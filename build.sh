#!/bin/bash
# Now builds both APK (debug-signed) and AAB (release-signed) with heart icon, targetSdk 35.
exec "$(dirname "$0")/build-release.sh"
