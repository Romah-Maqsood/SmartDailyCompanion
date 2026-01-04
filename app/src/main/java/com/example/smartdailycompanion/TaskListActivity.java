package com.example.smartdailycompanion;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class TaskListActivity extends BaseActivity {

    private RecyclerView taskRecyclerView;
    private TaskAdapter taskAdapter;
    private List<Task> taskList;
    private SharedPreferences sharedPreferences;
    private SharedPreferences.Editor editor;
    private Gson gson;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_list);

        sharedPreferences = getSharedPreferences("TaskPrefs", MODE_PRIVATE);
        editor = sharedPreferences.edit();
        gson = new Gson();

        taskRecyclerView = findViewById(R.id.task_recyclerview);
        taskRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        loadTasks();
        setupBottomNavigation();
    }

    @Override
    protected int getNavigationMenuItemId() {
        return R.id.navigation_tasks;
    }

    private void loadTasks() {
        String tasksJson = sharedPreferences.getString("tasks", "[]");
        Type taskListType = new TypeToken<ArrayList<Task>>(){}.getType();
        taskList = gson.fromJson(tasksJson, taskListType);

        if (taskList == null) {
            taskList = new ArrayList<>();
        }

        if (taskList.isEmpty()) {
            Toast.makeText(this, "No tasks found. Add some tasks first!", Toast.LENGTH_SHORT).show();
        }

        taskAdapter = new TaskAdapter(taskList, new TaskAdapter.OnTaskDeleteListener() {
            @Override
            public void onTaskDeleted(int position) {
                // Remove the task from the list
                taskList.remove(position);
                // Update the adapter
                taskAdapter.notifyItemRemoved(position);
                // Save the updated list to SharedPreferences
                saveTasksToSharedPreferences();
                // Show success message
                Toast.makeText(TaskListActivity.this, "Task deleted successfully", Toast.LENGTH_SHORT).show();
            }
        });
        taskRecyclerView.setAdapter(taskAdapter);
    }

    private void saveTasksToSharedPreferences() {
        String tasksJson = gson.toJson(taskList);
        editor.putString("tasks", tasksJson);
        editor.apply();
    }
}