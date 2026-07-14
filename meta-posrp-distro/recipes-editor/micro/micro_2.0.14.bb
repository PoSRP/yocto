DESCRIPTION = "Micro is a terminal-based text editor that aims to be easy to use and intuitive"
SUMMARY = "A small TUI text editor"
HOMEPAGE = "https://micro-editor.github.io"
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://LICENSE;md5=5d3b6c44af6e9177296f05709aab74a4"

# Go doesn't use system ld, so GNU_HASH can't be injected - skip check
INSANE_SKIP:${PN} += "ldflags"

do_compile[network] = "1"

SRC_URI = "git://github.com/zyedidia/micro.git;protocol=https;branch=master"

SRCREV = "04c577049ca898f097cd6a2dae69af0b4d4493e1"

S = "${WORKDIR}/git"

DEPENDS += "go-native"

do_compile() {
  oe_runmake build
}

do_install() {
  install -d ${D}${bindir}
  install -m 0755 micro ${D}${bindir}/micro
}
