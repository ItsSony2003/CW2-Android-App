package com.example.androidcw2;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.widget.Toast;

import androidx.annotation.Nullable;

import java.util.ArrayList;

public class HikeDatabase extends SQLiteOpenHelper {
    private Context context;
    private static final String DATABASE_NAME = "HikeDatabase.db";
    private static final int DATABASE_VERSION = 1;

    // Hike Table
    private static final String TABLE_NAME = "Hike_list";
    private static final String COL_ID = "hike_id";
    private static final String COL_NAME = "hike_name";
    private static final String COL_LOCATION = "hike_location";
    private static final String COL_DATE = "hike_date";
    private static final String COL_PARKING = "hike_parking";
    private static final String COL_LENGTH = "hike_length";
    private static final String COL_DIFFICULTY = "hike_difficulty";
    private static final String COL_DESCRIPTION = "hike_description";
    private static final String COL_WEATHER = "hike_weather";
    private static final String COL_DURATION = "hike_duration";


    // Observation Table
    private static final String OBS_TABLE = "Observation_list";
    private static final String COL_OBS_ID = "observation_id";
    private static final String COL_OBS_HIKE_ID = "hike_id";       // FK to Hike_list
    private static final String COL_OBS_DATE = "observation_date";
    private static final String COL_OBS_COMMENT = "observation_comment";

    public HikeDatabase(@Nullable Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
        this.context = context;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String query = "CREATE TABLE " + TABLE_NAME +
                " (" + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_NAME + " TEXT, " +
                COL_LOCATION + " TEXT, " +
                COL_DATE + " TEXT, " +
                COL_PARKING + " TEXT, " +
                COL_LENGTH + " TEXT, " +
                COL_DIFFICULTY + " TEXT, " +
                COL_DESCRIPTION + " TEXT, " +
                COL_WEATHER + " TEXT, " +
                COL_DURATION + " TEXT);";
        db.execSQL(query);

        // observation table
        String obsQuery = "CREATE TABLE " + OBS_TABLE + " (" +
                COL_OBS_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_OBS_HIKE_ID + " INTEGER, " +
                COL_OBS_DATE + " TEXT, " +
                COL_OBS_COMMENT + " TEXT);";
        db.execSQL(obsQuery);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        db.execSQL("DROP TABLE IF EXISTS " + OBS_TABLE);
        onCreate(db);
    }

    public void addHike(String name, String location, String date, String parking, String length,
                        String difficulty, String description, String weather, String duration) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();

        contentValues.put(COL_NAME, name);
        contentValues.put(COL_LOCATION, location);
        contentValues.put(COL_DATE, date);
        contentValues.put(COL_PARKING, parking);
        contentValues.put(COL_LENGTH, length);
        contentValues.put(COL_DIFFICULTY, difficulty);
        contentValues.put(COL_DESCRIPTION, description);
        contentValues.put(COL_WEATHER, weather);
        contentValues.put(COL_DURATION, duration);

