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

Every player can use them; no operator rights needed.

**Pause menu button:** the pause menu has an **On Air** button in its top-left corner that shows your tag. Clicking it switches Off → [REC] → [LIVE] → Off. It sits in a corner, away from the menu's own buttons, so it doesn't collide with mods or scripts that rearrange them. It only appears on servers and singleplayer worlds that have On Air. In singleplayer the paused game runs the change when you go back to it.

**Keybinds:** **Toggle [REC] tag** and **Toggle [LIVE] tag**, under "On Air" in Controls. They're unbound by default, so they never clash with another mod's keys.

## Where the tag shows

- **Above the player's head**, after their name.
- **In chat**, after their name in everything they say, and in join, leave and death messages. Hovering over the tag in chat explains it.
- **In the tab list.**
- **A chat announcement** when someone turns a tag on or off ("[REC] Steve is now recording", "Steve stopped recording"). It can be switched off in the config.

The tag **stays on until the player turns it off**, through death, dimension changes, logging out and server restarts. Forgetting to turn it off only leaves a harmless false warning, while a tag that quietly dropped would leave people recorded without knowing. When a player joins with a tag still on, they get a reminder of how to turn it off.

## Server only, or both sides

- **On both server and clients** (as in the modpack): everything above.
- **On the server only:** clients without the mod can still join. They see the tag in chat and in the tab list, but not above heads, and have no keybinds or pause menu button (they can still type the commands).

## Config

`config/on_air-common.toml`, read on the server:

```toml
#Tell everyone in chat when a player turns their [REC] or [LIVE] tag on or off.
announce = true
```

`config/on_air-client.toml`, each player's own:

```toml
#Which corner of the pause menu the On Air button sits in, or HIDDEN for no button.
#It only shows on servers (and singleplayer worlds) that have On Air.
#Allowed Values: TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT, HIDDEN
pause_button = "TOP_LEFT"
```

## Notes

- The tag goes after any name change another mod makes (nicknames and the like), and keeps scoreboard team prefixes and colours.
- If a player's scoreboard team changes while their tag is on, the tab list keeps the old team look until the tag is toggled or the player respawns or rejoins.

## Building

`./gradlew build` (Java 21). The jar is in `build/libs/`. GitHub Actions builds every push to `main` and puts the jar on the `ci-output` branch.

## Licence

MIT. See `LICENSE`.
