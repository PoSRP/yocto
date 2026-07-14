# The kernel's conmakehash tool regenerates consolemap_deftbl.c from cp437.uni
# during our build and bakes the absolute input path into a header comment.
# That path lives under TMPDIR, so the linux-mainline-src package trips the
# [buildpaths] QA check. It's a debug-only comment, not a runtime string, so
# suppress the check rather than post-processing generated kernel source.
INSANE_SKIP:${PN}-src += "buildpaths"
