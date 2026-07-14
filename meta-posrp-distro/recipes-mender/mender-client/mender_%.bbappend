FILESEXTRAPATHS:prepend := "${THISDIR}/files:"

# Replace the upstream MAC-only identity script with our own.
SRC_URI:append = " file://mender-device-identity"

do_install:append() {
    install -m 0755 ${UNPACKDIR}/mender-device-identity \
        ${D}${datadir}/mender/identity/mender-device-identity
}

# Remove test-only kernel modules added by meta-mender-qemu.
# These are only needed by Mender's own integration test suite and are not
# present in our kernel build.
RDEPENDS:mender-auth:remove:mender-image:qemuall = "kernel-module-ipt-reject kernel-module-ts-bm kernel-module-xt-string"
