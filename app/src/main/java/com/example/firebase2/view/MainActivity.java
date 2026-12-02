package com.example.firebase2.view;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;

import com.example.firebase2.R;
import com.example.firebase2.model.AuthRepository;
import com.example.firebase2.model.TaskItem;
import com.example.firebase2.model.TaskRepository;
import com.google.firebase.auth.FirebaseAuth;


public class MainActivity extends AppCompatActivity {
    private final ArrayList<TaskItem> tasks = new ArrayList<>();
    private TaskRepository repository;
    private EditText etTitle;
    private RecyclerView rvTasks;
    private TaskAdapter adapter;
    private Button btnAdd, btnLogout;
    private TextView tvEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etTitle = findViewById(R.id.etTitle);
        rvTasks = findViewById(R.id.rvTasks);
        btnAdd = findViewById(R.id.btnAdd);
        btnLogout = findViewById(R.id.btnLogout);
        tvEmail= findViewById(R.id.tvEmail);
        AuthRepository auth =new AuthRepository();
        String email= auth.getEmail();
        tvEmail.setText(email);
        repository = new TaskRepository(this);
        setupRecyclerView();

        btnAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                addTask();
            }
        });
        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AuthRepository authRepository = new AuthRepository();
                authRepository.logout();
                startActivity(new Intent(MainActivity.this, LoginActivity.class));
            }
        });

    }

    private void setupRecyclerView() {
        // The repository says WHICH tasks; the adapter shows them
        adapter = new TaskAdapter(repository.getAllTasks(), repository);

        // The LayoutManager decides HOW the rows are arranged (here: one under the other)
        rvTasks.setLayoutManager(new LinearLayoutManager(this));
        rvTasks.setAdapter(adapter);
    }

    private void addTask() {
        String title = etTitle.getText().toString().trim();
        if (title.isEmpty()) {
            etTitle.setError("צריך לכתוב שם למשימה");
            return;
        }
        TaskItem task = new TaskItem(title, "", "כללי", null);
        repository.addTask(task);
        etTitle.setText("");
    }

    @Override
    protected void onStop() {
        adapter.stopListening();
        //adapter.notifyDataSetChanged();
        super.onStop();
    }

    @Override
    protected void onStart() {
        super.onStart();
        //adapter.notifyDataSetChanged();
        adapter.startListening();
    }

}
