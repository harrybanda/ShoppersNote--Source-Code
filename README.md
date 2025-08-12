# ShoppersNote (2014) — Archived

A tiny Android app I built right after high school (2014). It lets you keep a shopping list and find nearby stores by category using Google Maps/Places.

## What it does
- Create, rename, copy, and delete shopping lists
- Add, edit, check/uncheck, and clear checked items
- Sort modes (alphabetical/age/newest; integrated vs. move-checked)
- Map view of nearby places (shopping malls, supermarkets, etc.)

## Tech (historical)
- Android SDK: minSdk 8, targetSdk 19
- Android Support v4, AppCompat v7
- Google Play services (Maps V2, Places Web Service)
- Legacy Gradle/Eclipse-era project structure

## Build (legacy)
This is preserved for posterity and may not build on modern Android Studio without migration.
- Do not expect it to compile out-of-the-box.
- If you try: open in Android Studio, update Gradle plugin/AGP, and migrate dependencies.

## API keys
- Add your own key for `com.google.android.maps.v2.API_KEY` in `AndroidManifest.xml`.
- Replace the Places Web Service `key=` parameter in:
  - `src/com/shoppersnote/location/StoresMap.java`
  - `src/com/shoppersnote/location/PlaceDetailsActivity.java`

## Privacy
Uses device location for the map feature. No backend; data is local to the device.

## Status
Archived. No maintenance planned. Shared for memories/learning.

## License
MIT © 2014–2025 Harry Banda

![Screenshots](https://github.com/user-attachments/assets/3bc49a04-97bd-45eb-bd99-023c30360a02)
