FILESEXTRAPATHS:prepend := "${THISDIR}/files:"

# Persist SSH host keys across reboots and OTA updates. Default read-only-rootfs
# handling in oe-core points sshd_config_readonly's HostKey lines at
# /var/run/ssh (tmpfs), which regenerates keys every boot and breaks known_hosts
# for every client. /data survives both.
OPENSSH_HOST_KEY_DIR_READONLY_CONFIG = "/data/persist/ssh"

SRC_URI:append = " file://10-data-mount.conf"

do_install:append() {
    install -d ${D}${systemd_unitdir}/system/sshdgenkeys.service.d
    install -m 0644 ${UNPACKDIR}/10-data-mount.conf \
        ${D}${systemd_unitdir}/system/sshdgenkeys.service.d/10-data-mount.conf
}

FILES:${PN}-sshd += " \
    ${systemd_unitdir}/system/sshdgenkeys.service.d \
    ${systemd_unitdir}/system/sshdgenkeys.service.d/10-data-mount.conf \
"
