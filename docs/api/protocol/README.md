# Game protocol: how to read the reference

A reference of all packets of the DarkOrbit game server, like Swagger for a socket: every type, its number, direction,
fields in wire order, types, bit rotation, array lengths, nested modules, inheritance, constants, where the bot uses
it and how many times it appeared in recordings of live sessions. The website (HTTP) is separate: [../http.md](../http.md),
[../http-openapi.yaml](../http-openapi.yaml).

| File | Contents |
|---|---|
| [index.md](index.md) | all 1387 types in one table: id, kind, direction, parent, field count, in the bot, in recordings |
| [requests.md](requests.md) | `*Request`: what the client sends (325) |
| [commands.md](commands.md) | `*Command`: what the server sends (780) |
| [modules.md](modules.md) | `*Module`: nested data inside packets (240) |
| [other.md](other.md) | other names (42): `KeepAlive`, `LoginResponse`, `StayinAlive`, hangar, xeno resonator… |
| [constants.md](constants.md) | all 2444 constants (enumeration values: statuses, types, reasons) |
| [schema.json](schema.json) | all of the above, machine-readable (for generators, search, comparing builds) |

Everything except this README is generated: `scripts/update-protocol-doc.sh` (after `scripts/update-protocol.sh`, when
a new client build is out). Do not edit the generated files by hand.

## 1. Where the data comes from and how far to trust it

- **Packet descriptions** come from the game client (`main.swf`): JPEXS decompilation → `tools/update_protocol.py` →
  `reference/protocol/packets-<date>.json` (the newest build, currently 53972741 of 2026-11-18, `versionHash`
  `56efb18becec3a2f2fb0412dfc20c2fb`). This is an exact description of what the client can read and write: every
  field and its order. The Java classes `orbit.protocol.gen.*` (module `protocol-gen`) are generated from the same
  files, so the reference and the bot's code always match.
- **Direction**: server and client use the same classes, so the description has no direction. In the reference,
  "observed" means the packet was seen in session recordings going that way (exact); "by name" follows the client's
  convention: `*Request` is sent by the client, `*Command` by the server; `*Module` is nested data (usually not sent
  on its own, but may be: `LegacyModule` is, both ways).
- **Seen live**: counted over `recordings/` (33 recordings, 213 805 packets, 287 types): each recording is decoded
  by its own client build (`tools/ProtocolSeen.java` through `Recorded`), with 0 parse errors. The recordings come
  only from our own accounts (GE1 / ru and others), so "not seen" means "not seen in our recordings", not "does not
  exist".
- **In the bot's code**: where the type name occurs in the sources (`*/src/main/java`, without generated classes):
  "creates" is `new Type(…)` (the bot sends or builds it), "parses" is `instanceof` / `case Type` (the bot handles it).
- **Packet numbers change with client updates**: from 2026-11-04 to 2026-11-18, of 1374 common types 998 changed
  id and 493 changed field order or rotation. So the id in the reference is for the stated build; the bot checks the
  version (`VersionCommand.equal`) and stops on a mismatch (`ProtocolOutdatedException`); then run
  `scripts/update-protocol.sh`. Old builds are kept for reading old recordings (`orbit.protocol.old.b<build>`).

## 2. Connection

1. **Website** (HTTP, [../http.md](../http.md)): login, the game page with flashvars (`userID`, `sessionID`,
   `factionID`, `host`, instance…), `maps.php` from the account server's host (not from the CDN): the map's game
   server address `gameserverIP` as `host:port` (no port means 5001). GE1 = cluster 22:
   `gameserver-22-0N-public.prod.darkorbit.com`, one IP, ports 6001–6007 (2 arenas + 5 game).
2. **TCP** to the game server. Right after connecting the client sends **a single byte `0x00`**.
3. → `VersionRequest` (666): the client's protocol hash. ← `VersionCommand` (667): `version`, `equal`. `equal = false`
   means the server considers the client outdated.
4. → `LoginRequest` (7): `userID`, `factionID`, `sessionID` (from the website), `version = "do-lz4-block-v3"` (this is
   how the client declares it understands compression), `instanceId` (server number: ru1 = 68, GE1 = 22),
   `isMiniClient = true`.
