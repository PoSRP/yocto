FROM ubuntu:26.04

ENV DEBIAN_FRONTEND=noninteractive
ENV LANG=en_US.UTF-8
ENV LC_ALL=en_US.UTF-8

RUN apt-get update && apt-get install -y \
    gawk wget git diffstat unzip texinfo \
    gcc build-essential chrpath socat cpio \
    python3 python3-pip python3-pexpect \
    xz-utils debianutils iputils-ping \
    python3-git python3-jinja2 python3-subunit \
    zstd lz4 file locales libacl1 libcrypt-dev \
    qemu-efi-aarch64 xxd \
    && locale-gen en_US.UTF-8 \
    && rm -rf /var/lib/apt/lists/*

RUN wget -q https://awscli.amazonaws.com/awscli-exe-linux-x86_64.zip -O /tmp/awscliv2.zip \
    && unzip -q /tmp/awscliv2.zip -d /tmp \
    && /tmp/aws/install \
    && rm -rf /tmp/awscliv2.zip /tmp/aws

USER ubuntu
WORKDIR /workspace

RUN cat >> /home/ubuntu/.bashrc << 'EOF'
if [ -d /workspace/openembedded-core ]; then
    mkdir -p /workspace/build/conf
    cp --update /workspace/conf/local.conf.sample /workspace/build/conf/local.conf
    cp --update /workspace/conf/bblayers.conf.sample /workspace/build/conf/bblayers.conf
    source /workspace/openembedded-core/oe-init-build-env /workspace/build > /dev/null
    export PATH=/workspace/scripts:$PATH
    /workspace/scripts/gen-version > /workspace/build/conf/auto-version.inc
    run-core-image-posrp() { runqemu qemuarm64 core-image-posrp nographic slirp snapshot "$@"; }
fi
EOF

CMD ["/bin/bash"]
