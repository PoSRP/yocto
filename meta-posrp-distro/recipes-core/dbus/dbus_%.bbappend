FILESEXTRAPATHS:prepend := "${THISDIR}/files:"

SRC_URI:append = " file://10-setgid-cap.conf"

do_install:append() {
    install -d ${D}${systemd_unitdir}/system/dbus.service.d
    install -m 0644 ${UNPACKDIR}/10-setgid-cap.conf \
        ${D}${systemd_unitdir}/system/dbus.service.d/
}

FILES:${PN}:append = " \
    ${systemd_unitdir}/system/dbus.service.d \
    ${systemd_unitdir}/system/dbus.service.d/10-setgid-cap.conf \
"
