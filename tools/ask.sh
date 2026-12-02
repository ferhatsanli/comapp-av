#!/bin/bash
# Shows a standard macOS dialog to the CEO and prints the answer on stdout.
#
#   tools/ask.sh "Question?"                      -> Evet | Hayır
#   tools/ask.sh --buttons "Geçti,Kaldı" "Q?"     -> the button pressed
#   tools/ask.sh --input "Q?"                     -> the typed text
#   tools/ask.sh --info "Message"                 -> OK (just informs)
#
# Waits up to ASK_TIMEOUT seconds (default 1800), then prints TIMEOUT. Exit code 0 always, so an
# agent reads the answer instead of treating "no" as an error. The text goes in as an argument,
# never pasted into AppleScript source, so quotes in it are safe.

mode="ask"
buttons="Hayır,Evet"
case "$1" in
  --buttons) buttons="$2"; shift 2 ;;
  --input) mode="input"; shift ;;
  --info) mode="info"; shift ;;
esac
message="$1"
timeout="${ASK_TIMEOUT:-1800}"

if [ -z "$message" ]; then
  echo "usage: tools/ask.sh [--buttons \"A,B\" | --input | --info] \"message\"" >&2
  exit 2
fi
if ! command -v osascript >/dev/null 2>&1; then
  echo "NO_DIALOG"
  exit 0
fi

osascript - "$mode" "$message" "$buttons" "$timeout" <<'APPLESCRIPT'
on run argv
  set mode to item 1 of argv
  set msg to item 2 of argv
  set AppleScript's text item delimiters to ","
  set btns to text items of (item 3 of argv)
  set AppleScript's text item delimiters to ""
  set secs to (item 4 of argv) as integer
  try
    tell application "System Events"
      activate
      if mode is "input" then
        set r to display dialog msg default answer "" buttons {"Gönder"} default button 1 with title "ComApp Tester" giving up after secs
      else if mode is "info" then
        set r to display dialog msg buttons {"OK"} default button 1 with title "ComApp Tester" giving up after secs
      else
        set r to display dialog msg buttons btns default button (count of btns) with title "ComApp Tester" giving up after secs
      end if
    end tell
  on error
    return "CANCELLED"
  end try
  if gave up of r then return "TIMEOUT"
  if mode is "input" then return text returned of r
  return button returned of r
end run
APPLESCRIPT
