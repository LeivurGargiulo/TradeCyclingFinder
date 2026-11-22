# Trade Reroll Finder

Fabric mod for Minecraft 26.3 (Java 25). Automatically rerolls a merchant's
trades until a chosen enchantment + level shows up in one of the offers -
the same end goal as [LibrarianTradeFinder](https://github.com/Greeenman999/LibrarianTradeFinder),
but the reroll itself is driven by [Trade Cycling](https://github.com/henkelmax/trade-cycling)
instead of the lectern break/place trick.

## How it works

Trade Cycling adds a free, no-XP-cost way to regenerate an open merchant's
offers: it sends a `CycleTradesPacket` to the server, which calls
`villager.setOffers(null)` and regenerates the trade list (the same thing
its own in-GUI cycle button does, and what Easy Villagers used to do).

This mod is a thin client-side driver on top of that: while you have a
trade screen open, it repeatedly sends that same packet and checks the
returned offers for the enchanted book you asked for. No lectern breaking,
no axe durability loss, no villager teleporting - just the vanilla trade
GUI, rerolled as fast as the server allows.

**Trade Cycling is a hard dependency** - install both mods. Works for any
villager profession, not just librarians (whatever trade slot can hold the
enchanted book you're after).

## Usage

Open a trade with a villager that has the enchanted book trade you want
visible (even at a level/price you don't want yet), then:

```
/trf search <enchantment> [level] [maxPrice]
/trf stop
/trf status
```

- `/trf search minecraft:mending` - search for Mending at its max level, any price.
- `/trf search minecraft:efficiency 5` - search for Efficiency V specifically.
- `/trf search minecraft:unbreaking 3 32` - Unbreaking III, only consider trades under 32 emeralds (reserved for future price filtering).
- `/tradefinder`/`/traderollfinder` both alias to the same commands (`/trf` is the short form).

While searching, an action bar overlay shows the reroll count. On a match
you get a chat message, a level-up sound, and the search stops automatically
on the matching slot. If the trader has banked XP (so Trade Cycling can't
cycle it for free) or you close the trade screen, the search stops and
tells you why.

## Building

```
./gradlew build
```

Output jar lands in `build/libs/`. Requires Java 25 and network access on
first run (Loom needs to fetch Minecraft 26.3, Fabric API, and the Trade
Cycling jar from Modrinth's maven).

## Project layout

Single Fabric module (client environment only - no server-side code needed,
since Trade Cycling already provides the server logic):

- `TradeRerollFinderMod` - client mod entrypoint, registers commands and the tick loop.
- `RerollFinder` - the actual search/reroll/match state machine.
- `Commands` - `/trf search|stop|status` using Brigadier + `ResourceArgument` for enchantment lookup.
- `HudUtils` - small chat/action-bar helpers.
