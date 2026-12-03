# Lasa't Lahi — Digital Filipino Cookbook

Lasa't Lahi is a native Android cookbook application focused on showcasing Filipino dishes from **Luzon, Visayas, and Mindanao**. It includes **24 recipe entries** across the three island groups and presents regional recipes with descriptions, preparation times, ingredients, and cooking instructions.

> **Project status:** Academic Android application project. The repository contains the Android Studio source project. It has not been represented as a published Play Store application or a cloud-backed service.

## Features

- Account registration and login using a local SQLite database.
- Password storage using salted PBKDF2-HMAC-SHA256 hashes.
- Regional recipe browsing for Luzon, Visayas, and Mindanao.
- Recipe details, preparation times, ingredients, and cooking steps.
- Per-account favorites saved in SQLite and retained between app sessions.
- Dietary preference selection saved per account. The current source saves the selected exclusions but does not yet use them to filter the recipe catalogue.
- Local profile, app rating, logout, and account deletion screens.

## Technology stack

| Area | Technology |
|---|---|
| Language | Java |
| UI | Android XML layouts, Material Components |
| IDE | Android Studio |
| Local data | SQLite / SQLiteOpenHelper |
| Session and onboarding preferences | Android SharedPreferences |
| Navigation | AndroidX Navigation Component |
| Lists | RecyclerView |
| Image loading | Glide |
| Build system | Gradle Kotlin DSL |

## Project structure

```text
lasatlahi/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/example/lasatlahi/
│   │   │   │   ├── adapters/
│   │   │   │   ├── models/
│   │   │   │   ├── viewmodel/
│   │   │   │   ├── DatabaseHelper.java
│   │   │   │   ├── PasswordHasher.java
│   │   │   │   ├── RecipeDataProvider.java
│   │   │   │   └── ...
│   │   │   └── res/
│   │   ├── test/
│   │   └── androidTest/
│   └── build.gradle.kts
├── gradle/
│   ├── libs.versions.toml
│   └── wrapper/
├── build.gradle.kts
├── gradle.properties
├── gradlew
├── gradlew.bat
├── settings.gradle.kts
├── .gitignore
└── README.md
```

## Run the application

1. Install Android Studio.
2. Clone this repository.
3. Open the project root (the folder containing `settings.gradle.kts`) in Android Studio.
4. Allow Gradle to sync and download the declared dependencies.
5. Connect an Android device or create an emulator.
6. Run the `app` configuration.

The project currently declares **minSdk 30** and **compileSdk 36**. Use an Android SDK installation that includes the required compile SDK.

## Local data and security notes

- Account records are stored locally in the app's SQLite database; there is no remote authentication server or cloud account sync in this version.
- New passwords are hashed with PBKDF2-HMAC-SHA256 (120,000 iterations) and a unique random salt before storage.
- The database upgrade path converts legacy plaintext passwords to hashes without dropping existing user records.
- Favorites are stored per user in SQLite. Deleting an account also deletes that account's favorites through a foreign-key cascade.
- This is an educational local application, not a production identity system. A production release should add stronger account recovery, abuse protections, and a reviewed security architecture.

## Individual contribution

**Application implementation:** Dharrween Villasana

The project was completed as an academic group assignment. The Android application implementation—including project setup, Java application code, XML layouts, local database integration, navigation, and feature integration—was handled individually by the named developer, using AI-assisted development as part of the coding workflow.

## Known limitations / future improvements

- Dietary exclusions are saved per account, but they are not yet applied as recipe filters.
- The app uses local SQLite storage and does not synchronize accounts, favorites, or preferences between devices.
- Add verified source/attribution details for recipe photographs and other third-party assets before public redistribution.
- Add automated UI and database migration tests.
- Add screenshots of the running application to this README.

## Asset attribution

Recipe images and fonts are bundled in `app/src/main/res/`. Confirm that you have permission to redistribute each third-party asset and add the required attribution or license information before making the repository public.
