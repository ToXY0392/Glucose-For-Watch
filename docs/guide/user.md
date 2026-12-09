# User guide — Glucose For Watch

Get your Dexcom glucose onto your Wear OS watch (tile, complication). The phone
app does not display glucose: it shows whether the watch and the sensor are
connected.

The app reads a **Dexcom G7** over Bluetooth in companion mode (the official
Dexcom app keeps the sensor on the same phone), with **Dexcom Share** as an
optional fallback when an account is set.

## Requirements

- Android phone and a Wear OS watch already paired with it (Wear OS app).
- A Dexcom **G7** used by the official Dexcom app on the same phone — see
  [dexcom.md](dexcom.md).
- Phone and watch on the same Wi-Fi network, for the watch setup only.
- Optional Dexcom Share fallback: Share enabled on your account and follower
  credentials (not the patient app login unless Share is configured), US or
  outside-US region.

## Installing the app

Download `glucose-for-watch-phone-<version>.apk` from the [latest release](https://github.com/ToXY0392/Glucose-For-Watch/releases/latest).

- **On the phone:** open the file from the browser download and allow installs from the browser when Android asks.
- **From a computer, with a USB stick:** copy the APK to a USB-C stick (or a USB stick with an OTG adapter), plug it into the phone, open the **Files** app, tap the APK and allow installs from Files.
- **From a computer, with a cable:** plug the phone in, choose *File transfer* on the phone, copy the APK to its *Downloads* folder, then open it from the **Files** app.

If Android blocks the install (the app does not come from Google Play): allow **Files** to install unknown apps when Android offers it (or Settings › Apps › Special app access › Install unknown apps). If Google Play Protect shows "Unverified app" or "Unsafe app", tap **More details › Install anyway**, and only for the APK from this repository.

Install only the phone APK: it installs the watch app during the setup. No developer tools are needed (no Android Studio, no ADB).

## Opening the app

A short animated intro (logo, name) plays when the app starts, then fades into
the home screen. Tap to skip it. Coming back to an app still open in the recent
apps does not replay it; it plays again after the app was closed (swiped away).

## First launch

1. **Welcome**: read the warning and tap *I understand*. Open **Terms of use**
   and **Privacy policy**: each opens full screen; scroll to the end, then tick
   *I accept the terms of use* / *I have read the privacy policy*. **Start**
   unlocks once all three are done.
2. **Choose my watch**: tap the watch that will receive glucose. If it is not
   listed: watch on, near the phone, Bluetooth on.
3. **Set up the watch — prepare**: on the watch, enable developer options
   (tap *Build number* 7 times), then *ADB debugging* and *Wireless debugging*,
   then *Pair new device*.
4. **Set up the watch — read the code**: the app finds the watch on the Wi-Fi;
   type the 6-digit pairing code shown on the watch, then tap **Set up**.
5. **Setting up the watch…**: pairing then installation of the watch app.
   On failure you go back to step 4 with a message.
6. **Watch setup complete**: tap **Continue**. Then turn off *Wireless
   debugging* on the watch; set up only on a trusted Wi-Fi network.
7. **Bluetooth permission** (Android 12+): allow nearby devices. Skipped if
   already granted. *Later* goes to the home screen.
8. **Searching for the sensor…**, then 9. **Sensor found**.
10. **Dexcom Share (optional)**: *Connect my account* or *Skip*.

## Daily use

### Phone home screen

| Element | Meaning |
|---------|---------|
| ☰ (top left) | Settings drawer |
| **Watch** card | Watch name, *Connected* / not connected, battery (green ≥ 20 %, red < 20 %) |
| **Sync** | Sends the latest reading to the watch now: the icon turns while sending, then a green check (hidden if the watch is not connected) |
| **Sensor** card | *Dexcom G7* and sensor number, or what to fix: *Turn on Bluetooth*, *Allow* |
| Bottom line | App version |

Green icon outline = connected, red = needs attention; the top-right icon is a
green check or a red warning, and a soft ring pulses around the icon.

### Settings drawer (☰)

Each card opens and closes, except the two switch cards; all cards are closed each time the drawer opens.

| Card | Content |
|------|---------|
| Sensor | Sensor in use (*Dexcom G7 · No.*), *New sensor* |
| Watch | Choose the watch, tile and complication, *Reconfigure the watch* |
| Background | Automatic sending on/off, battery restriction state, battery settings |
| Glucose unit | Switch between mg/dL and mmol/L |
| Appearance | Switch between light and dark |
| Dexcom Share | Connected: username (sign-in details hidden), *Log out* · Not connected: *Connect* |
| About | Medical warning, user notice, terms of use, privacy policy |

### Changing sensor

1. Pair the new sensor in the official Dexcom app first.
2. ☰ → **Sensor** → **New sensor**. The old sensor is forgotten for good
   (even if it is still paired with the phone) and the app searches for the new
   one; *Continue* returns to the home screen.
3. The first readings arrive once the sensor has warmed up (about 30 min);
   until then the watch keeps showing the last reading as stale.

### Watch tile

| Element | Meaning |
|---------|---------|
| Number | Latest synced glucose (AGP-colored) |
| Trend arrow | Direction of change |
| Sync button | Request refresh from phone |

Values use **AGP medical colors**: green in range, red low, and yellow/orange
high. A reading older than 15 min is shown as stale everywhere: dimmed on the
tile, placeholder on the complication.

The tile has no logo in its scrolling preview. The Wear app launcher icon uses
the same G-signal logo as the phone app; the complication's picker icon shows
the G alone.

### Complication

If the complication shows an old value while the tile is correct, or does
nothing when tapped (common after uninstalling and reinstalling the app: the
watch face keeps a preview that is no longer active), remove and
re-add it on the watch face.

### Dexcom Share timing (optional fallback)

- Dexcom publishes a reading every 5 min. The phone checks again when the next
  reading is due, then every 45 s until it arrives (every 120 s in
  low-battery / limited-sync mode).
- The phone keeps fetching from Dexcom when the watch is off-wrist; data
  catches up on reconnect.
- Network failures retry silently with backoff. The interrupted-sync
  notification is shown only after three consecutive failures; authentication
  failures prompt reconnection after two consecutive failures.

## Background operation

Keep **Automatic sending** on and the battery **unrestricted**
(☰ → Background → *Open battery settings*). Keep the sync notification if shown.

## Troubleshooting

### Glucose frozen on watch

1. Check the reading time on the watch, and the current value in the official
   Dexcom app.
2. On the phone, check the **Watch** card: *Connected*? Tap **Sync**.
3. Ensure Bluetooth is on and the watch is in range.
4. For complications only: remove and re-add on the watch face.
5. Last resort: ☰ → Watch → *Reconfigure the watch*.

### Watch not connected

Watch off, out of range, or Bluetooth off. Check all three, then open Glucose
For Watch on the phone.

### Sensor card shows a problem

- **Bluetooth off**: tap *Turn on Bluetooth*.
- **Permission missing**: tap *Allow*.
- **Sensor out of range**: bring the phone closer to the sensor.

### Dexcom authentication errors (Dexcom Share)

Verify Share is enabled in the official Dexcom app, confirm US vs outside-US
server, sign in again if your Dexcom account details changed.

If you uninstall and reinstall the phone app, enter your Dexcom Share settings
again; Android clears the app's encrypted local settings on uninstall.

### Dexcom Share unavailable

Dexcom Share is only the fallback when the sensor is out of Bluetooth range. If
Dexcom Share has an outage at that moment, Glucose For Watch cannot fetch fresh
readings until the sensor is back in range or the service recovers; there is no
app-side way to bypass a Dexcom service outage.

Cached readings may still appear on the watch. Check their timestamp and stale
indication; an old value is not a current reading. Check the official Dexcom
app for current readings, and do not base treatment decisions on stale cached
data.

## Support

Report issues with phone/watch model, app version and steps to
reproduce. **Do not include real glucose values or credentials.**

- [Medical disclaimer](../legal/medical-disclaimer.md)
