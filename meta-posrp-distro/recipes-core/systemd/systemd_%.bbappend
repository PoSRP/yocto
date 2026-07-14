# We want to stop a possible race against tmpfiles because of our read-only rootfs

FILESEXTRAPATHS:prepend := "${THISDIR}/files:"

SRC_URI:append = " file://10-tmpfiles-ordering.conf"
SRC_URI:append:orange-pi-zero3 = " file://50-lan.network"

do_install:append() {
    install -d ${D}${systemd_unitdir}/system/systemd-timesyncd.service.d
    install -m 0644 ${UNPACKDIR}/10-tmpfiles-ordering.conf \
        ${D}${systemd_unitdir}/system/systemd-timesyncd.service.d/
}

do_install:append:orange-pi-zero3() {
    install -d ${D}${systemd_unitdir}/network
    install -m 0644 ${UNPACKDIR}/50-lan.network \
        ${D}${systemd_unitdir}/network/50-lan.network
}

FILES:${PN}-timesyncd:append = " \
    ${systemd_unitdir}/system/systemd-timesyncd.service.d \
    ${systemd_unitdir}/system/systemd-timesyncd.service.d/10-tmpfiles-ordering.conf \
"

FILES:${PN}-networkd:append:orange-pi-zero3 = " \
    ${systemd_unitdir}/network/50-lan.network \
"
