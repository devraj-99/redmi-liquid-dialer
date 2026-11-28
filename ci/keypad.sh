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
dump(){ adb shell uiautomator dump /sdcard/u.xml >/dev/null 2>&1; adb pull /sdcard/u.xml shots/kp_$1.xml >/dev/null 2>&1; echo "== $1: $(grep -o 'text="[^"]*"' shots/kp_$1.xml | grep -E 'Enter Number|^text="[0-9+* ]+"' | tr '\n' ' ')"; }
tapd(){ adb shell input tap $1 $2; sleep 4; }
dump s0; adb exec-out screencap -p > shots/kp_s0.png
tapd 155 226; dump s1; adb exec-out screencap -p > shots/kp_s1.png
tapd 359 342; dump s2
tapd 563 458; dump s3; adb exec-out screencap -p > shots/kp_s3.png
tapd 359 574; dump s4
BK=$(python3 - <<'PY'
import re
x=open('shots/kp_s4.xml',encoding='utf8').read()
for n in re.findall(r'<node[^>]*>',x):
    if 'Backspace' in n:
        a=list(map(int,re.search(r'bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"',n).groups())); print((a[0]+a[2])//2,(a[1]+a[3])//2); break
PY
)
echo "backspace at: $BK"
adb exec-out screencap -p > shots/kp_s4.png
[ -n "$BK" ] && { tapd $BK; dump s5; adb exec-out screencap -p > shots/kp_s5.png; }
adb logcat -b all -d > shots/kp_full.txt; grep -iE 'FATAL|signal [0-9]+|died|am_crash|am_proc_died|Force finishing|liquiddialer' shots/kp_full.txt | tail -60 > shots/kp_crash.txt
