# ROSES Exposure album patch

Client patch for ROSES Exposure R7 on Minecraft 26.4 Fabric. Album notes accept text on both pages, and right-clicking a note leaves its contents intact.

## Credits

- [Mortuusars](https://github.com/mortuusars/Exposure) created the original Exposure photography mod.
- [HanLax93](https://github.com/HanLax93/Exposure) maintains Exposure-Unofficial, the fork our ROSES 26.4 port is based on. We adapted the click-position handling from [his album input fix](https://github.com/HanLax93/Exposure/commit/bdcc95fb6564ad1c904e27d017a99fcf65aabbe8), released in [Exposure-Unofficial 0.1.3 for Fabric 26.3](https://modrinth.com/mod/exposure-unofficial/version/0.1.3).
- The ROSES patch builds on our existing 26.4 R7 text focus fix and disables the album note's right-click clear shortcut and tooltip.

This is an unofficial community patch. It is distributed under the MIT license. See LICENSE.md for the original copyright and license notice.

## Install

Close Minecraft and back up your current ROSES Exposure R7 JAR outside the instance's mods folder. Put the patched JAR in the mods folder with only one copy of Exposure installed. Keep Polaroid as-is. The ROSES server can stay on R7.

The patched JAR passed a two-page test in an isolated Minecraft 26.4 world. Both notes survived right-click, allowed selective editing with Shift+Left, and persisted after closing and reopening the album.

Tested JAR SHA-256

    4B90977C9AB51D5D0196AF654C37074CE1F082436F21EF5AE53894F76DECCC53
