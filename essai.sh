mkdir -p res; P=fr.rwood.pleintravers
shot(){ adb exec-out screencap -p > res/$1.png; }
adb install Plein-travers-*.apk > res/log.txt 2>&1; adb logcat -c
adb shell settings put secure immersive_mode_confirmations confirmed
adb emu sensor set acceleration 0:7:7
adb shell am start -W -n $P/.MainActivity >> res/log.txt; sleep 75
adb shell input tap 434 1175; sleep 45; shot 1circuits
adb shell input tap 540 2288; sleep 25; shot 2depart
adb emu sensor set acceleration -4:6:6; adb shell input swipe 951 2169 951 2169 9000 & sleep 10; shot 3droite
adb emu sensor set acceleration 9:1:3; sleep 6; shot 4couche
adb shell input keyevent 4; sleep 6; shot 5pause
adb emu sensor set acceleration 9.6:0.5:1; sleep 12; shot 6pauserot
adb shell pidof $P >> res/log.txt
adb logcat -d | grep -iE "CONSOLE|AndroidRuntime|FATAL" | grep -iE "pleintravers|console|FATAL" | tail -30 >> res/log.txt
