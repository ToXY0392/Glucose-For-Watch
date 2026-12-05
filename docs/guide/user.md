# User guide — Glucose For Watch

Get your Dexcom glucose onto your Wear OS watch (tile, complication). The phone
app does not display glucose: it shows whether the watch and the sensor are
connected.

> **Two builds, two sources (for now).**
> - **Debug APK** (test build, the one published in the releases): new
>   Bluetooth-first flow. Reads a real **Dexcom G7** in companion mode (the
>   official Dexcom app keeps the sensor on the same phone), with Dexcom Share
>   as an optional fallback when an account is set.
> - **Release APK**: reads **Dexcom Share**, with the Share connection screen at
>   first launch.
>
> The home screen, settings drawer, watch tile and complication are the same in
> both builds.

## Requirements

- Android phone and a Wear OS watch already paired with it (Wear OS app).
- Debug build: a Dexcom **G7** used by the official Dexcom app on the same phone.
  Release build: a Dexcom **G6 or G7** — see [dexcom.md](dexcom.md).
- Debug build: phone and watch on the same Wi-Fi network for the watch setup.
- Release build: Dexcom Share enabled on your account and follower credentials
  (not the patient app login unless Share is configured), US or outside-US
  region.

## First launch — debug build (Bluetooth first)

1. **Welcome**: read the warning, tick *I understand* and accept the terms of use
   and privacy policy, then **Start**.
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

## First launch — release build

1. Open **Glucose For Watch**, accept the legal notices.
2. Connect Dexcom Share (Dexcom sign-in details, US or outside-US region).
3. Install `wear-debug.apk` on the watch (or use *Reconfigure the watch* in the
   menu, see below).

## Daily use

### Phone home screen

| Element | Meaning |
|---------|---------|
| ☰ (top left) | Settings drawer |
| **Watch** card | Watch name, *Connected* / not connected, battery (green ≥ 20 %, red < 20 %) |
| **Test sending** | Sends the latest reading to the watch now (hidden if the watch is not connected) |
| **Sensor** card | *Dexcom G7* and sensor number, or what to fix: *Turn on Bluetooth*, *Allow* |
| Bottom line | App version |

Green icon outline = connected, red = needs attention.

### Settings drawer (☰)

Each card opens and closes; all cards are closed each time the drawer opens.

| Card | Content |
|------|---------|
| Watch | Choose the watch, tile and complication, *Reconfigure the watch* |
| Glucose unit | mg/dL or mmol/L (closes after choosing) |
| Background | Automatic sending on/off, battery restriction state, battery settings |
| Dexcom Share | Connected: username (sign-in details hidden), *Log out* · Not connected: *Connect* |
| About | Medical warning, user notice, terms of use, privacy policy |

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
the same logo as the phone app; the complication's picker icon also uses that
logo.

### Complication

If the complication shows an old value while the tile is correct, remove and
re-add it on the watch face.

### Dexcom Share timing (release build)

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
2. On the phone, check the **Watch** card: *Connected*? Tap **Test sending**.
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

### Dexcom authentication errors (release build)

Verify Share is enabled in the official Dexcom app, confirm US vs outside-US
server, sign in again if your Dexcom account details changed.

If you uninstall and reinstall the phone app, enter your Dexcom Share settings
again; Android clears the app's encrypted local settings on uninstall.

### Dexcom Share unavailable

The release build retrieves readings from Dexcom Share. If Dexcom Share has an
outage, Glucose For Watch cannot fetch fresh readings or forward new readings to
the watch. Automatic retries resume when the service is reachable again; there
is no app-side way to bypass a Dexcom service outage.

Cached readings may still appear on the watch. Check their timestamp and stale
indication; an old value is not a current reading. Check the official Dexcom
app for current readings, and do not base treatment decisions on stale cached
data.

## Support

Report issues with phone/watch model, build (debug or release) and steps to
reproduce. **Do not include real glucose values or credentials.**

- [Medical disclaimer](../legal/medical-disclaimer.md)
