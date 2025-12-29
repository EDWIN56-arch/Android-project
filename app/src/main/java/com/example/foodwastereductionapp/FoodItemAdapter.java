package com.example.foodwastereductionapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class FoodItemAdapter extends RecyclerView.Adapter<FoodItemAdapter.ViewHolder> {

    private final List<FoodItem> foodItems;

    // Constructor
    public FoodItemAdapter(List<FoodItem> foodItems) {
        this.foodItems = new ArrayList<>(foodItems);
    }

    // Inflate the layout for each item
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_food, parent, false);
        return new ViewHolder(view);
    }

    // Bind data to the item views
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        FoodItem item = foodItems.get(position);

        holder.nameTextView.setText(item.getName());
        holder.manufactureDateTextView.setText("Manufacture Date: " + item.getManufactureDate());
        holder.expirationDateTextView.setText("Expiration Date: " + item.getExpirationDate());
        holder.quantityTextView.setText("Quantity: " + item.getQuantityWithUnit()); // Updated to show quantity with unit
        holder.descriptionTextView.setText("Description: " + item.getDescription());
    }

    // Return the size of the dataset
    @Override
    public int getItemCount() {
        return foodItems.size();
    }

    // Update food items and notify the adapter
    public void updateFoodItems(List<FoodItem> newFoodItems) {
        this.foodItems.clear();
        this.foodItems.addAll(newFoodItems);
        notifyDataSetChanged();
    }

    // ViewHolder class to hold item views
    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView nameTextView;
        TextView manufactureDateTextView;
        TextView expirationDateTextView;
        TextView quantityTextView;
        TextView descriptionTextView;

        public ViewHolder(View itemView) {
            super(itemView);
            nameTextView = itemView.findViewById(R.id.foodName);
            manufactureDateTextView = itemView.findViewById(R.id.foodManufactureDate);
            expirationDateTextView = itemView.findViewById(R.id.foodExpirationDate);
            quantityTextView = itemView.findViewById(R.id.foodQuantity);
            descriptionTextView = itemView.findViewById(R.id.foodDescription);
        }
    }
}
