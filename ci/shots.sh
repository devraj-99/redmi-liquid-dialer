#!/bin/bash
# usage: shots.sh <apk> <tag>
APK=$1; TAG=$2; PKG=com.redmi.liquiddialer
mkdir -p shots
tap_text() {
  adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1; adb pull /sdcard/ui.xml /tmp/ui.xml >/dev/null 2>&1
  python3 - "$1" <<'PY' > /tmp/xy.txt
import re,sys
t=sys.argv[1].lower(); x=open('/tmp/ui.xml',encoding='utf8').read()
for m in re.finditer(r'<node[^>]*>',x):
    n=m.group(0)
    tx=(re.search(r' text="([^"]*)"',n) or [0,''])[1]; cd=(re.search(r'content-desc="([^"]*)"',n) or [0,''])[1]
    if t in tx.lower() or t in cd.lower():
        b=re.search(r'bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"',n)
        if b:
            a=list(map(int,b.groups())); print((a[0]+a[2])//2,(a[1]+a[3])//2); break
PY
  read X Y < /tmp/xy.txt && { echo "tap $1 at $X $Y"; adb shell input tap $X $Y; } || echo "NOT FOUND: $1"
}
shot() { adb exec-out screencap -p > shots/${TAG}_$1.png; }
adb uninstall $PKG >/dev/null 2>&1
adb install -r $APK
adb shell pm grant $PKG android.permission.READ_CONTACTS 2>/dev/null
for P in READ_CALL_LOG WRITE_CALL_LOG CALL_PHONE READ_PHONE_STATE; do adb shell pm grant $PKG android.permission.$P; done
adb shell am start -n $PKG/.MainActivity; sleep 8; shot 1_home
adb shell uiautomator dump /sdcard/ui.xml >/dev/null; adb pull /sdcard/ui.xml shots/${TAG}_ui_home.xml
adb shell input swipe 360 1100 360 700 400; sleep 1; shot 1b_home_scrolled
tap_text "Contacts"; sleep 3; shot 2_contacts
adb shell uiautomator dump /sdcard/ui.xml >/dev/null; adb pull /sdcard/ui.xml shots/${TAG}_ui_contacts.xml
# open first contact: find first clickable row below header
python3 - <<'PY' > /tmp/xy.txt
import re
x=open('shots/'+__import__('os').environ.get('TAG','x')+'_ui_contacts.xml',encoding='utf8').read() if False else ''
PY
tap_text "Ramesh"; sleep 3; shot 3_contact_sheet
adb shell am force-stop $PKG; adb shell am start -n $PKG/.MainActivity; sleep 6
tap_text "Keypad"; sleep 3; shot 4_keypad
adb shell input text 5551234; sleep 2; shot 5_keypad_typed
adb logcat -d -s AndroidRuntime:E > shots/${TAG}_crash.txt
