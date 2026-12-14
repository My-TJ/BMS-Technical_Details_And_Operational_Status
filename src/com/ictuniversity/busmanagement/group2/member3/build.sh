#!/bin/bash
set -euo pipefail

SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd -- "$SCRIPT_DIR/../../../../../.." && pwd)"
SOURCE_DIR="$PROJECT_ROOT/src"
BUILD_DIR="$SCRIPT_DIR/build"
JAR_FILE="$SCRIPT_DIR/member3.jar"

rm -rf "$BUILD_DIR" "$JAR_FILE"
mkdir -p "$BUILD_DIR"

PROJECT_MEMBER_ROOT="$SOURCE_DIR/com/ictuniversity/busmanagement/group2"

find "$PROJECT_MEMBER_ROOT/member1" "$PROJECT_MEMBER_ROOT/member2" "$PROJECT_MEMBER_ROOT/member4/report" "$SCRIPT_DIR" -name "*.java" -print0 | xargs -0 javac -sourcepath "$SOURCE_DIR" -d "$BUILD_DIR"

jar cfe "$JAR_FILE" com.ictuniversity.busmanagement.group2.Main -C "$BUILD_DIR" com/ictuniversity/busmanagement/group2

echo "Member 3 executable JAR created: $JAR_FILE"
