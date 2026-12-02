package com.example.firebase2.model;

import android.content.Context;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.firebase.ui.firestore.FirestoreRecyclerOptions;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

public class TaskRepository {
    private static final String TAG = "From TaskRepository";
    private final Context context;                        // for the Toast
    private final CollectionReference tasksCollection ;
    private FirebaseFirestore db;

    public TaskRepository(Context context) {
        this.context = context;
        // NEW: who is logged in? uid = the ID Authentication gave this user
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        db = FirebaseFirestore.getInstance();
        tasksCollection = db.collection("users").document(uid).collection("tasks");

    }
    public void addTask(TaskItem task) {      // Create
        tasksCollection.add(task)
                .addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
                    @Override
                    public void onSuccess(DocumentReference doc) {
                        Toast.makeText(context, "נשמר בענן", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.e(TAG, "Error adding task", e);
                    }
                });
    }

    public FirestoreRecyclerOptions<TaskItem> getAllTasks() {     // Read
        Query query = tasksCollection
                .orderBy("createdAt", Query.Direction.DESCENDING);
        return new FirestoreRecyclerOptions.Builder<TaskItem>()
                .setQuery(query, TaskItem.class)
                .build();
    }

    // Update: replace the WHOLE document with the object
    public void updateTask(TaskItem task) {
        tasksCollection.document(task.getId())
                .set(task)
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.e(TAG, "Error updating task", e);
                    }
                });
    }

    // Update: change ONE field - the rest stays as it is
    public void setDone(TaskItem task, boolean done) {
        tasksCollection.document(task.getId())
                .update("done", done);
    }
    // Delete: the document is gone. The adapter removes the row by itself
    public void deleteTask(TaskItem task) {
        tasksCollection.document(task.getId())
                .delete()
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.e(TAG, "Error deleting task", e);
                    }
                });
    }

}
