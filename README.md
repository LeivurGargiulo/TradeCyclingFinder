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
trade screen open, it repeatedly sends that same packet (with a 250ms
cooldown between attempts so it isn't hammering the server harder than a
human mashing a button would) and checks the returned offers for the
enchanted book you asked for. No lectern breaking, no axe durability loss,
no villager teleporting - just the vanilla trade GUI, rerolled as fast as
the server reasonably allows.

**Trade Cycling is a hard dependency** - install both mods. Works for any
villager profession, not just librarians (whatever trade slot can hold the
enchanted book you're after).

## Usage

Chat can't be opened at all while a merchant screen is up, so the main way
in is a small button added to the top-left of the trade window:

- Click it while idle to open the enchantment picker - scroll/click an
  enchantment, set the level and max price (in emeralds) you want, hit
  "Start search". The screen closes and the reroll loop starts.
- Click it again while searching to stop immediately (it turns red/"X").

While searching, an action bar overlay shows the reroll count. On a match
you get a chat message, a level-up sound, and the search stops automatically
on the matching slot. If the trader has banked XP (so Trade Cycling can't
cycle it for free) or you close the trade screen, the search stops and
tells you why.

Commands still work for setups where chat access matters less (e.g.
scripting over a command block, or just preferring typing):

```
/trf search <enchantment> [level] [maxPrice]
/trf stop
/trf status
```

`/tradefinder`/`/traderollfinder` both alias to the same commands (`/trf`
is the short form). Note these can't actually be typed while the trade
screen has focus - use the in-GUI button for that case.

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

- `TradeRerollFinderMod` - client mod entrypoint; registers commands, the
  tick loop, and injects `RerollButton` into every opened `MerchantScreen`.
- `RerollFinder` - the actual search/reroll/match state machine (now with
  a time-based 250ms cooldown between reroll packets).
- `Commands` - `/trf search|stop|status` using Brigadier + `ResourceArgument`
  for enchantment lookup.
- `HudUtils` - small chat/action-bar helpers.
- `mixin/AbstractContainerScreenAccessor` - exposes `leftPos`/`topPos` (both
  protected on vanilla `AbstractContainerScreen`) so `RerollButton` can
  position itself relative to the trade window, same trick Trade Cycling
  uses for its own cycle button.
- `gui/RerollButton` - the small in-trade-screen button; opens the picker
  or stops an active search.
- `gui/EnchantRerollScreen` - the enchantment/level/max-price picker,
  LibrarianTradeFinder-style but simplified to a single target at a time.
- `gui/EnchantmentSelectList` - scrollable, clickable list of every
  registered enchantment backing that screen.
