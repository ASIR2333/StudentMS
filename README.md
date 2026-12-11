# 学生信息管理系统（Android 课程设计）

信息工程学院 2026-2027 第一学期《Android开发基础》期末课程设计。
基于 Java + SQLite 实现的管理员登录注册与学生信息增、删、改、查、分类、排序。

---

## 一、工程结构

```
StudentMS/
├── app/
│   ├── build.gradle                       模块构建配置
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml        四大组件与界面注册
│       │   ├── java/com/sdhy/sims/
│       │   │   ├── Student.java           学生实体
│       │   │   ├── Admin.java             管理员实体
│       │   │   ├── MyHelper.java          数据库辅助类（建表 + 预置 10 条数据）
│       │   │   ├── AdminDao.java          管理员表增查
│       │   │   ├── StudentDao.java        学生表增删改查、分类排序
│       │   │   ├── PrefsUtil.java         记住账号密码
│       │   │   ├── LoginActivity.java     登录界面
│       │   │   ├── RegisterActivity.java  注册界面
│       │   │   ├── MainActivity.java      操作主界面
│       │   │   ├── AddStudentActivity.java    添加学生
│       │   │   ├── DeleteStudentActivity.java 删除学生
│       │   │   ├── UpdateStudentActivity.java 修改学生
│       │   │   └── QueryStudentActivity.java  查询学生
│       │   └── res/
│       │       ├── layout/                8 个布局文件
│       │       ├── values/                字符串、颜色、主题
│       │       └── drawable/              背景与图标
│       └── androidTest/java/com/sdhy/sims/
│           └── ScreenshotTest.java        自动走流程并截图
├── .github/workflows/android.yml          CI：编译 APK + 模拟器截图
├── build.gradle
├── settings.gradle
├── gradle.properties
├── gradlew / gradlew.bat
└── gradle/wrapper/
```

---

## 二、在云端编译并截图（无需在本机安装任何环境）

### 第 1 步：建仓库

打开 https://github.com/new ，仓库名填 `StudentMS`，选 **Public**，
**不要**勾选 "Add a README file"，点 Create repository。

### 第 2 步：上传工程文件

在仓库页面点 **Add file → Upload files**。

把 `StudentMS` 文件夹里的这些项目**全选**后拖进去（`.github` 是隐藏目录，先不用管）：

```
app/
gradle/
gradlew
gradlew.bat
build.gradle
settings.gradle
gradle.properties
.gitignore
```

拖完点 **Commit changes**。

> 注意：要拖 `StudentMS` 里的**内容**，不是 `StudentMS` 文件夹本身，
> 否则文件会多套一层目录，CI 找不到 `gradlew`。

### 第 3 步：创建 CI 工作流

在仓库页面点 **Add file → Create new file**，文件名框里输入：

```
.github/workflows/android.yml
```

（输入 `/` 会自动建目录）然后把 `android.yml` 的内容整段粘进去，Commit。

### 第 4 步：等它跑完

提交后自动触发。也可以到 **Actions** 标签页点 `Build APK and Capture Screenshots`
→ **Run workflow** 手动触发。

一次完整运行约 10–15 分钟，其中大部分时间花在下载依赖和启动模拟器上。

### 第 5 步：下载产物

运行结束后，在这次的运行记录页面底部 **Artifacts** 区域下载：

| 产物 | 内容 |
|---|---|
| `StudentMS-debug-apk` | 可直接安装的 APK |
| `StudentMS-screenshots` | 12 张运行截图（PNG） |
| `StudentMS-test-report` | 测试报告，失败时用来排查 |

---

## 三、截图清单

| 文件名 | 内容 |
|---|---|
| 01_login.png | 登录界面 |
| 02_register.png | 注册界面 |
| 03_register_filled.png | 注册信息填写完成 |
| 04_login_after_register.png | 注册成功返回登录 |
| 05_main.png | 操作主界面 |
| 06_add.png | 添加学生信息 |
| 07_main_after_add.png | 添加成功返回主界面 |
| 08_query.png | 查询界面（10 条数据） |
| 09_update.png | 修改界面（已回填） |
| 10_delete.png | 删除界面（已查到） |
| 11_delete_confirm.png | 删除二次确认弹窗 |
| 12_query_final.png | 修改删除后的查询结果 |

---

## 四、界面与功能对照

| 需求 | 实现位置 |
|---|---|
| 登录界面背景标语 | `activity_login.xml` 顶部 TextView |
| 记住用户名和密码 | `PrefsUtil` + `LoginActivity.restoreRememberedAccount()` |
| 未注册却登录的异常 | `AdminDao.LOGIN_NO_USER` 分支 |
| 用户名密码错误的异常 | `AdminDao.LOGIN_WRONG_PASSWORD` 分支 |
| 注册两次密码不一致 | `RegisterActivity.doRegister()` |
| 注册用户名重复 | `AdminDao.exists()` 查重 |
| 添加学生（学号/姓名/专业/班级） | `AddStudentActivity` |
| 删除学生（按学号先查后删） | `DeleteStudentActivity` |
| 修改学生（按学号先查后改） | `UpdateStudentActivity` |
| 查询学生（全部 + 分类 + 排序） | `QueryStudentActivity` |
| 10 条以上测试数据 | `MyHelper.insertInitialStudents()` 预置 10 条，演示时再添加 1 条 |
| 驼峰命名、有意义命名 | 类名 `XxxActivity`/`XxxDao`，控件 `mEtXxx`/`mBtnXxx`/`mLvXxx` |
| 关键代码注释 | 每个类、每个主要方法均有中文注释 |

---

## 五、数据库设计

库名 `student.db`，版本 1。

**admin 表**

| 字段 | 类型 | 约束 |
|---|---|---|
| `_id` | INTEGER | PRIMARY KEY AUTOINCREMENT |
| `username` | TEXT | UNIQUE NOT NULL |
| `password` | TEXT | NOT NULL |

**student 表**

| 字段 | 类型 | 约束 |
|---|---|---|
| `sno` | TEXT | PRIMARY KEY |
| `name` | TEXT | NOT NULL |
| `major` | TEXT | — |
| `clazz` | TEXT | — |

> `class` 是 Java 关键字，故班级字段名用 `clazz`。

---

## 六、常见问题

**Q：Actions 里报 `Permission denied: ./gradlew`**
A：workflow 里已有 `chmod +x ./gradlew`，若仍失败，检查上传时 `gradlew` 是否完整。

**Q：模拟器起不来，日志里有 KVM 相关报错**
A：确认 workflow 里 `Enable KVM group perms` 这一步存在且在 emulator 步骤之前。

**Q：截图产物是空的**
A：多半是测试没跑通。下载 `StudentMS-test-report` 看具体断言失败在哪一步。

**Q：想改包名或应用名**
A：包名改 `app/build.gradle` 的 `namespace` 与 `applicationId`，并同步改 Java 的 `package` 行；
应用名改 `res/values/strings.xml` 的 `app_name`。

**Q：想换测试数据**
A：改 `MyHelper.insertInitialStudents()` 里的二维数组即可。

---

## 七、技术参数

| 项 | 值 |
|---|---|
| 语言 | Java 8 |
| 最低支持版本 | Android 7.0（API 24） |
| 编译版本 | API 34 |
| 构建工具 | Gradle 8.7 + AGP 8.5.2 |
| 依赖 | androidx.appcompat 1.6.1 |
| 数据库 | SQLite（SQLiteOpenHelper） |
| 界面 | 传统 View + XML 布局 |
