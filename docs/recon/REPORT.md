# Stage 0. Recon report

Date: 2026-11-09. Sources: the official `main.swf` decompiled with JPEXS FFDec 26.4.0, the ProjectOpenOrbit tools,
the Electron client `DarkOrbit Client.app`.
The description was written in our own words from the analysis. The decompiled code is not part of the repository
(it lies locally in `reference/decompiled/`, excluded from git).

## 1. Client version

| Parameter | Value |
|---|---|
| `main.swf` | 4 711 810 bytes, `Last-Modified: 2026-11-04 11:58:48 GMT`, SHA-256 `ea4d67ade0a97586…` |
| `preloader.swf` | 107 295 bytes, SHA-256 `525d762720da2d63…` |
| `loadingscreen.swf` | 287 063 bytes, SHA-256 `6f63d8f5ae7bfc2b…` |
| Source | `https://darkorbit-22.bpsecure.com/spacemap/{main,preloader,loadingscreen}.swf` |
| Client version | `10.0`, build `71960444` |
| Protocol hash (`VersionRequest`) | `0b64b1b04d103c9ec4b4f121acb7de36` |
| Compression capability (`LoginRequest.version`) | `do-lz4-block-v3` |

The swf files are ordinary compressed `CWS`. **There is no obfuscation:** names of packets, classes and fields are
readable, and `do-swf-decryptor` is not needed (this matches its README).

## 2. Transport

- A plain Flash TCP socket (`flash.net.Socket`), **no TLS and no encryption**.
- Byte order is **big-endian**.
- Server address: for each map it is taken from `<dynamicHost><basePath>xml/maps.php`, the field `gameserverIP` of the
  form `host:port`. If there is no port, it is 5001.
  Example (cluster 22): `gameserver-22-01-public.prod.darkorbit.com:6003`. All hosts of the cluster point to one IP
  (`170.33.12.50`) and differ by ports 6001–6007 (2 arenas + 5 game).
- The flashvar `localGS` can override the server for all maps (a debugging mechanism of the client).
- Right after the connection is established the client sends **a single byte `0x00`**.

## 3. Frame format

### Outgoing (client → server)
```
[len: 3 bytes, uint24 BE] [packetId: int16 BE] [packet fields…]
```
`len` is the length of everything after the header (id + fields). No compression.

### Incoming (server → client)
The same 3-byte length header. Then the body:
- if the first two bytes are **not** `FF FF`, it is one packet without compression: `[packetId int16][fields]`;
- if `FF FF`, it is a compressed envelope (only if the client declared compression in `LoginRequest`):
  - magic (4 bytes): `DOB3` is a block of several packets; `DOL4` is the old format, one packet;
  - size of the decompressed data (uint32 BE), CRC-32 of the decompressed data (uint32 BE);
  - data in **LZ4 block** format (the standard one: token, literals, 2-byte LE offset, match ≥ 4);
  - a `DOB3` envelope after decompression is a sequence of `[len uint24][packet]`, each packet an ordinary
    `[packetId][fields]`; nested `FF FF` cannot occur;
  - the limit of the decompressed size is 3 MB; on an error the client drops the connection.

The bot can declare compression (like the real client), both for plausibility and to save traffic. An LZ4
decompressor in Java is trivial (`lz4-java` exists, or our own ~80 lines).

## 4. Field encoding

`IDataOutput` primitives: `writeInt` (int32), `writeShort` (int16), `writeByte`, `writeBoolean` (1 byte),
`writeDouble` (float64), `writeFloat` (float32), `writeUTF` (uint16 length + UTF-8).

**Scrambling:** almost every integer field is cyclically shifted (rotated) by a constant before writing, a different
one for each field of each class. An int rotates over 32 bits, a short over 16 bits. Reading does the reverse shift.
The constants change from build to build, which is exactly why the protocol has to be regenerated after every patch.

Composite parts:
- **submodule** (a nested packet): written as a full packet with its own id; `int16 0` stands for an absent one. The
  real type is determined by the id (polymorphism through a factory);
- **array**: the length (int/short/byte), then elements, either primitives (also shifted) or submodules;
- **inheritance**: a descendant writes its own id, then the parent's fields (`super.write`), then its own.

`ModuleFactory` is the "id → class" registry, `HandlerLookup` is "id → handler" on the client side.

## 5. Login sequence

1. HTTP: website login, the game page with flashvars (`userID`, `sessionID`, `factionID`, `dynamicHost`,
   `basePath`, `pid`/instance and others). Details of the website login are stage 3.
2. The client loads `maps.php` and picks `gameserverIP` for the current map.
3. TCP connection → byte `0x00`.
4. → `VersionRequest` (id 666): the protocol hash.
5. ← `VersionCommand` (id 667): `version`, `equal`. If `equal = false`, the server considers the client outdated
   → **this is our detector "the protocol is outdated, run the regeneration"**.
6. → `LoginRequest` (id 7): `userID`, `factionID`, `sessionID`, `version = "do-lz4-block-v3"`,
   `instanceId`, `isMiniClient` (true for the "client" platform).
7. ← `LoginResponse` / initialisation of the ship and map (`ShipInitializationCommand` and others), to be
   clarified from live traffic in stage 1.
8. Until the login completes, the client sends only `VersionRequest`, `LoginRequest`,
   `KillScreenRepairRequest`, `ChannelCloseRequest`; the rest it queues.
9. Then `KeepAlive` (id 2, field `MouseClick: boolean`) every **15 s**.

