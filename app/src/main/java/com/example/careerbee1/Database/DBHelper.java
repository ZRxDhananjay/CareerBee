package com.example.careerbee1.Database;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DBHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "CareerBee.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_PROFILE_IMAGE = "ProfileImage";
    private static final String COLUMN_USER_ID = "userId";
    private static final String COLUMN_IMAGE_URI = "imageUri";

    public DBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String createTable = "CREATE TABLE " + TABLE_PROFILE_IMAGE + " (" +
                COLUMN_USER_ID + " TEXT PRIMARY KEY, " +
                COLUMN_IMAGE_URI + " TEXT)";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PROFILE_IMAGE);
        onCreate(db);
    }


    public String getProfileImage(String userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String imageUri = null;

        Cursor cursor = db.rawQuery("SELECT " + COLUMN_IMAGE_URI +
                        " FROM " + TABLE_PROFILE_IMAGE +
                        " WHERE " + COLUMN_USER_ID + "=?",
                new String[]{userId});

        if (cursor != null && cursor.moveToFirst()) {
            imageUri = cursor.getString(0);
            cursor.close();
        }
        return imageUri;
    }
}
