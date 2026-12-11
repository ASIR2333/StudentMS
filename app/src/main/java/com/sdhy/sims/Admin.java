package com.sdhy.sims;

/**
 * 管理员实体类，对应数据库 admin 表的一条记录。
 */
public class Admin {

    /** 自增主键 */
    private int id;
    /** 登录用户名，唯一 */
    private String username;
    /** 登录密码 */
    private String password;

    public Admin() {
    }

    public Admin(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
