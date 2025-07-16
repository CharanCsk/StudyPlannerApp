package com.example.studyplanner;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button; // <--- IMPORT android.widget.Button
import android.widget.TextView;
// Remove 'import android.widget.ImageButton;' if it's no longer needed elsewhere,
// or keep if other parts of your app use it. For this specific change,
// we are replacing ImageButton with Button for deleteButton.

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

public class FreeTimeAdapter extends RecyclerView.Adapter<FreeTimeAdapter.FreeTimeViewHolder> {

    private List<FreeTime> freeTimeList;
    private final AppDatabase db;
    private final Context context;

    public FreeTimeAdapter(Context context, List<FreeTime> freeTimeList) {
        this.context = context;
        this.freeTimeList = freeTimeList;
        this.db = AppDatabase.getInstance(context);
    }

    @NonNull
    @Override
    public FreeTimeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_free_time, parent, false);
        return new FreeTimeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FreeTimeViewHolder holder, int position) {
        FreeTime currentSlot = freeTimeList.get(position);
        String displayText = String.format(Locale.getDefault(), "%s: %s - %s",
                currentSlot.dayOfWeek, currentSlot.fromTime, currentSlot.toTime);
        holder.textView.setText(displayText);

        holder.deleteButton.setOnClickListener(v -> {
            // Ensure holder.getAdapterPosition() is valid before using it
            int currentPosition = holder.getAdapterPosition();
            if (currentPosition == RecyclerView.NO_POSITION) {
                return; // Item might have been removed already
            }
            FreeTime slotToDelete = freeTimeList.get(currentPosition); // Get the correct slot

            new AlertDialog.Builder(context)
                    .setTitle("Delete Free Time")
                    .setMessage("Are you sure you want to delete this time slot?")
                    .setPositiveButton("Delete", (dialog, which) -> {
                        new Thread(() -> {
                            db.freeTimeDao().delete(slotToDelete); // Use slotToDelete
                            // Ensure context is still valid and is an instance of FreeTimeActivity
                            if (context instanceof FreeTimeActivity) {
                                ((FreeTimeActivity) context).runOnUiThread(() -> {
                                    // Check again for position validity, as list might change
                                    int latestPosition = holder.getAdapterPosition();
                                    if (latestPosition != RecyclerView.NO_POSITION && latestPosition < freeTimeList.size()) {
                                        if (freeTimeList.get(latestPosition) == slotToDelete) { // Double check item
                                            freeTimeList.remove(latestPosition);
                                            notifyItemRemoved(latestPosition);
                                            // Optional: notifyItemRangeChanged if positions below shift
                                            // notifyItemRangeChanged(latestPosition, freeTimeList.size());
                                        }
                                    } else if (freeTimeList.isEmpty()){
                                        // Handle case where the list became empty
                                        notifyDataSetChanged(); // Or a more specific notification
                                    }
                                    // Consider updating the whole list if multiple changes might occur
                                    // or if positions are hard to track
                                });
                            }
                        }).start();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }

    @Override
    public int getItemCount() {
        return freeTimeList.size();
    }

    public void updateData(List<FreeTime> newFreeTimeList) {
        this.freeTimeList.clear();
        this.freeTimeList.addAll(newFreeTimeList);
        notifyDataSetChanged(); // This is generally safe but can be inefficient for large lists.
        // Consider using DiffUtil for better performance with dynamic list updates.
    }

    static class FreeTimeViewHolder extends RecyclerView.ViewHolder {
        TextView textView;
        Button deleteButton; // <--- TYPE CHANGED HERE from ImageButton to Button

        public FreeTimeViewHolder(@NonNull View itemView) {
            super(itemView);
            textView = itemView.findViewById(R.id.freeTimeLabel);
            deleteButton = itemView.findViewById(R.id.deleteFreeTimeButton); // This should now work
        }
    }
}
