package com.example.foodwastereductionapp;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class FoodExcessAdapter extends RecyclerView.Adapter<FoodExcessAdapter.ViewHolder> {

    private final List<FoodSharingItem> foodList;
    private final OnFoodExcessActionListener actionListener;
    private final Context context;
    private boolean isShareModeEnabled = false;

    public FoodExcessAdapter(Context context, List<FoodSharingItem> foodList, OnFoodExcessActionListener listener) {
        this.context = context;
        this.foodList = foodList;
        this.actionListener = listener;
    }

    public void setShareMode(boolean shareMode) {
        isShareModeEnabled = shareMode;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.food_item_layout, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        FoodSharingItem foodItem = foodList.get(position);

        // Set food item details in the ViewHolder
        holder.foodNameTextView.setText(foodItem.getFoodName());
        holder.foodStatusTextView.setText("Status: " + foodItem.getStatus());

        // Toggle the visibility of the share button based on share mode
        holder.shareButton.setVisibility(isShareModeEnabled ? View.VISIBLE : View.GONE);

        // Handle the Share button click
        holder.shareButton.setOnClickListener(v -> {
            Intent intent = new Intent(context, ShareDetailsActivity.class);
            intent.putExtra("food_name", foodItem.getFoodName()); // Ensure "food_name" is used as the key
            context.startActivity(intent);
        });


        // Handle the Delete button click
        holder.deleteButton.setOnClickListener(v -> {
            if (actionListener != null) {
                actionListener.onDelete(foodItem);
            }
        });
    }

    @Override
    public int getItemCount() {
        return foodList.size();
    }

    public interface OnFoodExcessActionListener {
        void onMarkAsShared(FoodSharingItem foodItem);

        void onDelete(FoodSharingItem foodItem);
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView foodNameTextView;
        TextView foodStatusTextView;
        Button shareButton;
        Button deleteButton;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            foodNameTextView = itemView.findViewById(R.id.textViewFoodName);
            foodStatusTextView = itemView.findViewById(R.id.textViewFoodStatus);
            shareButton = itemView.findViewById(R.id.buttonShare);
            deleteButton = itemView.findViewById(R.id.buttonDelete);
        }
    }
}
