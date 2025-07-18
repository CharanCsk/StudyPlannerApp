package com.example.studyplanner;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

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
            int currentPosition = holder.getAdapterPosition();
            if (currentPosition == RecyclerView.NO_POSITION) {
                return;
            }
            FreeTime slotToDelete = freeTimeList.get(currentPosition);

            new AlertDialog.Builder(context)
                    .setTitle("Delete Free Time")
                    .setMessage("Are you sure you want to delete this time slot?")
                    .setPositiveButton("Delete", (dialog, which) -> {
                        new Thread(() -> {
                            db.freeTimeDao().delete(slotToDelete);
                            if (context instanceof FreeTimeActivity) {
                                ((FreeTimeActivity) context).runOnUiThread(() -> {
                                    int latestPosition = holder.getAdapterPosition();
                                    if (latestPosition != RecyclerView.NO_POSITION && latestPosition < freeTimeList.size()) {
                                        if (freeTimeList.get(latestPosition) == slotToDelete) {
                                            freeTimeList.remove(latestPosition);
                                            notifyItemRemoved(latestPosition);
                                        }
                                    } else if (freeTimeList.isEmpty()){
                                        notifyDataSetChanged();
                                    }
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
        notifyDataSetChanged();
    }

    static class FreeTimeViewHolder extends RecyclerView.ViewHolder {
        TextView textView;
        Button deleteButton;

        public FreeTimeViewHolder(@NonNull View itemView) {
            super(itemView);
            textView = itemView.findViewById(R.id.freeTimeLabel);
            deleteButton = itemView.findViewById(R.id.deleteFreeTimeButton);
        }
    }
}
