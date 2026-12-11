package com.sdhy.sims;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 查询学生信息界面。
 * 展示全部学生信息，并支持按专业分类筛选、按不同规则排序。
 */
public class QueryStudentActivity extends AppCompatActivity {

    private Spinner mSpMajor;
    private Spinner mSpSort;
    private ListView mLvStudents;
    private TextView mTvCount;
    private Button mBtnBack;

    private StudentDao mStudentDao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_query);

        mStudentDao = new StudentDao(this);

        mSpMajor = findViewById(R.id.sp_major);
        mSpSort = findViewById(R.id.sp_sort);
        mLvStudents = findViewById(R.id.lv_students);
        mTvCount = findViewById(R.id.tv_count);
        mBtnBack = findViewById(R.id.btn_back);

        initMajorSpinner();
        initSortSpinner();

        // 分类或排序条件变化时重新查询
        AdapterView.OnItemSelectedListener listener = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                loadStudents();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        };
        mSpMajor.setOnItemSelectedListener(listener);
        mSpSort.setOnItemSelectedListener(listener);

        mBtnBack.setOnClickListener(v -> finish());

        loadStudents();
    }

    /** 专业下拉框：全部 + 数据库中已有的专业 */
    private void initMajorSpinner() {
        List<String> majors = new ArrayList<>();
        majors.add(getString(R.string.label_all));
        majors.addAll(mStudentDao.queryMajors());

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, majors);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        mSpMajor.setAdapter(adapter);
    }

    /** 排序下拉框 */
    private void initSortSpinner() {
        List<String> options = new ArrayList<>();
        options.add(getString(R.string.sort_sno_asc));
        options.add(getString(R.string.sort_sno_desc));
        options.add(getString(R.string.sort_name_asc));
        options.add(getString(R.string.sort_major_asc));

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, options);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        mSpSort.setAdapter(adapter);
    }

    /** 按当前筛选与排序条件加载学生列表 */
    private void loadStudents() {
        String major = (String) mSpMajor.getSelectedItem();
        String orderBy = resolveOrderBy(mSpSort.getSelectedItemPosition());

        List<Student> students = mStudentDao.query(major, orderBy);

        List<Map<String, String>> data = new ArrayList<>();
        for (Student student : students) {
            Map<String, String> item = new HashMap<>();
            item.put("sno", student.getSno());
            item.put("name", student.getName());
            item.put("major", student.getMajor());
            item.put("clazz", student.getClazz());
            data.add(item);
        }

        SimpleAdapter adapter = new SimpleAdapter(this, data, R.layout.item_student,
                new String[]{"sno", "name", "major", "clazz"},
                new int[]{R.id.tv_item_sno, R.id.tv_item_name,
                        R.id.tv_item_major, R.id.tv_item_clazz});
        mLvStudents.setAdapter(adapter);

        mTvCount.setText(getString(R.string.label_count, students.size()));
    }

    /** 把下拉框选项转换成 SQL 的 ORDER BY 子句 */
    private String resolveOrderBy(int position) {
        switch (position) {
            case 1:
                return MyHelper.COL_SNO + " DESC";
            case 2:
                return MyHelper.COL_NAME + " ASC";
            case 3:
                return MyHelper.COL_MAJOR + " ASC, " + MyHelper.COL_SNO + " ASC";
            case 0:
            default:
                return MyHelper.COL_SNO + " ASC";
        }
    }
}
