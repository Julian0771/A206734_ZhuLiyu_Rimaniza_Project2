# A206734_ZhuLiyu_Rimaniza_Project1 — SiramIQ

**TTTM2213 Mobile Application Programming · Project 1: Complete SDG Mobile Application**

| | |
|---|---|
| Student | ZHU LIYU (A206734) |
| SDG | **6 — Clean Water and Sanitation** |
| App | SiramIQ — irrigation water logging for smallholder plots |
| VSR video | https://youtu.be/Q5C9OvK5NdY (unlisted) |
| Problem statement | [docs/PROBLEM_STATEMENT.md](docs/PROBLEM_STATEMENT.md) |

## What the app does

A smallholder waters three or four plots by feel, so nobody knows how many litres went
where. SiramIQ turns every watering into a record and every record into feedback: log what
you used, see the weekly total against a goal, and see which plot is drinking the most.

## Six screens

| # | Route | Screen | Role |
|---|---|---|---|
| 1 | `home` | Home | weekly total vs goal, recent entries |
| 2 | `history` | History | every entry, newest first |
| 3 | `form` | Log watering | plot + millilitres + note |
| 4 | `detail/{entryId}` | Entry details | one entry, reached by route argument |
| 5 | `insights` | Weekly insights | per-plot totals, computed on the fly |
| 6 | `goal` | Weekly goal | change the target; Home follows immediately |

## How it is put together

- **Navigation Compose** with one `NavHost` and six destinations. Routes are an enum
  (`SiramIQRoute`), so a typo is a compile error. Only `detail/{entryId}` declares a
  `navArgument` — the screen takes an id and asks the ViewModel for the record.
- **One ViewModel** (`SiramIQViewModel`), created once at the top of the app and passed
  down. `entries` is a `mutableStateListOf`; the form draft and the weekly goal are
  `mutableStateOf`. Every screen reads that same instance, so adding an entry on the form
  updates Home, History and Insights without any extra plumbing.
- **Derived state, not duplicated state.** `perPlotTotals`, `weekTotalMl`, `goalPercent`
  are `val … get()` — computed from `entries` on every read, so a summary can never drift
  away from the records.
- **No Room, no cloud.** The brief rules them out, so an entry lives as long as the
  process. Persistence is a separate topic (Lab 5), not something this UI pretends to have.
- **Material 3** theme generated from the seed colour `#1B7F5A` (SDG 6 brand green).

## Build

```bash
# JDK 17+ and Android SDK 37
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Package `com.a206734.siramiq`, `minSdk 24`, `targetSdk 37`, Compose BOM 2026.02.01,
Navigation Compose 2.9.8, Lifecycle ViewModel Compose 2.9.4.

## What the demo proves

| Action in the app | Numbers to watch |
|---|---|
| Log 2500 ml on Plot A | Home: 135.50 L → 138.00 L, entries 3 → 4 |
| Change weekly goal 190 → 250 L | Home: 71 % → 54 % |
| Open an entry | `detail/entry-<timestamp>` in the addressable route |
| Delete an entry | History loses a row, Home total drops |
