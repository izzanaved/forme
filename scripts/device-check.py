#!/usr/bin/env python3
"""Checks on a running emulator what Robolectric can't: an app update, a killed process and a force-stop.

Usage: device-check.py OLD_APK NEW_APK
It uninstalls Forme's debug app first, so it refuses to run on a real phone.
"""
import re, subprocess, sys, time
import xml.etree.ElementTree as ET

APP = "io.github.izzanaved.forme.debug"
MAIN = APP + "/io.github.izzanaved.forme.MainActivity"


def adb(*args, check=True):
    done = subprocess.run(["adb", *args], capture_output=True, text=True, timeout=120)
    if check and done.returncode:
        sys.exit(f"adb {' '.join(args)}: {done.stdout}{done.stderr}")
    return done.stdout


def shell(command, check=True):
    return adb("shell", command, check=check)


def nodes():
    shell("rm -f /sdcard/ui.xml; uiautomator dump /sdcard/ui.xml", check=False)
    text = shell("cat /sdcard/ui.xml", check=False)
    try:
        return list(ET.fromstring(text).iter("node"))
    except ET.ParseError:
        return []


def words(node):
    return node.get("text") or node.get("content-desc") or ""


def find(text, seconds=40):
    end = time.time() + seconds
    seen = []
    while time.time() < end:
        seen = nodes()
        for node in seen:
            if text in words(node):
                return node
        time.sleep(0.5)
    sys.exit(f"FAILED: never saw {text!r}. On screen: {[words(n) for n in seen if words(n)]}")


def tap(text, then):
    """Taps, then waits for what should appear. A freshly started emulator can lose a tap, so it tries again."""
    for _ in range(4):
        time.sleep(0.6)  # the guided screen ignores taps in its first moments
        left, top, right, bottom = map(int, re.findall(r"\d+", find(text).get("bounds")))
        shell(f"input tap {(left + right) // 2} {(top + bottom) // 2}")
        end = time.time() + 10
        while time.time() < end:
            if any(then in words(node) for node in nodes()):
                return
    find(then, 0.1)


def launch():
    shell(f"am start -W -a android.intent.action.MAIN -c android.intent.category.LAUNCHER -n {MAIN}")


def pid():
    return shell(f"pidof {APP}", check=False).strip()


def passed(what):
    print("passed:", what, flush=True)


if shell("getprop ro.kernel.qemu").strip() != "1" and "emu64" not in shell("getprop ro.product.device"):
    sys.exit("This erases Forme's data, so it only runs on an emulator.")

old, new = sys.argv[1:]
adb("uninstall", APP, check=False)
adb("install", old)
launch()
tap("Start Day 1", "Continue: Easy cardio")
tap("Continue: Easy cardio", "1 of 9")
tap("Complete & Next", "2 of 9")
shell(f"am force-stop {APP}")

adb("install", "-r", new)
launch()
tap("Continue Day 1", "Day 1, 1 of 9 done")
passed("an update keeps the workout logged in the old version")

tap("Continue: ", "2 of 9")
before = pid()
shell("input keyevent KEYCODE_HOME")
for _ in range(30):
    time.sleep(1)
    shell(f"am kill {APP}")
    if not pid():
        break
else:
    sys.exit("FAILED: Android never killed the app in the background")
launch()
find("2 of 9")
assert pid() != before
tap("Complete & Next", "3 of 9")
passed("after Android kills the app, the same exercise is open and logging goes on")

shell(f"am force-stop {APP}")
launch()
tap("Continue Day 1", "Day 1, 2 of 9 done")
passed("a force-stop loses nothing")
