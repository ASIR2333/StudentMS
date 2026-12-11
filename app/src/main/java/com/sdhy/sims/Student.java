package com.sdhy.sims;

/**
 * 学生实体类，对应数据库 student 表的一条记录。
 * 字段：学号、姓名、专业、班级。
 */
public class Student {

    /** 学号，唯一标识，对应表主键 */
    private String sno;
    /** 姓名 */
    private String name;
    /** 专业 */
    private String major;
    /** 班级。class 是 Java 关键字，故字段名取 clazz */
    private String clazz;

    public Student() {
    }

    public Student(String sno, String name, String major, String clazz) {
        this.sno = sno;
        this.name = name;
        this.major = major;
        this.clazz = clazz;
    }

    public String getSno() {
        return sno;
    }

    public void setSno(String sno) {
        this.sno = sno;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getMajor() {
        return major;
    }

    public void setMajor(String major) {
        this.major = major;
    }

    public String getClazz() {
        return clazz;
    }

    public void setClazz(String clazz) {
        this.clazz = clazz;
    }

    @Override
    public String toString() {
        return "学号：" + sno + "\n姓名：" + name + "\n专业：" + major + "\n班级：" + clazz;
    }
}
