#!/bin/bash
set -euo pipefail

SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd -- "$SCRIPT_DIR/../../../../../.." && pwd)"
SOURCE_DIR="$PROJECT_ROOT/src"
BUILD_DIR="$SCRIPT_DIR/build"
JAR_FILE="$SCRIPT_DIR/member1.jar"

rm -rf "$BUILD_DIR" "$JAR_FILE"
mkdir -p "$BUILD_DIR"

find "$SCRIPT_DIR" -name "*.java" -print0 | xargs -0 javac -sourcepath "$SOURCE_DIR" -d "$BUILD_DIR"

jar cf "$JAR_FILE" \
  -C "$BUILD_DIR" com/ictuniversity/busmanagement/group2/app/AppConfig.class \
  -C "$BUILD_DIR" com/ictuniversity/busmanagement/group2/domain \
  -C "$BUILD_DIR" com/ictuniversity/busmanagement/group2/repository

echo "Member 1 JAR created: $JAR_FILE"
