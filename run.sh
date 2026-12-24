#!/usr/bin/env bash
set -e
cd "$(dirname "$0")"
if ! command -v mvn >/dev/null 2>&1; then
  echo "Apache Maven belum terpasang. Instal Maven terlebih dahulu." >&2
  exit 1
fi
mvn clean package
java -jar target/PandawaMotorECommerce.jar
