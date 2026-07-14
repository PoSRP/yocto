SUMMARY = "PoSRP fluent-bit configuration"
DESCRIPTION = "Fluent Bit pipeline definition for posrp-distro: \
inputs, filters, and file outputs writing under /data/log."
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

inherit allarch

SRC_URI = " \
    file://fluent-bit.yaml \
    file://fluent-bit-tmpfiles.conf \
    file://fluent-bit-override.conf \
"

S = "${UNPACKDIR}"

RDEPENDS:${PN} = "fluentbit"

do_install() {
    install -d ${D}${sysconfdir}/fluent-bit
    install -m 0644 ${UNPACKDIR}/fluent-bit.yaml \
        ${D}${sysconfdir}/fluent-bit/fluent-bit.yaml

    install -d ${D}${nonarch_libdir}/tmpfiles.d
    install -m 0644 ${UNPACKDIR}/fluent-bit-tmpfiles.conf \
        ${D}${nonarch_libdir}/tmpfiles.d/fluent-bit.conf

    install -d ${D}${systemd_unitdir}/system/fluent-bit.service.d
    install -m 0644 ${UNPACKDIR}/fluent-bit-override.conf \
        ${D}${systemd_unitdir}/system/fluent-bit.service.d/override.conf
}

FILES:${PN} = " \
    ${sysconfdir}/fluent-bit/fluent-bit.yaml \
    ${nonarch_libdir}/tmpfiles.d/fluent-bit.conf \
    ${systemd_unitdir}/system/fluent-bit.service.d/override.conf \
"
