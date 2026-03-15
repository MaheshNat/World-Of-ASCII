#!/bin/zsh
set -euo pipefail

ROOT_DIR=${0:A:h:h}
export GRADLE_USER_HOME="${ROOT_DIR}/.gradle-user-home"

exec "${ROOT_DIR}/gradlew" "$@"
