# Publishing on Google Play

Everything the Play Console asks for, ready to copy. The app already meets the technical requirements: it targets Android 16 (API 36), ships as an Android App Bundle, uses no permissions, and doesn't update itself outside Google Play.

## 1. Files to upload

| What | File |
|---|---|
| App bundle | `ControlHoras-x.y.z.aab` from the [latest release](https://github.com/marcos050122/ControlHoras/releases/latest) |
| App icon (512 × 512) | `docs/play-store/icon-512.png` |
| Feature graphic (1024 × 500) | `docs/play-store/feature-graphic.png` |
| Phone screenshots, English | `docs/screenshots/en/*.png` (800 × 1600) |
| Phone screenshots, Spanish | `docs/screenshots/es/*.png` (800 × 1600) |
| Store text | `docs/play-store/listing-en.md`, `docs/play-store/listing-es.md` |
| Privacy policy URL | https://github.com/marcos050122/ControlHoras/blob/main/PRIVACY.md |

Use the `.aab`, not the `.apk`. The `.aab` is the Play build: no internet permission and no in-app updates. The `.apk` is the GitHub build.

## 2. Signing

When creating the app, choose **Play App Signing** (the default). The `.aab` is signed with this project's key, which Google then uses as the *upload key*. Keep `release.keystore` and its password backed up: every future upload must be signed with it.

## 3. App content answers

| Section | Answer |
|---|---|
| Privacy policy | URL above |
| Ads | No, the app has no ads |
| App access | All functionality is available without special access |
| Content rating | Questionnaire category *Utility / Productivity*; answer No to every content question → Everyone / PEGI 3 |
| Target audience | 18 and over |
| News app | No |
| Data safety | **No data collected, no data shared.** Data is not encrypted in transit because none is transmitted. Users can delete data in the app (*Backup › Delete all data*) |
| Government app | No |
| Financial features | None |
| Health | None |

## 4. Store settings

- **App name:** Control de Horas
- **Default language:** Spanish (es-419) or English (en-US); add the other as a translation
- **Category:** Productivity
- **Price:** Free

## 5. Testing track (required for new personal accounts)

Personal developer accounts created after November 13, 2023 must run a **closed test with at least 12 testers, opted in continuously for 14 days**, before they can apply for production. Upload the `.aab` to *Testing › Closed testing*, add testers by email, and keep the test running for 14 days. Accounts registered as an **organization** (a business) don't have this requirement.

## 6. Releasing updates on Play

1. Push the new version to `main` with its `CHANGELOG.md` section.
2. GitHub builds `ControlHoras-x.y.z.aab` (the version code goes up automatically).
3. Upload it in *Production › Create new release* and paste the notes from `CHANGELOG.md`.
