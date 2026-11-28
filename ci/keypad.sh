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
tapd(){ adb shell input tap $1 $2; sleep 0.8; }
tapd 155 226; tapd 359 342; tapd 563 458; tapd 359 574; tapd 155 342
adb exec-out screencap -p > shots/kp_1_digits.png
adb shell uiautomator dump /sdcard/ui.xml >/dev/null; adb pull /sdcard/ui.xml shots/kp_ui1.xml >/dev/null
python3 - <<'PY' > /tmp/xy.txt
import re
x=open('shots/kp_ui1.xml',encoding='utf8').read()
for n in re.findall(r'<node[^>]*>',x):
    if 'content-desc="Backspace"' in n:
        a=list(map(int,re.search(r'bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"',n).groups())); print((a[0]+a[2])//2,(a[1]+a[3])//2); break
PY
cat /tmp/xy.txt; read BX BY < /tmp/xy.txt; [ -n "$BX" ] && { adb shell input tap $BX $BY; sleep 1; adb shell input tap $BX $BY; sleep 1; }
adb exec-out screencap -p > shots/kp_2_after_backspace.png
adb shell uiautomator dump /sdcard/ui.xml >/dev/null; adb pull /sdcard/ui.xml shots/kp_ui2.xml >/dev/null
adb logcat -d -s AndroidRuntime:E > shots/kp_crash.txt
