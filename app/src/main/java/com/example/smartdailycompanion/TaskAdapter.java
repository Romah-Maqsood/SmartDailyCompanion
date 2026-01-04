package com.example.smartdailycompanion;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;
import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    private List<Task> taskList;
    private OnTaskDeleteListener onTaskDeleteListener;

    public interface OnTaskDeleteListener {
        void onTaskDeleted(int position);
    }

    public TaskAdapter(List<Task> taskList, OnTaskDeleteListener listener) {
        this.taskList = taskList;
        this.onTaskDeleteListener = listener;
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        Task task = taskList.get(position);
        holder.taskTitle.setText(task.getTitle());
        holder.taskDescription.setText(task.getDescription());
        holder.taskTime.setText(task.getTimestamp());

        // Decode and set the image if it exists
        if (task.getImageBase64() != null && !task.getImageBase64().isEmpty()) {
            try {
                byte[] decodedString = Base64.decode(task.getImageBase64(), Base64.DEFAULT);
                Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
                holder.taskImage.setImageBitmap(decodedByte);
                holder.taskImage.setVisibility(View.VISIBLE);
            } catch (IllegalArgumentException e) {
                // Handle potential Base64 decoding errors
                holder.taskImage.setVisibility(View.GONE);
            }
        } else {
            holder.taskImage.setVisibility(View.GONE);
        }

        // Handle the delete button click
        holder.deleteButton.setOnClickListener(v -> {
            int currentPosition = holder.getAdapterPosition();
            if (currentPosition != RecyclerView.NO_POSITION) {
                Task taskToDelete = taskList.get(currentPosition);
                String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();

                // Ensure we have a valid task ID before attempting to delete
                if (taskToDelete.getId() != null && !taskToDelete.getId().isEmpty() && userId != null) {
                    // Delete from Firebase
                    FirebaseDatabase.getInstance().getReference("Tasks")
                            .child(userId)
                            .child(taskToDelete.getId())
                            .removeValue()
                            .addOnSuccessListener(aVoid -> {
                                // Firebase deletion successful, notify listener to delete locally
                                if (onTaskDeleteListener != null) {
                                    onTaskDeleteListener.onTaskDeleted(currentPosition);
                                }
                            })
                            .addOnFailureListener(e -> {
                                // Failed to delete from Firebase
                                Toast.makeText(holder.itemView.getContext(), "Failed to delete task: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                            });
                } else {
                    Toast.makeText(holder.itemView.getContext(), "Cannot delete task without a valid ID", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return taskList.size();
    }

    static class TaskViewHolder extends RecyclerView.ViewHolder {
        TextView taskTitle, taskDescription, taskTime;
        ImageView deleteButton, taskImage;

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            taskTitle = itemView.findViewById(R.id.task_title);
            taskDescription = itemView.findViewById(R.id.task_description);
            taskTime = itemView.findViewById(R.id.task_time);
            deleteButton = itemView.findViewById(R.id.delete_button);
            taskImage = itemView.findViewById(R.id.task_image);
        }
    }
}