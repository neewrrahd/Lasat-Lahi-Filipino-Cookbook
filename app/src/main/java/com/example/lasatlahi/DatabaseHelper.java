package com.example.lasatlahi;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.lasatlahi.models.User;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Local SQLite storage for Lasa't Lahi accounts and per-user recipe favorites.
 * Passwords are stored as salted PBKDF2-HMAC-SHA256 hashes, never as plaintext.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final int DATABASE_VERSION = 3;
    private static final String DATABASE_NAME = "LasatLahi.db";

    private static final String TABLE_USERS = "users";
    private static final String TABLE_FAVORITES = "favorites";

    private static final String COLUMN_ID = "id";
    private static final String COLUMN_USERNAME = "username";
    private static final String COLUMN_EMAIL = "email";
    private static final String COLUMN_PASSWORD = "password";
    private static final String COLUMN_FULL_NAME = "full_name";

    private static final String COLUMN_USER_ID = "user_id";
    private static final String COLUMN_RECIPE_NAME = "recipe_name";

    private static final String CREATE_TABLE_USERS =
            "CREATE TABLE " + TABLE_USERS + " ("
                    + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + COLUMN_USERNAME + " TEXT UNIQUE NOT NULL,"
                    + COLUMN_EMAIL + " TEXT UNIQUE NOT NULL,"
                    + COLUMN_PASSWORD + " TEXT NOT NULL,"
                    + COLUMN_FULL_NAME + " TEXT NOT NULL"
                    + ")";

    private static final String CREATE_TABLE_FAVORITES =
            "CREATE TABLE IF NOT EXISTS " + TABLE_FAVORITES + " ("
                    + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + COLUMN_USER_ID + " INTEGER NOT NULL,"
                    + COLUMN_RECIPE_NAME + " TEXT NOT NULL,"
                    + "UNIQUE(" + COLUMN_USER_ID + ", " + COLUMN_RECIPE_NAME + "),"
                    + "FOREIGN KEY(" + COLUMN_USER_ID + ") REFERENCES "
                    + TABLE_USERS + "(" + COLUMN_ID + ") ON DELETE CASCADE"
                    + ")";

    public DatabaseHelper(Context context) {
        super(context.getApplicationContext(), DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_USERS);
        db.execSQL(CREATE_TABLE_FAVORITES);
    }

    /**
     * Non-destructive upgrade path. Existing accounts are preserved.
     * Version 1 stored plaintext passwords; version 2 hashes them;
     * version 3 adds per-user favorites.
     */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            migrateLegacyPasswords(db);
        }
        if (oldVersion < 3) {
            db.execSQL(CREATE_TABLE_FAVORITES);
        }
    }

    private void migrateLegacyPasswords(SQLiteDatabase db) {
        List<ContentValues> updates = new ArrayList<>();
        List<String> userIds = new ArrayList<>();

        try (Cursor cursor = db.query(
                TABLE_USERS,
                new String[]{COLUMN_ID, COLUMN_PASSWORD},
                null, null, null, null, null)) {
            while (cursor.moveToNext()) {
                String storedPassword = cursor.getString(
                        cursor.getColumnIndexOrThrow(COLUMN_PASSWORD));
                if (storedPassword != null
                        && !PasswordHasher.isHashedPassword(storedPassword)) {
                    int userId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
                    ContentValues values = new ContentValues();
                    values.put(COLUMN_PASSWORD, PasswordHasher.hashPassword(storedPassword));
                    updates.add(values);
                    userIds.add(String.valueOf(userId));
                }
            }
        }

        for (int i = 0; i < updates.size(); i++) {
            db.update(TABLE_USERS, updates.get(i), COLUMN_ID + " = ?",
                    new String[]{userIds.get(i)});
        }
    }

    public boolean addUser(User user) {
        if (user == null || isBlank(user.getUsername()) || isBlank(user.getEmail())
                || user.getPassword() == null || isBlank(user.getFullName())) {
            return false;
        }

        SQLiteDatabase db = getWritableDatabase();
        try {
            ContentValues values = new ContentValues();
            values.put(COLUMN_USERNAME, user.getUsername());
            values.put(COLUMN_EMAIL, user.getEmail());
            values.put(COLUMN_PASSWORD, PasswordHasher.hashPassword(user.getPassword()));
            values.put(COLUMN_FULL_NAME, user.getFullName());
            return db.insert(TABLE_USERS, null, values) != -1;
        } finally {
            db.close();
        }
    }

    public boolean checkUserExists(String username, String email) {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.query(
                TABLE_USERS,
                new String[]{COLUMN_ID},
                COLUMN_USERNAME + " = ? OR " + COLUMN_EMAIL + " = ?",
                new String[]{username, email}, null, null, null)) {
            return cursor.moveToFirst();
        } finally {
            db.close();
        }
    }

    public User authenticateUser(String usernameOrEmail, String password) {
        if (isBlank(usernameOrEmail) || password == null) {
            return null;
        }

        SQLiteDatabase db = getWritableDatabase();
        try {
            int id;
            String username;
            String email;
            String storedPassword;
            String fullName;

            try (Cursor cursor = db.query(
                    TABLE_USERS,
                    new String[]{COLUMN_ID, COLUMN_USERNAME, COLUMN_EMAIL,
                            COLUMN_PASSWORD, COLUMN_FULL_NAME},
                    COLUMN_USERNAME + " = ? OR " + COLUMN_EMAIL + " = ?",
                    new String[]{usernameOrEmail, usernameOrEmail},
                    null, null, null, "1")) {

                if (!cursor.moveToFirst()) {
                    return null;
                }

                id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
                username = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USERNAME));
                email = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMAIL));
                storedPassword = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PASSWORD));
                fullName = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_FULL_NAME));
            }

            boolean authenticated;
            if (PasswordHasher.isHashedPassword(storedPassword)) {
                authenticated = PasswordHasher.verifyPassword(password, storedPassword);
            } else {
                authenticated = storedPassword != null && MessageDigest.isEqual(
                        password.getBytes(StandardCharsets.UTF_8),
                        storedPassword.getBytes(StandardCharsets.UTF_8));

                // Upgrade a legacy plaintext password immediately after successful login.
                if (authenticated) {
                    ContentValues upgrade = new ContentValues();
                    upgrade.put(COLUMN_PASSWORD, PasswordHasher.hashPassword(password));
                    db.update(TABLE_USERS, upgrade, COLUMN_ID + " = ?",
                            new String[]{String.valueOf(id)});
                }
            }

            if (!authenticated) {
                return null;
            }

            // Never return the password hash to UI/session code.
            return new User(id, username, email, null, fullName);
        } finally {
            db.close();
        }
    }

    public User getUserById(int id) {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.query(
                TABLE_USERS,
                new String[]{COLUMN_ID, COLUMN_USERNAME, COLUMN_EMAIL, COLUMN_FULL_NAME},
                COLUMN_ID + " = ?", new String[]{String.valueOf(id)},
                null, null, null)) {
            if (!cursor.moveToFirst()) return null;
            return new User(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USERNAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMAIL)),
                    null,
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_FULL_NAME))
            );
        } finally {
            db.close();
        }
    }

    public boolean updateUser(User user) {
        if (user == null || user.getId() <= 0) return false;

        SQLiteDatabase db = getWritableDatabase();
        try {
            ContentValues values = new ContentValues();
            values.put(COLUMN_USERNAME, user.getUsername());
            values.put(COLUMN_EMAIL, user.getEmail());
            values.put(COLUMN_FULL_NAME, user.getFullName());

            // A null/empty password means "leave the existing password unchanged".
            if (user.getPassword() != null && !user.getPassword().isEmpty()) {
                String passwordToStore = PasswordHasher.isHashedPassword(user.getPassword())
                        ? user.getPassword()
                        : PasswordHasher.hashPassword(user.getPassword());
                values.put(COLUMN_PASSWORD, passwordToStore);
            }

            return db.update(TABLE_USERS, values, COLUMN_ID + " = ?",
                    new String[]{String.valueOf(user.getId())}) > 0;
        } finally {
            db.close();
        }
    }

    public boolean deleteUser(int id) {
        if (id <= 0) return false;
        SQLiteDatabase db = getWritableDatabase();
        try {
            return db.delete(TABLE_USERS, COLUMN_ID + " = ?",
                    new String[]{String.valueOf(id)}) > 0;
        } finally {
            db.close();
        }
    }

    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.query(
                TABLE_USERS,
                new String[]{COLUMN_ID, COLUMN_USERNAME, COLUMN_EMAIL, COLUMN_FULL_NAME},
                null, null, null, null, COLUMN_USERNAME + " COLLATE NOCASE ASC")) {
            while (cursor.moveToNext()) {
                users.add(new User(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USERNAME)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMAIL)),
                        null,
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_FULL_NAME))
                ));
            }
        } finally {
            db.close();
        }
        return users;
    }

    public boolean addFavorite(int userId, String recipeName) {
        if (userId <= 0 || isBlank(recipeName)) return false;
        SQLiteDatabase db = getWritableDatabase();
        try {
            ContentValues values = new ContentValues();
            values.put(COLUMN_USER_ID, userId);
            values.put(COLUMN_RECIPE_NAME, recipeName);
            return db.insertWithOnConflict(
                    TABLE_FAVORITES, null, values, SQLiteDatabase.CONFLICT_IGNORE) != -1;
        } finally {
            db.close();
        }
    }

    public boolean removeFavorite(int userId, String recipeName) {
        if (userId <= 0 || isBlank(recipeName)) return false;
        SQLiteDatabase db = getWritableDatabase();
        try {
            return db.delete(TABLE_FAVORITES,
                    COLUMN_USER_ID + " = ? AND " + COLUMN_RECIPE_NAME + " = ?",
                    new String[]{String.valueOf(userId), recipeName}) > 0;
        } finally {
            db.close();
        }
    }

    public boolean isFavorite(int userId, String recipeName) {
        if (userId <= 0 || isBlank(recipeName)) return false;
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.query(
                TABLE_FAVORITES,
                new String[]{COLUMN_ID},
                COLUMN_USER_ID + " = ? AND " + COLUMN_RECIPE_NAME + " = ?",
                new String[]{String.valueOf(userId), recipeName},
                null, null, null, "1")) {
            return cursor.moveToFirst();
        } finally {
            db.close();
        }
    }

    public Set<String> getFavoriteRecipeNames(int userId) {
        Set<String> names = new HashSet<>();
        if (userId <= 0) return names;

        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.query(
                TABLE_FAVORITES,
                new String[]{COLUMN_RECIPE_NAME},
                COLUMN_USER_ID + " = ?",
                new String[]{String.valueOf(userId)},
                null, null, COLUMN_RECIPE_NAME + " COLLATE NOCASE ASC")) {
            while (cursor.moveToNext()) {
                names.add(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_RECIPE_NAME)));
            }
        } finally {
            db.close();
        }
        return names;
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
