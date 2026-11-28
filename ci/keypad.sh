#!/bin/bash
PKG=com.redmi.liquiddialer; mkdir -p shots
adb install -r new.apk
for P in READ_CONTACTS READ_CALL_LOG WRITE_CALL_LOG CALL_PHONE READ_PHONE_STATE; do adb shell pm grant $PKG android.permission.$P; done
adb shell am start -n $PKG/.MainActivity; sleep 8
adb shell uiautomator dump /sdcard/ui.xml >/dev/null; adb pull /sdcard/ui.xml /tmp/ui.xml >/dev/null
python3 - <<'PY' > /tmp/xy.txt
import re
x=open('/tmp/ui.xml',encoding='utf8').read()
for n in re.findall(r'<node[^>]*>',x):
    if 'content-desc="Keypad"' in n:
        a=list(map(int,re.search(r'bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"',n).groups())); print((a[0]+a[2])//2,(a[1]+a[3])//2); break
PY
read X Y < /tmp/xy.txt; echo "keypad btn $X $Y"; adb shell input tap $X $Y; sleep 3
adb exec-out screencap -p > shots/kp_0_open.png
tapd(){ adb shell input tap $1 $2; sleep 1.5; }
adb shell wm size; adb shell getprop ro.build.version.sdk
adb shell dumpsys activity activities | grep -E 'topResumed' > shots/kp_top0.txt; tapd 155 226; adb exec-out screencap -p > shots/kp_a_after1.png
tapd 359 342; adb exec-out screencap -p > shots/kp_b_after5.png
adb shell uiautomator dump /sdcard/ui.xml >/dev/null; adb pull /sdcard/ui.xml shots/kp_ui_b.xml >/dev/null
adb shell dumpsys activity activities | grep -E 'mResumedActivity|topResumed' > shots/kp_top.txt
adb logcat -b all -d > shots/kp_full.txt; grep -iE 'FATAL|signal [0-9]+|died|am_crash|am_proc_died|Force finishing|liquiddialer' shots/kp_full.txt | tail -60 > shots/kp_crash.txt
