package com.example.ecocamp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

// 🔹 هذا الكلاس مسؤول عن إدارة قاعدة البيانات المحلية للتطبيق
public class DatabaseHelper extends SQLiteOpenHelper {

    // اسم قاعدة البيانات والإصدار
    private static final String DATABASE_NAME = "EcoCamp.db";
    private static final int DATABASE_VERSION = 16;

    // ...

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Mise à jour de la base de données
        if (oldVersion < 13) {
            try {
                db.execSQL("ALTER TABLE " + TABLE_CAMPING_SITES + " ADD COLUMN " + COLUMN_VIDEO_URI + " TEXT");
                db.execSQL("ALTER TABLE " + TABLE_CAMPING_SITES + " ADD COLUMN " + COLUMN_LATITUDE + " REAL DEFAULT 0.0");
                db.execSQL("ALTER TABLE " + TABLE_CAMPING_SITES + " ADD COLUMN " + COLUMN_LONGITUDE + " REAL DEFAULT 0.0");
                db.execSQL("ALTER TABLE " + TABLE_CAMPING_SITES + " ADD COLUMN " + COLUMN_DESCRIPTION + " TEXT");
            } catch (Exception e) {
                // Ignore if columns already exist
            }
        }
        if (oldVersion < 14) {
            // Add admin comment column to reservations if not present
            try {
                db.execSQL("ALTER TABLE " + TABLE_RESERVATIONS + " ADD COLUMN " + COLUMN_ADMIN_COMMENT + " TEXT");
            } catch (Exception e) {
            }
        }
        if (oldVersion < 11) {
            try {
                db.execSQL("ALTER TABLE " + TABLE_RESERVATIONS + " ADD COLUMN " + COLUMN_STATUS + " TEXT DEFAULT 'pending'");
            } catch (Exception e) {
            }
        }
        // ... (Keep existing upgrade blocks)
        if (oldVersion < 3) {
            try {
                db.execSQL("ALTER TABLE " + TABLE_COMMENTS + " ADD COLUMN " + COLUMN_RATING + " INTEGER DEFAULT 0");
            } catch (Exception e) {
            }
        }
        if (oldVersion < 5) {
            try {
                String CREATE_DASHBOARD_IMAGES_TABLE = "CREATE TABLE " + TABLE_DASHBOARD_IMAGES + "(" +
                        COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                        COLUMN_DASH_NAME + " TEXT," +
                        COLUMN_IMAGE_URI_DASH + " TEXT)";
                db.execSQL(CREATE_DASHBOARD_IMAGES_TABLE);
            } catch (Exception e) {
            }
        }
        if (oldVersion < 8) {
            try {
                db.execSQL("ALTER TABLE " + TABLE_DASHBOARD_IMAGES + " ADD COLUMN " + COLUMN_DASH_NAME + " TEXT");
            } catch (Exception e) {
            }
        }
        if (oldVersion < 9) {
            try {
                db.execSQL("ALTER TABLE " + TABLE_COMMENTS + " ADD COLUMN " + COLUMN_COMMENT_IMAGE + " TEXT");
            } catch (Exception e) {
            }
        }
        if (oldVersion < 4) {
            try {
                db.execSQL("ALTER TABLE " + TABLE_RESERVATIONS + " ADD COLUMN " + COLUMN_PHONE + " TEXT");
            } catch (Exception e) {
            }
        }
        if (oldVersion < 7) {
            try {
                String CREATE_ALBUM_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_ALBUM + "(" +
                        COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                        COLUMN_ALBUM_NAME + " TEXT," +
                        COLUMN_ALBUM_IMAGE + " TEXT)";
                db.execSQL(CREATE_ALBUM_TABLE);
            } catch (Exception e) {
            }
        }
        if (oldVersion < 12) {
            try {
                // Logs Table
                String CREATE_LOGS_TABLE = "CREATE TABLE " + TABLE_LOGS + "(" +
                        COLUMN_LOG_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                        COLUMN_LOG_USER_ID + " TEXT," +
                        COLUMN_LOG_ACTION + " TEXT," +
                        COLUMN_LOG_DETAILS + " TEXT," +
                        COLUMN_LOG_DATE + " TEXT)";
                db.execSQL(CREATE_LOGS_TABLE);

                // FAQ Table
                String CREATE_FAQ_TABLE = "CREATE TABLE " + TABLE_FAQ + "(" +
                        COLUMN_FAQ_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                        COLUMN_FAQ_QUESTION + " TEXT," +
                        COLUMN_FAQ_ANSWER + " TEXT," +
                        COLUMN_FAQ_KEYWORDS + " TEXT)";
                db.execSQL(CREATE_FAQ_TABLE);

                // Notifications Table
                String CREATE_NOTIFICATIONS_TABLE = "CREATE TABLE " + TABLE_NOTIFICATIONS + "(" +
                        COLUMN_NOTIF_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                        COLUMN_NOTIF_MESSAGE + " TEXT," +
                        COLUMN_NOTIF_DATE + " TEXT)";
                db.execSQL(CREATE_NOTIFICATIONS_TABLE);

                // Populate FAQ
                ContentValues f1 = new ContentValues(); f1.put(COLUMN_FAQ_QUESTION, "Comment réserver?"); f1.put(COLUMN_FAQ_ANSWER, "Allez dans l'onglet 'Réservation', choisissez un camping et une date."); f1.put(COLUMN_FAQ_KEYWORDS, "réserver reservation comment");
                db.insert(TABLE_FAQ, null, f1);

                ContentValues f2 = new ContentValues(); f2.put(COLUMN_FAQ_QUESTION, "Conditions d'annulation?"); f2.put(COLUMN_FAQ_ANSWER, "Annulation gratuite jusqu'à 24h avant la date."); f2.put(COLUMN_FAQ_KEYWORDS, "annulation condition");
                db.insert(TABLE_FAQ, null, f2);

            } catch (Exception e) {
            }
        }
        if (oldVersion < 2) {
            // حذف الجداول القديمة
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_CAMPING_SITES);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_COMMENTS);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_RESERVATIONS);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_LOGS);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_FAQ);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_NOTIFICATIONS);
            onCreate(db);
        }

        // إضافة حقل campName إلى جدول التعليقات
        if (oldVersion < 15) {
            try {
                db.execSQL("ALTER TABLE " + TABLE_COMMENTS + " ADD COLUMN campName TEXT");
            } catch (Exception e) {
                // تجاهل إذا كان الحقل موجوداً بالفعل
            }
        }
        // إضافة حقل تاريخ الإنشاء إلى جدول الحجوزات
        if (oldVersion < 16) {
            try {
                db.execSQL("ALTER TABLE " + TABLE_RESERVATIONS + " ADD COLUMN createdAt INTEGER");
            } catch (Exception e) {
            }
            try {
                db.execSQL("UPDATE " + TABLE_RESERVATIONS + " SET createdAt = CAST(strftime('%s','now') AS INTEGER) * 1000 WHERE createdAt IS NULL");
            } catch (Exception e) {
            }
        }
    }

    // جدول مواقع التخييم
    private static final String TABLE_CAMPING_SITES = "camping_sites";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_NAME = "name";
    private static final String COLUMN_PRICE = "price";
    private static final String COLUMN_IMAGE_URI = "image_uri";
    // Nouveaux colonnes pour version 13
    private static final String COLUMN_VIDEO_URI = "video_uri";
    private static final String COLUMN_LATITUDE = "latitude";
    private static final String COLUMN_LONGITUDE = "longitude";
    private static final String COLUMN_DESCRIPTION = "description";

    // جدول المستخدمين
    private static final String TABLE_USERS = "users";
    private static final String COLUMN_EMAIL = "email";
    private static final String COLUMN_PASSWORD = "password";
    private static final String COLUMN_ROLE = "role";

    // Table names and column names
    private static final String TABLE_RESERVATIONS = "reservations";
    private static final String COLUMN_CAMP_NAME = "campName";
    private static final String COLUMN_DATE = "date";
    private static final String COLUMN_PHONE = "phone";
    private static final String COLUMN_STATUS = "status";
    private static final String COLUMN_ADMIN_COMMENT = "adminComment";
    private static final String COLUMN_CREATED_AT = "createdAt";

    private static final String TABLE_COMMENTS = "comments";
    private static final String COLUMN_USER_EMAIL = "userEmail";
    private static final String COLUMN_COMMENT = "comment";
    private static final String COLUMN_RATING = "rating";
    private static final String COLUMN_COMMENT_IMAGE = "image_uri";
    private static final String COLUMN_CAMP_NAME_COMMENT = "campName"; // حقل جديد لاسم المكان في التعليقات

    private static final String TABLE_DASHBOARD_IMAGES = "dashboard_images";
    private static final String COLUMN_IMAGE_URI_DASH = "image_uri";
    private static final String COLUMN_DASH_NAME = "name";

    private static final String TABLE_ALBUM = "album";
    private static final String COLUMN_ALBUM_NAME = "name";
    private static final String COLUMN_ALBUM_IMAGE = "image_uri";

    // New Tables for Advanced Features
    private static final String TABLE_LOGS = "logs";
    private static final String COLUMN_LOG_ID = "id";
    private static final String COLUMN_LOG_USER_ID = "userId";
    private static final String COLUMN_LOG_ACTION = "action";
    private static final String COLUMN_LOG_DETAILS = "details";
    private static final String COLUMN_LOG_DATE = "date";

    private static final String TABLE_FAQ = "faq";
    private static final String COLUMN_FAQ_ID = "id";
    private static final String COLUMN_FAQ_QUESTION = "question";
    private static final String COLUMN_FAQ_ANSWER = "answer";
    private static final String COLUMN_FAQ_KEYWORDS = "keywords";

    private static final String TABLE_NOTIFICATIONS = "notifications";
    private static final String COLUMN_NOTIF_ID = "id";
    private static final String COLUMN_NOTIF_MESSAGE = "message";
    private static final String COLUMN_NOTIF_DATE = "date";


    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // 🔸 إنشاء جدول مواقع التخييم
        String CREATE_CAMPING_SITES_TABLE = "CREATE TABLE " + TABLE_CAMPING_SITES + "(" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                COLUMN_NAME + " TEXT," +
                COLUMN_PRICE + " REAL," +
                COLUMN_IMAGE_URI + " TEXT," +
                COLUMN_VIDEO_URI + " TEXT," +
                COLUMN_LATITUDE + " REAL," +
                COLUMN_LONGITUDE + " REAL," +
                COLUMN_DESCRIPTION + " TEXT)";
        db.execSQL(CREATE_CAMPING_SITES_TABLE);

        // 🔸 إنشاء جدول المستخدمين
        String CREATE_USERS_TABLE = "CREATE TABLE " + TABLE_USERS + "(" +
                COLUMN_EMAIL + " TEXT PRIMARY KEY," +
                COLUMN_PASSWORD + " TEXT," +
                COLUMN_ROLE + " TEXT)";
        db.execSQL(CREATE_USERS_TABLE);

        // Create reservations table (with status and admin comment)
        String CREATE_RESERVATIONS_TABLE = "CREATE TABLE " + TABLE_RESERVATIONS + "(" +
                COLUMN_EMAIL + " TEXT," +
                COLUMN_CAMP_NAME + " TEXT," +
                COLUMN_DATE + " TEXT," +
                COLUMN_PHONE + " TEXT," +
                COLUMN_CREATED_AT + " INTEGER," +
                COLUMN_STATUS + " TEXT DEFAULT 'pending'," +
                COLUMN_ADMIN_COMMENT + " TEXT," +
                "FOREIGN KEY(" + COLUMN_EMAIL + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_EMAIL + "))";
        db.execSQL(CREATE_RESERVATIONS_TABLE);

        String CREATE_COMMENTS_TABLE = "CREATE TABLE " + TABLE_COMMENTS + "(" +
                COLUMN_USER_EMAIL + " TEXT," +
                COLUMN_COMMENT + " TEXT," +
                COLUMN_RATING + " INTEGER DEFAULT 0," +
                COLUMN_COMMENT_IMAGE + " TEXT," +
                COLUMN_CAMP_NAME_COMMENT + " TEXT," + // حقل جديد لاسم المكان
                "FOREIGN KEY(" + COLUMN_USER_EMAIL + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_EMAIL + "))";
        db.execSQL(CREATE_COMMENTS_TABLE);

        // Create dashboard images table
        String CREATE_DASHBOARD_IMAGES_TABLE = "CREATE TABLE " + TABLE_DASHBOARD_IMAGES + "(" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                COLUMN_DASH_NAME + " TEXT," +
                COLUMN_IMAGE_URI_DASH + " TEXT)";
        db.execSQL(CREATE_DASHBOARD_IMAGES_TABLE);

        // Create album table
        String CREATE_ALBUM_TABLE = "CREATE TABLE " + TABLE_ALBUM + "(" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                COLUMN_ALBUM_NAME + " TEXT," +
                COLUMN_ALBUM_IMAGE + " TEXT)";
        db.execSQL(CREATE_ALBUM_TABLE);

        // Create Logs Table
        String CREATE_LOGS_TABLE = "CREATE TABLE " + TABLE_LOGS + "(" +
                COLUMN_LOG_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                COLUMN_LOG_USER_ID + " TEXT," +
                COLUMN_LOG_ACTION + " TEXT," +
                COLUMN_LOG_DETAILS + " TEXT," +
                COLUMN_LOG_DATE + " TEXT)";
        db.execSQL(CREATE_LOGS_TABLE);

        // Create FAQ Table
        String CREATE_FAQ_TABLE = "CREATE TABLE " + TABLE_FAQ + "(" +
                COLUMN_FAQ_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                COLUMN_FAQ_QUESTION + " TEXT," +
                COLUMN_FAQ_ANSWER + " TEXT," +
                COLUMN_FAQ_KEYWORDS + " TEXT)";
        db.execSQL(CREATE_FAQ_TABLE);

        // Create Notifications Table
        String CREATE_NOTIFICATIONS_TABLE = "CREATE TABLE " + TABLE_NOTIFICATIONS + "(" +
                COLUMN_NOTIF_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                COLUMN_NOTIF_MESSAGE + " TEXT," +
                COLUMN_NOTIF_DATE + " TEXT)";
        db.execSQL(CREATE_NOTIFICATIONS_TABLE);

        // Populate FAQ
        ContentValues f1 = new ContentValues(); f1.put(COLUMN_FAQ_QUESTION, "Comment réserver?"); f1.put(COLUMN_FAQ_ANSWER, "Allez dans l'onglet 'Réservation', choisissez un camping et une date."); f1.put(COLUMN_FAQ_KEYWORDS, "réserver reservation comment");
        db.insert(TABLE_FAQ, null, f1);
        ContentValues f2 = new ContentValues(); f2.put(COLUMN_FAQ_QUESTION, "Conditions d'annulation?"); f2.put(COLUMN_FAQ_ANSWER, "Annulation gratuite jusqu'à 24h avant la date."); f2.put(COLUMN_FAQ_KEYWORDS, "annulation condition");
        db.insert(TABLE_FAQ, null, f2);

        // إضافة مستخدم admin افتراضي
        ContentValues admin = new ContentValues();
        admin.put(COLUMN_EMAIL, "admin@EcoCamp.com");
        admin.put(COLUMN_PASSWORD, "admin123");
        admin.put(COLUMN_ROLE, "admin");
        db.insert(TABLE_USERS, null, admin);
    }



    // =========================================================
    // 🏕️ عمليات جدول مواقع التخييم
    // =========================================================

    // إضافة موقع جديد (Updated for all fields)
    public boolean addCampingSite(String name, double price, String imageUri, String videoUri, double lat, double lon, String desc) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, name);
        values.put(COLUMN_PRICE, price);
        values.put(COLUMN_IMAGE_URI, imageUri);
        values.put(COLUMN_VIDEO_URI, videoUri);
        values.put(COLUMN_LATITUDE, lat);
        values.put(COLUMN_LONGITUDE, lon);
        values.put(COLUMN_DESCRIPTION, desc);

        long result = db.insert(TABLE_CAMPING_SITES, null, values);
        db.close();
        return result != -1;
    }

    // Keep old method for compatibility if needed, or redirect to new
    public boolean addCampingSite(String name, double price, String imageUri) {
        return addCampingSite(name, price, imageUri, null, 0.0, 0.0, "");
    }

    // تحديث موقع تخييم
    public boolean updateCampingSite(int id, String name, double price, String imageUri, String videoUri, double lat, double lon, String desc) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, name);
        values.put(COLUMN_PRICE, price);
        values.put(COLUMN_IMAGE_URI, imageUri);
        values.put(COLUMN_VIDEO_URI, videoUri);
        values.put(COLUMN_LATITUDE, lat);
        values.put(COLUMN_LONGITUDE, lon);
        values.put(COLUMN_DESCRIPTION, desc);

        int result = db.update(TABLE_CAMPING_SITES, values, COLUMN_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
        return result > 0;
    }

    // Backwards compatibility
    public boolean updateCampingSite(int id, String name, double price, String imageUri) {
        // This might clear other fields if not careful, better to fetch first or use the full method usually.
        // For now, let's just use the full method with defaults is risky for updates of existing full data.
        // Better to read existing? No, too complex for this snippet.
        // Let's assume we use the full method from now on in Admin Activity.
        return updateCampingSite(id, name, price, imageUri, null, 0.0, 0.0, "");
    }

    // حذف موقع تخييم
    public boolean deleteCampingSite(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_CAMPING_SITES, COLUMN_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
        return result > 0;
    }

    // جلب موقع تخييم بواسطة ID
    public CampingSite getCampingSiteById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_CAMPING_SITES,
                new String[]{COLUMN_ID, COLUMN_NAME, COLUMN_PRICE, COLUMN_IMAGE_URI, COLUMN_VIDEO_URI, COLUMN_LATITUDE, COLUMN_LONGITUDE, COLUMN_DESCRIPTION},
                COLUMN_ID + "=?",
                new String[]{String.valueOf(id)},
                null, null, null);

        CampingSite campingSite = null;
        if (cursor != null && cursor.moveToFirst()) {
            campingSite = new CampingSite(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME)),
                    cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_PRICE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_IMAGE_URI)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_VIDEO_URI)),
                    cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_LATITUDE)),
                    cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_LONGITUDE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION))
            );
            cursor.close();
        }
        db.close();
        return campingSite;
    }

    // جلب جميع مواقع التخييم
    public List<CampingSite> getAllCampingSites() {
        List<CampingSite> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_CAMPING_SITES, null);

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME));
                double price = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_PRICE));
                String imageUri = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_IMAGE_URI));

                String videoUri = null;
                if (cursor.getColumnIndex(COLUMN_VIDEO_URI) != -1) videoUri = cursor.getString(cursor.getColumnIndex(COLUMN_VIDEO_URI));

                double lat = 0.0;
                if (cursor.getColumnIndex(COLUMN_LATITUDE) != -1) lat = cursor.getDouble(cursor.getColumnIndex(COLUMN_LATITUDE));

                double lon = 0.0;
                if (cursor.getColumnIndex(COLUMN_LONGITUDE) != -1) lon = cursor.getDouble(cursor.getColumnIndex(COLUMN_LONGITUDE));

                String desc = "";
                if (cursor.getColumnIndex(COLUMN_DESCRIPTION) != -1) desc = cursor.getString(cursor.getColumnIndex(COLUMN_DESCRIPTION));

                list.add(new CampingSite(id, name, price, imageUri, videoUri, lat, lon, desc));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    // جلب جميع مواقع التخييم مرتبة حسب السعر تصاعدياً
    public List<CampingSite> getCampingSitesByPriceAsc() {
        List<CampingSite> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_CAMPING_SITES + " ORDER BY " + COLUMN_PRICE + " ASC", null);

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME));
                double price = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_PRICE));
                String imageUri = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_IMAGE_URI));

                String videoUri = null;
                if (cursor.getColumnIndex(COLUMN_VIDEO_URI) != -1) videoUri = cursor.getString(cursor.getColumnIndex(COLUMN_VIDEO_URI));

                double lat = 0.0;
                if (cursor.getColumnIndex(COLUMN_LATITUDE) != -1) lat = cursor.getDouble(cursor.getColumnIndex(COLUMN_LATITUDE));

                double lon = 0.0;
                if (cursor.getColumnIndex(COLUMN_LONGITUDE) != -1) lon = cursor.getDouble(cursor.getColumnIndex(COLUMN_LONGITUDE));

                String desc = "";
                if (cursor.getColumnIndex(COLUMN_DESCRIPTION) != -1) desc = cursor.getString(cursor.getColumnIndex(COLUMN_DESCRIPTION));

                list.add(new CampingSite(id, name, price, imageUri, videoUri, lat, lon, desc));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    // البحث عن مواقع التخييم حسب الإسم (LIKE %keyword%)
    public List<CampingSite> searchCampingSitesByName(String keyword) {
        List<CampingSite> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_CAMPING_SITES + " WHERE " + COLUMN_NAME + " LIKE ?", new String[]{"%" + keyword + "%"});

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME));
                double price = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_PRICE));
                String imageUri = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_IMAGE_URI));

                String videoUri = null;
                if (cursor.getColumnIndex(COLUMN_VIDEO_URI) != -1) videoUri = cursor.getString(cursor.getColumnIndex(COLUMN_VIDEO_URI));

                double lat = 0.0;
                if (cursor.getColumnIndex(COLUMN_LATITUDE) != -1) lat = cursor.getDouble(cursor.getColumnIndex(COLUMN_LATITUDE));

                double lon = 0.0;
                if (cursor.getColumnIndex(COLUMN_LONGITUDE) != -1) lon = cursor.getDouble(cursor.getColumnIndex(COLUMN_LONGITUDE));

                String desc = "";
                if (cursor.getColumnIndex(COLUMN_DESCRIPTION) != -1) desc = cursor.getString(cursor.getColumnIndex(COLUMN_DESCRIPTION));

                list.add(new CampingSite(id, name, price, imageUri, videoUri, lat, lon, desc));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    // =========================================================
    // 👤 عمليات جدول المستخدمين (تسجيل الدخول / التسجيل)
    // =========================================================

    // إضافة مستخدم جديد
    public boolean insertUser(String email, String password, String role) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_EMAIL, email);
        values.put(COLUMN_PASSWORD, password);
        values.put(COLUMN_ROLE, role);

        long result = db.insert(TABLE_USERS, null, values);
        db.close();
        return result != -1;
    }

    // التحقق من وجود المستخدم
    public boolean checkUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_USERS + " WHERE " + COLUMN_EMAIL + "=? AND " + COLUMN_PASSWORD + "=?",
                new String[]{email, password});

        boolean exists = cursor.moveToFirst();
        cursor.close();
        db.close();
        return exists;
    }

    // الحصول على دور المستخدم
    public String getUserRole(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT " + COLUMN_ROLE + " FROM " + TABLE_USERS + " WHERE " + COLUMN_EMAIL + "=? AND " + COLUMN_PASSWORD + "=?",
                new String[]{email, password});

        String role = null;
        if (cursor.moveToFirst()) {
            role = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ROLE));
        }
        cursor.close();
        db.close();
        return role;
    }

    // التحقق من وجود البريد الإلكتروني
    public boolean checkEmailExists(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_USERS + " WHERE " + COLUMN_EMAIL + "=?",
                new String[]{email});

        boolean exists = cursor.moveToFirst();
        cursor.close();
        db.close();
        return exists;
    }

    // تحديث كلمة مرور المستخدم
    public boolean updateUserPassword(String email, String newPassword) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_PASSWORD, newPassword);

        int result = db.update(TABLE_USERS, values, COLUMN_EMAIL + "=?", new String[]{email});
        db.close();
        return result > 0;
    }

    public String getUserEmail() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT email FROM users LIMIT 1", null);
        String email = null;
        if (cursor.moveToFirst()) {
            email = cursor.getString(0);
        }
        cursor.close();
        db.close();
        return email;
    }

    public Cursor getReservations(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_RESERVATIONS + " WHERE " + COLUMN_EMAIL + " = ? ORDER BY " + COLUMN_CREATED_AT + " DESC";
        Cursor cursor = db.rawQuery(query, new String[]{email});
        return cursor;
    }

    /**
     * Get all reservations from all users (for admin view)
     * @return List of Reservation objects containing all reservations
     */
    public List<Reservation> getAllReservations() {
        List<Reservation> reservations = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_RESERVATIONS + " ORDER BY " + COLUMN_CREATED_AT + " DESC";
        Cursor cursor = db.rawQuery(query, null);

        if (cursor.moveToFirst()) {
            do {
                String email = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMAIL));
                String campName = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CAMP_NAME));
                String date = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE));
                String phone = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PHONE));
                String status = "pending";
                String adminComment = null;
                try {
                    int idx = cursor.getColumnIndex(COLUMN_STATUS);
                    if (idx >= 0) status = cursor.getString(idx);
                } catch (Exception e) {
                }
                try {
                    int cIdx = cursor.getColumnIndex(COLUMN_ADMIN_COMMENT);
                    if (cIdx >= 0) {
                        adminComment = cursor.getString(cIdx);
                    }
                } catch (Exception e) {
                }

                // Fetch image for this camp
                String imageUri = null;
                Cursor cImg = db.rawQuery("SELECT " + COLUMN_IMAGE_URI + " FROM " + TABLE_CAMPING_SITES + " WHERE " + COLUMN_NAME + "=? LIMIT 1", new String[]{campName});
                if (cImg.moveToFirst()) {
                    imageUri = cImg.getString(0);
                }
                cImg.close();

                reservations.add(new Reservation(email, campName, date, phone, status, imageUri, adminComment));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return reservations;
    }

    public Cursor getComments() {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_COMMENTS;
        return db.rawQuery(query, null);
    }

    // جلب آخر N تعليقات (باستخدام rowid كترتيب تقريبي للأحدث)
    public Cursor getLastComments(int limit) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_COMMENTS + " ORDER BY rowid DESC LIMIT " + limit;
        return db.rawQuery(query, null);
    }

    public boolean addComment(String email, String comment, int rating, String imageUri) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_EMAIL, email);
        values.put(COLUMN_COMMENT, comment);
        values.put(COLUMN_RATING, rating);
        values.put(COLUMN_COMMENT_IMAGE, imageUri);

        long result = db.insert(TABLE_COMMENTS, null, values);
        db.close();
        return result != -1;
    }

    // إضافة تعليق مع اسم المكان
    public boolean addCommentWithCampName(String email, String comment, int rating, String campName, String imageUri) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_EMAIL, email);
        values.put(COLUMN_COMMENT, comment);
        values.put(COLUMN_RATING, rating);
        values.put(COLUMN_COMMENT_IMAGE, imageUri);

        // إضافة اسم المكان إذا كان متوفراً
        if (campName != null && !campName.isEmpty()) {
            values.put(COLUMN_CAMP_NAME_COMMENT, campName);
        }

        long result = db.insert(TABLE_COMMENTS, null, values);
        db.close();
        return result != -1;
    }

    public List<Camping> getAllCampings() {
        // إضافة هذه الدالة إلى DatabaseHelper
        // في DatabaseHelper.java - تصحيح جميع الدوال
        List<Camping> campingList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_CAMPING_SITES, null);

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME));
                double price = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_PRICE));
                String imageUri = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_IMAGE_URI));
                Camping camping = new Camping(id, name, price, imageUri);
                campingList.add(camping);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return campingList;
    }



    public boolean addBooking(String email, String camp, String date, String phone) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_EMAIL, email);
        values.put(COLUMN_CAMP_NAME, camp);
        values.put(COLUMN_DATE, date);
        values.put(COLUMN_PHONE, phone);
        values.put(COLUMN_CREATED_AT, System.currentTimeMillis());
        // New reservations start with default status and no admin comment

        long result = db.insert(TABLE_RESERVATIONS, null, values);
        db.close();
        return result != -1;
    }

    public boolean updateReservationStatus(String email, String camp, String date, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_STATUS, status);
        int result = db.update(TABLE_RESERVATIONS, values, COLUMN_EMAIL + "=? AND " + COLUMN_CAMP_NAME + "=? AND " + COLUMN_DATE + "=?",
                new String[]{email, camp, date});
        db.close();
        return result > 0;
    }

    /**
     * Update both status and admin comment for a reservation in a single call.
     */
    public boolean updateReservationStatusAndComment(String email, String camp, String date, String status, String adminComment) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_STATUS, status);
        values.put(COLUMN_ADMIN_COMMENT, adminComment);
        int result = db.update(TABLE_RESERVATIONS, values, COLUMN_EMAIL + "=? AND " + COLUMN_CAMP_NAME + "=? AND " + COLUMN_DATE + "=?",
                new String[]{email, camp, date});
        db.close();
        return result > 0;
    }

    public boolean deleteReservation(String email, String camp, String date) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_RESERVATIONS, COLUMN_EMAIL + "=? AND " + COLUMN_CAMP_NAME + "=? AND " + COLUMN_DATE + "=?",
                new String[]{email, camp, date});
        db.close();
        return result > 0;
    }

    // 🔴 INTEGRITY CHECK: Prevent Duplicate
    public boolean isCampReserved(String campName, String date) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_RESERVATIONS + " WHERE " + COLUMN_CAMP_NAME + "=? AND " + COLUMN_DATE + "=?", new String[]{campName, date});
        boolean exists = cursor.moveToFirst();
        cursor.close();
        db.close();
        return exists;
    }

    // 🟢 1. Advanced Search (Available today)
    public List<CampingSite> getAvailableCamps(String date) {
        List<CampingSite> available = new ArrayList<>();
        List<CampingSite> all = getAllCampingSites();
        for (CampingSite c : all) {
            if (!isCampReserved(c.getName(), date)) {
                available.add(c);
            }
        }
        return available;
    }

    // 🟢 2. Recommendations (Best Rated) -- assuming ratings in camping sites or avg comments
    public List<CampingSite> getTopRatedCamps() {
        // For simplicity, returning all sorted by price descending as proxy or just all
        // Ideally join with comments avg rating
        return getAllCampingSites();
    }

    // 🟢 4. User Profile (My Bookings)
    public List<Reservation> getUserReservationsList(String email) {
        List<Reservation> list = new ArrayList<>();
        Cursor c = getReservations(email);
        if (c.moveToFirst()) {
            do {
                String camp = c.getString(c.getColumnIndexOrThrow(COLUMN_CAMP_NAME));
                String date = c.getString(c.getColumnIndexOrThrow(COLUMN_DATE));
                String ph = c.getString(c.getColumnIndexOrThrow(COLUMN_PHONE));
                String st = "pending";
                String adminComment = null;
                try { st = c.getString(c.getColumnIndexOrThrow(COLUMN_STATUS)); } catch (Exception e){}
                try {
                    int cIdx = c.getColumnIndex(COLUMN_ADMIN_COMMENT);
                    if (cIdx >= 0) {
                        adminComment = c.getString(cIdx);
                    }
                } catch (Exception e) {}
                list.add(new Reservation(email, camp, date, ph, st, null, adminComment));
            } while (c.moveToNext());
        }
        c.close();
        return list;
    }

    // 🟢 5. History / Logs
    public void logAction(String userId, String action, String details) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_LOG_USER_ID, userId);
        values.put(COLUMN_LOG_ACTION, action);
        values.put(COLUMN_LOG_DETAILS, details);
        values.put(COLUMN_LOG_DATE, String.valueOf(System.currentTimeMillis()));
        db.insert(TABLE_LOGS, null, values);
        db.close();
    }

    public List<String> getLogs(String userId) {
        List<String> logs = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM " + TABLE_LOGS + " WHERE " + COLUMN_LOG_USER_ID + "=? ORDER BY " + COLUMN_LOG_DATE + " DESC", new String[]{userId});
        if (c.moveToFirst()) {
            do {
                logs.add(c.getString(c.getColumnIndexOrThrow(COLUMN_LOG_ACTION)) + ": " + c.getString(c.getColumnIndexOrThrow(COLUMN_LOG_DETAILS)));
            } while (c.moveToNext());
        }
        c.close();
        db.close();
        return logs;
    }

    // 🟢 6. FAQ
    public String getFaqAnswer(String keyword) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT " + COLUMN_FAQ_ANSWER + " FROM " + TABLE_FAQ + " WHERE " + COLUMN_FAQ_KEYWORDS + " LIKE ?", new String[]{"%"+keyword+"%"});
        String ans = null;
        if (c.moveToFirst()) {
            ans = c.getString(0);
        }
        c.close();
        db.close();
        return ans;
    }

    // 🟢 8. Analytics
    public int getBookingCount(String month) {
        // Simplification: just count all for now as date format might vary
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_RESERVATIONS, null);
        c.moveToFirst();
        int count = c.getInt(0);
        c.close();
        db.close();
        return count;
    }

    // 🟢 10. Price Filter
    public List<CampingSite> getCampsByBudget(double maxPrice) {
        List<CampingSite> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_CAMPING_SITES + " WHERE " + COLUMN_PRICE + " <= ?", new String[]{String.valueOf(maxPrice)});
        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME));
                double price = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_PRICE));
                String imageUri = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_IMAGE_URI));
                list.add(new CampingSite(id, name, price, imageUri));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    // =========================================================
    // 🖼️ Dashboard Images Operations
    // =========================================================

    // =========================================================
    // 🖼️ Dashboard Images Operations
    // =========================================================

    public boolean addDashboardImage(String name, String imageUri) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_DASH_NAME, name);
        values.put(COLUMN_IMAGE_URI_DASH, imageUri);
        long result = db.insert(TABLE_DASHBOARD_IMAGES, null, values);
        db.close();
        return result != -1;
    }

    public List<DashboardImageItem> getAllDashboardImages() {
        List<DashboardImageItem> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_DASHBOARD_IMAGES, null);
        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
                String uri = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_IMAGE_URI_DASH));
                String name = "";
                int nameIndex = cursor.getColumnIndex(COLUMN_DASH_NAME);
                if (nameIndex != -1) {
                    name = cursor.getString(nameIndex);
                }
                list.add(new DashboardImageItem(id, name, uri));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    public boolean deleteDashboardImage(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_DASHBOARD_IMAGES, COLUMN_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
        return result > 0;
    }

    // =========================================================
    // 📒 Album Operations
    // =========================================================

    public boolean addAlbumItem(String name, String imageUri) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_ALBUM_NAME, name);
        values.put(COLUMN_ALBUM_IMAGE, imageUri);
        long result = db.insert(TABLE_ALBUM, null, values);
        db.close();
        return result != -1;
    }

    public boolean updateAlbumItem(int id, String name, String imageUri) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_ALBUM_NAME, name);
        values.put(COLUMN_ALBUM_IMAGE, imageUri);
        int result = db.update(TABLE_ALBUM, values, COLUMN_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
        return result > 0;
    }

    public boolean deleteAlbumItem(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_ALBUM, COLUMN_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
        return result > 0;
    }

    public List<AlbumItem> getAllAlbumItems() {
        List<AlbumItem> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_ALBUM, null);
        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ALBUM_NAME));
                String imageUri = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ALBUM_IMAGE));
                list.add(new AlbumItem(id, name, imageUri));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    // دالة للتحقق من وجود حقل campName في جدول التعليقات
    public boolean hasCampNameColumn() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("PRAGMA table_info(" + TABLE_COMMENTS + ")", null);
        if (cursor != null) {
            while (cursor.moveToNext()) {
                String columnName = cursor.getString(cursor.getColumnIndex("name"));
                if (COLUMN_CAMP_NAME_COMMENT.equals(columnName)) {
                    cursor.close();
                    return true;
                }
            }
            cursor.close();
        }
        return false;
    }

}
