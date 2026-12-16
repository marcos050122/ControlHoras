# Control de Horas

A simple Android time card. Set your usual schedule once and every workday counts automatically; you only tap the days that were different. See your running total for each pay period (weekly, every two weeks, twice a month or monthly), day by day.

Available in **Spanish and English** (follows the phone's language). No account, no ads, no tracking: everything stays on the phone.

## Screenshots

| Month | Edit a day | Log | Year |
|:---:|:---:|:---:|:---:|
| <img src="docs/screenshots/en/1-month.png" width="200" alt="Month view with running total, pay period cards and calendar"> | <img src="docs/screenshots/en/2-day.png" width="200" alt="Editing a day: worked with clock-in and clock-out, or day off"> | <img src="docs/screenshots/en/3-log.png" width="200" alt="Log: each day with its hours and running total"> | <img src="docs/screenshots/en/4-year.png" width="200" alt="Year view with a tile per month"> |
| **Settings** | **Backup** | **Welcome** | **Dark mode** |
| <img src="docs/screenshots/en/5-settings.png" width="200" alt="Settings: language, name, schedule, break, workdays, week start, pay"> | <img src="docs/screenshots/en/6-backup.png" width="200" alt="Backup: save, send, restore from file or text, delete all data"> | <img src="docs/screenshots/en/7-welcome.png" width="200" alt="First-run setup"> | <img src="docs/screenshots/en/8-dark.png" width="200" alt="Month view in dark mode"> |

Spanish screenshots are in [`docs/screenshots/es`](docs/screenshots/es). All screenshots use sample data.

## Features

- **Running total.** The main number is the hours worked so far, with the projected total and a progress bar.
- **Pay periods.** Choose how often you are paid: every week, every two weeks (14 days, counted from a date you set), twice a month (*quincena*: the 1st–15th and the 16th–end) or every month. Each period shows hours worked out of hours projected; weeks and 14-day periods that cross into another month are counted whole.
- **One tap per day.** *Worked* (clock-in and clock-out prefilled, editable for that day) or *Day off*.
- **Calendar.** Green and coral alternate by pay period; upcoming days lighter, days off striped, custom hours under the date. Swipe to change months; *Back to today* returns to the current month.
- **Log.** Every day through today, most recent first, with its hours and the running total. Share the month report by any app.
- **Year.** All 12 months at a glance; tap one for details.
- **Hours and minutes.** Totals as `H:MM`, summed in minutes so nothing is lost to rounding.
- **Optional extras.** Unpaid break subtracted from each worked day; hourly pay with estimated earnings in any common currency.
- **Bilingual.** Spanish and English, automatic or chosen in Settings. Dates and times follow the language (e.g. `6:00 AM` vs `6:00`), and the week can start on any day.
- **Help everywhere.** An (i) next to each value explains it.
- **Backup.** Save a backup file to the phone, send it to another app, restore it from a file or pasted text, or delete all data.
- **Accessible and polished.** Edge-to-edge layout, dark mode, predictive back gesture, bundled fonts (works fully offline).

## Two builds

| Build | File | Where | Updates |
|---|---|---|---|
| **GitHub** | `ControlHoras-x.y.z.apk` | [Releases](https://github.com/marcos050122/ControlHoras/releases/latest) | In the app: *Profile › Updates* checks GitHub and downloads the new APK. Needs internet permission for that check only. |
| **Google Play** | `ControlHoras-x.y.z.aab` | Upload to the Play Console | Through Google Play only. No internet permission. |

Both come from the same code (`github` and `play` product flavors) and are signed with the same key.

## Install (GitHub build)

1. On your Android phone, open the [latest release](https://github.com/marcos050122/ControlHoras/releases/latest).
2. Download `ControlHoras-x.y.z.apk` and open it. Allow installing from your browser if Android asks.

Requires Android 10 or newer.

## Google Play

The app is ready for Google Play: it targets Android 16 (API 36), ships as an App Bundle, requests no permissions in the Play build, and collects no data. Store text, graphics, screenshots and the Play Console answers are in [`docs/PLAY_STORE.md`](docs/PLAY_STORE.md).

## Privacy

See [PRIVACY.md](PRIVACY.md). In short: all data stays on the device; nothing is collected or shared.

## How it works

The app is a single HTML page running in an Android `WebView`. A small Java bridge gives the page access to files, sharing, links, the app version and the back button.

```
app/src/main/assets/index.html                 The app: UI, translations, calculations, storage
app/src/main/assets/fonts/                     Inter and Inter Tight (SIL Open Font License)
app/src/main/java/com/ym/horas/MainActivity.java   WebView host and Android bridge
app/src/github/AndroidManifest.xml             Internet permission, GitHub build only
.github/workflows/build-apk.yml                Builds and publishes releases
CHANGELOG.md                                   Release notes, one section per version
PRIVACY.md                                     Privacy policy
docs/                                          Screenshots and Google Play material
```

## Releasing a new version

1. Make the change, mostly in `app/src/main/assets/index.html`. Add any new text to both the `es` and `en` sections of `STR`.
2. Add a section at the top of `CHANGELOG.md`, e.g. `## 1.5.0`, and the same version (in both languages) to the `CHANGELOG` list in `index.html`.
3. Push to `main`.

The workflow reads the first version in `CHANGELOG.md`. If that release doesn't exist yet, it builds the signed APK and AAB and publishes them with the notes from that section. It also keeps the title and notes of every existing release in sync with `CHANGELOG.md`. The version code is derived from the version number (`1.4.0` → `10400`).

### Signing

Every build is signed with the same key, so updates install over the previous version and keep the user's data. The key is not in this repository:

- **GitHub:** repository secrets `KEYSTORE_BASE64` and `KEYSTORE_PASSWORD`.
- **Local builds:** `release.keystore` and `keystore.properties` in the project folder (both ignored by git).

Keep a backup of the keystore and its password. Without them, new versions can't be installed over the existing app, and new uploads to Google Play can't be signed.

## Building locally

Open the project in Android Studio, pick the `githubDebug` or `playDebug` build variant, and run it. For release files: *Build › Generate App Bundles or APKs*.