There is also `LegacyModule`, string commands of the old protocol (`"a|b|c"`), used for some actions; to be parsed
from live traffic.

## 6. Packets (JSON)

File: `reference/protocol/packets-2026-11-04.json`, **1374 packets**, all ids unique.
Produced by the upstream parser `darkorbit-netcode-parser` without changes (`tools/recon/run_parser.py`).

| Type | Count |
|---|---|
| `*Command` (server → client) | 780 |
| `*Request` (client → server) | 321 |
| `*Module` (nested structures) | 236 |
| other names | 37 |

Check (`tools/recon/validate_packets.py`): for each class the number of primitive writes in `write()` was compared with
the JSON; there are no mismatches (the two differences found turned out to be errors of the check itself).
One file is not parsed, `CannonType`, which is an enumeration, not a packet.

Parser limitations that our own generator takes into account:
- the JSON has no explicit packet direction (determined by the name suffix and `HandlerLookup`);
- only `write()` is parsed; `read()` is assumed symmetric, **to be confirmed by tests on live traffic**;
- `if/else` branches with submodules are reduced to "submodule", so polymorphic fields need a base type.

`darkorbit-netcode-generator` is a 16-line stub with no functionality. **We write our own generator in Java** (stage 2).

## 7. What matters for safety and `humanize`

- `CaptchaTriggerCommand` / `CaptchaCollectRequest` / `CaptchaResolvedCommand` are the **in-game captcha** (boxes on
  the map). The bot must recognise it and solve it or stop, otherwise a ban follows.
- `LogBoxInformationRequest` is a packet with checksums (adler32/crc32, `classId`, `pixelColor`…), which looks like a
  client integrity check. The current client code does **not send** it (it exists only in the factory); check in live
  traffic whether the server sends it on request.
- The client sends analytics on a separate channel (`EventStreamClient`: connections, drops, errors). A packet bot does
  not send it, which is a potential difference from the real client. To be assessed in stage 1.
- The `isMiniClient` flag in `LoginRequest` and `MouseClick` in `KeepAlive`: the server sees the client type and the
  presence of mouse clicks. The bot must set them like the real client.

## 8. MITM method for `DarkOrbit Client.app` (without patching the swf)

The client is Electron 2.8.0 (an open-source build) with PepperFlash. It starts with `ignore-certificate-errors`
and understands `--dosid`, `--url`, `--dev`.

**Chosen method:** redirect the DNS names of the game servers to `127.0.0.1`.
The sniffer listens locally on the same ports (6001–6007…) and forwards the traffic to the real IP, decrypting and
unpacking on the way. Ways to redirect:
1. A Chromium flag at start: `--host-resolver-rules="MAP *.prod.darkorbit.com 127.0.0.1"`
   (no sudo, no change to the system, this process only). **Check first in stage 1** that PepperFlash sockets use
   the browser's resolver.
2. If (1) does not work, entries in `/etc/hosts` (macOS) / `hosts` (Windows) for the 7 hosts of the cluster (needs
   sudo, reversible).
3. A fallback: replacing `gameserverIP` in the `maps.php` answer through an HTTP proxy (`--proxy-server`); the client
   already ignores certificate errors.

Before connecting, Flash requests a socket policy (`<policy-file-request/>`); the sniffer forwards it transparently
to the real server.

An alternative for Windows: the client has `darkDev/packet_dumper.py` (a Frida hook inside PepperFlash that captures
packets as objects). It is not supported on macOS, so we do not take it as the main path.

## 9. Open questions (closed in stage 1)

1. Does `--host-resolver-rules` work for PepperFlash sockets.
2. Which cluster/`dynamicHost` GE1 has (in the example above it is cluster 22; its mapping to servers is seen in the
   flashvars after login).
3. The exact packet sequence after `LoginRequest` and the timings, from a recording.
4. The symmetry of `read()`/`write()` for all packets, by tests on a recording.
5. Whether `LogBoxInformationRequest` is sent and under what conditions.

## 10. Environment

- JPEXS FFDec 26.4.0 in `~/tools/ffdec-26.4.0/` (no Homebrew cask, the official zip was used).
- Temurin 21 was **not installed** (needs sudo, to be installed by hand). JDK 17 was enough for stage 0.
- ProjectOpenOrbit in `tools/external/` (outside git): `do-swf-decryptor` is not needed,
  `darkorbit-netcode-parser` works without changes, `darkorbit-netcode-generator` is empty.

## How to reproduce

```sh
# 1. download the swf
D=reference/client/$(date +%F); mkdir -p $D
for f in preloader loadingscreen main; do
  curl -sSA Mozilla/5.0 -o $D/$f.swf https://darkorbit-22.bpsecure.com/spacemap/$f.swf; done
# 2. decompile
java -jar ~/tools/ffdec-26.4.0/ffdec.jar -format script:as -export script reference/decompiled/<ver>/main $D/main.swf
# 3. parse
python3 -I tools/recon/run_parser.py tools/external/darkorbit-netcode-parser/src \
  reference/decompiled/<ver>/main/scripts/net/bigpoint/darkorbit/com/module reference/protocol/packets-<ver>.json
python3 -I tools/recon/validate_packets.py reference/protocol/packets-<ver>.json \
  reference/decompiled/<ver>/main/scripts/net/bigpoint/darkorbit/com/module
```
The full run takes about 2 minutes. In stage 2 this turned into the single script `update-protocol`.
