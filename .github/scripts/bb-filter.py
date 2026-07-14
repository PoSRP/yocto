#!/usr/bin/env python3
"""
Filter bitbake's piped output for CI: write the full log to BITBAKE_LOG,
print a much terser stream to stdout.
- Periodic progress with the recipes currently running
- Every warning and error with its indented continuation lines so failure context stays intact.

Environment knobs:
  BITBAKE_LOG                  path to write the full log (default bitbake-build.log)
  BITBAKE_PROGRESS_INTERVAL    seconds between periodic status prints (default 30)
  BITBAKE_PROGRESS_MAX_RECIPES max recipe names shown per status line (default 10)
"""

import os
import re
import sys
import time

LOG_FILE = os.environ.get("BITBAKE_LOG", "bitbake-build.log")
PROGRESS_INTERVAL = int(os.environ.get("BITBAKE_PROGRESS_INTERVAL", "30"))
MAX_RECIPES_SHOWN = int(os.environ.get("BITBAKE_PROGRESS_MAX_RECIPES", "10"))

PASSTHROUGH = re.compile(
    r"^("
    r"Parsing of \d+|"
    r"Sstate summary:|"
    r"NOTE: Tasks Summary:|"
    r"NOTE: Executing Tasks|"
    r"NOTE: Resolving any missing|"
    r"NOTE: Fetching uninative|"
    r"Summary:"
    r")"
)

ERROR_LINE = re.compile(r"^(ERROR|WARNING|FATAL|CRITICAL):")
SETSCENE_PROGRESS = re.compile(r"^NOTE: Running setscene task (\d+) of (\d+)")
TASK_PROGRESS = re.compile(r"^NOTE: Running (?:noexec )?task (\d+) of (\d+)")
RECIPE_STARTED = re.compile(r"^NOTE: recipe ([^:]+): task ([\w.]+): Started")
RECIPE_FINISHED = re.compile(
    r"^NOTE: recipe ([^:]+): task ([\w.]+): (Succeeded|Failed)"
)
SUMMARY_FAILED = re.compile(r"^Summary: \d+ tasks? failed:")


def recipe_name(s):
    # Strip the trailing -rN release suffix
    return re.sub(r"-r\d+$", "", s)


def unique_names(entries):
    seen = set()
    out = []
    for name, _ in entries:
        if name not in seen:
            seen.add(name)
            out.append(name)
    return out


def main():
    setscene_done = setscene_total = 0
    task_done = task_total = 0
    running_setscene = []
    running_work = []
    last_progress = time.monotonic()

    def emit_progress(force=False):
        nonlocal last_progress
        now = time.monotonic()
        if not force and now - last_progress < PROGRESS_INTERVAL:
            return
        last_progress = now
        ts = time.strftime("%H:%M:%S")
        if setscene_total and setscene_done < setscene_total and running_setscene:
            names = unique_names(running_setscene)
            shown = names[:MAX_RECIPES_SHOWN]
            extra = len(names) - len(shown)
            tail = f", +{extra} more" if extra else ""
            print(
                f"[{ts}] Running setscene tasks ({setscene_done}/{setscene_total}): {', '.join(shown)}{tail}",
                flush=True,
            )
        if task_total and running_work:
            names = unique_names(running_work)
            shown = names[:MAX_RECIPES_SHOWN]
            extra = len(names) - len(shown)
            tail = f", +{extra} more" if extra else ""
            print(
                f"[{ts}] Running work tasks ({task_done}/{task_total}): {', '.join(shown)}{tail}",
                flush=True,
            )

    in_build_config = False
    build_config_lines = []
    in_failure_list = False
    in_error = False

    with open(LOG_FILE, "w", buffering=1) as log:
        for line in sys.stdin:
            log.write(line)
            s = line.rstrip()

            if s == "Build Configuration:":
                in_build_config = True
                build_config_lines = [s]
                continue
            if in_build_config:
                if s == "":
                    print("\n".join(build_config_lines), flush=True)
                    print("", flush=True)
                    in_build_config = False
                    build_config_lines = []
                else:
                    build_config_lines.append(s)
                continue

            if SUMMARY_FAILED.match(s):
                in_failure_list = True
                print(s, flush=True)
                continue
            if in_failure_list:
                if s.startswith((" ", "\t")):
                    print(s, flush=True)
                    continue
                in_failure_list = False

            if in_error:
                if s == "" or s.startswith((" ", "\t")):
                    print(s, flush=True)
                    continue
                in_error = False

            if ERROR_LINE.match(s):
                print(s, flush=True)
                in_error = True
                continue

            if PASSTHROUGH.match(s):
                print(s, flush=True)
                continue

            m = SETSCENE_PROGRESS.match(s)
            if m:
                setscene_done = int(m.group(1))
                setscene_total = int(m.group(2))
                emit_progress()
                continue

            m = TASK_PROGRESS.match(s)
            if m:
                task_done = int(m.group(1))
                task_total = int(m.group(2))
                emit_progress()
                continue

            m = RECIPE_STARTED.match(s)
            if m:
                recipe, task = m.group(1), m.group(2)
                entry = (recipe_name(recipe), task)
                target = (
                    running_setscene if task.endswith("_setscene") else running_work
                )
                if entry not in target:
                    target.append(entry)
                continue

            m = RECIPE_FINISHED.match(s)
            if m:
                recipe, task, outcome = m.group(1), m.group(2), m.group(3)
                entry = (recipe_name(recipe), task)
                target = (
                    running_setscene if task.endswith("_setscene") else running_work
                )
                if entry in target:
                    target.remove(entry)
                if outcome == "Failed":
                    print(s, flush=True)
                continue

    ts = time.strftime("%H:%M:%S")
    if setscene_total:
        print(f"[{ts}] Final setscene: {setscene_done}/{setscene_total}", flush=True)
    if task_total:
        print(f"[{ts}] Final work tasks: {task_done}/{task_total}", flush=True)


if __name__ == "__main__":
    main()
