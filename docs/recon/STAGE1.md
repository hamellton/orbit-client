# Stage 1. Sniffer: results

Date: 2026-11-09. Server GE1, client `DarkOrbit Client.app` 2.8.0, game build 71960444.

## Result of the live session

| Measure | Value |
|---|---|
| Game connections | 6 (login + 5 transitions between servers) |
| Packets | 12 018 |
| Distinct types | 184 |
| Unknown ids | **0** |
| Field parse errors | **0** (every packet parsed to its last byte) |
| LZ4 / CRC unpacking errors | 0 |

Field values were checked for sense: coordinates are within the map, the hero's `MoveRequest` continues the previous
point, `AttackLaserRequest.targetId` matches the NPC id from `ShipCreateCommand`, NPC names and box types are
readable. So the cyclic rotations and the `read`/`write` symmetry were recovered correctly (open question 4 of the
stage 0 report is closed).

## What was confirmed and what is new

- **Interception.** Flash (PepperFlash) **ignores the browser's proxy** and connects to the game server directly. The
  working scheme: the client starts with `--host-resolver-rules="MAP *.prod.darkorbit.com 127.0.0.1"`, the sniffer
  listens on ports 6001–6007 on `127.0.0.1` and forwards to the real IP. The website's traffic goes through SOCKS5 (for
  observation). Patching the swf and the hosts file is not needed.
- **GE1 = cluster 22**: `gameserver-22-0N-public.prod.darkorbit.com`, IP `170.33.12.50`, `LoginRequest.instanceId = 22`.
- **Login** exactly as in the stage 0 report: byte `0x00` → `VersionRequest` → `VersionCommand{equal=true}` →
  `LoginRequest{version="do-lz4-block-v3", isMiniClient=true}` → at once a compressed stream (`EnergyUpdateCommand`,
  `UserSettingsCommand`, `UserKeyBindingsUpdate`, `WindowItemCommand`…, `UILayoutCommand`, `PlayerUpdateCommand`,
  `LegacyModule`…). The login answer takes ~0.35–0.5 s.
- **Map change = reconnect.** The server sends `ReloginCommand`, the client closes the socket and logs in again on
  another port of the cluster (6003 ↔ 6004 ↔ 6005). The bot has to repeat the same.
- **KeepAlive**: the client sends it every ~15 s (sometimes earlier, 6.7 s), the server answers `StayinAlive` (30 of
  30). The `MouseClick` field is `false` in all recordings.
- **Website login is protected by hCaptcha** (`api.hcaptcha.com`), which matters for stage 3: a login by
  login/password without a human may fail, so a login by a ready `dosid` is needed.
- The map captcha (`CaptchaTriggerCommand`) and `LogBoxInformationRequest` were **not seen** in the session.

## The most frequent packets

Client → server: `MoveRequest` 439, `SpaceSearchRequest` 64, `LegacyModule` 63, `KeepAlive` 30,
`UIWindowUpdateRequest` 22, `ReadyRequest` 14, `UIButtonTriggerRequest` 14, `JumpRequest` 5,
`AttackLaserRequest` 1, `InstantRepairRequest` 1, `PetRequest` 2.

Server → client: `MoveCommand` 2805, `MenuItemStatusCommand` 1523, `LegacyModule` 1488,
`MenuItemTimerCommand` 883, `QuestConditionUpdateCommand` 659, `RemoveCollectableCommand` 316,
`AddOreCommand` 228, `AttackLaserRunCommand` 215, `ShipCreateCommand` 151, `AddBoxCommand` 96.

## How to use it

```sh
scripts/sniff-session.sh                       # sniffer + client, log in logs/sniffer.log
sniffer/build/install/sniffer/bin/session-report --decode recordings
sniffer/build/install/sniffer/bin/session-report --show MoveRequest,AddBoxCommand recordings/<file>.dorec
```

Recordings are `recordings/*.dorec` (outside git: they contain the account id and other players' nicknames; the
`sessionID` is masked). The format is described in `SessionRecorder`.

## What is not yet in the recordings (capture later as needed)

Map captcha, death and revival, repair at the base, rockets/ammo switching, abilities, boosters, group. The sniffer
will parse them the same way; it is only a matter of the play scenario.
