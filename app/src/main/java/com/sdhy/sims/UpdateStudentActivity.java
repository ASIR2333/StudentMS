package com.sdhy.sims;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

/**
 * 修改学生信息界面。
 * 先按学号查询并把原信息回填到输入框，修改后提交更新。
 */
public class UpdateStudentActivity extends AppCompatActivity {

    private EditText mEtSno;
    private Button mBtnQuery;
    private EditText mEtName;
    private EditText mEtMajor;
    private EditText mEtClazz;
    private Button mBtnUpdate;
    private TextView mTvTip;

    private StudentDao mStudentDao;
    /** 当前查询到的待修改学生，为 null 表示尚未查到 */
    private Student mTarget;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_update);

        mStudentDao = new StudentDao(this);

        mEtSno = findViewById(R.id.et_upd_sno);
        mBtnQuery = findViewById(R.id.btn_upd_query);
        mEtName = findViewById(R.id.et_upd_name);
        mEtMajor = findViewById(R.id.et_upd_major);
        mEtClazz = findViewById(R.id.et_upd_clazz);
        mBtnUpdate = findViewById(R.id.btn_upd_submit);
        mTvTip = findViewById(R.id.tv_upd_tip);

        mBtnUpdate.setEnabled(false);

        mBtnQuery.setOnClickListener(v -> doQuery());
        mBtnUpdate.setOnClickListener(v -> doUpdate());
    }

    /** 按学号查询，并把原信息回填到编辑框 */
    private void doQuery() {
        String sno = mEtSno.getText().toString().trim();
        if (TextUtils.isEmpty(sno)) {
            Toast.makeText(this, R.string.tip_input_sno, Toast.LENGTH_SHORT).show();
            return;
        }

        mTarget = mStudentDao.findBySno(sno);

        // 异常处理：查不到该学号
        if (mTarget == null) {
            mTvTip.setText(R.string.tip_student_not_found);
            mEtName.setText("");
            mEtMajor.setText("");
            mEtClazz.setText("");
            mBtnUpdate.setEnabled(false);
            Toast.makeText(this, R.string.tip_student_not_found, Toast.LENGTH_SHORT).show();
            return;
        }

        mEtName.setText(mTarget.getName());
        mEtMajor.setText(mTarget.getMajor());
        mEtClazz.setText(mTarget.getClazz());
        mTvTip.setText("已找到该学生，可修改后提交");
        mBtnUpdate.setEnabled(true);
    }

    /** 提交修改 */
    private void doUpdate() {
        if (mTarget == null) {
            return;
        }

        String name = mEtName.getText().toString().trim();
        String major = mEtMajor.getText().toString().trim();
        String clazz = mEtClazz.getText().toString().trim();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(major) || TextUtils.isEmpty(clazz)) {
            Toast.makeText(this, R.string.tip_input_all, Toast.LENGTH_SHORT).show();
            return;
        }

        // 学号作为主键不参与修改，只更新其余字段
        Student updated = new Student(mTarget.getSno(), name, major, clazz);

        if (mStudentDao.update(updated)) {
            Toast.makeText(this, R.string.tip_update_success, Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, R.string.tip_update_fail, Toast.LENGTH_SHORT).show();
        }
    }
}
