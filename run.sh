#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"

mvn -B -ntp clean test "$@"
cat target/access-matrix.txt
