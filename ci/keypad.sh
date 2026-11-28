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
sleep 10
tapx(){ adb shell uiautomator dump /sdcard/u.xml >/dev/null 2>&1; adb pull /sdcard/u.xml /tmp/u.xml >/dev/null 2>&1
python3 - "$1" "$2" <<'PY' > /tmp/xy.txt
import re,sys
k,v=sys.argv[1],sys.argv[2]
x=open('/tmp/u.xml',encoding='utf8').read()
for n in re.findall(r'<node[^>]*>',x):
    if f'{k}="{v}"' in n:
        a=list(map(int,re.search(r'bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"',n).groups())); print((a[0]+a[2])//2,(a[1]+a[3])//2); break
PY
read X Y < /tmp/xy.txt; echo "tap $1=$2 at $X $Y"; [ -n "$X" ] && adb shell input tap $X $Y; sleep 4; }
field(){ adb shell uiautomator dump /sdcard/u.xml >/dev/null 2>&1; adb pull /sdcard/u.xml shots/kp_$1.xml >/dev/null 2>&1; adb exec-out screencap -p > shots/kp_$1.png; }
field t0
tapx text 5; field t1
tapx text 9; field t2
tapx text 0; field t3
tapx content-desc Backspace; field t4
tapx content-desc Backspace; field t5
adb logcat -b all -d > shots/kp_full.txt; grep -iE 'FATAL|signal [0-9]+|died|am_crash|am_proc_died|Force finishing|liquiddialer' shots/kp_full.txt | tail -60 > shots/kp_crash.txt
