#!/bin/sh
set -e

# Runs as root, but only for these three lines.
#
# A mounted volume replaces whatever was in the image at that path,
# including its ownership — so the chown in the Dockerfile is wiped
# at runtime and has to happen here instead, after the mount exists.
ROOT="${OUTBOX_STORAGE_ROOT:-/data/outbox-files}"

mkdir -p "$ROOT"
chown -R outbox:outbox "$ROOT"

# Drop to the unprivileged user for the actual application. exec
# replaces this shell with the JVM, so Java becomes PID 1 and
# receives shutdown signals directly.
exec su-exec outbox java $JAVA_OPTS -jar /app/app.jar