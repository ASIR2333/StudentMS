package com.sdhy.sims;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * 数据库辅助类。
 * 负责创建 student.db，建立 admin（管理员）与 student（学生）两张表，
 * 并在首次创建时预置 10 条规范的学生测试数据。
 */
public class MyHelper extends SQLiteOpenHelper {

    /** 数据库文件名 */
    public static final String DB_NAME = "student.db";
    /** 数据库版本号，结构变化时递增 */
    public static final int DB_VERSION = 1;

    /** 管理员表 */
    public static final String TABLE_ADMIN = "admin";
    public static final String COL_ADMIN_ID = "_id";
    public static final String COL_USERNAME = "username";
    public static final String COL_PASSWORD = "password";

    /** 学生表 */
    public static final String TABLE_STUDENT = "student";
    public static final String COL_SNO = "sno";
    public static final String COL_NAME = "name";
    public static final String COL_MAJOR = "major";
    public static final String COL_CLAZZ = "clazz";

    public MyHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // 管理员表：用户名唯一，避免重复注册
        db.execSQL("CREATE TABLE " + TABLE_ADMIN + " ("
                + COL_ADMIN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_USERNAME + " TEXT UNIQUE NOT NULL, "
                + COL_PASSWORD + " TEXT NOT NULL)");

        // 学生表：学号直接作为主键，天然保证唯一
        db.execSQL("CREATE TABLE " + TABLE_STUDENT + " ("
                + COL_SNO + " TEXT PRIMARY KEY, "
                + COL_NAME + " TEXT NOT NULL, "
                + COL_MAJOR + " TEXT, "
                + COL_CLAZZ + " TEXT)");

        insertInitialStudents(db);
    }

    /**
     * 预置 10 条学生数据，覆盖多个专业与班级，
     * 便于直接演示查询界面的分类与排序功能。
     */
    private void insertInitialStudents(SQLiteDatabase db) {
        String[][] students = {
                {"2024010101", "李明", "软件技术", "24软件1班"},
                {"2024010102", "王芳", "软件技术", "24软件1班"},
                {"2024010103", "张伟", "软件技术", "24软件1班"},
                {"2024010104", "刘洋", "软件技术", "24软件2班"},
                {"2024010105", "陈静", "软件技术", "24软件2班"},
                {"2024010201", "赵磊", "计算机应用技术", "24计应1班"},
                {"2024010202", "孙倩", "计算机应用技术", "24计应1班"},
                {"2024010301", "周涛", "计算机网络技术", "24网络1班"},
                {"2024010302", "吴敏", "计算机网络技术", "24网络1班"},
                {"2024010401", "郑浩", "大数据技术", "24大数据1班"}
        };

        for (String[] row : students) {
            db.execSQL("INSERT INTO " + TABLE_STUDENT
                    + " (" + COL_SNO + ", " + COL_NAME + ", " + COL_MAJOR + ", " + COL_CLAZZ + ")"
                    + " VALUES (?, ?, ?, ?)", row);
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_STUDENT);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ADMIN);
        onCreate(db);
    }
}
