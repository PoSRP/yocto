#!/bin/sh
# Sign a user public key with the PoSRP user CA. Produces a certificate valid
# for 52 weeks, principal 'root', identified by <id>.
#
# The cert's <id> is what appears in KRL revocation entries and sshd auth logs.
#
# Usage:
#   ./scripts/sign-ssh-key.sh <path-to-user.pub> <id>
#
# Env:
#   POSRP_CA_KEY  path to the CA private key (default: $HOME/.posrp/ca_user)
set -eu

USER_PUB=${1:?usage: $0 <user.pub> <id>}
ID=${2:?usage: $0 <user.pub> <id>}

CA_KEY=${POSRP_CA_KEY:-$HOME/.posrp/ca_user}

if [ ! -r "$CA_KEY" ]; then
    echo "sign-ssh-key: CA private key not readable at $CA_KEY" >&2
    echo "sign-ssh-key: set POSRP_CA_KEY or place the key at the default path" >&2
    exit 1
fi

if [ ! -r "$USER_PUB" ]; then
    echo "sign-ssh-key: cannot read $USER_PUB" >&2
    exit 1
fi

ssh-keygen -s "$CA_KEY" -I "$ID" -n root -V +52w "$USER_PUB"
echo "sign-ssh-key: wrote ${USER_PUB%.pub}-cert.pub"
