#!/usr/bin/env python3
"""Install an APK on a Xiaomi/HyperOS device that gates adb installs behind an
on-device confirmation dialog. Starts `adb install`, waits for the dialog and
taps its primary button via uiautomator.

Usage: python3 tools/adb_install.py path/to/app.apk [--package com.example.app]
"""
import os
import re
import subprocess
import sys
import time
import xml.etree.ElementTree as ET


def dump_ui():
    subprocess.run(["adb", "shell", "uiautomator", "dump", "/sdcard/_ui.xml"],
                   capture_output=True, timeout=20)
    out = subprocess.run(["adb", "exec-out", "cat", "/sdcard/_ui.xml"],
                         capture_output=True, timeout=20)
    return out.stdout.decode("utf-8", "ignore")


def find_button(xml, labels=("install", "تثبيت", "install anyway", "ok")):
    try:
        root = ET.fromstring(xml)
    except ET.ParseError:
        return None
    for node in root.iter("node"):
        text = (node.attrib.get("text") or "").strip().lower()
        if text in labels:
            m = re.match(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]", node.attrib.get("bounds", ""))
            if m:
                x1, y1, x2, y2 = map(int, m.groups())
                return ((x1 + x2) // 2, (y1 + y2) // 2, node.attrib.get("text"))
    return None


def main():
    apk = sys.argv[1]
    if not os.environ.get("ANDROID_SERIAL"):
        devs = subprocess.run(["adb", "devices"], capture_output=True, text=True).stdout
        serials = [l.split("\t")[0] for l in devs.splitlines()[1:] if "\tdevice" in l]
        usb = [s for s in serials if ":" not in s]
        if usb:
            os.environ["ANDROID_SERIAL"] = usb[0]
        elif serials:
            os.environ["ANDROID_SERIAL"] = serials[0]
    print("serial:", os.environ.get("ANDROID_SERIAL"))
    proc = subprocess.Popen(["adb", "install", "-r", apk],
                            stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True)
    deadline = time.time() + 45
    tapped = 0
    while time.time() < deadline and proc.poll() is None:
        time.sleep(1.2)
        btn = find_button(dump_ui())
        if btn:
            x, y, label = btn
            subprocess.run(["adb", "shell", "input", "tap", str(x), str(y)],
                           capture_output=True, timeout=15)
            tapped += 1
            print(f"tapped '{label}' at {x},{y}")
            if tapped >= 3:
                break
    try:
        out, _ = proc.communicate(timeout=120)
    except subprocess.TimeoutExpired:
        proc.kill()
        out, _ = proc.communicate()
    print(out.strip())
    print("taps:", tapped)
    sys.exit(proc.returncode)


if __name__ == "__main__":
    main()
