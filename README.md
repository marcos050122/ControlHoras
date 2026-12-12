# Control de Horas

A simple Android app to log the days and hours you work and see your running total for each pay period (*quincena*: the 1st–15th and the 16th–end of the month).

Set your normal schedule once. Every workday counts automatically, so you only tap the days that were different: a shorter day, a Saturday you worked, or a day off. Everything is stored on the phone and works offline.

> The app's interface is in Spanish.

## Screenshots

| Month (*Mes*) | Edit a day | Register (*Registro*) |
|:---:|:---:|:---:|
| <img src="docs/screenshots/month.png" width="240" alt="Month view with running total, pay period cards and calendar"> | <img src="docs/screenshots/day.png" width="240" alt="Editing a day: worked day with clock-in and clock-out times, or day off"> | <img src="docs/screenshots/register.png" width="240" alt="Register: each day with its hours and running total"> |
| **Year** (*Año*) | **Settings** (*Ajustes*) | |
| <img src="docs/screenshots/year.png" width="240" alt="Year view with a tile per month"> | <img src="docs/screenshots/settings.png" width="240" alt="Settings: name, schedule, unpaid break, workdays and backup"> | |

*Screenshots use sample data.*

## Features

- **Running total.** The main number is the hours worked so far this month, with the projected month total and a progress bar.
- **Pay periods.** Separate cards for the 1st–15th and the 16th–end of the month, each with hours worked out of hours projected.
- **One-tap days.** Tap a day and choose *Día trabajado* (worked day: clock-in and clock-out prefilled from Settings, editable for that day) or *Día libre* (day off).
- **Calendar.** Green for the first pay period, coral for the second. Past days are solid; upcoming days are lighter until they happen. Custom hours appear under the day number.
- **Register** (*Registro*). Every day up to today, newest first, with its schedule, hours and the running total at the end of that day.
- **Year.** All 12 months as tiles: totals for past months, the running total for the current month, projections for the rest.
- **Hours and minutes.** Totals are shown as `H:MM`, summed in minutes so nothing gets lost to rounding.
- **Unpaid break.** Optional break minutes subtracted from every worked day.
- **Help.** An (i) button next to each value explains what it means.
- **Backup.** Export all data to a file and restore it on another phone.
- **Updates.** The app checks this repository for new releases. When one is available, a dot appears on the profile button; *Actualizaciones › Descargar e instalar* gets it. Updates install over the existing app and keep your data.

## Install

1. On your Android phone, open the [latest release](https://github.com/marcos050122/ControlHoras/releases/latest).
2. Download `ControlHoras-x.y.z.apk` and open it.
3. Allow installing apps from your browser if Android asks.

Requires Android 10 or newer.

## How it works

The app is a single HTML page (`app/src/main/assets/index.html`) running in an Android `WebView`. A small Java bridge (`MainActivity.java`) lets the page save backup files, share text, read the installed version, open the download for an update, and handle the back button. Data is kept in the WebView's local storage.

```
app/src/main/assets/index.html   The whole app: UI, calculations, storage
app/src/main/java/.../MainActivity.java   WebView host and Android bridge
.github/workflows/build-apk.yml   Builds and publishes releases
CHANGELOG.md                      Release notes (one section per version)
docs/screenshots/                 Images used in this README
```

## Releasing a new version

1. Make the change in `app/src/main/assets/index.html`.
2. Add a section at the top of `CHANGELOG.md`, for example `## 1.4.0`, with its notes. Add the same version to the `CHANGELOG` list inside `index.html`, which the app shows when it is offline.
3. Push to `main`.

The workflow reads the first version in `CHANGELOG.md`. If that release doesn't exist yet, it builds a signed APK and publishes it with the notes from that section. It also keeps the title and notes of every existing release in sync with `CHANGELOG.md`.

### Signing

Every release is signed with the same key, so each update installs over the previous one without losing data. The key is not in this repository:

- **GitHub:** repository secrets `KEYSTORE_BASE64` and `KEYSTORE_PASSWORD`.
- **Local builds:** `release.keystore` and `keystore.properties` in the project folder (both ignored by git).

Keep a backup of the keystore. If it is lost, future versions can't be installed over the existing app.

## Building locally

Open the project in Android Studio and choose *Build › Generate App Bundles or APKs › Generate APKs*. With `keystore.properties` present, local builds use the same release key.
