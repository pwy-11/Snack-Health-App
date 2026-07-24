package com.example.snack;

import static com.example.snack.DBHelper.TABLE_CACHE;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;
import java.util.ArrayList;
import java.util.List;

public class SnackDao {
    private final DBHelper dbHelper;
    private static final int MAX_CACHE_COUNT = 200;
    private static final long SEVEN_DAY_MS = 7 * 24 * 60 * 60 * 1000L;
    private static final String TAG = "SnackDao";

    public SnackDao(Context context) {
        dbHelper = new DBHelper(context);
    }

    // ========== 缓存模块 ==========
    public void addCache(Snack snack) {
        String snackName = snack.getName();
        String objectId = snack.getObjectId();
        if (snackName == null || snackName.trim().isEmpty() || objectId == null) {
            Log.e(TAG, "零食名称/objectId为空，放弃入库");
            return;
        }
        SQLiteDatabase db = null;
        try {
            db = dbHelper.getWritableDatabase();
            long now = System.currentTimeMillis();
            long expireTime = now + SEVEN_DAY_MS;

            ContentValues values = new ContentValues();
            values.put("user_id", 0);
            values.put("name", snackName);
            values.put("image", snack.getImage());
            values.put("calorie", snack.getCalorie());
            values.put("sugar", snack.getSugar());
            values.put("fat", snack.getFat());
            values.put("protein", snack.getProtein());
            values.put("carbs", snack.getCarbs());
            values.put("sodium", snack.getSodium());
            values.put("star", snack.getStar());
            values.put("objectId", objectId);
            values.put("keyword", snack.getKeyword());
            values.put("component", snack.getComponent());
            values.put("suggest", snack.getSuggest());
            values.put(DBHelper.COL_EXPIRE_TIME, expireTime);

            int update = db.update(TABLE_CACHE, values, "objectId=?", new String[]{objectId});
            if (update <= 0) {
                db.insert(TABLE_CACHE, null, values);
            }

            cleanOverMaxCache(db);
            cleanExpireCache(db, now);
        } catch (Exception e) {
            Log.e(TAG, "addCache异常", e);
        } finally {
            if (db != null && db.isOpen()) db.close();
        }
    }

    private void cleanExpireCache(SQLiteDatabase db, long now) {
        try {
            db.delete(TABLE_CACHE, DBHelper.COL_EXPIRE_TIME + "<?", new String[]{String.valueOf(now)});
        } catch (Exception e) {
            Log.e(TAG, "清理过期缓存异常", e);
        }
    }

