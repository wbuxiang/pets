#!/bin/sh
# ----------------------------------------------------------------------------
# Maven Wrapper startup script, POSIX shell script
# ----------------------------------------------------------------------------

set -e

BASEDIR="$(cd "$(dirname "$0")" && pwd)"
WRAPPER_JAR="$BASEDIR/.mvn/wrapper/maven-wrapper.jar"
WRAPPER_LAUNCHER=org.apache.maven.wrapper.MavenWrapperMain

if [ ! -f "$WRAPPER_JAR" ]; then
  echo "Maven Wrapper jar not found at $WRAPPER_JAR" >&2
  exit 1
fi

JAVA_EXE="java"
if [ -n "$JAVA_HOME" ] && [ -x "$JAVA_HOME/bin/java" ]; then
  JAVA_EXE="$JAVA_HOME/bin/java"
fi

exec "$JAVA_EXE" ${MAVEN_OPTS} -classpath "$WRAPPER_JAR" "-Dmaven.multiModuleProjectDirectory=$BASEDIR" $WRAPPER_LAUNCHER "$@"

