#!/bin/sh
set -eu

if [ "$#" -lt 1 ]; then
    echo "Usage: $0 CONFIG_FILE [GRADLE_ARGUMENT...]" >&2
    exit 2
fi

config_file=$1
shift

case "$config_file" in
    /*) ;;
    *) config_file="$PWD/$config_file" ;;
esac

project_directory=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)

exec "$project_directory/gradlew" -p "$project_directory" \
    -Pmodkit.targets=26.4-fabric \
    :26.4-fabric:migrateConfig "-PconfigFile=$config_file" "$@"