    private void cleanOverMaxCache(SQLiteDatabase db) {
        Cursor cursor = null;
        try {
            cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_CACHE, null);
            int total = 0;
            if (cursor.moveToFirst()) total = cursor.getInt(0);
            if (total > MAX_CACHE_COUNT) {
                db.execSQL("DELETE FROM " + TABLE_CACHE + " WHERE id=(SELECT MIN(id) FROM " + TABLE_CACHE + ")");
            }
        } catch (Exception e) {
            Log.e(TAG, "清理超限缓存异常", e);
        } finally {
            if (cursor != null) cursor.close();
        }
    }

    public List<Snack> getCacheByKeyword(String keyword) {
        List<Snack> list = new ArrayList<>();
        long now = System.currentTimeMillis();
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = dbHelper.getReadableDatabase();
            String likeParam = "%" + keyword + "%";
            // 条件：名称匹配 或者 分类关键词匹配，同时不过期
            String sql = "SELECT * FROM " + TABLE_CACHE + " WHERE (name LIKE ? OR keyword LIKE ?) AND " + DBHelper.COL_EXPIRE_TIME + ">?";
            cursor = db.rawQuery(sql, new String[]{likeParam, likeParam, String.valueOf(now)});
            parseSnackCursor(cursor, list);
            for(Snack s : list){
                Log.d("缓存数据打印", "零食："+s.getName()+" | keyword："+s.getKeyword());
            }
        } catch (Exception e) {
            Log.e(TAG, "关键词查询缓存异常", e);
        } finally {
            if (cursor != null) cursor.close();
            if (db != null && db.isOpen()) db.close();
        }
        Log.d("分类筛选日志", "关键词["+keyword+"] 匹配到数量：" + list.size());
        return list;
    }

    public Snack getCacheByObjectId(String objId) {
        if(objId == null) return null;
        long now = System.currentTimeMillis();
        SQLiteDatabase db = null;
        Cursor cursor = null;
        Snack snack = null;
        try {
            db = dbHelper.getReadableDatabase();
            cursor = db.rawQuery("select * from " + TABLE_CACHE + " where objectId=? and " + DBHelper.COL_EXPIRE_TIME + ">?",
                    new String[]{objId, String.valueOf(now)});
            if(cursor.moveToFirst()){
                snack = cursorToSnack(cursor);
            }
        } catch (Exception e) {
            Log.e(TAG, "objectId查询缓存异常", e);
        } finally {
            if (cursor != null) cursor.close();
            if (db != null && db.isOpen()) db.close();
        }
        return snack;
    }

    private void parseSnackCursor(Cursor cursor, List<Snack> list) {
        while (cursor.moveToNext()) {
            Snack s = cursorToSnack(cursor);
            if(s.getName() != null && !s.getName().trim().isEmpty()){
                list.add(s);
            }
        }
    }

    // 核心优化：按列名取值，不再依赖索引顺序，表结构变更不崩溃
    private Snack cursorToSnack(Cursor cursor){
        Snack s = new Snack();
        try {
            int idIndex = cursor.getColumnIndex("id");
            int nameIndex = cursor.getColumnIndex("name");
            int imageIndex = cursor.getColumnIndex("image");
            int calorieIndex = cursor.getColumnIndex("calorie");
            int sugarIndex = cursor.getColumnIndex("sugar");
            int fatIndex = cursor.getColumnIndex("fat");
            int proteinIndex = cursor.getColumnIndex("protein");
            int carbsIndex = cursor.getColumnIndex("carbs");
            int sodiumIndex = cursor.getColumnIndex("sodium");
            int starIndex = cursor.getColumnIndex("star");
            int objectIdIndex = cursor.getColumnIndex("objectId");
            int keywordIndex = cursor.getColumnIndex("keyword");
            int componentIndex = cursor.getColumnIndex("component");
            int suggestIndex = cursor.getColumnIndex("suggest");

            if (idIndex >= 0) s.setId(cursor.getInt(idIndex));
            if (nameIndex >= 0) s.setName(cursor.getString(nameIndex));
            if (imageIndex >= 0) s.setImage(cursor.getString(imageIndex));
            if (calorieIndex >= 0) s.setCalorie(cursor.getFloat(calorieIndex));
            if (sugarIndex >= 0) s.setSugar(cursor.getFloat(sugarIndex));
            if (fatIndex >= 0) s.setFat(cursor.getFloat(fatIndex));
            if (proteinIndex >= 0) s.setProtein(cursor.getFloat(proteinIndex));
            if (carbsIndex >= 0) s.setCarbs(cursor.getFloat(carbsIndex));
            if (sodiumIndex >= 0) s.setSodium(cursor.getFloat(sodiumIndex));
            if (starIndex >= 0) s.setStar(cursor.getInt(starIndex));
            if (objectIdIndex >= 0) s.setObjectId(cursor.getString(objectIdIndex));
            if (keywordIndex >= 0) s.setKeyword(cursor.getString(keywordIndex));
            if (componentIndex >= 0) s.setComponent(cursor.getString(componentIndex));
            if (suggestIndex >= 0) s.setSuggest(cursor.getString(suggestIndex));
        } catch (Exception e) {
            Log.e(TAG, "游标解析异常", e);
        }
        return s;
    }

    // ========== 用户注册登录 ==========
    public long registerUser(String username, String pwd) {
        SQLiteDatabase db = null;
        long rowId = -1;
        try {
            db = dbHelper.getWritableDatabase();
            ContentValues cv = new ContentValues();
            cv.put("username", username);
            cv.put("password", pwd);
            rowId = db.insert(DBHelper.TABLE_USER, null, cv);
        } catch (Exception e) {
            Log.e(TAG, "注册异常", e);
        } finally {
            if (db != null && db.isOpen()) db.close();
        }
        return rowId;
    }

    public User loginUser(String username, String pwd) {
        SQLiteDatabase db = null;
        Cursor cursor = null;
        User user = null;
        try {
            db = dbHelper.getReadableDatabase();
            cursor = db.rawQuery("SELECT * FROM " + DBHelper.TABLE_USER + " WHERE username=? AND password=?",
                    new String[]{username, pwd});
            if (cursor.moveToFirst()) {
                user = new User();
                int uidIndex = cursor.getColumnIndex("uid");
                int nameIndex = cursor.getColumnIndex("username");
                int pwdIndex = cursor.getColumnIndex("password");
                if (uidIndex >= 0) user.setUid(cursor.getInt(uidIndex));
                if (nameIndex >= 0) user.setUsername(cursor.getString(nameIndex));
                if (pwdIndex >= 0) user.setPassword(cursor.getString(pwdIndex));
            }
        } catch (Exception e) {
            Log.e(TAG, "登录异常", e);
        } finally {
            if (cursor != null) cursor.close();
            if (db != null && db.isOpen()) db.close();
        }
        return user;
    }

    public boolean usernameExists(String name) {
        SQLiteDatabase db = null;
        Cursor cursor = null;
        boolean exist = false;
        try {
            db = dbHelper.getReadableDatabase();
            cursor = db.rawQuery("SELECT uid FROM " + DBHelper.TABLE_USER + " WHERE username=?", new String[]{name});
            exist = cursor.getCount() > 0;
        } catch (Exception e) {
            Log.e(TAG, "用户名查询异常", e);
        } finally {
            if (cursor != null) cursor.close();
            if (db != null && db.isOpen()) db.close();
        }
        return exist;
    }

    // ========== 收藏模块 ==========
    public void addFavorite(Snack snack, int userId) {
        SQLiteDatabase db = null;
        try {
            db = dbHelper.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put("user_id", userId);
            values.put("name", snack.getName());
            values.put("image", snack.getImage());
            values.put("calorie", snack.getCalorie());
            values.put("sugar", snack.getSugar());
            values.put("fat", snack.getFat());
            values.put("protein", snack.getProtein());
            values.put("carbs", snack.getCarbs());
            values.put("sodium", snack.getSodium());
            values.put("star", snack.getStar());
            values.put("objectId", snack.getObjectId());
            db.insert(DBHelper.TABLE_FAVORITE, null, values);
        } catch (Exception e) {
            Log.e(TAG, "添加收藏异常", e);
        } finally {
            if (db != null && db.isOpen()) db.close();
        }
    }

    public void deleteFavorite(String objectId, int userId) {
        SQLiteDatabase db = null;
        try {
            db = dbHelper.getWritableDatabase();
            db.delete(DBHelper.TABLE_FAVORITE, "objectId=? AND user_id=?", new String[]{objectId, String.valueOf(userId)});
        } catch (Exception e) {
            Log.e(TAG, "删除收藏异常", e);
        } finally {
            if (db != null && db.isOpen()) db.close();
        }
    }

    public boolean isFavorite(String objectId, int userId) {
        SQLiteDatabase db = null;
        Cursor cursor = null;
        boolean exist = false;
        try {
            db = dbHelper.getReadableDatabase();
            cursor = db.rawQuery("SELECT * FROM " + DBHelper.TABLE_FAVORITE + " WHERE objectId=? AND user_id=?",
                    new String[]{objectId, String.valueOf(userId)});
            exist = cursor.getCount() > 0;
        } catch (Exception e) {
            Log.e(TAG, "收藏状态查询异常", e);
        } finally {
            if (cursor != null) cursor.close();
            if (db != null && db.isOpen()) db.close();
        }
        return exist;
    }

    public List<Snack> getUserFavoriteList(int userId) {
        List<Snack> list = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = dbHelper.getReadableDatabase();
            cursor = db.rawQuery("SELECT * FROM " + DBHelper.TABLE_FAVORITE + " WHERE user_id=?", new String[]{String.valueOf(userId)});
            while (cursor.moveToNext()) {
                list.add(cursorToSnack(cursor));
            }
        } catch (Exception e) {
            Log.e(TAG, "收藏列表查询异常", e);
        } finally {
            if (cursor != null) cursor.close();
            if (db != null && db.isOpen()) db.close();
        }
        return list;
    }

    // ========== 浏览历史模块 ==========
    public void addHistory(Snack snack, int userId) {
        SQLiteDatabase db = null;
        try {
            db = dbHelper.getWritableDatabase();
            String objId = snack.getObjectId();
            long now = System.currentTimeMillis();

            int update = db.update(DBHelper.TABLE_HISTORY,
                    createHistoryValues(snack, now, userId),
                    "objectId=? AND user_id=?",
                    new String[]{objId, String.valueOf(userId)});
            if(update <= 0){
                db.insert(DBHelper.TABLE_HISTORY, null, createHistoryValues(snack, now, userId));
            }
        } catch (Exception e) {
            Log.e(TAG, "添加历史异常", e);
        } finally {
            if (db != null && db.isOpen()) db.close();
        }
    }

    private ContentValues createHistoryValues(Snack snack, long time, int userId){
        ContentValues values = new ContentValues();
        values.put("user_id", userId);
        values.put("name", snack.getName());
        values.put("image", snack.getImage());
        values.put("calorie", snack.getCalorie());
        values.put("sugar", snack.getSugar());
        values.put("fat", snack.getFat());
        values.put("protein", snack.getProtein());
        values.put("carbs", snack.getCarbs());
        values.put("sodium", snack.getSodium());
        values.put("star", snack.getStar());
        values.put("objectId", snack.getObjectId());
        values.put(DBHelper.COL_VIEW_TIME, time);
        return values;
    }

    public List<Snack> getUserHistoryList(int userId) {
        List<Snack> list = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = dbHelper.getReadableDatabase();
            cursor = db.rawQuery("SELECT * FROM " + DBHelper.TABLE_HISTORY + " WHERE user_id=? ORDER BY view_time DESC",
                    new String[]{String.valueOf(userId)});
            while (cursor.moveToNext()) {
                Snack s = cursorToSnack(cursor);
                int timeIndex = cursor.getColumnIndex(DBHelper.COL_VIEW_TIME);
                if (timeIndex >= 0) s.setBrowseTime(cursor.getLong(timeIndex));
                list.add(s);
            }
        } catch (Exception e) {
            Log.e(TAG, "历史列表查询异常", e);
        } finally {
            if (cursor != null) cursor.close();
            if (db != null && db.isOpen()) db.close();
        }
        return list;
    }

    public void clearUserHistory(int userId) {
        SQLiteDatabase db = null;
        try {
            db = dbHelper.getWritableDatabase();
            db.delete(DBHelper.TABLE_HISTORY, "user_id=?", new String[]{String.valueOf(userId)});
        } catch (Exception e) {
            Log.e(TAG, "清空历史异常", e);
        } finally {
            if (db != null && db.isOpen()) db.close();
        }
    }

    // 删除单条历史（兼容别名）
    public void deleteSingleHistory(String objectId, int userId){
        deleteHistoryByObjectId(objectId, userId);
    }

    public void deleteHistoryByObjectId(String objectId, int userId) {
        SQLiteDatabase db = null;
        try {
            db = dbHelper.getWritableDatabase();
            db.delete(DBHelper.TABLE_HISTORY, "objectId=? AND user_id=?", new String[]{objectId, String.valueOf(userId)});
        } catch (Exception e) {
            Log.e(TAG, "删除单条历史异常", e);
        } finally {
            if (db != null && db.isOpen()) db.close();
        }
    }

    // ========== 热度统计与离线推荐 ==========
    public int getTotalCollectCountByName(String snackName) {
        if(snackName == null || snackName.trim().isEmpty()) return 0;
        int count = 0;
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = dbHelper.getReadableDatabase();
            cursor = db.rawQuery("SELECT COUNT(*) FROM " + DBHelper.TABLE_FAVORITE + " WHERE name LIKE ?", new String[]{"%" + snackName + "%"});
            if (cursor.moveToFirst()) count = cursor.getInt(0);
        } catch (Exception e) {
            Log.e(TAG, "收藏数统计异常", e);
        } finally {
            if (cursor != null) cursor.close();
            if (db != null && db.isOpen()) db.close();
        }
        return count;
    }

    public int getTotalBrowseCountByName(String snackName) {
        if(snackName == null || snackName.trim().isEmpty()) return 0;
        int count = 0;
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = dbHelper.getReadableDatabase();
            cursor = db.rawQuery("SELECT COUNT(*) FROM " + DBHelper.TABLE_HISTORY + " WHERE name LIKE ?", new String[]{"%" + snackName + "%"});
            if (cursor.moveToFirst()) count = cursor.getInt(0);
        } catch (Exception e) {
            Log.e(TAG, "浏览数统计异常", e);
        } finally {
            if (cursor != null) cursor.close();
            if (db != null && db.isOpen()) db.close();
        }
        return count;
    }

    // 修复：热度排序不修改原对象的star评分字段
    public List<Snack> getAllCacheWithHotScore() {
        List<Snack> tempAllCache = new ArrayList<>();
        long now = System.currentTimeMillis();
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = dbHelper.getReadableDatabase();
            cursor = db.rawQuery("select * from " + TABLE_CACHE + " where " + DBHelper.COL_EXPIRE_TIME + ">?", new String[]{String.valueOf(now)});
            parseSnackCursor(cursor, tempAllCache);
        } catch (Exception e) {
            Log.e(TAG, "全量缓存查询异常", e);
        } finally {
            if (cursor != null) cursor.close();
            if (db != null && db.isOpen()) db.close();
        }

        // 用临时变量存热度值，不修改原snack的star评分
        List<SnackWithHot> hotList = new ArrayList<>();
        for(Snack item : tempAllCache){
            String name = item.getName();
            int collect = getTotalCollectCountByName(name);
            int browse = getTotalBrowseCountByName(name);
            int hot = collect * 3 + browse;
            hotList.add(new SnackWithHot(item, hot));
        }

        // 按热度降序排序
        hotList.sort((o1, o2) -> Integer.compare(o2.hot, o1.hot));

        // 提取排序后的零食列表，保留原始健康评分
        List<Snack> result = new ArrayList<>();
        for(SnackWithHot item : hotList){
            result.add(item.snack);
        }
        return result;
    }

    // 内部辅助类：临时存储热度值
    private static class SnackWithHot {
        Snack snack;
        int hot;
        SnackWithHot(Snack snack, int hot) {
            this.snack = snack;
            this.hot = hot;
        }
    }

    public List<Snack> getGlobalHotRecommend(int limitNum) {
        List<Snack> allHot = getAllCacheWithHotScore();
        if (allHot.size() <= limitNum) return allHot;
        return allHot.subList(0, limitNum);
    }

    public List<Snack> getRawAllCache() {
        List<Snack> list = new ArrayList<>();
        long now = System.currentTimeMillis();
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = dbHelper.getReadableDatabase();
            cursor = db.rawQuery("select * from " + TABLE_CACHE + " where " + DBHelper.COL_EXPIRE_TIME + ">?", new String[]{String.valueOf(now)});
            parseSnackCursor(cursor, list);
        } catch (Exception e) {
            Log.e(TAG, "原始缓存查询异常", e);
        } finally {
            if (cursor != null) cursor.close();
            if (db != null && db.isOpen()) db.close();
        }
        return list;
    }

    public void clearAllCache() {
        SQLiteDatabase db = null;
        try {
            db = dbHelper.getWritableDatabase();
            db.delete(DBHelper.TABLE_CACHE, null, null);
        } catch (Exception e) {
            Log.e(TAG, "清空缓存异常", e);
        } finally {
            if (db != null && db.isOpen()) db.close();
        }
    }
    // ========== 搜索历史模块 ==========
    /**
     * 保存搜索历史，同关键词自动更新时间，去重
     */
    public void addSearchHistory(String keyword, int userId) {
        if (keyword == null || keyword.trim().isEmpty()) return;
        SQLiteDatabase db = null;
        try {
            db = dbHelper.getWritableDatabase();
            long now = System.currentTimeMillis();
            ContentValues values = new ContentValues();
            values.put("user_id", userId);
            values.put("keyword", keyword.trim());
            values.put("search_time", now);

            // 存在则更新时间，不存在则插入
            int update = db.update(DBHelper.TABLE_SEARCH_HISTORY, values,
                    "user_id=? AND keyword=?",
                    new String[]{String.valueOf(userId), keyword.trim()});
            if (update <= 0) {
                db.insert(DBHelper.TABLE_SEARCH_HISTORY, null, values);
            }
        } catch (Exception e) {
            Log.e(TAG, "保存搜索历史异常", e);
        } finally {
            if (db != null && db.isOpen()) db.close();
        }
    }

    /**
     * 获取用户搜索历史，按时间倒序，最多limit条
     */
    public List<String> getSearchHistoryList(int userId, int limit) {
        List<String> list = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = dbHelper.getReadableDatabase();
            cursor = db.rawQuery("SELECT keyword FROM " + DBHelper.TABLE_SEARCH_HISTORY +
                            " WHERE user_id=? ORDER BY search_time DESC LIMIT ?",
                    new String[]{String.valueOf(userId), String.valueOf(limit)});
            while (cursor.moveToNext()) {
                int index = cursor.getColumnIndex("keyword");
                if (index >= 0) {
                    list.add(cursor.getString(index));
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "查询搜索历史异常", e);
        } finally {
            if (cursor != null) cursor.close();
            if (db != null && db.isOpen()) db.close();
        }
        return list;
    }

    /**
     * 清空当前用户所有搜索历史
     */
    public void clearSearchHistory(int userId) {
        SQLiteDatabase db = null;
        try {
            db = dbHelper.getWritableDatabase();
            db.delete(DBHelper.TABLE_SEARCH_HISTORY, "user_id=?", new String[]{String.valueOf(userId)});
        } catch (Exception e) {
            Log.e(TAG, "清空搜索历史异常", e);
        } finally {
            if (db != null && db.isOpen()) db.close();
        }
    }

}