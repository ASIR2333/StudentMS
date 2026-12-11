package com.sdhy.sims;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

/**
 * 管理员数据访问类。
 * 封装 admin 表的查询、注册、登录校验，Activity 中不再直接写 SQL。
 */
public class AdminDao {

    /** 登录成功 */
    public static final int LOGIN_OK = 0;
    /** 用户不存在（尚未注册） */
    public static final int LOGIN_NO_USER = 1;
    /** 密码错误 */
    public static final int LOGIN_WRONG_PASSWORD = 2;

    private final MyHelper mHelper;

    public AdminDao(Context context) {
        mHelper = new MyHelper(context);
    }

    /**
     * 校验登录。
     *
     * @return {@link #LOGIN_OK}、{@link #LOGIN_NO_USER} 或 {@link #LOGIN_WRONG_PASSWORD}
     */
    public int login(String username, String password) {
        SQLiteDatabase db = mHelper.getReadableDatabase();
        Cursor cursor = db.query(MyHelper.TABLE_ADMIN,
                new String[]{MyHelper.COL_PASSWORD},
                MyHelper.COL_USERNAME + " = ?",
                new String[]{username},
                null, null, null);
        try {
            if (!cursor.moveToFirst()) {
                return LOGIN_NO_USER;
            }
            String stored = cursor.getString(cursor.getColumnIndexOrThrow(MyHelper.COL_PASSWORD));
            return password.equals(stored) ? LOGIN_OK : LOGIN_WRONG_PASSWORD;
        } finally {
            cursor.close();
        }
    }

    /** 判断用户名是否已被注册 */
    public boolean exists(String username) {
        SQLiteDatabase db = mHelper.getReadableDatabase();
        Cursor cursor = db.query(MyHelper.TABLE_ADMIN,
                new String[]{MyHelper.COL_ADMIN_ID},
                MyHelper.COL_USERNAME + " = ?",
                new String[]{username},
                null, null, null);
        try {
            return cursor.moveToFirst();
        } finally {
            cursor.close();
        }
    }

    /**
     * 注册管理员账号。
     *
     * @return true 表示写入成功
     */
    public boolean register(String username, String password) {
        SQLiteDatabase db = mHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(MyHelper.COL_USERNAME, username);
        values.put(MyHelper.COL_PASSWORD, password);
        return db.insert(MyHelper.TABLE_ADMIN, null, values) != -1;
    }
}
