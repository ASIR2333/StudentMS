package com.sdhy.sims;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

/**
 * 管理员注册界面。
 * 输入用户名、密码、确认密码，校验通过后写入 admin 表。
 */
public class RegisterActivity extends AppCompatActivity {

    private EditText mEtUsername;
    private EditText mEtPassword;
    private EditText mEtConfirm;
    private Button mBtnRegister;
    private Button mBtnBackLogin;

    private AdminDao mAdminDao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        mAdminDao = new AdminDao(this);

        mEtUsername = findViewById(R.id.et_reg_username);
        mEtPassword = findViewById(R.id.et_reg_password);
        mEtConfirm = findViewById(R.id.et_reg_confirm);
        mBtnRegister = findViewById(R.id.btn_register);
        mBtnBackLogin = findViewById(R.id.btn_back_login);

        mBtnRegister.setOnClickListener(v -> doRegister());
        // 未注册直接返回登录界面
        mBtnBackLogin.setOnClickListener(v -> finish());
    }

    /** 执行注册校验与写入 */
    private void doRegister() {
        String username = mEtUsername.getText().toString().trim();
        String password = mEtPassword.getText().toString().trim();
        String confirm = mEtConfirm.getText().toString().trim();

        if (TextUtils.isEmpty(username) || TextUtils.isEmpty(password) || TextUtils.isEmpty(confirm)) {
            Toast.makeText(this, R.string.tip_input_all, Toast.LENGTH_SHORT).show();
            return;
        }

        // 异常处理：两次输入的密码不一致
        if (!password.equals(confirm)) {
            Toast.makeText(this, R.string.tip_password_mismatch, Toast.LENGTH_SHORT).show();
            mEtConfirm.setText("");
            mEtConfirm.requestFocus();
            return;
        }

        // 异常处理：用户名已被占用
        if (mAdminDao.exists(username)) {
            Toast.makeText(this, R.string.tip_user_exists, Toast.LENGTH_SHORT).show();
            return;
        }

        if (mAdminDao.register(username, password)) {
            // 记录用户名，返回登录界面时自动带出
            PrefsUtil.saveLastUsername(this, username);
            Toast.makeText(this, R.string.tip_register_success, Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, R.string.tip_register_fail, Toast.LENGTH_SHORT).show();
        }
    }
}
