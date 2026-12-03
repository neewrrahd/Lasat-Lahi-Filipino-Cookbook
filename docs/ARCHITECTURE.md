# Application Architecture

Lasa't Lahi is a native Android application organized around AndroidX Fragments and the Navigation Component.

## Main layers

- **Presentation:** Java Fragments and XML layouts render onboarding, authentication, regional recipe lists, recipe details, cooking steps, favorites, and profile screens.
- **Recipe catalogue:** `RecipeDataProvider` supplies the bundled recipe catalogue and its local drawable resources.
- **Local persistence:** `DatabaseHelper` manages the SQLite users and favorites tables.
- **Session and onboarding state:** `SessionManager` uses Android `SharedPreferences` to retain the signed-in user, onboarding completion, rating, and dietary exclusions per account.
- **Image presentation:** Glide loads local drawable resources into recipe views.

## Data flow

```mermaid
flowchart TD
    A[Android Activity] --> B[Navigation Host]
    B --> C[Java Fragments]
    C --> D[RecipeDataProvider]
    C --> E[DatabaseHelper]
    C --> F[SessionManager]
    D --> G[Bundled Recipe Data and Drawables]
    E --> H[(SQLite: Users and Favorites)]
    F --> I[(SharedPreferences)]
```

## Local storage model

### Users

Stores the account ID, username, email, full name, and a salted PBKDF2-HMAC-SHA256 password hash. The database upgrade path migrates passwords from the original plaintext schema without dropping existing user records.

### Favorites

Stores a user ID and recipe name. The `(user_id, recipe_name)` pair is unique, so a user cannot create duplicate favorite entries. A foreign key deletes that user's favorites when the account is deleted.

### SharedPreferences

Stores the active session and per-user onboarding preferences. This data remains local to the Android installation and is not synchronized to a server.

## Important scope note

The dietary preference screen currently saves selected exclusions per account. The saved exclusions are not yet applied to filter the recipe catalogue. The application also has no remote API, cloud database, or cross-device synchronization in this version.
