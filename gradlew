#!/bin/sh
export JAVA_HOME=$(/usr/libexec/java_home)
DIR="$(cd "$(dirname "$0")" && pwd)"
"$DIR/gradle/wrapper/gradle-wrapper.jar" "$@"
