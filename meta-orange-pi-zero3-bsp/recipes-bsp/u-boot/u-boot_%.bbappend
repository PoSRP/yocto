# meta-sunxi's u-boot bbappend sets BL31=${DEPLOY_DIR_IMAGE}/bl31.bin, which
# assumes a TFA recipe that deploys to the top level of DEPLOY_DIR_IMAGE.
# meta-arm's TFA (via firmware.bbclass) deploys to a per-PN subdir and isn't
# reliably scheduled in time anyway. The bl31.bin is already in the recipe
# sysroot via populate_sysroot, so point BL31 at that path. EXTRA_OEMAKE
# accumulates and make takes the last value when the same var is repeated,
# so this overrides the sunxi setting.
EXTRA_OEMAKE:append:orange-pi-zero3 = " BL31=${RECIPE_SYSROOT}/firmware/trusted-firmware-a/bl31.bin"

# Bake a default kernel command line and a longer autoboot delay. Mender's
# bootcmd appends ${bootargs} when launching the kernel, but the upstream
# orangepi_zero3 defconfig leaves bootargs empty, so the kernel boots silent
# with no console. The 2s default autoboot delay is also too short to reliably
# interrupt, so bump it to 5s.
do_configure:append:orange-pi-zero3() {
    sed -i \
        -e '/^# CONFIG_USE_BOOTARGS is not set/d' \
        -e '/^CONFIG_BOOTARGS=/d' \
        -e '/^CONFIG_BOOTDELAY=/d' \
        ${B}/.config
    cat >> ${B}/.config <<EOF
CONFIG_USE_BOOTARGS=y
CONFIG_BOOTARGS="console=ttyS0,115200 earlycon clk_ignore_unused"
CONFIG_BOOTDELAY=5
EOF
    cd ${B}
    oe_runmake olddefconfig
}
