# Security Notes

This is an educational Android application that stores account data locally. It is not a production authentication service.

## Implemented safeguards

- Passwords are stored as PBKDF2-HMAC-SHA256 hashes with per-password random salts.
- Existing version-1 plaintext passwords are migrated to hashes during the non-destructive SQLite database upgrade.
- Password hashes are not returned in `User` objects used by the UI.
- Favorites are scoped to the local account ID.
- User deletion cascades to the user's favorites.

## Before production use

- Perform an independent security review and test database migrations on backup copies.
- Add account recovery and appropriate rate limiting if remote authentication is introduced.
- Consider Android Keystore-backed encryption for sensitive local data where appropriate.
- Do not commit signing keys, local configuration, user databases, or credentials.
- Verify third-party asset licenses before redistribution.
