import ctypes
import os
import subprocess
import time
import winsound

import pyautogui
pyautogui.FAILSAFE = False

ROOT = os.path.dirname(os.path.abspath(__file__))
RESTORE_PY = os.path.join(ROOT, 'restore_src.py')

user32 = ctypes.windll.user32


def find_and_focus_window(title_sub='DaDenAdventure', timeout=15.0):
    found = []

    @ctypes.WINFUNCTYPE(ctypes.c_bool, ctypes.c_void_p, ctypes.c_void_p)
    def enum_cb(hwnd, lparam):
        if user32.IsWindowVisible(hwnd):
            length = user32.GetWindowTextLengthW(hwnd)
            if length > 0:
                buf = ctypes.create_unicode_buffer(length + 1)
                user32.GetWindowTextW(hwnd, buf, length + 1)
                if title_sub.lower() in buf.value.lower() and '_console' not in buf.value.lower():
                    found.append((hwnd, buf.value))
        return True

    deadline = time.time() + timeout
    while time.time() < deadline:
        found.clear()
        user32.EnumWindows(enum_cb, 0)
        if found:
            hwnd, title = found[0]
            user32.ShowWindow(hwnd, 9)  # SW_RESTORE
            user32.SetForegroundWindow(hwnd)
            time.sleep(0.5)
            print(f'[OK] Focused window: {title} (hwnd={hwnd})', flush=True)
            return hwnd
        time.sleep(0.5)
    raise RuntimeError(f'Khong tim thay cua so {title_sub}!')


def hold_key(key, dur):
    pyautogui.keyDown(key)
    time.sleep(dur)
    pyautogui.keyUp(key)


def main():
    lib_jars = [os.path.join(ROOT, 'lib', f) for f in os.listdir(os.path.join(ROOT, 'lib')) if f.endswith('.jar')] if os.path.isdir(os.path.join(ROOT, 'lib')) else []
    cp = os.pathsep.join([os.path.join(ROOT, 'bin'), os.path.join(ROOT, 'res')] + lib_jars)

    si = subprocess.STARTUPINFO()
    si.dwFlags |= subprocess.STARTF_USESHOWWINDOW
    si.wShowWindow = 1  # SW_SHOWNORMAL

    try:
        subprocess.Popen(
            ['java', '-cp', cp, 'main.initiator'],
            cwd=ROOT,
            startupinfo=si,
            creationflags=subprocess.CREATE_NEW_CONSOLE,
        )
        time.sleep(3.0)
        find_and_focus_window('DaDenAdventure', timeout=15.0)

        # Enter fullscreen & start game
        pyautogui.press('f11')
        time.sleep(1.5)
        pyautogui.press('enter')
        time.sleep(3.0)

        print('=== HAY BAM ALT + F7 BAT MEDAL 120FPS TRONG 6 GIAY ===', flush=True)
        winsound.Beep(1000, 400)
        time.sleep(6.0)

        # Clip 1: Botane + Obelisk
        pyautogui.press('f1')
        time.sleep(1.5)
        hold_key('d', 1.2)
        for k in ('j', '1', '2', 'j', '3'):
            pyautogui.press(k)
            time.sleep(1.6)
        hold_key('d', 1.5)
        pyautogui.press('f')
        time.sleep(4.5)

        # Clip 2: Marek & Cooper
        pyautogui.press('f2')
        time.sleep(1.5)
        pyautogui.press('f')
        time.sleep(3.5)
        pyautogui.press('enter')
        time.sleep(1.0)
        pyautogui.press('enter')
        time.sleep(1.0)
        hold_key('a', 2.0)
        hold_key('d', 2.0)
        hold_key('a', 2.0)

        # Clip 3: Boss Broco
        pyautogui.press('f3')
        time.sleep(1.5)
        for _ in range(3):
            hold_key('d', 0.8)
            pyautogui.press('1')
            time.sleep(1.0)
            pyautogui.press('2')
            time.sleep(1.0)
            hold_key('a', 0.8)
            pyautogui.press('3')
            time.sleep(1.0)

        # Clip 4: Boss Djuac2 + Enuma Elish
        pyautogui.press('f4')
        time.sleep(1.5)
        for _ in range(3):
            hold_key('d', 0.8)
            pyautogui.press('4')
            time.sleep(1.0)
            pyautogui.press('5')
            time.sleep(1.0)
            hold_key('a', 0.8)
            pyautogui.press('6')
            time.sleep(1.0)
        pyautogui.press('e')
        time.sleep(4.0)

        print('=== DA XONG 4 CANH! HAY BAM ALT + F7 TAT MEDAL TRONG 5 GIAY ===', flush=True)
        winsound.Beep(800, 400)
        time.sleep(5.0)
    finally:
        subprocess.run(['taskkill', '/F', '/IM', 'java.exe'], stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
        subprocess.run(['python', RESTORE_PY], check=True)


if __name__ == '__main__':
    main()
