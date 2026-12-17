# Toca en el emulador el primer elemento cuyo texto calza
import re, subprocess, sys, time
for _ in range(6):
    subprocess.run("adb shell uiautomator dump /sdcard/u.xml", shell=True, capture_output=True)
    x = subprocess.run("adb shell cat /sdcard/u.xml", shell=True, capture_output=True, text=True).stdout
    for n in re.findall(r"<node [^>]*>", x):
        t = re.search(r' text="([^"]*)"', n)[1]
        if re.fullmatch(sys.argv[1], t, re.I):
            a, b, c, d = map(int, re.search(r'bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"', n).groups())
            subprocess.run(f"adb shell input tap {(a + c) // 2} {(b + d) // 2}", shell=True)
            print("toque:", t); time.sleep(3); sys.exit()
    time.sleep(2)
print("NO ENCONTRADO:", sys.argv[1], re.findall(r' text="([^"]+)"', x))
