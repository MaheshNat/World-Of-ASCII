#!/bin/zsh
set -euo pipefail

ROOT_DIR=${0:A:h:h}

export WORLD_OF_ASCII_DEBUG="${WORLD_OF_ASCII_DEBUG:-true}"

exec "${ROOT_DIR}/scripts/gradle.sh" run "$@"
