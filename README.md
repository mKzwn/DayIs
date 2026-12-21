# DayIs

**DayIs** is a native Android app built with **Kotlin**, **Jetpack Compose**, and **Material 3 Expressive** to discover National Days, National Months, Public Holidays, World Religious Celebrations, and Sponsored/Registered Days—complete with history, origins, and ways to celebrate.

## Features

- **Today**: Editorial daily overview with all observances for today (including all 12 December 21 observances), ongoing National Months carousel, and a 7-day upcoming preview.
- **Full History & Ways to Celebrate**: Tap any National Day or National Month to inspect **About**, **History & Origins** (founded year, founder/sponsor, observance type context), and **3 curated Ways to Celebrate**, plus one-tap **Save** and **Share**.
- **Calendar**: Interactive monthly grid with Saved, Public/Religious, and Multiple-Day indicators, daily observances list, custom day creation, and the displayed month's **National Months** listed cleanly at the bottom.
- **Explore & Filtered Search**: Simplified search bar with an embedded filter button opening a Material 3 filter sheet (**Show**: National Days / National Months, **Observance Type**, **View**: All / Next 30 Days / Saved, and **Topic**).
- **Rich Offline Catalog**:
  - **478 National Days** covering all 366 days of the year (including leap day), floating Nth-weekday holidays, movable lunar/Easter religious dates (2026–2030), sponsored/registered days, and observances synced with `nationaldaycalendar.com`.
  - **51 National Months** spanning January through December.
- **Settings**:
  - **Light, Dark & System** theme selector + Android 12+ **Material You Dynamic Color** toggle.
  - **GitHub Releases Update Checker**: Enter `mKzwn/DayIs` (or any fork `owner/repo`) to check the latest GitHub Release for newer versions and download the APK.
  - **Daily Morning Reminders** powered by `WorkManager`.

## Building from Source

```bash
./gradlew testDebugUnitTest assembleRelease
```

The signed release APK is output to `app/build/outputs/apk/release/app-release.apk`.

## Installing on Android

Download the latest **`DayIs.apk`** from the [GitHub Releases](https://github.com/mKzwn/DayIs/releases) page and open it on your Android device (Android 8.0+ / API 26+).
