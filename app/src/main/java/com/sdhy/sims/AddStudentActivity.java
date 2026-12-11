package com.sdhy.sims;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

/**
 * 添加学生信息界面。
 * 录入学号、姓名、专业、班级，校验通过后写入数据库并返回操作主界面。
 */
public class AddStudentActivity extends AppCompatActivity {

    private EditText mEtSno;
    private EditText mEtName;
    private EditText mEtMajor;
    private EditText mEtClazz;
    private Button mBtnSubmit;

    private StudentDao mStudentDao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add);

        mStudentDao = new StudentDao(this);

        mEtSno = findViewById(R.id.et_add_sno);
        mEtName = findViewById(R.id.et_add_name);
        mEtMajor = findViewById(R.id.et_add_major);
        mEtClazz = findViewById(R.id.et_add_clazz);
        mBtnSubmit = findViewById(R.id.btn_add_submit);

        mBtnSubmit.setOnClickListener(v -> doAdd());
    }

    /** 校验并写入一条学生记录 */
    private void doAdd() {
        String sno = mEtSno.getText().toString().trim();
        String name = mEtName.getText().toString().trim();
        String major = mEtMajor.getText().toString().trim();
        String clazz = mEtClazz.getText().toString().trim();

        if (TextUtils.isEmpty(sno) || TextUtils.isEmpty(name)
                || TextUtils.isEmpty(major) || TextUtils.isEmpty(clazz)) {
            Toast.makeText(this, R.string.tip_input_all, Toast.LENGTH_SHORT).show();
            return;
        }

        // 异常处理：学号已存在（主键冲突）
        if (mStudentDao.findBySno(sno) != null) {
            Toast.makeText(this, R.string.tip_sno_exists, Toast.LENGTH_SHORT).show();
            return;
        }

        if (mStudentDao.insert(new Student(sno, name, major, clazz))) {
            Toast.makeText(this, R.string.tip_add_success, Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, R.string.tip_add_fail, Toast.LENGTH_SHORT).show();
        }
    }
}
