FILESEXTRAPATHS:prepend := "${THISDIR}/files:"

# Enable CONFIG_SYN_COOKIES so systemd-sysctl doesn't warn about missing
# net/ipv4/tcp_syncookies at boot, and so the SYN flood mitigation is
# actually available.
SRC_URI:append = " file://syncookies.cfg"
