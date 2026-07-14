SUMMARY = "Ensure a valid (possibly empty) SSH KRL exists on /data before sshd starts"
DESCRIPTION = "sshd's RevokedKeys directive points at /data/persist/ssh_revoked_keys. \
A missing or malformed KRL makes sshd reject every pubkey authentication, so this \
oneshot creates an empty valid KRL on first boot when nothing is there yet. Live \
revocation is done by writing an updated KRL directly to that path; sshd reads it \
on every auth attempt."
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

inherit allarch systemd

SRC_URI = " \
    file://posrp-ssh-revocation \
    file://posrp-ssh-revocation.service \
"

S = "${UNPACKDIR}"

SYSTEMD_SERVICE:${PN} = "posrp-ssh-revocation.service"

RDEPENDS:${PN} = "openssh-keygen"

do_install() {
    install -d ${D}${sbindir}
    install -m 0755 ${UNPACKDIR}/posrp-ssh-revocation ${D}${sbindir}/posrp-ssh-revocation

    install -d ${D}${systemd_system_unitdir}
    install -m 0644 ${UNPACKDIR}/posrp-ssh-revocation.service \
        ${D}${systemd_system_unitdir}/posrp-ssh-revocation.service
}

FILES:${PN} = " \
    ${sbindir}/posrp-ssh-revocation \
    ${systemd_system_unitdir}/posrp-ssh-revocation.service \
"
