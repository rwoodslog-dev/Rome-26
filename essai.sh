mkdir -p res; P=fr.rwood.pleintravers
shot(){ adb exec-out screencap -p > res/$1.png; }
adb install Plein-travers-*.apk > res/log.txt 2>&1; adb logcat -c
adb shell settings put secure immersive_mode_confirmations confirmed
adb shell am start -W -n $P/.MainActivity >> res/log.txt; sleep 45; shot 1menu
adb shell wm size >> res/log.txt
# onglet Circuits, puis Démarrer (écran 1080x2400)
adb emu sensor set acceleration 0:7:7; adb shell input tap 430 845; sleep 40; shot 2circuits
adb shell input tap 540 2170; sleep 20; shot 3depart
adb emu sensor set acceleration 5:6:6; sleep 12; shot 4penche
adb shell dumpsys window displays | grep -iE "mCurrentRotation|mLastOrientation|rotation=" | head -4 >> res/log.txt
adb shell input keyevent 4; sleep 4; shot 5retour
adb logcat -d | grep -iE "chromium|AndroidRuntime|pleintravers|FATAL" | tail -80 >> res/log.txt
