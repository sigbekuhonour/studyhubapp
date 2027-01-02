#!/usr/bin/env bash
set -euo pipefail

APP_ID="com.honoursigbeku.studyhubapp"
MAIN_ACTIVITY="com.honoursigbeku.studyhubapp/.MainActivity"
AVD_NAME="Pixel_10_Pro"
IOS_SIM_NAME="iPhone 17"
JDK21_HOME="/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home"
LOCK_FILE="/tmp/studyhub-verify.lock"
STATE_DIR="/tmp/studyhub-verify-state"
EVIDENCE_ROOT="/tmp/studyhub-verify-evidence"

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "$SCRIPT_DIR/../../../.." && pwd)"
APK_PATH="$REPO_ROOT/androidApp/build/outputs/apk/debug/androidApp-debug.apk"

resolve_adb() {
  local sdk_dir
  sdk_dir="$(android info sdk | awk 'NR==1 {print $NF}')"
  if [[ -x "$sdk_dir/platform-tools/adb" ]]; then
    echo "$sdk_dir/platform-tools/adb"
  elif command -v adb >/dev/null 2>&1; then
    command -v adb
  else
    echo "ERROR: adb not found in Android SDK ($sdk_dir/platform-tools/adb) or PATH" >&2
    exit 1
  fi
}

first_device_serial() {
  local adb_bin="$1"
  "$adb_bin" devices | awk 'NR>1 && $2=="device" {print $1; exit}'
}

usage() {
  cat <<'EOF'
Usage: verify-studyhub.sh <command> [options]

Commands:
  launch       --run-id <id> [--fresh] [--skip-build]
  doctor       --run-id <id>
  layout       --run-id <id> --out <file.json>
  screenshot   --run-id <id> --out <file.png>
  tap-text     --run-id <id> --text "<exact text>" [--contains]
  tap-desc     --run-id <id> --desc "<contentDesc>" [--contains]
  type         --run-id <id> --value "<text>"
  back         --run-id <id>
  restart      --run-id <id>
  db-check     --run-id <id>
  cleanup      --run-id <id>
  ios-smoke    --run-id <id> [--skip-build]
EOF
}

if [[ $# -lt 1 || "$1" == "--help" || "$1" == "-h" ]]; then
  usage
  exit 0
fi

CMD="$1"
shift

RUN_ID=""
FRESH=0
SKIP_BUILD=0
OUT_PATH=""
MATCH_TEXT=""
MATCH_DESC=""
CONTAINS=0
TYPE_VALUE=""

while [[ $# -gt 0 ]]; do
  case "$1" in
    --run-id) RUN_ID="$2"; shift 2 ;;
    --fresh) FRESH=1; shift ;;
    --skip-build) SKIP_BUILD=1; shift ;;
    --out) OUT_PATH="$2"; shift 2 ;;
    --text) MATCH_TEXT="$2"; shift 2 ;;
    --desc) MATCH_DESC="$2"; shift 2 ;;
    --contains) CONTAINS=1; shift ;;
    --value) TYPE_VALUE="$2"; shift 2 ;;
    *) echo "Unknown option: $1" >&2; usage; exit 1 ;;
  esac
done

if [[ -z "$RUN_ID" ]]; then
  echo "ERROR: --run-id is required" >&2
  exit 1
fi

mkdir -p "$STATE_DIR" "$EVIDENCE_ROOT/$RUN_ID"
STATE_FILE="$STATE_DIR/$RUN_ID.env"

