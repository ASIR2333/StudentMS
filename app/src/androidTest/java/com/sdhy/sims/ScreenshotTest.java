package com.sdhy.sims;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.matcher.RootMatchers.isDialog;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import android.graphics.Bitmap;
import android.util.Log;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.File;
import java.io.FileOutputStream;

/**
 * 自动走一遍完整业务流程，并在每个关键界面截图。
 *
 * 截图保存在应用外部私有目录 files/shots 下，
 * 由 CI 通过 adb pull 取回，作为作业的"运行结果截图"。
 */
@RunWith(AndroidJUnit4.class)
public class ScreenshotTest {

    private static final String TAG = "ScreenshotTest";

    /** 每个界面切换后的等待时间，保证截图时画面已稳定 */
    private static final long SETTLE_MS = 900;

    /**
     * 每次运行前清空数据库，保证从"未注册"状态开始，
     * 同时让 MyHelper.onCreate 重新预置 10 条学生数据。
     */
    @BeforeClass
    public static void resetDatabase() {
        InstrumentationRegistry.getInstrumentation()
                .getTargetContext()
                .deleteDatabase(MyHelper.DB_NAME);
    }

    /** 截取当前屏幕并写入 files/shots 目录 */
    private static void shot(String name) {
        try {
            Bitmap bitmap = InstrumentationRegistry.getInstrumentation()
                    .getUiAutomation()
                    .takeScreenshot();
            if (bitmap == null) {
                Log.e(TAG, "截图为空: " + name);
                return;
            }

            File dir = new File(InstrumentationRegistry.getInstrumentation()
                    .getTargetContext().getExternalFilesDir(null), "shots");
            if (!dir.exists() && !dir.mkdirs()) {
                Log.e(TAG, "无法创建截图目录: " + dir.getAbsolutePath());
                return;
            }

            File file = new File(dir, name + ".png");
            FileOutputStream fos = new FileOutputStream(file);
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos);
            fos.flush();
            fos.close();
            bitmap.recycle();

            Log.i(TAG, "已保存截图 " + file.getAbsolutePath());
        } catch (Exception e) {
            Log.e(TAG, "截图失败: " + name, e);
        }
    }

    private static void settle() throws InterruptedException {
        Thread.sleep(SETTLE_MS);
    }

    @Test
    public void captureAllScreens() throws Exception {

        // ---------- 1. 登录界面 ----------
        ActivityScenario.launch(LoginActivity.class);
        settle();
        shot("01_login");

        // ---------- 2. 注册界面 ----------
        onView(withId(R.id.btn_to_register)).perform(click());
        settle();
        shot("02_register");

        // 填写注册信息
        onView(withId(R.id.et_reg_username)).perform(replaceText("admin"), closeSoftKeyboard());
        onView(withId(R.id.et_reg_password)).perform(replaceText("123456"), closeSoftKeyboard());
        onView(withId(R.id.et_reg_confirm)).perform(replaceText("123456"), closeSoftKeyboard());
        settle();
        shot("03_register_filled");

        // 提交注册，返回登录界面
        onView(withId(R.id.btn_register)).perform(click());
        settle();
        settle();
        shot("04_login_after_register");

        // ---------- 3. 登录 ----------
        onView(withId(R.id.et_password)).perform(replaceText("123456"), closeSoftKeyboard());
        onView(withId(R.id.cb_remember)).perform(click());
        onView(withId(R.id.btn_login)).perform(click());
        settle();
        settle();
        shot("05_main");

        // ---------- 4. 添加学生信息 ----------
        onView(withId(R.id.btn_add)).perform(click());
        settle();

        onView(withId(R.id.et_add_sno)).perform(replaceText("2024010106"), closeSoftKeyboard());
        onView(withId(R.id.et_add_name)).perform(replaceText("林小雨"), closeSoftKeyboard());
        onView(withId(R.id.et_add_major)).perform(replaceText("软件技术"), closeSoftKeyboard());
        onView(withId(R.id.et_add_clazz)).perform(replaceText("24软件2班"), closeSoftKeyboard());
        settle();
        shot("06_add");

        onView(withId(R.id.btn_add_submit)).perform(click());
        settle();
        settle();
        shot("07_main_after_add");

        // ---------- 5. 查询学生信息 ----------
        onView(withId(R.id.btn_query)).perform(click());
        settle();
        settle();
        shot("08_query");

        // ---------- 6. 修改学生信息 ----------
        onView(withId(R.id.btn_back)).perform(click());
        settle();

        onView(withId(R.id.btn_update)).perform(click());
        settle();
        onView(withId(R.id.et_upd_sno)).perform(replaceText("2024010101"), closeSoftKeyboard());
        onView(withId(R.id.btn_upd_query)).perform(click());
        settle();
        shot("09_update");

        // 修改姓名后提交
        onView(withId(R.id.et_upd_name)).perform(replaceText("李明华"), closeSoftKeyboard());
        onView(withId(R.id.btn_upd_submit)).perform(click());
        settle();
        settle();

        // ---------- 7. 删除学生信息 ----------
        onView(withId(R.id.btn_delete)).perform(click());
        settle();
        onView(withId(R.id.et_del_sno)).perform(replaceText("2024010106"), closeSoftKeyboard());
        onView(withId(R.id.btn_del_query)).perform(click());
        settle();
        shot("10_delete");

        // 弹出二次确认对话框
        onView(withId(R.id.btn_del_submit)).perform(click());
        settle();
        shot("11_delete_confirm");

        onView(withText("确定")).inRoot(isDialog()).perform(click());
        settle();
        settle();

        // ---------- 8. 删除后的查询界面 ----------
        onView(withId(R.id.btn_query)).perform(click());
        settle();
        settle();
        shot("12_query_final");
    }
}
