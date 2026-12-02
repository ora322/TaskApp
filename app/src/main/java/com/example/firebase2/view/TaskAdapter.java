package com.example.firebase2.view;

import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.firebase2.R;
import com.example.firebase2.model.TaskItem;
import com.example.firebase2.model.TaskRepository;
import com.firebase.ui.firestore.FirestoreRecyclerAdapter;
import com.firebase.ui.firestore.FirestoreRecyclerOptions;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Locale;

public class TaskAdapter extends FirestoreRecyclerAdapter<TaskItem, TaskAdapter.TaskViewHolder> {

    private static final String TAG = "MyTasks";
    public static final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
    private final TaskRepository repository;

    public TaskAdapter(@NonNull FirestoreRecyclerOptions<TaskItem> options,
                       TaskRepository repository) {
        super(options);
        this.repository = repository;
    }


    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View row = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(row);
    }

    @Override
    protected void onBindViewHolder(@NonNull TaskViewHolder holder,
                                    int position, @NonNull TaskItem task) {
        holder.tvTitle.setText(task.getTitle());
        holder.tvDetails.setText(buildDetails(task));
        holder.cbDone.setChecked(task.isDone());

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(v.getContext(), EditTaskActivity.class);
                intent.putExtra(EditTaskActivity.EXTRA_TASK, task);  // Serializable
                v.getContext().startActivity(intent);
            }
        });

        // OnClick, NOT OnCheckedChange
        holder.cbDone.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                repository.setDone(task, holder.cbDone.isChecked());
            }
        });

    }

    private String buildDetails(TaskItem task) {
        String details = task.getCategory();
        if (task.getDueDate() != null) {   // null = no due date
            details = details + " · עד " + dateFormat.format(task.getDueDate());
        }
        return details;
    }

    // TaskAdapter.java
    @Override
    public void stopListening() {
        int count = getItemCount();
        super.stopListening();
        if (count > 0) {
            notifyItemRangeRemoved(0, count);
        }
    }
    protected static class TaskViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle;
        TextView tvDetails;
        CheckBox cbDone;

        TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDetails = itemView.findViewById(R.id.tvDetails);
            cbDone = itemView.findViewById(R.id.cbDone);
        }
    }
}
