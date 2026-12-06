# SiramIQ · Project 2

**TTTM2213 Mobile Application Programming — Project 2: Advanced Data, APIs & Sensor Integration**

ZHU LIYU · A206734 · Instructor: Dr Rimaniza

---

## What this is

SiramIQ is an irrigation ledger for smallholders. Project 1 could total a week of
watering but forgot everything when the process died, could not see the weather,
and kept every farm isolated. Project 2 turns the session record into a ledger
that survives a restart, knows what the sky will do, and can be read by the whole
village.

**SDG 6 — Clean Water and Sanitation.** Target 6.4 asks for a rise in water-use
efficiency, and agriculture is the largest freshwater user on earth.

## The four pillars

| Pillar | Where it lives | What it actually does |
|---|---|---|
| **Room** (local persistence) | `data/local/` | Watering entries, the weekly goal and the last known farm position survive process death and airplane mode |
| **Firebase Firestore** (cloud) | `data/remote/CommunityRepository.kt` | A shared `community_posts` collection: saved-water posts and leak reports, pushed to every phone in real time |
| **Retrofit + REST API** (internet) | `data/remote/WeatherApi.kt` | Four days of rainfall from [Open-Meteo](https://open-meteo.com) — free, no API key |
| **GPS sensor** (hardware) | `data/location/LocationProvider.kt` | The coordinates that the weather request needs and that a leak report carries |

The pillars are wired together, not demonstrated separately: GPS produces the
coordinates, Retrofit turns them into rainfall, the advice is computed from that
rainfall, and Firestore publishes it to the neighbours. Room is what lets any of
it still be there tomorrow.

## Screens (9)

1. **Sign in** — local demo credentials (`admin` / `123456`), no backend
2. **Home** — weekly total against the goal, three metrics, six navigation entries, live weather strip
3. **History** — every entry from Room, newest first
4. **Entry details** — reached by route argument carrying only the entry id; shows the GPS stamp
5. **Log watering** — plot, millilitres, note, optional location tag
6. **Weekly insights** — per-plot bars and a sentence generated from the data
7. **Weekly goal** — writes to Room, Home updates immediately
8. **Rain advisor** *(new)* — GPS → Open-Meteo → skip / half / irrigate verdict
9. **Community wall** *(new)* — Firestore real-time feed, post saved water or a leak

## Setup

```bash
git clone <this repo>
```

Open the folder in Android Studio (or run `./gradlew assembleDebug`). Requirements:
JDK 21, Android SDK with platform 37, an emulator or device on API 24+.

**Firebase is optional to build and required for the Community wall.** The
`google-services` plugin is only applied when `app/google-services.json` exists,
so the project compiles and the other three pillars work without it. To enable
the cloud pillar:

1. Create a Firebase project and add an Android app with the package name
   `com.a206734.siramiq`.
2. Enable **Firestore Database** (test mode is enough for marking).
3. Download `google-services.json` into **`app/`** (not the repository root).
4. Rebuild. No code change is needed.

Until then the Community screen shows a short note explaining what is missing
instead of crashing.

### Permissions

| Permission | Why |
|---|---|
| `INTERNET` | Open-Meteo request and Firestore |
| `ACCESS_FINE_LOCATION` / `ACCESS_COARSE_LOCATION` | The GPS stamp and the weather lookup |

Location is requested at runtime. If you deny it, the app still works: the form
saves without a stamp, and the weather screen falls back to the last position it
stored, then to a message.

## Tests

```bash
./gradlew test
```

Six unit tests cover `buildAdvice()` — the pure function that turns rainfall into a
skip / half / irrigate verdict. They run without a device or a network, so the
thresholds in the weather screen are pinned by assertions rather than by memory.

## Architecture

```
MainActivity
└── SiramIQApp (NavHost, 9 routes)
    └── SiramIQViewModel (AndroidViewModel)
        ├── SiramIQRepository ── Room DAO ── SQLite (siramiq_p2.db)
        ├── WeatherRepository ── Retrofit ── api.open-meteo.com
        ├── CommunityRepository ── Firestore (community_posts)
        └── LocationProvider ── FusedLocation → platform GPS → last known
```

Room is the single source of truth for personal data. The UI never keeps its own
copy of the list; it renders whatever the DAO's `Flow` last emitted. Writes go to
the database first and come back through the same flow, so the screen can never
disagree with the table.

## Tech stack

Kotlin 2.2 · Jetpack Compose (Material 3) · Navigation Compose · ViewModel +
State · Room 2.8 with KSP · Retrofit 2.11 + Gson · OkHttp logging · Firebase
Firestore (BOM 35) · Google Play services Location · Coroutines / Flow.

minSdk 24 · targetSdk 37 · compileSdk 37.

## Data

`irrigation_entries` — id, plotName, millilitres, note, loggedAt, createdAt,
latitude, longitude. The coordinates are nullable on purpose: "no location" is
not the same fact as "latitude 0".

`app_settings` — a single row holding the weekly goal and the last known farm
position.

Firestore `community_posts` — author, kind (`SAVED` / `LEAK`), millilitres,
message, latitude, longitude, createdAt.

## Credits

Rainfall data by [Open-Meteo](https://open-meteo.com) (CC BY 4.0), used without
an API key. Built for TTTM2213 Project 2; AI assistance (DeepSeek Harness) was
used for scaffolding, comments and review, and every design decision in
`DECISIONS.md` is mine.
