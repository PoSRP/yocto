SUMMARY = "First-boot root password provisioning with Mender-safe persistence"
DESCRIPTION = "Reads plaintext /data/root-password on first boot, hashes it, \
persists the resulting shadow file to /data/persist/shadow, and bind-mounts \
that over /etc/shadow on every boot so A/B rootfs updates don't wipe the \
credential. Fails loud if no password source is present, so the read-only \
rootfs never silently boots with an unset root password."
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

inherit allarch systemd

SRC_URI = " \
    file://posrp-root-password \
    file://posrp-root-password.service \
"

S = "${UNPACKDIR}"

SYSTEMD_SERVICE:${PN} = "posrp-root-password.service"

RDEPENDS:${PN} = "openssl-bin"

do_install() {
    install -d ${D}${sbindir}
    install -m 0755 ${UNPACKDIR}/posrp-root-password ${D}${sbindir}/posrp-root-password

    install -d ${D}${systemd_system_unitdir}
    install -m 0644 ${UNPACKDIR}/posrp-root-password.service \
        ${D}${systemd_system_unitdir}/posrp-root-password.service
}

FILES:${PN} = " \
    ${sbindir}/posrp-root-password \
    ${systemd_system_unitdir}/posrp-root-password.service \
"
