#!/usr/bin/env python3

"""
QEMU boot harness for core-image-posrp.

Boots QEMU via runqemu, logs in over the serial console, runs the on-device
tests (/usr/sbin/posrp-tests) and outputs to stdout and exit code.
"""

import os
import sys
import pexpect

BOOT_TIMEOUT = 600  # TCG arm64 without KVM is slow; allow 10 minutes
TESTS_TIMEOUT = 300  # posrp-tests includes a long fluent-bit settle
RUNQEMU_CMD = "runqemu qemuarm64 core-image-posrp nographic nonetwork snapshot"
QEMU_LOG = os.environ.get("QEMU_LOG", "qemu-test.log")
PROMPT = r"root@qemuarm64:.*#\s"


class Tee:
    def __init__(self, *streams):
        self.streams = streams

    def write(self, data):
        if isinstance(data, str):
            data = data.replace("\r", "")
        for s in self.streams:
            s.write(data)

    def flush(self):
        for s in self.streams:
            try:
                s.flush()
            except Exception:
                pass


qemu_log = open(QEMU_LOG, "w", buffering=1)
child = pexpect.spawn(
    RUNQEMU_CMD,
    encoding="utf-8",
    codec_errors="replace",
    timeout=BOOT_TIMEOUT,
)

child.logfile_read = qemu_log

exit_code = 1
try:
    print("Waiting for boot...")
    child.expect(r"qemuarm64 login:\s*", timeout=BOOT_TIMEOUT)
    child.sendline("root")
    child.expect(PROMPT, timeout=30)
    print("Logged in. Running posrp-tests.\n")

    child.logfile_read = Tee(sys.stdout, qemu_log)
    child.sendline("/usr/sbin/posrp-tests; printf '__POSRP_EXIT_%d__\\n' $?")
    child.expect(r"__POSRP_EXIT_(\d+)__", timeout=TESTS_TIMEOUT)
    exit_code = int(child.match.group(1))

    child.logfile_read = qemu_log
    child.sendline("poweroff")
    child.expect(pexpect.EOF, timeout=60)
except pexpect.TIMEOUT:
    print(
        f"\nFAIL: posrp-tests did not finish within {TESTS_TIMEOUT}s "
        "(no exit sentinel seen). Check output above for the last emitted line."
    )
    child.close(force=True)
    sys.exit(1)
except pexpect.EOF:
    print("\nFAIL: QEMU exited unexpectedly")
    sys.exit(1)
finally:
    if child.isalive():
        child.close(force=True)
    qemu_log.close()

sys.exit(exit_code)
