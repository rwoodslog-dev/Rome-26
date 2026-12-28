mkdir -p res; P=fr.rwood.pleintravers
shot(){ adb exec-out screencap -p > res/$1.png; }
adb install Plein-travers-*.apk > res/log.txt 2>&1; adb logcat -c
adb shell settings put secure immersive_mode_confirmations confirmed
adb emu sensor set acceleration 0:7:7
adb shell am start -W -n $P/.MainActivity >> res/log.txt; sleep 75
adb shell input tap 434 1175; sleep 50; shot 1circuits
adb shell input swipe 540 2240 540 2240 200; sleep 30; shot 2depart
adb shell input swipe 540 2240 540 2240 900; sleep 25; shot 3depart
adb emu sensor set acceleration -4:6:6; adb shell input swipe 951 2169 951 2169 12000 & sleep 13; shot 4droite
adb emu sensor set acceleration 9:1:3; sleep 6; shot 5couche
adb shell input keyevent 4; sleep 6; shot 6pause
adb logcat -d | grep -iE "CONSOLE|AndroidRuntime|FATAL" | grep -iE "pleintravers|console|FATAL" | tail -60 >> res/log.txt
