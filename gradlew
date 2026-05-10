#!/usr/bin/env sh
#############################################################################
# Gradle start up script for UN*X
#############################################################################

# Add default JVM options here. You can also use JAVA_OPTS and GRADLE_OPTS to pass JVM options to this script.
DEFAULT_JVM_OPTS="-Xmx64m"

APP_NAME="Gradle"

warn() {
  echo "$*" 1>&2
}

die() {
  warn "$*"
  exit 1
}

if [ -z "$JAVA_HOME" ]; then
  JAVA_CMD="java"
else
  JAVA_CMD="$JAVA_HOME/bin/java"
fi

if [ ! -x "$JAVA_CMD" ]; then
  die "Java executable not found. Please set JAVA_HOME to a JDK installation directory."
fi

BASEDIR=$(dirname "$0")
exec "$JAVA_CMD" $DEFAULT_JVM_OPTS -classpath "$BASEDIR/gradle/wrapper/gradle-wrapper.jar" org.gradle.wrapper.GradleWrapperMain "$@"
