package com.example.snack;

import android.content.Context;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

public class DBHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "snack_db";
    // 版本升级到8，触发数据库升级，无需卸载重装
    private static final int VERSION = 8;

    public static final String TABLE_USER = "user";
    public static final String TABLE_CACHE = "cache_snack";
    public static final String TABLE_FAVORITE = "favorite_snack";
    public static final String TABLE_HISTORY = "history_snack";
    public static final String TABLE_SEARCH_HISTORY = "search_history"; // 预留搜索历史表

    public static final String COL_VIEW_TIME = "view_time";
    public static final String COL_EXPIRE_TIME = "expire_time";
    private static final String TAG = "DBHelper";

    public DBHelper(Context context) {
        super(context, DB_NAME, null, VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // 逐表创建，单表异常不影响整体
        execSqlSafe(db, createUserTable());
        execSqlSafe(db, createCacheTable());
        execSqlSafe(db, createFavoriteTable());
        execSqlSafe(db, createHistoryTable());
        execSqlSafe(db, createSearchHistoryTable());

        // 创建索引，提升查询性能
        createAllIndexes(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        Log.i(TAG, "数据库升级：旧版本=" + oldVersion + "，新版本=" + newVersion);

        // 递进式升级：从低版本逐步升级，确保每个版本的变更都执行到
        if (oldVersion < 7) {
            // 版本6及以下：补全缓存表过期字段
            execSqlSafe(db, "ALTER TABLE " + TABLE_CACHE + " ADD COLUMN expire_time LONG DEFAULT 0");
            // 补全可能缺失的成分、建议字段
            execSqlSafe(db, "ALTER TABLE " + TABLE_CACHE + " ADD COLUMN component TEXT");
            execSqlSafe(db, "ALTER TABLE " + TABLE_CACHE + " ADD COLUMN suggest TEXT");
            // 补全收藏、历史表缺失字段
            execSqlSafe(db, "ALTER TABLE " + TABLE_FAVORITE + " ADD COLUMN carbs REAL DEFAULT 0");
            execSqlSafe(db, "ALTER TABLE " + TABLE_FAVORITE + " ADD COLUMN sodium REAL DEFAULT 0");
            execSqlSafe(db, "ALTER TABLE " + TABLE_HISTORY + " ADD COLUMN carbs REAL DEFAULT 0");
            execSqlSafe(db, "ALTER TABLE " + TABLE_HISTORY + " ADD COLUMN sodium REAL DEFAULT 0");
        }

        if (oldVersion < 8) {
            // 版本7升8：修复收藏表、历史表唯一约束 + 新建索引 + 补建搜索历史表
            upgradeFavoriteTableConstraint(db);
            upgradeHistoryTableConstraint(db);
            createAllIndexes(db);
            // 【关键修复】补建搜索历史表
            execSqlSafe(db, createSearchHistoryTable());
        }
    }

    // ===================== 建表语句 =====================
    private String createUserTable() {
        return "CREATE TABLE IF NOT EXISTS " + TABLE_USER + " ("
                + "uid INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "username TEXT UNIQUE,"
                + "password TEXT)";
    }

    private String createCacheTable() {
        return "CREATE TABLE IF NOT EXISTS " + TABLE_CACHE + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "user_id INTEGER DEFAULT 0,"
                + "name TEXT,"
                + "image TEXT,"
                + "calorie REAL DEFAULT 0,"
                + "sugar REAL DEFAULT 0,"
                + "fat REAL DEFAULT 0,"
                + "protein REAL DEFAULT 0,"
                + "carbs REAL DEFAULT 0,"
                + "sodium REAL DEFAULT 0,"
                + "star INTEGER DEFAULT 0,"
                + "objectId TEXT UNIQUE,"
                + "keyword TEXT,"
                + "component TEXT,"
                + "suggest TEXT,"
                + "expire_time LONG DEFAULT 0)";
    }

    private String createFavoriteTable() {
        return "CREATE TABLE IF NOT EXISTS " + TABLE_FAVORITE + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "user_id INTEGER NOT NULL,"
                + "name TEXT,"
                + "image TEXT,"
                + "calorie REAL DEFAULT 0,"
                + "sugar REAL DEFAULT 0,"
                + "fat REAL DEFAULT 0,"
                + "protein REAL DEFAULT 0,"
                + "carbs REAL DEFAULT 0,"
                + "sodium REAL DEFAULT 0,"
                + "star INTEGER DEFAULT 0,"
                + "objectId TEXT NOT NULL,"
                + "UNIQUE(user_id, objectId))"; // 联合唯一：同一用户同一款零食只能收藏一次
    }

    private String createHistoryTable() {
        return "CREATE TABLE IF NOT EXISTS " + TABLE_HISTORY + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "user_id INTEGER NOT NULL,"
                + "name TEXT,"
                + "image TEXT,"
                + "calorie REAL DEFAULT 0,"
                + "sugar REAL DEFAULT 0,"
                + "fat REAL DEFAULT 0,"
                + "protein REAL DEFAULT 0,"
                + "carbs REAL DEFAULT 0,"
                + "sodium REAL DEFAULT 0,"
                + "star INTEGER DEFAULT 0,"
                + "objectId TEXT NOT NULL,"
                + "view_time LONG DEFAULT 0,"
                + "UNIQUE(user_id, objectId))"; // 联合唯一：同一用户同一款零食只保留最新浏览记录
    }

    private String createSearchHistoryTable() {
        return "CREATE TABLE IF NOT EXISTS " + TABLE_SEARCH_HISTORY + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "user_id INTEGER NOT NULL,"
                + "keyword TEXT NOT NULL,"
                + "search_time LONG DEFAULT 0,"
                + "UNIQUE(user_id, keyword))";
    }

    // ===================== 索引创建 =====================
    private void createAllIndexes(SQLiteDatabase db) {
        // 缓存表：按objectId查询是高频操作
        execSqlSafe(db, "CREATE INDEX IF NOT EXISTS idx_cache_objectId ON " + TABLE_CACHE + "(objectId)");
        execSqlSafe(db, "CREATE INDEX IF NOT EXISTS idx_cache_expire ON " + TABLE_CACHE + "(expire_time)");

        // 收藏表：按用户+objectId查询
        execSqlSafe(db, "CREATE INDEX IF NOT EXISTS idx_fav_user ON " + TABLE_FAVORITE + "(user_id)");
        execSqlSafe(db, "CREATE INDEX IF NOT EXISTS idx_fav_obj ON " + TABLE_FAVORITE + "(objectId)");

        // 历史表：按用户查询+时间排序
        execSqlSafe(db, "CREATE INDEX IF NOT EXISTS idx_history_user ON " + TABLE_HISTORY + "(user_id)");
        execSqlSafe(db, "CREATE INDEX IF NOT EXISTS idx_history_time ON " + TABLE_HISTORY + "(view_time)");
    }

    // ===================== 升级辅助方法 =====================
    // 修复收藏表唯一约束：重建表并迁移数据
    private void upgradeFavoriteTableConstraint(SQLiteDatabase db) {
        try {
            String tempTable = "favorite_snack_temp";
            // 1. 新建临时表（带正确约束）
            db.execSQL("CREATE TABLE " + tempTable + " AS SELECT * FROM " + TABLE_FAVORITE + " WHERE 1=0");
            db.execSQL("DROP TABLE IF EXISTS " + tempTable);
            db.execSQL(createFavoriteTable().replace(TABLE_FAVORITE, tempTable));
            // 2. 迁移旧数据
            db.execSQL("INSERT OR IGNORE INTO " + tempTable + " SELECT * FROM " + TABLE_FAVORITE);
            // 3. 删除旧表，重命名临时表
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_FAVORITE);
            db.execSQL("ALTER TABLE " + tempTable + " RENAME TO " + TABLE_FAVORITE);
        } catch (Exception e) {
            Log.e(TAG, "收藏表升级失败", e);
        }
    }

    // 修复历史表唯一约束：重建表并迁移数据
    private void upgradeHistoryTableConstraint(SQLiteDatabase db) {
        try {
            String tempTable = "history_snack_temp";
            db.execSQL(createHistoryTable().replace(TABLE_HISTORY, tempTable));
            db.execSQL("INSERT OR IGNORE INTO " + tempTable + " SELECT * FROM " + TABLE_HISTORY);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_HISTORY);
            db.execSQL("ALTER TABLE " + tempTable + " RENAME TO " + TABLE_HISTORY);
        } catch (Exception e) {
            Log.e(TAG, "历史表升级失败", e);
        }
    }

    // 安全执行SQL，异常不崩溃
    private void execSqlSafe(SQLiteDatabase db, String sql) {
        try {
            db.execSQL(sql);
        } catch (SQLException e) {
            Log.e(TAG, "SQL执行失败：" + sql, e);
        }
    }

    // 清空缓存表（补全资源关闭）
    public void clearAllCacheTable() {
        SQLiteDatabase db = null;
        try {
            db = getWritableDatabase();
            db.delete(TABLE_CACHE, null, null);
        } catch (Exception e) {
            Log.e(TAG, "清空缓存失败", e);
        } finally {
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
    }
}