find_and_tap() {
  local mode="$1"
  local target="$2"
  local contains_flag="$3"
  local adb_bin
  adb_bin="$(resolve_adb)"
  local serial
  serial="$(first_device_serial "$adb_bin")"
  if [[ -z "$serial" ]]; then
    echo "ERROR: No online Android device found" >&2
    exit 1
  fi

  local tmp_json
  tmp_json="$(mktemp)"
  trap 'rm -f "$tmp_json"' RETURN
  android layout --device "$serial" --output "$tmp_json" >/dev/null

  local coords
  coords="$(python3 - "$tmp_json" "$mode" "$target" "$contains_flag" <<'PY'
import json, re, sys

path, mode, target, contains_flag = sys.argv[1], sys.argv[2], sys.argv[3], sys.argv[4] == "1"
with open(path, "r", encoding="utf-8") as f:
    data = json.load(f)

def iter_nodes(obj):
    if isinstance(obj, list):
        for item in obj:
            yield from iter_nodes(item)
    elif isinstance(obj, dict):
        yield obj
        for key in ("content", "children", "elements", "nodes"):
            if key in obj:
                yield from iter_nodes(obj[key])

fields = ("text",) if mode == "text" else ("content-desc", "contentDesc")
matches = []
for node in iter_nodes(data):
    val = None
    for f in fields:
        if isinstance(node.get(f), str):
            val = node[f]
            break
    if val is None:
        continue
    hit = (target in val) if contains_flag else (val == target)
    if hit:
        matches.append(node)

for node in matches:
    center = node.get("center")
    if isinstance(center, str):
        m = re.match(r"\[\s*(\d+)\s*,\s*(\d+)\s*\]", center)
        if m:
            print(f"{m.group(1)} {m.group(2)}")
            sys.exit(0)
    bounds = node.get("bounds")
    if isinstance(bounds, str):
        m = re.match(r"\[\s*(\d+)\s*,\s*(\d+)\s*\]\[\s*(\d+)\s*,\s*(\d+)\s*\]", bounds)
        if m:
            x = (int(m.group(1)) + int(m.group(3))) // 2
            y = (int(m.group(2)) + int(m.group(4))) // 2
            print(f"{x} {y}")
            sys.exit(0)

sys.exit(1)
PY
)" || {
    echo "ERROR: Could not find element with $mode='$target' in android layout" >&2
    exit 1
  }

  read -r tap_x tap_y <<< "$coords"
  "$adb_bin" -s "$serial" shell input tap "$tap_x" "$tap_y"
  echo "Tapped $mode='$target' at ($tap_x, $tap_y)"
}

case "$CMD" in
  launch)
    if [[ -f "$LOCK_FILE" ]]; then
      existing_run="$(cat "$LOCK_FILE")"
      if [[ "$existing_run" != "$RUN_ID" ]]; then
        echo "ERROR: Verification lock held by '$existing_run' ($LOCK_FILE). Run cleanup first." >&2
        exit 1
      fi
    fi
    echo "$RUN_ID" > "$LOCK_FILE"

    if [[ "$SKIP_BUILD" -eq 0 ]]; then
      JAVA_HOME="$JDK21_HOME" "$REPO_ROOT/gradlew" -p "$REPO_ROOT" :androidApp:assembleDebug
    fi

    ADB_BIN="$(resolve_adb)"
    SERIAL="$(first_device_serial "$ADB_BIN")"
    STARTED_EMULATOR=0

    if [[ -z "$SERIAL" ]]; then
      android emulator start "$AVD_NAME"
      STARTED_EMULATOR=1
      for _ in $(seq 1 30); do
        SERIAL="$(first_device_serial "$ADB_BIN")"
        if [[ -n "$SERIAL" ]] && [[ "$("$ADB_BIN" -s "$SERIAL" shell getprop sys.boot_completed | tr -d '\r')" == "1" ]]; then
          break
        fi
        sleep 2
      done
    fi

    if [[ -z "$SERIAL" ]]; then
      echo "ERROR: Emulator $AVD_NAME failed to come online" >&2
      exit 1
    fi

    cat > "$STATE_FILE" <<EOF
