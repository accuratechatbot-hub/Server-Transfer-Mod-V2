# Server Transfer (Forge 1.20.1)

Adds a `/transfer` command that sends players from your server to any other Minecraft server (Hypixel, etc.).

## Commands

| Command | Who | What it does |
|---|---|---|
| `/transfer <address>` | any player | Moves you to that server, e.g. `/transfer mc.hypixel.net` or `/transfer 1.2.3.4:25570` |
| `/transfer send <players> <address>` | ops (level 2) | Sends the selected players, e.g. `/transfer send @a mc.hypixel.net` |

## How it works

Minecraft 1.20.1 has no built-in "transfer" packet, so this mod does it in two halves:

1. The server command validates the address and sends a small packet to the player.
2. The player's client receives it, shows a confirmation screen, then disconnects and connects to the new address using the player's own account.

Because of that, **the mod must be installed on the server AND on every player's client**.
Players without it can still join your server, but `/transfer` will tell you they can't be moved.

The confirmation screen is deliberate: it stops a server from silently moving players somewhere else.

## Build

Requires JDK 17.

1. Download the Forge 1.20.1 MDK (47.x) from files.minecraftforge.net and copy `gradlew`, `gradlew.bat` and the `gradle/` folder from it into this project (or run `gradle wrapper --gradle-version 8.1.1`).
2. Run `./gradlew build`
3. Your jar is at `build/libs/servertransfer-1.20.1-1.0.0.jar`

Drop the jar into `mods/` on the server and on each client.

## Mod isolation

If your client has other mods (Ponder, Mowzie's Mobs ...), Forge normally refuses to join a server that doesn't have them
("Connection closed - mismatched mod channel list"). While you connect through `/transfer`, this mod hides every other
mod's network channel from Forge's login handshake, then puts them back when you leave the server or the connection fails.

- It only hides **network channels**. Your mods still load and run on your client.
- Mods can't talk to a server that doesn't have them, so their multiplayer features won't work there.
- Forge also reports your mod **IDs** in its handshake. That list is not hidden.
- It does not help against servers that run a different set of mods and need yours (registry sync will still fail).
- Turn it off in `config/servertransfer-client.toml` with `isolateMods = false`, for example when transferring to another server running the same mods.
- Some servers don't allow modded clients or gameplay-changing mods. Check the rules of the server you are joining.

## Notes

- Connecting to another server uses the player's normal login, so online-mode servers like Hypixel work as usual.
- Some large networks restrict modded clients. Check the target server's rules.
- To change the package name, rename `com.example.servertransfer` in the source folders, the `group` in `build.gradle`, and nothing else needs touching (the mod id stays `servertransfer`).