5. ← at once the initialisation stream (compressed): `LoginResponse` (login status: the `STATUS_*` constants in
   [other.md](other.md#loginresponse); the client's texts are in `GameConnection`), `ShipInitializationCommand`,
   settings, windows, the map… The answer takes ~0.35–0.5 s.
6. Until the login is confirmed the client sends only `VersionRequest`, `LoginRequest`, `KillScreenRepairRequest`,
   `ChannelCloseRequest`; the rest comes after (`orbit.game.StartupSequence` repeats what the client sends after
   login: a cold start and a map change differ, checked against recordings).
7. **KeepAlive** (2, field `MouseClick`): the client sends it every ~15 s (6.7–9.4 s seen); the server answers
   `StayinAlive`.
8. **Map change**: the server sends `ReloginCommand`, the client closes the socket and logs in again (steps 2–5) on
   another port of the cluster. On some transitions there is a `JumpToServerCommand` without a new `LoginResponse`.
9. **Logout**: `LegacyModule` with the message `0|l` from the server (session ended).
10. `LegacyModule` (1): string commands of the old protocol `"a|b|c"` in both directions (some actions and events:
    logout, rewards, messages). The reference does not list its messages, since they are strings, not fields; the
    known ones are parsed in `orbit.world.World` and `WorldFeed`.

## 3. Frames

**Client → server:** `[len:u24 BE][id:int16 BE][fields…]`, `len` is the length of id + fields. Not compressed.

**Server → client:** `[len:u24 BE][payload]`, the payload is either one packet `[id:int16][fields]` or (if it
starts with `FF FF` and the client declared compression) an envelope:

```
FF FF | magic:4 | rawSize:u32 | crc32(raw):u32 | LZ4 block…
```

- `DOB3` (`0x444F4233`): inside is a sequence of `[len:u24][packet]`;
- `DOL4` (`0x444F4C34`, obsolete): inside is exactly one packet.
- `rawSize` is at most 3 MB, the CRC32 is over the decompressed data; a mismatch is an error. Code: `orbit.net.Frames`,
  `orbit.net.Downstream`, `Lz4Block`.

## 4. Field encoding (the "on the wire" column)

| In the reference | Bytes |
|---|---|
| `int32 BE` | 4 bytes, most significant first, signed |
| `int16 BE` | 2 bytes |
| `int8` | 1 byte |
| `bool` | 1 byte, 0 is false, anything else true |
| `float64 BE` | 8 bytes IEEE-754 (this is how the client writes `Number` too) |
| `float32 BE` | 4 bytes IEEE-754 |
| string | `u16` length in bytes + UTF-8 |
| array | length (`u8` / `int16` / `int32`, stated), then the elements one after another |
| module | `int16` type id + its fields; id `0` is null. The type may be a subclass of the declared one, by id |
| array of modules | length, then for each element an `int16` id + fields (elements of different subclasses) |
| "parent id + its fields" (`super_call`) | the whole parent class is written at this place: the parent's `int16` id again, then its fields as it describes them |

**Rotation (`rotl k`)** is a client protection: an integer on the wire is the value rotated **left** by `k` bits
within its width (8 / 16 / 32). To read it, rotate **right** by `k`. Example: `LoginRequest.userID` `rotl 3`,
`factionID` (int16) `rotl 7`. Rotations and field order change with the client build.

Class fields that are not in the "wire body" are not written by the client (internal ones); they are listed
separately for the type.

## 5. How to use it when extending the bot

- You need a packet: find it in [index.md](index.md) → the type's section: fields, nested modules (links), constants,
  where it is already used. In code it is the class `orbit.protocol.gen.<Name>` (fields, `read`/`write`),
  `PacketCodec.decode/encode`.
- Sending: `GameConnection.send(new XxxRequest(…))`; incoming packets are handled by `orbit.world.World.apply` and
  its subscribers.
- Not in the recordings: catch it live with `scripts/sniff-session.sh` + `session-report --show Name` (fields of the
  parsed packets), then run `scripts/update-protocol-doc.sh` again to refresh the counters.
- A new client build: `scripts/update-protocol.sh` (download, decompile, compare, generate classes) →
  `scripts/update-protocol-doc.sh` → commit together with `reference/protocol/` and `docs/api/protocol/`.
