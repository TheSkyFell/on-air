# On Air

A NeoForge 1.21.1 mod, made for the Create: Mint & Machine modpack. Mod ID: `on_air`.

Players who record or stream can show a red **[REC]** or **[LIVE]** tag next to their name, so everyone else knows and can choose what they say and do nearby.

## Using it

| Command | What it does |
|---|---|
| `/rec` | Turns the [REC] tag on, or off if it's already on. |
| `/live` | Turns the [LIVE] tag on, or off if it's already on. |
| `/rec on`, `/live on` | Turns that tag on (switching from the other one). |
| `/rec off`, `/live off` | Turns any tag off. |

Every player can use them; no operator rights needed. There are also two keybinds, **Toggle [REC] tag** and **Toggle [LIVE] tag**, under "On Air" in Controls. They're unbound by default, so they never clash with another mod's keys.

## Where the tag shows

- **Above the player's head**, after their name.
- **In chat**, after their name in everything they say, and in join, leave and death messages. Hovering over the tag in chat explains it.
- **In the tab list.**
- **A chat announcement** when someone turns a tag on or off ("[REC] Steve is now recording", "Steve stopped recording"). It can be switched off in the config.

The tag **stays on until the player turns it off**, through death, dimension changes, logging out and server restarts. Forgetting to turn it off only leaves a harmless false warning, while a tag that quietly dropped would leave people recorded without knowing. When a player joins with a tag still on, they get a reminder of how to turn it off.

## Server only, or both sides

- **On both server and clients** (as in the modpack): everything above.
- **On the server only:** clients without the mod can still join. They see the tag in chat and in the tab list, but not above heads, and have no keybinds.

## Config

`config/on_air-common.toml`, read on the server:

```toml
#Tell everyone in chat when a player turns their [REC] or [LIVE] tag on or off.
announce = true
```

## Notes

- The tag goes after any name change another mod makes (nicknames and the like), and keeps scoreboard team prefixes and colours.
- If a player's scoreboard team changes while their tag is on, the tab list keeps the old team look until the tag is toggled or the player respawns or rejoins.

## Building

`./gradlew build` (Java 21). The jar is in `build/libs/`. GitHub Actions builds every push to `main` and puts the jar on the `ci-output` branch.

## Licence

MIT. See `LICENSE`.
