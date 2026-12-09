# Boomarkt for Android

[![CI](https://github.com/mrdave3000/boomarkt-android/actions/workflows/ci.yml/badge.svg)](https://github.com/mrdave3000/boomarkt-android/actions/workflows/ci.yml)

Boomarkt is a location-based discovery app for local businesses. Users browse a live map of
nearby establishments by category (food, culture, shopping, sports, …) and open brand profiles
with their products, coupons and events. Coupons can be redeemed in-app with a store code.

Originally built in 2015–2016. In 2026 the project was brought up to a modern toolchain, given
an automated test suite, and reconnected to its backend,
[boomarkt-api](https://github.com/mrdave3000/boomarkt-api), which runs locally with Docker.

## Features

- **Map-first browsing.** Google Maps with category markers that reload as the camera moves.
- **Brand profiles.** Establishments, products, coupons and events for each brand.
- **Search.** Combined search across establishments, products, coupons and events.
- **Coupon redemption.** Email and store-code validation before redeeming a promotion.
- **Caching.** In-memory LRU caches for models and bitmaps, with Volley's disk cache for HTTP.

## Tech stack

| Area        | Choice                                                         |
|-------------|----------------------------------------------------------------|
| Language    | Java 17                                                        |
| Build       | Gradle 8.11, Android Gradle Plugin 8.7, version catalog        |
| SDK         | minSdk 21, target/compile SDK 34                               |
| UI          | AndroidX (Fragment, RecyclerView, CardView, ViewPager, Palette)|
| Networking  | Volley                                                         |
| Maps        | Google Play Services Maps and Fused Location Provider          |
| Testing     | JUnit 4, Robolectric, Google Truth, JaCoCo                     |
| CI          | GitHub Actions                                                 |

## Getting started

### Requirements

- JDK 17
- Android SDK with platform 34 (Android Studio installs this for you)

### Configuration

Secrets are never committed. Add them to `local.properties` in the project root (it's gitignored),
or set them as environment variables:

```properties
sdk.dir=/path/to/Android/sdk

# Google Maps SDK for Android key (the map and its markers are blank without it)
MAPS_API_KEY=your-maps-api-key

# Backend address (optional; debug defaults to the emulator's host, http://10.0.2.2:6262)
BOOMARKT_SERVER_URL=http://192.168.1.20:6262

# Release signing (optional: only needed for assembleRelease)
RELEASE_STORE_FILE=/path/to/release.keystore
RELEASE_STORE_PASSWORD=...
RELEASE_KEY_ALIAS=...
RELEASE_KEY_PASSWORD=...
```

### Build and run

The app needs the [boomarkt-api](https://github.com/mrdave3000/boomarkt-api) backend. It comes
with demo data, so you can run the whole stack locally:

```bash
# 1. Start the backend (in the boomarkt-api repo)
docker compose up --build

# 2. Build and install the app (in this repo)
./gradlew installDebug
```

Debug builds talk to `http://10.0.2.2:6262`, which is the emulator's address for your computer.
The demo businesses are in Quito, Ecuador, so set the emulator's location to La Floresta
(`adb emu geo fix -78.4891 -0.2105`) or open *Extended controls → Location*.

To use a physical phone, set `BOOMARKT_SERVER_URL=http://<your-computer's-LAN-IP>:6262` in
`local.properties`. Release builds use `BOOMARKT_SERVER_URL` too, and only allow HTTPS.

## Testing

```bash
./gradlew testDebugUnitTest                  # run the unit tests
./gradlew createDebugUnitTestCoverageReport  # tests + JaCoCo coverage report
./gradlew lintDebug                          # Android lint
```

Reports are written to `app/build/reports/tests/`, `app/build/reports/coverage/` and
`app/build/reports/lint-results-debug.html`.

The unit tests run on the JVM with Robolectric, so they need no emulator. They cover the app's
data layer:

| Test class          | What it covers                                                                 |
|---------------------|--------------------------------------------------------------------------------|
| `ToolsTest`         | API URL builders (lng/lat ordering) and email, store-code and free-text validators |
| `BrandTest`         | Brand profile parsing, child id lists, `updateSelf` merges                    |
| `EstablishmentTest` | Parsing with embedded or plain-id owners and partial payloads                 |
| `EventTest`         | ISO-8601 and legacy timestamp parsing, embedded locations                     |
| `ProductTest`       | Parsing and the free-item price fallback                                      |
| `CuponTest`         | Coupon parsing and partial payloads                                           |
| `SessionTest`       | Device id generation and persistence, intro flag, email                       |
| `CacheManagerTest`  | Cache-by-id behaviour, brand de-duplication, payloads without an `_id`         |

API responses are modelled as JSON fixtures in `app/src/test/resources/fixtures/`.

### Bugs found by the test suite

Writing the tests turned up these bugs in the original code. Each has a regression test.

- **Event dates were never parsed.** The format string used `mm` (minutes) instead of `MM` (month).
  It also expected a space-separated timestamp, while the API sends ISO-8601 (`2015-12-22T23:00:42Z`).
- **One missing field wiped out an establishment.** All fields were read in a single `try` block,
  so a venue without a website lost its name, phone and map coordinates.
- **Brand child lists were always `null`.** The `ArrayList` fields were never initialised, so
  establishment, product, coupon and event ids were silently dropped.
- **Products with no price showed "$ null".** A missing `price` skipped the `"0.00"` fallback,
  and the null check used `==` string comparison.
- **Records without an `_id` crashed the cache.** `LruCache.put` throws on a `null` key.
- **Search URLs weren't encoded.** A query with a space or an accent produced an invalid URL.
- **Numeric prices rendered as "3.5".** The API stores prices as numbers; they now always show
  two decimals.

### Bugs found by running the app

Running the modernized app on an Android 14 emulator against the local backend found these:

- **Crash on launch.** The map screens are platform `android.app.Fragment`s that embedded
  AndroidX `SupportMapFragment`s. Android 14 refuses the mix. They now use `MapFragment`
  through the screen's own child fragment manager.
- **No location on a fresh install.** With no cached GPS fix, the app searched around (0,0)
  and never asked again. It now requests a current location, and waits for the map to load
  before moving the camera.
- **Crash after loading markers.** The marker loop set its own list to `null` on the last item,
  then read it again.
- **One card per screen in list view.** Each card filled the whole screen height.

## Project structure

```
app/src/main/java/com/boomarkt/app/
├── App.java                 # Main activity: navigation, location, fragment stack
├── cacheManager.java        # Volley queue + LRU caches for models and bitmaps
├── Tools.java               # API endpoints and input validators
├── Json.java                # Null-safe JSON and timestamp helpers
├── Brand / Establishment / Product / Cupon / Event.java   # API models
├── Session.java             # SharedPreferences-backed device session
└── *Fragment / *Adapter     # UI screens and RecyclerView adapters
```
