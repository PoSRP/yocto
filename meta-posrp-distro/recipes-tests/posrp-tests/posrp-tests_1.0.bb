SUMMARY = "PoSRP on-device regression tests"
DESCRIPTION = "Runs some functional checks for both QEMU and hardware."
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

inherit allarch

SRC_URI = "file://posrp-tests"
S = "${UNPACKDIR}"

RDEPENDS:${PN} = "bash gzip"

do_install() {
    install -d ${D}${sbindir}
    install -m 0755 ${UNPACKDIR}/posrp-tests ${D}${sbindir}/posrp-tests
}

FILES:${PN} = "${sbindir}/posrp-tests"
