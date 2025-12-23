package com.example.aquamentor;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.content.ContentValues;
import android.database.Cursor;
import android.util.Log;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String TAG = "DatabaseHelper";
    private static final String DATABASE_NAME = "AquaMentorDB";
    private static final int DATABASE_VERSION = 2;

    // Kullanıcı Tablosu
    public static final String TABLE_USER = "users";
    private static final String COL_ID = "id";
    private static final String COL_USERNAME = "username";
    private static final String COL_PASSWORD = "password";
    private static final String COL_EMAIL = "email";
    private static final String COL_WEIGHT = "weight";
    private static final String COL_HEIGHT = "height";
    private static final String COL_AGE = "age";
    private static final String COL_DAILY_TARGET = "daily_target";
    private static final String COL_ACTIVITY_LEVEL = "activity_level";
    private static final String COL_IS_REGISTERED = "is_registered";

    // Su Tüketimi Tablosu
    private static final String TABLE_WATER_LOG = "water_log";
    private static final String LOG_COL_DATE = "log_date";
    private static final String LOG_COL_AMOUNT = "amount_ml";

    private static final String CREATE_USER_TABLE = "CREATE TABLE " + TABLE_USER + " ("
            + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + COL_USERNAME + " TEXT UNIQUE,"
            + COL_PASSWORD + " TEXT,"
            + COL_EMAIL + " TEXT,"
            + COL_WEIGHT + " REAL,"
            + COL_HEIGHT + " INTEGER DEFAULT 0,"
            + COL_AGE + " INTEGER DEFAULT 0,"
            + COL_DAILY_TARGET + " INTEGER,"
            + COL_ACTIVITY_LEVEL + " TEXT,"
            + COL_IS_REGISTERED + " INTEGER DEFAULT 0"
            + ")";

    private static final String CREATE_WATER_LOG_TABLE = "CREATE TABLE " + TABLE_WATER_LOG + " ("
            + LOG_COL_DATE + " TEXT PRIMARY KEY,"
            + LOG_COL_AMOUNT + " INTEGER"
            + ")";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_USER_TABLE);
        db.execSQL(CREATE_WATER_LOG_TABLE);
        Log.d(TAG, "Veritabanı oluşturuldu.");

        ContentValues values = new ContentValues();
        values.put(COL_USERNAME, "default_user");
        values.put(COL_PASSWORD, "password123");
        values.put(COL_EMAIL, "default@mail.com");
        values.put(COL_WEIGHT, 0.0);
        values.put(COL_DAILY_TARGET, 0);
        values.put(COL_ACTIVITY_LEVEL, "Az");
        values.put(COL_IS_REGISTERED, 0);
        db.insert(TABLE_USER, null, values);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_WATER_LOG);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USER);
        onCreate(db);
    }

    // ⭐ YENİ EKLENDİ: Şifremi Unuttum için kırmızılığı bitiren metot
    public String getPasswordIfValid(String username, String emailPrefix) {
        SQLiteDatabase db = this.getReadableDatabase();
        String password = null;

        Cursor cursor = db.query(TABLE_USER,
                new String[]{COL_PASSWORD, COL_EMAIL},
                COL_USERNAME + " = ?",
                new String[]{username},
                null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            String fullEmail = cursor.getString(cursor.getColumnIndexOrThrow(COL_EMAIL));
            String storedPassword = cursor.getString(cursor.getColumnIndexOrThrow(COL_PASSWORD));

            // Güvenlik Kontrolü: E-posta girilen parça ile mi başlıyor?
            if (fullEmail.toLowerCase().startsWith(emailPrefix.toLowerCase())) {
                password = storedPassword;
            }
            cursor.close();
        }
        db.close();
        return password;
    }

    public boolean updateUserTarget(int yeniKilo) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        int yeniHedef = yeniKilo * 35;
        values.put(COL_WEIGHT, (double) yeniKilo);
        values.put(COL_DAILY_TARGET, yeniHedef);
        int result = db.update(TABLE_USER, values, COL_ID + " = 1", null);
        db.close();
        return result > 0;
    }

    public boolean updateFullBioProfile(int weight, int height, int age, String activity) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_WEIGHT, (double) weight);
        values.put(COL_HEIGHT, height);
        values.put(COL_AGE, age);
        values.put(COL_ACTIVITY_LEVEL, activity);
        values.put(COL_DAILY_TARGET, weight * 35);
        int result = db.update(TABLE_USER, values, COL_ID + " = 1", null);
        db.close();
        return result > 0;
    }

    public int getKullaniciKilosu() {
        SQLiteDatabase db = this.getReadableDatabase();
        int kilo = 0;
        Cursor cursor = db.query(TABLE_USER, new String[]{COL_WEIGHT}, COL_ID + " = 1", null, null, null, null);
        if (cursor != null && cursor.moveToFirst()) {
            kilo = (int) cursor.getDouble(cursor.getColumnIndexOrThrow(COL_WEIGHT));
            cursor.close();
        }
        db.close();
        return kilo;
    }

    public boolean saveUserRegistration(String username, String password, String email, double weight, int dailyTarget, String activityLevel) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_USERNAME, username);
        values.put(COL_PASSWORD, password);
        values.put(COL_EMAIL, email);
        values.put(COL_WEIGHT, weight);
        values.put(COL_DAILY_TARGET, dailyTarget);
        values.put(COL_ACTIVITY_LEVEL, activityLevel);
        values.put(COL_IS_REGISTERED, 1);
        long result = db.update(TABLE_USER, values, COL_ID + " = 1", null);
        db.close();
        return result != -1;
    }

    public int getActivityLevelMultiplier() {
        SQLiteDatabase db = this.getReadableDatabase();
        String activityLevel = "Az";
        int multiplier = 30;
        Cursor cursor = db.query(TABLE_USER, new String[]{COL_ACTIVITY_LEVEL}, COL_ID + " = 1", null, null, null, null);
        if (cursor != null && cursor.moveToFirst()) {
            activityLevel = cursor.getString(cursor.getColumnIndexOrThrow(COL_ACTIVITY_LEVEL));
            cursor.close();
        }
        db.close();
        if (activityLevel.equals("Orta")) multiplier = 35;
        else if (activityLevel.equals("Çok")) multiplier = 40;
        return multiplier;
    }

    public boolean checkUser(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USER, new String[]{COL_ID}, COL_USERNAME + "=? AND " + COL_PASSWORD + "=?", new String[]{username, password}, null, null, null);
        int count = cursor.getCount();
        cursor.close();
        db.close();
        return count > 0;
    }

    public boolean isUserRegistered() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USER, new String[]{COL_IS_REGISTERED}, COL_ID + " = 1", null, null, null, null);
        int isRegistered = 0;
        if (cursor != null && cursor.moveToFirst()) {
            isRegistered = cursor.getInt(cursor.getColumnIndexOrThrow(COL_IS_REGISTERED));
            cursor.close();
        }
        db.close();
        return isRegistered == 1;
    }

    public boolean logWaterConsumption(int amountML) {
        SQLiteDatabase db = this.getWritableDatabase();
        String date = getCurrentDate();
        ContentValues values = new ContentValues();
        values.put(LOG_COL_AMOUNT, amountML);
        long result = db.update(TABLE_WATER_LOG, values, LOG_COL_DATE + " = ?", new String[]{date});
        if (result == 0) {
            values.put(LOG_COL_DATE, date);
            result = db.insert(TABLE_WATER_LOG, null, values);
        }
        db.close();
        return result != -1;
    }

    public int getDailyConsumedWater() {
        SQLiteDatabase db = this.getReadableDatabase();
        String date = getCurrentDate();
        int consumed = 0;
        Cursor cursor = db.query(TABLE_WATER_LOG, new String[]{LOG_COL_AMOUNT}, LOG_COL_DATE + " = ?", new String[]{date}, null, null, null);
        if (cursor != null && cursor.moveToFirst()) {
            consumed = cursor.getInt(cursor.getColumnIndexOrThrow(LOG_COL_AMOUNT));
            cursor.close();
        }
        db.close();
        return consumed;
    }

    public int getDailyTarget() {
        SQLiteDatabase db = this.getReadableDatabase();
        int target = 2500;
        Cursor cursor = db.query(TABLE_USER, new String[]{COL_DAILY_TARGET}, COL_ID + " = 1", null, null, null, null);
        if (cursor != null && cursor.moveToFirst()) {
            target = cursor.getInt(cursor.getColumnIndexOrThrow(COL_DAILY_TARGET));
            cursor.close();
        }
        db.close();
        return target;
    }

    private String getCurrentDate() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
    }
}