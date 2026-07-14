<h1 align="center">PoSRP Yocto</h1>

<p align="center">
  A somewhat minimal Yocto Linux distro with Mender OTA and read-only roots
</p>

<p align="center">
  <a href="https://github.com/PoSRP/yocto/actions/workflows/ci-qemu.yaml"><img alt="QEMU" src="https://github.com/PoSRP/yocto/actions/workflows/ci-qemu.yaml/badge.svg"></a>
  <a href="https://github.com/PoSRP/yocto/actions/workflows/ci-hardware.yaml"><img alt="Hardware" src="https://github.com/PoSRP/yocto/actions/workflows/ci-hardware.yaml/badge.svg"></a>
  <a href="LICENSE"><img alt="License: MIT" src="https://img.shields.io/badge/license-MIT-blue?style=flat"></a>
</p>

---

## Significant details

- Systemd based
- Mender OTA with A/B layout and read-only rootfs
- Supported machines
  - QEMU
  - Orange Pi Zero 3 (no wireless *yet*)
- Docker dev env so I don't have to install a bunch of things
- Password-based root login permitted over serial
- Key-based SSH login only
- Fluent-bit controlled persistent logs with rotation

### Image targets

- `core-image-posrp`
  - The minimal "reference" image

## Encrypted files

Some files are encrypted with git-crypt. If you need full features, you'll have to fill them in yourself.

This can be empty, Mender will just reject us, `meta-posrp-distro/conf/distro/include/mender-secrets.inc`:

```sh
MENDER_TENANT_TOKEN=""
```

The SSH user CA public key at `meta-posrp-distro/recipes-connectivity/openssh-ca/files/ssh_user_ca.pub`
is also git-crypt encrypted. Replace it with the contents of your CA's `.pub` file (see SSH access below).

## Usage

Build the Docker image (first time or after Dockerfile changes):

```sh
docker compose build
```

Start a build session:

```sh
docker compose run --rm build
```

The build environment is set up automatically on login. Conf files are updated from samples on each start.

## Inside the container

Build an image for QEMU (default MACHINE):

```sh
bitbake core-image-posrp
```

Boot the image in QEMU:

```sh
run-core-image-posrp
```

Build an image for the Orange Pi Zero 3 (1GB):

```sh
export MACHINE=orange-pi-zero3
bitbake core-image-posrp
```

Flashing the image to a micro SD card (from outside Docker):

```sh
sudo bmaptool copy \
  tmp/deploy/images/orange-pi-zero3/core-image-posrp-orange-pi-zero3.sdimg \
  /dev/sdX
```

To set a non-default root password, we need to replace some of the content.
Mount the 4th image partition, and write a new password to it:

```sh
sudo mkdir -p /tmp/sd-mnt
sudo mount /dev/sdX4 /tmp/sd-mnt
echo -n 'new-real-password' | sudo tee /tmp/sd-mnt/root-password
sudo chmod 600 /tmp/sd-mnt/root-password
sudo umount /dev/sdX4
```

## SSH access

Hardware images use cert-based SSH only. Password auth is off and root login
is restricted to `prohibit-password`. QEMU images stay password-friendly for CI.

### One-time CA setup

Generate the user CA keypair somewhere safe:

```sh
mkdir -p ~/.posrp
ssh-keygen -t ed25519 -f ~/.posrp/ca_user -C posrp-user-ca
```

Copy the public key into the image tree so it gets baked in:

```sh
cp ~/.posrp/ca_user.pub \
   meta-posrp-distro/recipes-connectivity/openssh-ca/files/ssh_user_ca.pub
```

### Signing a user key

```sh
./scripts/sign-ssh-key.sh ~/.ssh/id_ed25519.pub posrp-thinkpad-x13
```

That writes `~/.ssh/id_ed25519-cert.pub` next to the key. `ssh` picks it up
automatically. The `<id>` is what shows up in sshd auth logs and is what you'd
revoke by. Override the CA key location with `POSRP_CA_KEY`.

### Revoking an ID

Build a KRL spec listing the IDs you want dead, generate the KRL, copy it to
the device's `/data/persist/ssh_revoked_keys`:

```sh
cat > krl.spec <<'EOF'
id: posrp-thinkpad-x13
EOF

ssh-keygen -k -f revoked.krl -s ~/.posrp/ca_user.pub krl.spec

scp revoked.krl root@<device>:/data/persist/ssh_revoked_keys
```

sshd reads the KRL on every auth attempt, so no restart needed. Next connection
attempt against a revoked cert fails.

## Repository secrets

Repository Actions secrets:

```sh
AWS_ACCESS_KEY_ID     # For the sstate and downloads cache
AWS_SECRET_ACCESS_KEY # For the sstate and downloads cache
AWS_ENDPOINT_URL      # For the sstate and downloads cache
GIT_CRYPT_KEY         # For unlocking the encrypted files
MENDER_TOKEN          # For pushing to mender from the release workflow
```

Dependabot will also need this set, same contents as the actions secrets:

```sh
AWS_ACCESS_KEY_ID     # For the sstate and downloads cache
AWS_SECRET_ACCESS_KEY # For the sstate and downloads cache
AWS_ENDPOINT_URL      # For the sstate and downloads cache
GIT_CRYPT_KEY         # For unlocking the encrypted files
```
