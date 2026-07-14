SUMMARY = "PoSRP SSH user CA public key and hardened sshd_config drop-in"
DESCRIPTION = "Installs the user CA public key at /etc/ssh/ssh_user_ca.pub and a \
sshd_config drop-in that turns on TrustedUserCAKeys and RevokedKeys, disables \
password auth, and sets PermitRootLogin to prohibit-password."
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

inherit allarch

SRC_URI = " \
    file://ssh_user_ca.pub \
    file://10-posrp-ca.conf \
"

S = "${UNPACKDIR}"

RDEPENDS:${PN} = "openssh-sshd"

do_install() {
    install -d ${D}${sysconfdir}/ssh
    install -m 0644 ${UNPACKDIR}/ssh_user_ca.pub ${D}${sysconfdir}/ssh/ssh_user_ca.pub

    install -d ${D}${sysconfdir}/ssh/sshd_config.d
    install -m 0644 ${UNPACKDIR}/10-posrp-ca.conf \
        ${D}${sysconfdir}/ssh/sshd_config.d/10-posrp-ca.conf
}

FILES:${PN} = " \
    ${sysconfdir}/ssh/ssh_user_ca.pub \
    ${sysconfdir}/ssh/sshd_config.d/10-posrp-ca.conf \
"
