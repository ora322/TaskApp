package com.example.firebase2.view;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.firebase2.R;
import com.example.firebase2.model.TaskItem;
import com.example.firebase2.model.TaskRepository;

import java.util.Calendar;

public class EditTaskActivity extends AppCompatActivity {
    public static final String EXTRA_TASK = "task";  // the name tag
    private TaskItem task;                             // being edited

    private TaskRepository repository;
    private EditText etTitle;
    private EditText etDescription;
    private EditText etCategory;
    private CheckBox cbDone;
    private TextView tvDueDate;
    private Button btnDelete;
    private Button btnPickDate;
    private Button btnSave;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_edit_task);

        repository = new TaskRepository(this);
        task = (TaskItem) getIntent().getSerializableExtra(EXTRA_TASK);

        etTitle = findViewById(R.id.etEditTitle);
        etDescription = findViewById(R.id.etEditDescription);
        etCategory = findViewById(R.id.etEditCategory);
        cbDone = findViewById(R.id.cbEditDone);
        tvDueDate = findViewById(R.id.tvDueDate);
        btnDelete = findViewById(R.id.btnDelete);
        btnPickDate = findViewById(R.id.btnPickDate);
        btnSave = findViewById(R.id.btnSave);

// 2. Show the current values  (CHANGE HERE: your fields)
        etTitle.setText(task.getTitle());
        etDescription.setText(task.getDescription());
        etCategory.setText(task.getCategory());
        cbDone.setChecked(task.isDone());
        showDueDate();          // "בלי תאריך יעד" or dd/MM/yyyy

// 3. the buttons: btnPickDate -> pickDate(), btnSave -> saveTask(),
//    btnDelete -> repository.deleteTask(task); finish();
        btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                repository.deleteTask(task);
                finish();
            }
        });
        btnPickDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pickDate();
            }
        });
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveTask();
                finish();
            }
        });
    }

    private void pickDate() {
        Calendar cal = Calendar.getInstance();          // today...
        if (task.getDueDate() != null) {
            cal.setTime(task.getDueDate());             // ...or the current due date
        }
        DatePickerDialog dialog = new DatePickerDialog(this,
                new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker view, int year, int month, int day) {
                        Calendar picked = Calendar.getInstance();
                        picked.set(year, month, day, 0, 0, 0);   // January = 0
                        task.setDueDate(picked.getTime());        // Calendar -> Date
                        showDueDate();
                    }
                },
                cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH));
        dialog.show();
    }

    private void saveTask() {
        String title = etTitle.getText().toString().trim();
        if (title.isEmpty()) { etTitle.setError("צריך לכתוב שם למשימה"); return; }
        task.setTitle(title);
        task.setDescription(etDescription.getText().toString().trim());
        task.setCategory(etCategory.getText().toString().trim());
        task.setDone(cbDone.isChecked());     // dueDate: set by the date picker
        repository.updateTask(task);          // set(task) - the whole document
    }

    private void showDueDate() {
        if (task.getDueDate() == null) {
            tvDueDate.setText(R.string.no_due_date);     // "בלי תאריך יעד"
        } else {
            tvDueDate.setText(TaskAdapter.dateFormat.format(task.getDueDate()));
        }
    }
}