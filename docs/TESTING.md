# Manual Test Checklist

Run these checks on an Android emulator or physical Android device after Gradle sync and a successful build.

## Authentication

- [ ] Register with valid full name, username, email, and password.
- [ ] Confirm duplicate username or email is rejected.
- [ ] Sign in with the username and correct password.
- [ ] Sign in with the email and correct password.
- [ ] Confirm an incorrect password is rejected.
- [ ] Inspect the local SQLite `users` table in a development build and confirm the password column contains a PBKDF2 hash rather than the original password.
- [ ] Upgrade a copy of a version-1 database and confirm existing accounts remain available after migration.

## Recipe browsing

- [ ] Open each regional tab: Luzon, Visayas, and Mindanao.
- [ ] Confirm the expected recipe cards and images load.
- [ ] Open a recipe and verify its description, origin, preparation time, ingredients, and instructions.
- [ ] Open the cooking steps screen from a recipe detail page.

## Favorites persistence

- [ ] Mark a recipe as a favorite.
- [ ] Open the Favorites screen and confirm the recipe appears.
- [ ] Close and reopen the app, sign in with the same account, and confirm the favorite remains.
- [ ] Remove the favorite and confirm it disappears from the Favorites screen.
- [ ] Sign in with a different account and confirm favorites are isolated by account.
- [ ] Delete an account and verify its favorites are removed.

## Preferences and session

- [ ] Select dietary exclusions and finish onboarding.
- [ ] Reopen the preferences screen for the same account and confirm the selection is restored.
- [ ] Log out from the Home, Favorites, and Profile screens and confirm the app returns to Login.
- [ ] Confirm a logged-out user cannot see another account's favorites.

## Build and release checks

- [ ] Sync the project with the required Android SDK and Gradle version.
- [ ] Run unit tests.
- [ ] Build a debug APK.
- [ ] Test on at least one emulator or physical device.
- [ ] Add screenshots of the tested application to the repository.
- [ ] Verify redistribution rights and attribution for bundled recipe images and fonts before making the repository public.