        long result = db.insert(TABLE_NAME, null, contentValues);
        if(result == -1){
            Toast.makeText(context, "FAILED!", Toast.LENGTH_SHORT).show();
        }else{
            Toast.makeText(context, "Add Hike Successfully!", Toast.LENGTH_SHORT).show();
        }
    }

    Cursor readAllHikeData(){
        String query = "SELECT * FROM " + TABLE_NAME;
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = null;
        if(db != null){
            cursor = db.rawQuery(query, null);
        }
        return cursor;
    }

    public Hike viewHikeById(int hikeId) {
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT * FROM " + TABLE_NAME +
                " WHERE " + COL_ID + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(hikeId)});

        Hike hike = null;

        if (cursor != null && cursor.moveToFirst()) {
            int id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID));
            String name = cursor.getString(cursor.getColumnIndexOrThrow(COL_NAME));
            String location = cursor.getString(cursor.getColumnIndexOrThrow(COL_LOCATION));
            String date = cursor.getString(cursor.getColumnIndexOrThrow(COL_DATE));
            String parking = cursor.getString(cursor.getColumnIndexOrThrow(COL_PARKING));
            String length = cursor.getString(cursor.getColumnIndexOrThrow(COL_LENGTH));
            String difficulty = cursor.getString(cursor.getColumnIndexOrThrow(COL_DIFFICULTY));
            String description = cursor.getString(cursor.getColumnIndexOrThrow(COL_DESCRIPTION));
            String weather = cursor.getString(cursor.getColumnIndexOrThrow(COL_WEATHER));
            String duration = cursor.getString(cursor.getColumnIndexOrThrow(COL_DURATION));

            hike = new Hike(
                    id, name, location, date,
                    parking, length, difficulty,
                    description, weather, duration
            );
        }

        if (cursor != null) cursor.close();
        return hike;
    }

    public boolean updateHike(int id,
                              String name,
                              String location,
                              String date,
                              String parking,
                              String length,
                              String difficulty,
                              String description,
                              String weather,
                              String duration) {

        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COL_NAME, name);
        values.put(COL_LOCATION, location);
        values.put(COL_DATE, date);
        values.put(COL_PARKING, parking);
        values.put(COL_LENGTH, length);
        values.put(COL_DIFFICULTY, difficulty);
        values.put(COL_DESCRIPTION, description);
        values.put(COL_WEATHER, weather);
        values.put(COL_DURATION, duration);

        int rows = db.update(
                TABLE_NAME,
                values,
                COL_ID + " = ?",
                new String[]{String.valueOf(id)}
        );

        return rows > 0;   // true = success, false = failed
    }

    public boolean deleteHike(int hikeId) {
        SQLiteDatabase db = this.getWritableDatabase();

        // Delete all observations linked to this hike
        db.delete(
                OBS_TABLE,
                COL_OBS_HIKE_ID + " = ?",
                new String[]{String.valueOf(hikeId)}
        );

        // Then delete the hike itself
        int rows = db.delete(
                TABLE_NAME,
                COL_ID + " = ?",
                new String[]{String.valueOf(hikeId)}
        );

        return rows > 0;     // true if the hike row was deleted
    }

    public boolean deleteAllHikesAndObservations() {
        SQLiteDatabase db = this.getWritableDatabase();

        // 1. Delete all observations first
        db.delete(OBS_TABLE, null, null);

        // 2. Delete all hikes
        int rows = db.delete(TABLE_NAME, null, null);

        // 3. Reset AUTOINCREMENT counters
        db.execSQL("DELETE FROM sqlite_sequence WHERE name='" + TABLE_NAME + "';");
        db.execSQL("DELETE FROM sqlite_sequence WHERE name='" + OBS_TABLE + "';");

        return rows > 0;
    }

    // -------------------------------------------------------
    // Get all observations for a specific hike
    public Cursor readObservationsForHike(int hikeId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + OBS_TABLE +
                " WHERE " + COL_OBS_HIKE_ID + " = ?" +
                " ORDER BY " + COL_OBS_ID + " DESC";
        return db.rawQuery(query, new String[]{String.valueOf(hikeId)});
    }

    // Add a new observation
    public boolean addObservation(int hikeId, String date, String comment) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_OBS_HIKE_ID, hikeId);
        values.put(COL_OBS_DATE, date);
        values.put(COL_OBS_COMMENT, comment);

        long result = db.insert(OBS_TABLE, null, values);
        return result != -1;
    }

    // Get single observation by id
    public Observation getObservationById(int obsId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + OBS_TABLE +
                " WHERE " + COL_OBS_ID + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(obsId)});

        Observation obs = null;
        if (cursor != null && cursor.moveToFirst()) {
            int id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_OBS_ID));
            int hikeId = cursor.getInt(cursor.getColumnIndexOrThrow(COL_OBS_HIKE_ID));
            String date = cursor.getString(cursor.getColumnIndexOrThrow(COL_OBS_DATE));
            String comment = cursor.getString(cursor.getColumnIndexOrThrow(COL_OBS_COMMENT));

            obs = new Observation(id, hikeId, date, comment);
        }
        if (cursor != null) cursor.close();
        return obs;
    }

    public boolean updateObservation(int obsId, String date, String comment) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_OBS_DATE, date);
        values.put(COL_OBS_COMMENT, comment);

        int rows = db.update(OBS_TABLE, values,
                COL_OBS_ID + " = ?",
                new String[]{String.valueOf(obsId)});
        return rows > 0;
    }

    public boolean deleteObservation(int obsId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(OBS_TABLE,
                COL_OBS_ID + " = ?",
                new String[]{String.valueOf(obsId)});
        return rows > 0;
    }

    // Search
    public Cursor searchHikesByName(String namePrefix) {
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT * FROM " + TABLE_NAME +
                " WHERE " + COL_NAME + " LIKE ?";

        // "first few letters" -> 'prefix%'
        String[] args = new String[]{ namePrefix + "%" };

        return db.rawQuery(query, args);
    }
}
