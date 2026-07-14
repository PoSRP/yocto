SUMMARY = "PoSRP Fluent Bit log rotation"
DESCRIPTION = "Rotates, compresses, and trims Fluent Bit output files \
under /data/log on a systemd timer."
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

inherit allarch systemd

SRC_URI = " \
    file://fluent-bit-log-rotate \
    file://log-rotate.conf \
    file://fluent-bit-log-rotate.service \
    file://fluent-bit-log-rotate.timer \
"

S = "${UNPACKDIR}"

SYSTEMD_SERVICE:${PN} = "fluent-bit-log-rotate.timer"

RDEPENDS:${PN} = "bash gzip"

do_install() {
    install -d ${D}${sbindir}
    install -m 0755 ${UNPACKDIR}/fluent-bit-log-rotate \
        ${D}${sbindir}/fluent-bit-log-rotate

    install -d ${D}${sysconfdir}/fluent-bit
    install -m 0644 ${UNPACKDIR}/log-rotate.conf \
        ${D}${sysconfdir}/fluent-bit/log-rotate.conf

    install -d ${D}${systemd_system_unitdir}
    install -m 0644 ${UNPACKDIR}/fluent-bit-log-rotate.service \
        ${D}${systemd_system_unitdir}/fluent-bit-log-rotate.service
    install -m 0644 ${UNPACKDIR}/fluent-bit-log-rotate.timer \
        ${D}${systemd_system_unitdir}/fluent-bit-log-rotate.timer
}

FILES:${PN} = " \
    ${sbindir}/fluent-bit-log-rotate \
    ${sysconfdir}/fluent-bit/log-rotate.conf \
    ${systemd_system_unitdir}/fluent-bit-log-rotate.service \
    ${systemd_system_unitdir}/fluent-bit-log-rotate.timer \
"