RUN_ID=$RUN_ID
DEVICE_SERIAL=$SERIAL
STARTED_EMULATOR=$STARTED_EMULATOR
AVD_NAME=$AVD_NAME
EOF

    android install --device "$SERIAL" --apks "$APK_PATH"
    if [[ "$FRESH" -eq 1 ]]; then
      "$ADB_BIN" -s "$SERIAL" shell pm clear "$APP_ID" >/dev/null
    fi

    "$ADB_BIN" -s "$SERIAL" shell am start -W -n "$MAIN_ACTIVITY" >/dev/null

    ready=0
    for _ in $(seq 1 15); do
      layout_out="$(android layout --device "$SERIAL" 2>/dev/null || true)"
      if echo "$layout_out" | grep -qE "A quiet desk for deep study\.|Workspace"; then
        ready=1
        break
      fi
      sleep 1
    done

    if [[ "$ready" -ne 1 ]]; then
      echo "ERROR: StudyHub did not reach Onboarding or Workspace UI within timeout" >&2
      exit 1
    fi
    echo "LAUNCH_OK run_id=$RUN_ID device=$SERIAL evidence_dir=$EVIDENCE_ROOT/$RUN_ID"
    ;;

  doctor)
    echo "android_cli=$(command -v android)"
    ADB_BIN="$(resolve_adb)"
    echo "adb=$ADB_BIN"
    if [[ ! -d "$JDK21_HOME" ]]; then
      echo "ERROR: JDK 21 missing at $JDK21_HOME" >&2
      exit 1
    fi
    echo "jdk21=$JDK21_HOME"
    SERIAL="$(first_device_serial "$ADB_BIN")"
    if [[ -z "$SERIAL" ]]; then
      echo "ERROR: No online Android device" >&2
      exit 1
    fi
    echo "device=$SERIAL"
    pkg_info="$("$ADB_BIN" -s "$SERIAL" shell dumpsys package "$APP_ID" | grep -E "versionCode=|versionName=" | head -n 2 | tr -d '\r' | xargs)"
    if [[ -z "$pkg_info" ]]; then
      echo "ERROR: Package $APP_ID is not installed on $SERIAL" >&2
      exit 1
    fi
    echo "package=$APP_ID ($pkg_info)"
    resumed="$("$ADB_BIN" -s "$SERIAL" shell dumpsys activity activities | grep -E "mResumedActivity|topResumedActivity" | head -n 1 | tr -d '\r' | xargs)"
    echo "foreground=$resumed"
    if ! echo "$resumed" | grep -q "$APP_ID"; then
      echo "ERROR: $APP_ID is not in the foreground" >&2
      exit 1
    fi
    layout_len="$(android layout --device "$SERIAL" | wc -c | xargs)"
    if [[ "$layout_len" -lt 10 ]]; then
      echo "ERROR: android layout returned empty tree" >&2
      exit 1
    fi
    echo "layout_bytes=$layout_len"
    echo "DOCTOR_OK run_id=$RUN_ID"
    ;;

  layout)
    [[ -n "$OUT_PATH" ]] || { echo "ERROR: --out is required" >&2; exit 1; }
    mkdir -p "$(dirname "$OUT_PATH")"
    ADB_BIN="$(resolve_adb)"
    SERIAL="$(first_device_serial "$ADB_BIN")"
    android layout --device "$SERIAL" --pretty --output "$OUT_PATH"
    echo "Wrote layout to $OUT_PATH"
    ;;

  screenshot)
    [[ -n "$OUT_PATH" ]] || { echo "ERROR: --out is required" >&2; exit 1; }
    mkdir -p "$(dirname "$OUT_PATH")"
    ADB_BIN="$(resolve_adb)"
    SERIAL="$(first_device_serial "$ADB_BIN")"
    android screen capture --device "$SERIAL" -o "$OUT_PATH"
    echo "Wrote screenshot to $OUT_PATH"
    ;;

  tap-text)
    [[ -n "$MATCH_TEXT" ]] || { echo "ERROR: --text is required" >&2; exit 1; }
    find_and_tap "text" "$MATCH_TEXT" "$CONTAINS"
    ;;

  tap-desc)
    [[ -n "$MATCH_DESC" ]] || { echo "ERROR: --desc is required" >&2; exit 1; }
    find_and_tap "desc" "$MATCH_DESC" "$CONTAINS"
    ;;

  type)
    [[ -n "$TYPE_VALUE" ]] || { echo "ERROR: --value is required" >&2; exit 1; }
    ADB_BIN="$(resolve_adb)"
    SERIAL="$(first_device_serial "$ADB_BIN")"
    encoded="${TYPE_VALUE// /%s}"
    "$ADB_BIN" -s "$SERIAL" shell input text "$encoded"
    echo "Typed value into focused field"
    ;;

  back)
    ADB_BIN="$(resolve_adb)"
    SERIAL="$(first_device_serial "$ADB_BIN")"
    "$ADB_BIN" -s "$SERIAL" shell input keyevent 4
    echo "Sent KEYCODE_BACK"
    ;;

  restart)
    ADB_BIN="$(resolve_adb)"
    SERIAL="$(first_device_serial "$ADB_BIN")"
    "$ADB_BIN" -s "$SERIAL" shell am force-stop "$APP_ID"
    sleep 1
    "$ADB_BIN" -s "$SERIAL" shell am start -W -n "$MAIN_ACTIVITY" >/dev/null
    sleep 2
    echo "Restarted $APP_ID without clearing data"
    ;;

  db-check)
    ADB_BIN="$(resolve_adb)"
    SERIAL="$(first_device_serial "$ADB_BIN")"
    "$ADB_BIN" -s "$SERIAL" shell "run-as $APP_ID ls -la databases"
    ;;

  cleanup)
    ADB_BIN="$(resolve_adb)"
    if [[ -f "$STATE_FILE" ]]; then
      # shellcheck disable=SC1090
      source "$STATE_FILE"
      if [[ -n "${DEVICE_SERIAL:-}" ]]; then
        "$ADB_BIN" -s "$DEVICE_SERIAL" shell am force-stop "$APP_ID" 2>/dev/null || true
      fi
      if [[ "${STARTED_EMULATOR:-0}" == "1" ]]; then
        android emulator stop "${AVD_NAME:-$AVD_NAME}" || true
      fi
      rm -f "$STATE_FILE"
    fi
    if [[ -f "$LOCK_FILE" && "$(cat "$LOCK_FILE")" == "$RUN_ID" ]]; then
      rm -f "$LOCK_FILE"
    fi
    echo "CLEANUP_OK run_id=$RUN_ID evidence_preserved=$EVIDENCE_ROOT/$RUN_ID"
    ;;

  ios-smoke)
    if [[ "$SKIP_BUILD" -eq 0 ]]; then
      xcodebuild -project "$REPO_ROOT/iosApp/StudyHub.xcodeproj" -scheme StudyHub -destination "platform=iOS Simulator,name=$IOS_SIM_NAME" build
    fi
    UDID="$(xcrun simctl list devices available | grep "$IOS_SIM_NAME (" | head -n 1 | sed -E 's/.*\(([0-9A-F-]+)\).*/\1/')"
    if [[ -z "$UDID" ]]; then
      echo "ERROR: Simulator '$IOS_SIM_NAME' not found" >&2
      exit 1
    fi
    WAS_BOOTED=0
    if xcrun simctl list devices booted | grep -q "$UDID"; then
      WAS_BOOTED=1
    else
      xcrun simctl boot "$UDID"
      xcrun simctl bootstatus "$UDID" -b
    fi
    APP_PATH="$(find "$HOME/Library/Developer/Xcode/DerivedData" -path "*StudyHub-*/Build/Products/Debug-iphonesimulator/StudyHub.app" -maxdepth 5 | head -n 1)"
    if [[ -z "$APP_PATH" ]]; then
      echo "ERROR: StudyHub.app not found in DerivedData" >&2
      exit 1
    fi
    xcrun simctl install "$UDID" "$APP_PATH"
    xcrun simctl terminate "$UDID" "$APP_ID" 2>/dev/null || true
    xcrun simctl launch "$UDID" "$APP_ID"
    sleep 3
    mkdir -p "$EVIDENCE_ROOT/$RUN_ID/ios"
    xcrun simctl io "$UDID" screenshot "$EVIDENCE_ROOT/$RUN_ID/ios/launch.png"
    if [[ "$WAS_BOOTED" -eq 0 ]]; then
      xcrun simctl shutdown "$UDID"
    fi
    echo "IOS_SMOKE_OK evidence=$EVIDENCE_ROOT/$RUN_ID/ios/launch.png"
    ;;

  *)
    echo "Unknown command: $CMD" >&2
    usage
    exit 1
    ;;
esac
