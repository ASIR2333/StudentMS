package com.sdhy.sims;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

/**
 * 登录界面。
 * 支持"记住用户名和密码"，并对未注册、密码错误两种情况分别给出提示。
 */
public class LoginActivity extends AppCompatActivity {

    private EditText mEtUsername;
    private EditText mEtPassword;
    private CheckBox mCbRemember;
    private Button mBtnLogin;
    private Button mBtnToRegister;

    private AdminDao mAdminDao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        mAdminDao = new AdminDao(this);

        initViews();
        restoreRememberedAccount();
    }

    /** 绑定控件并设置点击事件 */
    private void initViews() {
        mEtUsername = findViewById(R.id.et_username);
        mEtPassword = findViewById(R.id.et_password);
        mCbRemember = findViewById(R.id.cb_remember);
        mBtnLogin = findViewById(R.id.btn_login);
        mBtnToRegister = findViewById(R.id.btn_to_register);

        mBtnLogin.setOnClickListener(v -> doLogin());
        mBtnToRegister.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class)));
    }

    /** 若之前勾选过"记住用户名和密码"，进入界面时自动填充 */
    private void restoreRememberedAccount() {
        if (PrefsUtil.isRemember(this)) {
            mEtUsername.setText(PrefsUtil.getUsername(this));
            mEtPassword.setText(PrefsUtil.getPassword(this));
            mCbRemember.setChecked(true);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // 从注册界面返回时，若用户名框为空则带出刚注册的用户名，减少重复输入
        if (TextUtils.isEmpty(mEtUsername.getText().toString().trim())) {
            String lastUsername = PrefsUtil.getLastUsername(this);
            if (!TextUtils.isEmpty(lastUsername)) {
                mEtUsername.setText(lastUsername);
                mEtUsername.setSelection(lastUsername.length());
            }
        }
    }

    /** 执行登录校验 */
    private void doLogin() {
        String username = mEtUsername.getText().toString().trim();
        String password = mEtPassword.getText().toString().trim();

        // 空值校验
        if (TextUtils.isEmpty(username) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, R.string.tip_input_empty, Toast.LENGTH_SHORT).show();
            return;
        }

        int result = mAdminDao.login(username, password);

        // 异常处理一：账号尚未注册
        if (result == AdminDao.LOGIN_NO_USER) {
            Toast.makeText(this, R.string.tip_user_not_exist, Toast.LENGTH_SHORT).show();
            return;
        }

        // 异常处理二：密码错误
        if (result == AdminDao.LOGIN_WRONG_PASSWORD) {
            Toast.makeText(this, R.string.tip_wrong_password, Toast.LENGTH_SHORT).show();
            mEtPassword.setText("");
            mEtPassword.requestFocus();
            return;
        }

        // 登录成功：按勾选状态保存或清除账号信息
        if (mCbRemember.isChecked()) {
            PrefsUtil.saveLogin(this, username, password);
        } else {
            PrefsUtil.clearLogin(this);
        }

        Toast.makeText(this, R.string.tip_login_success, Toast.LENGTH_SHORT).show();
        startActivity(new Intent(LoginActivity.this, MainActivity.class));
        finish();
    }
}
