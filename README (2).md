# Show the Lyrics for Minecraft Bedrock (Android)

A recreation of the Java mod Show the Lyrics, in early development. Audit date: 27 December 2026.

**Status:** the phone-to-Minecraft connection and music detection work in first tests. They are not yet joined, and neither Phase 1 nor Phase 2 is complete.

## Parts
- **Phase 1 test:** Bedrock behavior pack, Python server for Termux, demo lyrics.
- **Music probe (`StlProbe.zip`):** Android app that lists media sessions.
- **`.github/workflows/build.yml`:** builds the probe APK on GitHub.

## Run the connection test
1. Import `ShowTheLyrics-Phase1.mcpack`; enable it in a world with cheats on.
2. In Minecraft settings, turn **Require Encrypted WebSockets** off (turn it back on afterwards).
3. In Termux, run `python server.py`, then type the printed `/connect` command in Minecraft.

## Build the probe
Upload `StlProbe.zip` and the workflow, open **Actions**, download **StlProbe-apk**, install it and grant notification access.

## Companion app 0.3 (`Companion.zip`): 0.3 changes untested
Version 0.2 built and ran on the phone (screenshots): synced LRCLIB lyrics for "GRAILED", "No matching lyrics" for an unlisted song, and waiting while a song showed 00:00.
New in 0.3: BetterLyrics TTML first (cached songs only, no API key), LRCLIB fallback, early search while loading. Background vocals, translations and TTML lyric offsets are ignored. No file import or next-track preload.
Looks up the current song on LRCLIB and caches the result. Build with `.github/workflows/build-companion.yml`; it needs its own notification access. Uninstall an older copy before installing a new build.

| Stage | State |
|---|---|
| 1. Media session monitoring | Passed in the probe (Mochy) |
| 2. Lyrics lookup and cache | LRCLIB partly passed; BetterLyrics awaiting test |
| 3. Timestamp sync and seeking | Not started |
| 4. Minecraft link and background service | Not started; Termux still needed |

Limits: foreground only. A match needs the same title, an overlapping artist and a length within 2.5 s, so some valid lyrics may be missed. The repository has not been inspected.

# Audit

## 1. What changed
Built the connection test and the music probe. Since the last audit, pause and track changes were tested.

## 2. Correctly implemented
- Minecraft connects, shows lyrics, and reconnects manually (user-reported).
- Probe reads app, title, artist, album, state, position, duration and artwork.

## 3. Incomplete
- The server is a Python script, not yet part of the Android app.
- Probe is not connected to Minecraft and fetches no lyrics.
- No player selection, exclusions, manual track identification or automatic reconnection.
- Particles, combat events, signs and floating text have no prototypes.

## 4. Bugs (found by code review, not reproduced)
- Text over 300 characters is silently dropped by the pack.
- Demo clock ignores the music, keeps running while disconnected and loops.
- Build mode can leave old text up until the next line's first word.
- Server ignores messages split across WebSocket frames.

## 5. Assumptions
- No experimental API is used.
- Position is estimated from the player's last update and speed.
- Minecraft's command length limit is untested with long lines.

## 6. Security and performance
- Connect only to a server you trust: it can run commands in the world.
- The token is short, attempts are unlimited, and `--no-token` removes the check.
- Probe refreshes twice a second; battery use is unmeasured.
- Notification access is broad; the code reads media sessions only.

## 7. Required corrections
1. Split long lines.
2. Drive lyrics from the player's position, including pause and seek.
3. Move the server into the app.
4. Add player selection.

## 8. Milestones
| Milestone | Status |
|---|---|
| Phase 1: feasibility | Core goal met; checks and research open |
| Phase 2: detection | Started; basic tests pass in Mochy |
| Phases 3-10 | Not started |

## 9. Evidence
| Test (screenshots unless noted) | Result |
|---|---|
| Connect, leave world, reconnect (user report) | Pass |
| Playing: "Duck Or Ape" | 0:09.3 / 1:39.2, player showed 00:09 / 01:39 |
| Paused | State 2 (paused), 0:15.9, player showed 00:15 |
| Track change: "GRAILED" | 0:01.8 / 2:21.0, all fields read |
| Track change: "miss melancholy" | 0:02.5 / 3:09.2, album missing, artwork yes |
| Seek (user report) | Pass: position jumped with the song |
| App name | `com.mochy.mochymusic` (read from screenshot) |
| Server with simulated client (Claude's computer) | Pass |

**Not tested:** other music apps, multiple players, word highlight, build mode, 5 minutes with Minecraft in the foreground.
