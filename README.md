<div align="center">

# ▓ WIFIRECON ▓

**Non-root Android WiFi recon suite — no OTG, no hardware, software only.**

`Kotlin` · `Jetpack Compose` · `minSdk 26` · `zero root`

</div>

---

## What it does

| Module | Capability | Needs root? |
|---|---|---|
| **Radar Sweep** | Enumerate nearby APs — SSID, BSSID, channel, encryption, RSSI, signal bars | No |
| **Evil Twin Forge** | Host a captive-portal login page, harvest submitted credentials locally | No |
| **Crack Lab** | Offline WPA/WPA2 handshake dictionary attack (PBKDF2-SHA1 + MIC verify) | No |
| **Port Mapper** | Coroutine socket scan of common ports on a host | No |
| **DNS Enum** | Forward + reverse resolution | No |

## What it deliberately does **not** do

Stock Android's WiFi stack gives apps no raw frame access, so on-device **monitor mode, handshake capture, deauth injection and WPS brute-force are impossible without root or an external USB adapter.** WiFiRecon is honest about that boundary instead of faking it:

- ✗ Capture handshakes on-device → bring a `.cap` from a PC and crack it in Crack Lab
- ✗ Inject deauth frames → use it alongside a rooted tool if you need injection
- ✓ Everything listed in the table above works on a stock, unrooted phone

## Design

Operator-console aesthetic — void-black canvas, matrix-green/violet neon accents, CRT scanline overlay, animated radar sweep, monospace telemetry, glitch titles, terminal log streams. Built to feel like a field unit, not a Material demo.

## Build

Requires JDK 17 and Android SDK 34.
