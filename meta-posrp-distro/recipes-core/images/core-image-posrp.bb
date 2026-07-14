SUMMARY = "PoSRP base image"
LICENSE = "MIT"

require recipes-core/images/core-image-minimal.bb

IMAGE_FEATURES:append = " \
    ssh-server-openssh \
    dev-pkgs \
"

# qemuarm64 is the machine-less test path. Keep password + empty-root so CI can
# ssh in without setting up cert auth. Hardware uses cert-only auth via
# posrp-ssh-ca, which sets PermitRootLogin prohibit-password in a sshd_config
# drop-in, so allow-root-login is not needed there.
IMAGE_FEATURES:append:qemuarm64 = " allow-root-login empty-root-password allow-empty-password"
IMAGE_INSTALL:append:orange-pi-zero3 = " posrp-root-password posrp-ssh-ca posrp-ssh-revocation kernel-modules coreutils wireless-regdb-static"

IMAGE_INSTALL:append = " bash fluent-bit-config fluent-bit-log-rotate posrp-tests"

# Adding 'posrp' as a default password to make testing easier
inherit extrausers
EXTRA_USERS_PARAMS:append:orange-pi-zero3 = " usermod -p '\$6\$/vmEzlpSFTUfLtt2\$63L2JOhY9nDUg9C9sO9t/89VTsQiqyIdG.r9X0ScNajrpqWp5pykY3/9PrnEVpOHbPUMuJ68YVXyHbbV5qgBU.' root;"

IMAGE_INSTALL:append = " \
    usbutils \
    i2c-tools \
    libgpiod-tools \
    procps \
    iproute2 \
    htop \
    less \
    file \
    tree \
    lsof \
    jq \
    nano \
    strace \
    tcpdump \
"

# bluez5 only where the hardware exists
IMAGE_INSTALL:append = "${@bb.utils.contains('MACHINE_FEATURES', 'bluetooth', ' bluez5', '', d)}"

# Bake a stable UUID into the QEMU rootfs so mender-device-identity always
# reports a consistent hardware_id without needing a writable data partition.
python bake_qemu_machine_uuid() {
    import os, uuid as _uuid
    uuid_file = os.path.join(d.getVar('TOPDIR'), 'conf', 'qemu-machine-uuid')
    if not os.path.exists(uuid_file):
        with open(uuid_file, 'w') as f:
            f.write(str(_uuid.uuid4()) + '\n')
    with open(uuid_file) as f:
        machine_uuid = f.read().strip()
    dest = os.path.join(d.getVar('IMAGE_ROOTFS'), 'etc', 'mender', 'machine-uuid')
    os.makedirs(os.path.dirname(dest), exist_ok=True)
    with open(dest, 'w') as f:
        f.write(machine_uuid + '\n')
}
ROOTFS_POSTPROCESS_COMMAND:append:qemuarm64 = " bake_qemu_machine_uuid"

# Add TFA for the opiz3 hardware
EXTRA_IMAGEDEPENDS:append:orange-pi-zero3 = " trusted-firmware-a"

# meta-mender's mender-bootimg.bbclass reads ${DEPLOY_DIR_IMAGE}/${KERNEL_IMAGETYPE}
# in its IMAGE_CMD but only declares dosfstools-native/mtools-native as
# do_image_bootimg[depends]. oe-core only chains virtual/kernel:do_deploy off
# do_build, so scheduler order is undefined. bitbake 2.18 reshuffled it and
# started running do_image_bootimg before Image was deployed.
do_image_bootimg[depends] += "virtual/kernel:do_deploy"

# Drop sunxi64.inc's wic.gz/wic.bmap defaults. The Mender sdimg image type builds the
# full A/B SD image natively and meta-sunxi's WKS_FILES default doesn't include A/B.
IMAGE_FSTYPES:remove:orange-pi-zero3 = "wic.gz wic.bmap"

# Pin orange-pi-zero3 rootfs to a fixed 2 GiB budget. Mender A/B partitions
# cannot be resized via update, so we size them generously up front.
ROOTFS_PART_SIZE_MB:orange-pi-zero3 = "2048"
IMAGE_ROOTFS_SIZE:orange-pi-zero3 = "${@int('${ROOTFS_PART_SIZE_MB}') * 1024}"
IMAGE_OVERHEAD_FACTOR:orange-pi-zero3 = "1.0"
IMAGE_ROOTFS_EXTRA_SPACE:orange-pi-zero3 = "0"
IMAGE_ROOTFS_MAXSIZE:orange-pi-zero3 = "${@int('${ROOTFS_PART_SIZE_MB}') * 1024}"

# Add a line in the build output about how much space we're consuming
ROOTFS_POSTPROCESS_COMMAND:append:orange-pi-zero3 = " check_rootfs_size;"
check_rootfs_size() {
    local part_kb=$(expr ${ROOTFS_PART_SIZE_MB} \* 1024)
    local used_kb=$(du -sk ${IMAGE_ROOTFS} | cut -f1)
    local pct=$(expr ${used_kb} \* 100 / ${part_kb})
    local pct_warn=70
    bbplain "[rootfs size]: ${used_kb} KB used of ${part_kb} KB, ${pct}% of ${ROOTFS_PART_SIZE_MB} MB partition budget"
    if [ "${pct}" -gt "${pct_warn}" ]; then
        bbwarn "[rootfs size]: Rootfs is over ${pct_warn}% of partition budget"
    fi
}
