package com.example.foodwastereductionapp;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class FoodSharingAdapter extends RecyclerView.Adapter<FoodSharingAdapter.ViewHolder> {

    private final FoodSharingDatabaseHelper dbHelper;
    private List<FoodSharingItem> foodSharingList;
    private boolean isShareMode = false;

    // Constructor
    public FoodSharingAdapter(List<FoodSharingItem> foodSharingList, FoodSharingDatabaseHelper dbHelper) {
        this.foodSharingList = foodSharingList;
        this.dbHelper = dbHelper;
    }

    // Method to toggle share mode and refresh the RecyclerView
    public void setShareMode(boolean shareMode) {
        this.isShareMode = shareMode;
        notifyDataSetChanged();
    }

    // Update data in the adapter
    public void updateFoodSharingList(List<FoodSharingItem> updatedList) {
        this.foodSharingList = updatedList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_food_sharing, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        FoodSharingItem item = foodSharingList.get(position);

        // Bind data to the views
        holder.foodNameTextView.setText(item.getFoodName());
        holder.categoryTextView.setText(item.getCategory());
        holder.quantityTextView.setText(item.getQuantityWithUnit());
        holder.locationTextView.setText(item.getLocation());
        holder.expiryDateTextView.setText(item.getExpiryDate());

        // Set visibility for buttons based on share mode
        if (isShareMode) {
            holder.markAsSharedButton.setVisibility(View.VISIBLE);
            holder.shareButton.setVisibility(View.VISIBLE);
        } else {
            holder.markAsSharedButton.setVisibility(View.GONE);
            holder.shareButton.setVisibility(View.GONE);
        }

        // Mark as Shared button click listener
        holder.markAsSharedButton.setOnClickListener(v -> {
            dbHelper.updateFoodStatus(item.getId(), "Shared");
            Toast.makeText(v.getContext(), "Marked as Shared", Toast.LENGTH_SHORT).show();

            // Remove item and notify adapter
            foodSharingList.remove(position);
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, foodSharingList.size());
        });

        // Share button click listener
        holder.shareButton.setOnClickListener(v -> {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Food Sharing Details");
            shareIntent.putExtra(Intent.EXTRA_TEXT, String.format(
                    "Food Name: %s\nCategory: %s\nQuantity: %s\nLocation: %s\nExpiry Date: %s\nStatus: %s",
                    item.getFoodName(), item.getCategory(), item.getQuantityWithUnit(),
                    item.getLocation(), item.getExpiryDate(), item.getStatus()
            ));
            v.getContext().startActivity(Intent.createChooser(shareIntent, "Share via"));
        });

        // Delete button click listener
        holder.deleteButton.setOnClickListener(v -> {
            dbHelper.deleteFoodItem(item.getId());
            Toast.makeText(v.getContext(), "Item Deleted", Toast.LENGTH_SHORT).show();

            // Remove item and notify adapter
            foodSharingList.remove(position);
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, foodSharingList.size());
        });
    }

    @Override
    public int getItemCount() {
        return foodSharingList.size();
    }

    // ViewHolder class
    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView foodNameTextView, categoryTextView, quantityTextView, locationTextView, expiryDateTextView;
        Button markAsSharedButton, shareButton, deleteButton;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            // Initialize views
            foodNameTextView = itemView.findViewById(R.id.textViewFoodName);
            categoryTextView = itemView.findViewById(R.id.textViewCategory);
            quantityTextView = itemView.findViewById(R.id.textViewQuantity);
            locationTextView = itemView.findViewById(R.id.textViewLocation);
            expiryDateTextView = itemView.findViewById(R.id.textViewExpiryDate);
            markAsSharedButton = itemView.findViewById(R.id.buttonMarkAsShared);
            shareButton = itemView.findViewById(R.id.buttonShare);
            deleteButton = itemView.findViewById(R.id.buttonDelete);
        }
    }
}
