#!/bin/sh
# J-5 vertical screenshots + recording (session 36): the runner executes
# the workflow step's script ONE LINE per `sh -c`, so heredocs and
# multi-line loops NEVER survive — this file is the only way to carry
# them. Invoked as a single line: `sh tools/visual-audit-run.sh`.
set +e
mkdir -p ./visual-audit-pngs
adb logcat -c || true
adb shell screenrecord /sdcard/visual-audit-run.mp4 || true &
REC_PID=$!
( adb logcat -s VisualAudit:I | while read -r line; do
  name=$(echo "$line" | sed -n 's/.*VISUAL-PARK \(.*\)$/\1/p')
  if [ -n "$name" ]; then
    sleep 2
    adb exec-out screencap -p > "./visual-audit-pngs/${name}.png" || true
    echo "captured ${name}.png"
  fi
done ) &
TAIL_PID=$!
timeout 400 ./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.roshansahu.kosha.visual.VisualAuditTest -Pandroid.testInstrumentationRunnerArguments.visualAudit=true --stacktrace || true
sleep 3
kill $TAIL_PID $REC_PID 2>/dev/null || true
sleep 3
adb pull /sdcard/visual-audit-run.mp4 ./visual-audit-pngs/ || true
ls -la ./visual-audit-pngs/ || true
