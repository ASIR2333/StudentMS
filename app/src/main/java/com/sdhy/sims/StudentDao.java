package com.sdhy.sims;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

/**
 * 学生数据访问类。
 * 封装 student 表的增、删、改、查，以及专业分类和排序查询。
 */
public class StudentDao {

    private final MyHelper mHelper;

    public StudentDao(Context context) {
        mHelper = new MyHelper(context);
    }

    /**
     * 添加学生。学号为主键，重复时会写入失败。
     *
     * @return true 表示添加成功
     */
    public boolean insert(Student student) {
        SQLiteDatabase db = mHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(MyHelper.COL_SNO, student.getSno());
        values.put(MyHelper.COL_NAME, student.getName());
        values.put(MyHelper.COL_MAJOR, student.getMajor());
        values.put(MyHelper.COL_CLAZZ, student.getClazz());
        return db.insert(MyHelper.TABLE_STUDENT, null, values) != -1;
    }

    /**
     * 按学号删除学生。
     *
     * @return true 表示确实删除了一行
     */
    public boolean delete(String sno) {
        SQLiteDatabase db = mHelper.getWritableDatabase();
        int rows = db.delete(MyHelper.TABLE_STUDENT,
                MyHelper.COL_SNO + " = ?", new String[]{sno});
        return rows > 0;
    }

    /**
     * 按学号修改学生信息。
     *
     * @return true 表示确实更新了一行
     */
    public boolean update(Student student) {
        SQLiteDatabase db = mHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(MyHelper.COL_NAME, student.getName());
        values.put(MyHelper.COL_MAJOR, student.getMajor());
        values.put(MyHelper.COL_CLAZZ, student.getClazz());
        int rows = db.update(MyHelper.TABLE_STUDENT, values,
                MyHelper.COL_SNO + " = ?", new String[]{student.getSno()});
        return rows > 0;
    }

    /**
     * 按学号精确查询。
     *
     * @return 找到返回学生对象，否则返回 null
     */
    public Student findBySno(String sno) {
        SQLiteDatabase db = mHelper.getReadableDatabase();
        Cursor cursor = db.query(MyHelper.TABLE_STUDENT, null,
                MyHelper.COL_SNO + " = ?", new String[]{sno},
                null, null, null);
        try {
            if (cursor.moveToFirst()) {
                return readStudent(cursor);
            }
            return null;
        } finally {
            cursor.close();
        }
    }

    /**
     * 条件查询。
     *
     * @param major   专业筛选条件，传 null 或"全部"表示不筛选
     * @param orderBy 排序子句，例如 "sno ASC"
     */
    public List<Student> query(String major, String orderBy) {
        SQLiteDatabase db = mHelper.getReadableDatabase();

        String selection = null;
        String[] args = null;
        if (major != null && !major.isEmpty() && !"全部".equals(major)) {
            selection = MyHelper.COL_MAJOR + " = ?";
            args = new String[]{major};
        }

        Cursor cursor = db.query(MyHelper.TABLE_STUDENT, null,
                selection, args, null, null, orderBy);

        List<Student> list = new ArrayList<>();
        try {
            while (cursor.moveToNext()) {
                list.add(readStudent(cursor));
            }
        } finally {
            cursor.close();
        }
        return list;
    }

    /** 查询全部学生，按学号升序 */
    public List<Student> queryAll() {
        return query(null, MyHelper.COL_SNO + " ASC");
    }

    /** 取出所有不重复的专业名称，用于查询界面的分类下拉框 */
    public List<String> queryMajors() {
        SQLiteDatabase db = mHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT DISTINCT " + MyHelper.COL_MAJOR
                + " FROM " + MyHelper.TABLE_STUDENT
                + " WHERE " + MyHelper.COL_MAJOR + " IS NOT NULL AND " + MyHelper.COL_MAJOR + " <> ''"
                + " ORDER BY " + MyHelper.COL_MAJOR + " ASC", null);

        List<String> majors = new ArrayList<>();
        try {
            while (cursor.moveToNext()) {
                majors.add(cursor.getString(0));
            }
        } finally {
            cursor.close();
        }
        return majors;
    }

    /** 从游标当前行读取一个学生对象 */
    private Student readStudent(Cursor cursor) {
        Student student = new Student();
        student.setSno(cursor.getString(cursor.getColumnIndexOrThrow(MyHelper.COL_SNO)));
        student.setName(cursor.getString(cursor.getColumnIndexOrThrow(MyHelper.COL_NAME)));
        student.setMajor(cursor.getString(cursor.getColumnIndexOrThrow(MyHelper.COL_MAJOR)));
        student.setClazz(cursor.getString(cursor.getColumnIndexOrThrow(MyHelper.COL_CLAZZ)));
        return student;
    }
}
