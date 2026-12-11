package com.sdhy.sims;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

/**
 * 删除学生信息界面。
 * 先按学号查询出学生信息，确认无误后再执行删除。
 */
public class DeleteStudentActivity extends AppCompatActivity {

    private EditText mEtSno;
    private Button mBtnQuery;
    private Button mBtnDelete;
    private TextView mTvResult;

    private StudentDao mStudentDao;
    /** 当前查询到的待删除学生，为 null 表示尚未查到 */
    private Student mTarget;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_delete);

        mStudentDao = new StudentDao(this);

        mEtSno = findViewById(R.id.et_del_sno);
        mBtnQuery = findViewById(R.id.btn_del_query);
        mBtnDelete = findViewById(R.id.btn_del_submit);
        mTvResult = findViewById(R.id.tv_del_result);

        // 未查询到学生前，删除按钮不可用
        mBtnDelete.setEnabled(false);

        mBtnQuery.setOnClickListener(v -> doQuery());
        mBtnDelete.setOnClickListener(v -> confirmDelete());
    }

    /** 按学号查询学生并展示 */
    private void doQuery() {
        String sno = mEtSno.getText().toString().trim();
        if (TextUtils.isEmpty(sno)) {
            Toast.makeText(this, R.string.tip_input_sno, Toast.LENGTH_SHORT).show();
            return;
        }

        mTarget = mStudentDao.findBySno(sno);

        // 异常处理：查不到该学号
        if (mTarget == null) {
            mTvResult.setText(R.string.tip_student_not_found);
            mBtnDelete.setEnabled(false);
            Toast.makeText(this, R.string.tip_student_not_found, Toast.LENGTH_SHORT).show();
            return;
        }

        mTvResult.setText(mTarget.toString());
        mBtnDelete.setEnabled(true);
    }

    /** 删除前弹窗二次确认，避免误删 */
    private void confirmDelete() {
        if (mTarget == null) {
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_delete_title)
                .setMessage(getString(R.string.dialog_delete_message, mTarget.getSno()))
                .setPositiveButton(R.string.dialog_ok, (dialog, which) -> doDelete())
                .setNegativeButton(R.string.dialog_cancel, null)
                .show();
    }

    /** 执行删除并返回操作主界面 */
    private void doDelete() {
        if (mStudentDao.delete(mTarget.getSno())) {
            Toast.makeText(this, R.string.tip_delete_success, Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, R.string.tip_delete_fail, Toast.LENGTH_SHORT).show();
        }
    }
}
