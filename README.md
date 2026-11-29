# Filobulus

Mining mod for Hypixel Skyblock. Fabric, Minecraft 26.3.

Work in progress.

# Disclaimer
I used AI when building this project, I know alot of people are really not fond of AI so if that's not your thing I just wanted to leave a disclaimer here.
I'm also not very proud of these tools but it does help me develop things so much faster. 

## Build

Needs JDK 25.

```
./gradlew build
```

If you just want the mod check the releases tab and that's it, you can do /filobulus to configure the mod settings and check the features.

## What it needs

The mod only reads what the game shows, so a few things have to be on:

- Minecraft chat set to Shown.
- The Hypixel scoreboard on the right.
- The Area widget in the tab list (`/widgets`).
- The Frozen Corpses widget in the tab list, set up with `/widgets` while in a mineshaft. The journal reads the corpses from it.
- Sack Notifications in the Skyblock settings (Personal, Chat Feedback). The profit tracker counts from the `[Sacks]` messages.
- The PRISTINE! and COMPACT! chat messages make the profit tracker update right away, without them it waits for the sack message.
- The chat message for a found mineshaft portal. It tells your own shafts from party shafts, and the vanguard warp cost depends on that.
- Optional: the pity widget and the Active Effects widget in the tab list, for the pity row and the cold potion warning.

If one of the first ones is missing the mod says so once in chat. That can be switched off in the settings (Setup hints).

## Thanks

spazmuz, for the help with some ideas. 

SoSeaL1, for the Glacite Tunnels Pickobulus waypoints that ship with the mod.
