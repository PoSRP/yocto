# qemuarm64 uses QEMU's runtime-generated DTB - no packaged DTB is built,
# so kernel-devicetree doesn't exist and must not be required.
MACHINE_ESSENTIAL_EXTRA_RDEPENDS:remove = "kernel-devicetree"

# meta-sunxi only ships the DTB via IMAGE_BOOT_FILES (FAT boot partition), but
# Mender's bootcmd loads it from /boot/${mender_dtb_name} on the ext4 rootfs.
# Pull kernel-devicetree into the boot-essential set so each rootfs slot has
# its own copy.
MACHINE_ESSENTIAL_EXTRA_RRECOMMENDS:append:orange-pi-zero3 = " kernel-devicetree"

# Bootloader: grub on qemuarm64 (default from mender-full), u-boot on sunxi.
MENDER_FEATURES_ENABLE:append:orange-pi-zero3 = " mender-uboot"
MENDER_FEATURES_DISABLE:append:orange-pi-zero3 = " mender-grub"

# Image type: uefiimg on qemuarm64 (default from mender-full), sdimg on sunxi.
_MENDER_IMAGE_TYPE_DEFAULT:orange-pi-zero3 = "mender-image-sd"

# qemuarm64 disk is presented via virtio-blk-pci, guest sees /dev/vda not /dev/mmcblk0
MENDER_STORAGE_DEVICE:qemuarm64 = "/dev/vda"

# Boot from the full partitioned uefiimg (not raw ext4) so all 4 mender partitions exist
QB_DEFAULT_FSTYPE:qemuarm64 = "uefiimg"
# Direct kernel boot (no UEFI firmware in QEMU) so hardcode root to rootfs-A partition
QB_KERNEL_ROOT:qemuarm64 = "/dev/vda2"

# Some reasonably large enough size for 2x roots + data on QEMU
MENDER_STORAGE_TOTAL_SIZE_MB:qemuarm64 = "2048"

# Mender SD-card storage layout for orange-pi-zero3. Sunxi SPL convention.
# Disk:
#   [MBR]
#   [SPL+uboot @ 8KiB]
#   [env x2 @ 4 MiB]
#   [p1=boot 128 MiB @ 8 MiB]
#   [p2=rootfsA 2 GiB]
#   [p3=rootfsB 2 GiB]
#   [p4=data ~3 GiB]
# Floor target is the smallest expected card (8 GiB nominal, ~7400 MiB usable).
MENDER_STORAGE_DEVICE:orange-pi-zero3 = "/dev/mmcblk0"
MENDER_STORAGE_TOTAL_SIZE_MB:orange-pi-zero3 = "7400"
MENDER_BOOT_PART_SIZE_MB:orange-pi-zero3 = "128"
MENDER_DATA_PART_SIZE_MB:orange-pi-zero3 = "3072"
MENDER_PARTITION_ALIGNMENT:orange-pi-zero3 = "1048576"
MENDER_IMAGE_BOOTLOADER_FILE:orange-pi-zero3 = "u-boot-sunxi-with-spl.bin"
MENDER_IMAGE_BOOTLOADER_BOOTSECTOR_OFFSET:orange-pi-zero3 = "16"
MENDER_UBOOT_ENV_STORAGE_DEVICE_OFFSET:orange-pi-zero3 = "4194304"
MENDER_RESERVED_SPACE_BOOTLOADER_DATA:orange-pi-zero3 = "8388608"

# I'm on the EU servers
MENDER_SERVER_URL = "https://eu.hosted.mender.io"
MENDER_ARTIFACT_NAME = "${MACHINE}-release-${DISTRO_VERSION}"

# Some known default for the poll intervals
MENDER_UPDATE_POLL_INTERVAL_SECONDS = "3600"
MENDER_INVENTORY_POLL_INTERVAL_SECONDS = "3600"

# Include our tenant token
require conf/distro/include/mender-secrets.inc
