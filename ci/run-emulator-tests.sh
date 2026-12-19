#!/usr/bin/env bash
set -uo pipefail
mkdir -p ci-results
status=0
gradle --no-daemon :app:connectedDebugAndroidTest || status=$?
adb logcat -d -t 5000 > ci-results/logcat.txt || true
for f in 01-library 02-form 03-detail 04-play-records 05-achievements; do
  if adb shell run-as com.example.gameshelf test -f "files/ci-$f.png"; then
    adb exec-out run-as com.example.gameshelf cat "files/ci-$f.png" > "ci-results/$f.png" || true
  fi
done
exit "$status"
