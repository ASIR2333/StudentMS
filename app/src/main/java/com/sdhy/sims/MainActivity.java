package com.sdhy.sims;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

/**
 * 操作主界面。
 * 登录成功后进入，作为四个功能模块的统一入口。
 */
public class MainActivity extends AppCompatActivity {

    private Button mBtnAdd;
    private Button mBtnDelete;
    private Button mBtnUpdate;
    private Button mBtnQuery;
    private Button mBtnLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mBtnAdd = findViewById(R.id.btn_add);
        mBtnDelete = findViewById(R.id.btn_delete);
        mBtnUpdate = findViewById(R.id.btn_update);
        mBtnQuery = findViewById(R.id.btn_query);
        mBtnLogout = findViewById(R.id.btn_logout);

        // 四个功能按钮分别跳转到对应的独立界面
        mBtnAdd.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, AddStudentActivity.class)));
        mBtnDelete.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, DeleteStudentActivity.class)));
        mBtnUpdate.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, UpdateStudentActivity.class)));
        mBtnQuery.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, QueryStudentActivity.class)));

        // 退出登录：清空已保存的登录信息并回到登录界面
        mBtnLogout.setOnClickListener(v -> {
            PrefsUtil.clearLogin(this);
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }
}
