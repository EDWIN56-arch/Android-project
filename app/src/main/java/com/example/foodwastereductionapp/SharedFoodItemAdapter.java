package com.example.foodwastereductionapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class SharedFoodItemAdapter extends RecyclerView.Adapter<SharedFoodItemAdapter.SharedFoodItemViewHolder> {

    private final List<SharedFoodItem> sharedFoodItems;

    public SharedFoodItemAdapter(List<SharedFoodItem> sharedFoodItems) {
        this.sharedFoodItems = sharedFoodItems;
    }

    @Override
    public SharedFoodItemViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        // Inflate the custom layout for each item in the RecyclerView
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.shared_food_item_layout, parent, false);
        return new SharedFoodItemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(SharedFoodItemViewHolder holder, int position) {
        // Bind the data to the views in the ViewHolder
        SharedFoodItem foodItem = sharedFoodItems.get(position);
        holder.nameTextView.setText(foodItem.getName());
        holder.expirationDateTextView.setText(foodItem.getExpirationDate());
        holder.descriptionTextView.setText(foodItem.getDescription());
    }

    @Override
    public int getItemCount() {
        // Return the total number of items in the data set
        return sharedFoodItems.size();
    }

    public static class SharedFoodItemViewHolder extends RecyclerView.ViewHolder {
        // Define the views to display each shared food item
        TextView nameTextView;
        TextView expirationDateTextView;
        TextView descriptionTextView;

        public SharedFoodItemViewHolder(View itemView) {
            super(itemView);
            // Initialize the views from the layout
            nameTextView = itemView.findViewById(R.id.foodItemName);
            expirationDateTextView = itemView.findViewById(R.id.foodItemExpirationDate);
            descriptionTextView = itemView.findViewById(R.id.foodItemDescription);
        }
    }
}
