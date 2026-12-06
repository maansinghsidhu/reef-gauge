#!/usr/bin/env bash
set -euo pipefail

APP_ID="io.appfactory.reefgauge"
LOCALES=(en es pt-BR fr de it ja ko zh-CN hi id tr ar)

mkdir -p maestro-artifacts maestro-artifacts/buttons maestro-artifacts/i18n

echo "Installing Maestro CLI..."
curl -Ls "https://get.maestro.mobile.dev" | bash
export PATH="$HOME/.maestro/bin:$PATH"
maestro --version

APK=$(find app/build/outputs/apk/foss/debug -name "*.apk" | head -n 1)
echo "Installing $APK..."
adb install -r "$APK"

# Clear logcat buffer before E2E run for strict 0-crash assertion
adb logcat -c

# Start background screen recording (max 180s) for PR visual review
adb shell screenrecord --time-limit 180 /sdcard/maestro-run.mp4 &
REC_PID=$!

MAESTRO_EXIT=0
if [ -d ".maestro" ] && [ -n "$(find .maestro -maxdepth 1 -name '*.yaml' -o -name '*.yml')" ]; then
  maestro test .maestro/ \
    --format junit \
    --output maestro-artifacts/maestro-report.xml \
    --debug-output maestro-artifacts/debug || MAESTRO_EXIT=$?
else
  echo "::error::No .maestro/*.yaml flows found!"
  MAESTRO_EXIT=1
fi

adb exec-out screencap -p > maestro-artifacts/final-screen.png || true
adb shell pkill -2 screenrecord || true
wait "$REC_PID" || true
sleep 2
adb pull /sdcard/maestro-run.mp4 maestro-artifacts/maestro-run.mp4 || true

# Collect button screenshots from wherever Maestro saved them (PWD, .maestro/, or ~/.maestro/tests/)
find . "$HOME/.maestro" -type f -name "[0-9][0-9]_*.png" -not -path "./maestro-artifacts/buttons/*" -not -path "./maestro-artifacts/i18n/*" 2>/dev/null | while IFS= read -r png; do
  base=$(basename "$png")
  cp -f "$png" "maestro-artifacts/buttons/${base}" || true
done
echo "Collected $(find maestro-artifacts/buttons -maxdepth 1 -name '*.png' | wc -l) button screenshots."

echo "=== Starting 13-Language Emulator Screenshot Sweep ==="
adb shell pm clear "$APP_ID" || true
adb shell pm grant "$APP_ID" android.permission.POST_NOTIFICATIONS >/dev/null 2>&1 || true

tap_resource_id() {
  local res_id="$1"
  local attempt
  for attempt in 1 2 3; do
    adb shell uiautomator dump /sdcard/ui_dump.xml >/dev/null 2>&1 || true
    adb pull /sdcard/ui_dump.xml /tmp/ui_dump.xml >/dev/null 2>&1 || true
    local coords
    coords=$(python3 - "$res_id" <<'PY'
import re, sys, xml.etree.ElementTree as ET
target = sys.argv[1]
try:
    tree = ET.parse("/tmp/ui_dump.xml")
    for node in tree.getroot().iter("node"):
        if node.attrib.get("resource-id") == target:
            m = re.match(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]", node.attrib.get("bounds", ""))
            if m:
                x1, y1, x2, y2 = map(int, m.groups())
                print(f"{(x1 + x2) // 2} {(y1 + y2) // 2}")
                sys.exit(0)
except Exception:
    pass
sys.exit(1)
PY
    ) || true
    if [ -n "$coords" ]; then
      # shellcheck disable=SC2086
      adb shell input tap $coords
      return 0
    fi
    sleep 1
  done
  echo "Warning: Could not find resource-id '$res_id' in UI dump"
  return 1
}

for LOCALE in "${LOCALES[@]}"; do
  echo "Capturing locale: $LOCALE"
  adb shell cmd locale set-app-locales "$APP_ID" --locales "$LOCALE"
  adb shell am force-stop "$APP_ID"
  adb shell am start -n "${APP_ID}/.MainActivity" >/dev/null
  sleep 4
  adb exec-out screencap -p > "maestro-artifacts/i18n/${LOCALE}_01_home.png"

  if tap_resource_id "nav_settings"; then
    sleep 2
    adb exec-out screencap -p > "maestro-artifacts/i18n/${LOCALE}_02_settings.png"
  fi
done

# Reset app locale back to system default
adb shell cmd locale set-app-locales "$APP_ID" --locales "" || true

echo "=== Generating Contact Sheets ==="
python3 -c "import PIL" 2>/dev/null || pip3 install --quiet pillow
python3 - <<'PY'
import math
import pathlib
from PIL import Image, ImageDraw, ImageFont

def make_contact_sheet(src_dir: pathlib.Path, out_path: pathlib.Path, cols: int = 4) -> None:
    files = sorted(src_dir.glob("*.png"))
    if not files:
        print(f"No PNGs in {src_dir}, skipping contact sheet.")
        return
    thumb_w, thumb_h = 360, 780
    label_h = 32
    rows = math.ceil(len(files) / cols)
    sheet = Image.new("RGB", (cols * thumb_w, rows * (thumb_h + label_h)), (16, 24, 34))
    draw = ImageDraw.Draw(sheet)
    font = ImageFont.load_default()
    for idx, f in enumerate(files):
        r, c = divmod(idx, cols)
        x0, y0 = c * thumb_w, r * (thumb_h + label_h)
        try:
            with Image.open(f) as im:
                im = im.convert("RGB")
                im.thumbnail((thumb_w - 8, thumb_h - 8))
                sheet.paste(im, (x0 + 4, y0 + label_h + 4))
        except Exception as exc:
            print(f"Failed to load {f}: {exc}")
        draw.text((x0 + 8, y0 + 8), f.stem[:42], fill=(220, 240, 250), font=font)
    sheet.save(out_path)
    print(f"Saved contact sheet: {out_path} ({len(files)} images)")

make_contact_sheet(pathlib.Path("maestro-artifacts/buttons"), pathlib.Path("maestro-artifacts/buttons_contact_sheet.png"), cols=4)
make_contact_sheet(pathlib.Path("maestro-artifacts/i18n"), pathlib.Path("maestro-artifacts/i18n_contact_sheet.png"), cols=4)
PY

# Capture full logcat and assert zero fatal crashes for our app package across Maestro + 13 locales
adb logcat -d > maestro-artifacts/logcat.txt || true
CRASH_HITS=$(grep -E "FATAL EXCEPTION|Process: ${APP_ID}|ANR in ${APP_ID}" maestro-artifacts/logcat.txt || true)
if echo "$CRASH_HITS" | grep -q "$APP_ID"; then
  echo "::error::Logcat 0-crash assertion FAILED for ${APP_ID}!"
  grep -A 25 -E "FATAL EXCEPTION|ANR in ${APP_ID}" maestro-artifacts/logcat.txt | head -n 80
  exit 1
fi
echo "PASS: Logcat 0-crash assertion verified for ${APP_ID}."

exit $MAESTRO_EXIT
