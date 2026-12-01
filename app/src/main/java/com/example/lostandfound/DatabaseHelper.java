package com.example.lostandfound;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "lost_and_found.db";
    private static final int DATABASE_VERSION = 4;

    public static final String TABLE_USERS = "users";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_USERNAME = "username";
    public static final String COLUMN_EMAIL = "email";
    public static final String COLUMN_PASSWORD = "password";

    public static final String TABLE_ITEMS = "items";
    public static final String COLUMN_ITEM_ID = "id";
    public static final String COLUMN_REPORT_ID = "report_id";
    public static final String COLUMN_ITEM_NAME = "item_name";
    public static final String COLUMN_STATUS = "status";
    public static final String COLUMN_DATE = "date";
    public static final String COLUMN_ITEM_TYPE = "item_type";

    private static final String TABLE_USERS_CREATE =
            "CREATE TABLE " + TABLE_USERS + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_USERNAME + " TEXT, " +
                    COLUMN_EMAIL + " TEXT UNIQUE, " +
                    COLUMN_PASSWORD + " TEXT)";

    private static final String TABLE_ITEMS_CREATE =
            "CREATE TABLE " + TABLE_ITEMS + " (" +
                    COLUMN_ITEM_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_REPORT_ID + " TEXT, " +
                    COLUMN_ITEM_NAME + " TEXT, " +
                    COLUMN_STATUS + " TEXT, " +
                    COLUMN_DATE + " TEXT, " +
                    COLUMN_ITEM_TYPE + " TEXT)";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(TABLE_USERS_CREATE);
        db.execSQL(TABLE_ITEMS_CREATE);

        // Insert default test account
        ContentValues userValues = new ContentValues();
        userValues.put(COLUMN_USERNAME, "User12345");
        userValues.put(COLUMN_EMAIL, "user@example.com");
        userValues.put(COLUMN_PASSWORD, "password123");
        db.insert(TABLE_USERS, null, userValues);

        insertSampleItemsIfNeeded(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ITEMS);
        onCreate(db);
    }

    public boolean registerUser(String username, String email, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USERNAME, username);
        values.put(COLUMN_EMAIL, email);
        values.put(COLUMN_PASSWORD, password);

        long result = db.insert(TABLE_USERS, null, values);
        db.close();
        return result != -1;
    }

    public boolean checkUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] columns = {COLUMN_ID};
        String selection = COLUMN_EMAIL + " = ? AND " + COLUMN_PASSWORD + " = ?";
        String[] selectionArgs = {email, password};

        Cursor cursor = db.query(TABLE_USERS, columns, selection, selectionArgs, null, null, null);
        int count = cursor.getCount();
        cursor.close();
        db.close();
        return count > 0;
    }

    public boolean checkEmailExist(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] columns = {COLUMN_ID};
        String selection = COLUMN_EMAIL + " = ?";
        String[] selectionArgs = {email};

        Cursor cursor = db.query(TABLE_USERS, columns, selection, selectionArgs, null, null, null);
        int count = cursor.getCount();
        cursor.close();
        db.close();
        return count > 0;
    }

    public void insertSampleItemsIfNeeded(SQLiteDatabase db) {
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_ITEMS, null);
        if (cursor != null && cursor.moveToFirst()) {
            int count = cursor.getInt(0);
            cursor.close();
            if (count == 0) {
                insertItem(db, "L000001", "Black leather wallet", "Lost", "September 11, 2026", "LOST");
                insertItem(db, "L000002", "iPhone 13 Pro", "Lost", "September 10, 2026", "LOST");
                insertItem(db, "F000001", "Campus Dorm Keys", "Found", "September 9, 2026", "FOUND");
                insertItem(db, "L000003", "Blue Hydro Flask", "Lost", "September 8, 2026", "LOST");
                insertItem(db, "F000002", "Calculus Textbook", "Found", "September 7, 2026", "FOUND");
            }
        }
    }

    private void insertItem(SQLiteDatabase db, String reportId, String itemName, String status, String date, String itemType) {
        ContentValues cv = new ContentValues();
        cv.put(COLUMN_REPORT_ID, reportId);
        cv.put(COLUMN_ITEM_NAME, itemName);
        cv.put(COLUMN_STATUS, status);
        cv.put(COLUMN_DATE, date);
        cv.put(COLUMN_ITEM_TYPE, itemType);
        db.insert(TABLE_ITEMS, null, cv);
    }

    public List<ItemModel> getItemsByType(String itemType) {
        List<ItemModel> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_ITEMS, null, COLUMN_ITEM_TYPE + " = ?", new String[]{itemType}, null, null, COLUMN_ITEM_ID + " DESC");
        if (cursor != null && cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ITEM_ID));
                String reportId = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_REPORT_ID));
                String itemName = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ITEM_NAME));
                String status = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_STATUS));
                String date = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE));
                list.add(new ItemModel(id, reportId, itemName, status, date, itemType));
            } while (cursor.moveToNext());
            cursor.close();
        }
        db.close();
        return list;
    }

    public void addItem(String reportId, String itemName, String status, String date, String itemType) {
        SQLiteDatabase db = this.getWritableDatabase();
        insertItem(db, reportId, itemName, status, date, itemType);
        db.close();
    }

    public void deleteItem(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_ITEMS, COLUMN_ITEM_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
    }
}
