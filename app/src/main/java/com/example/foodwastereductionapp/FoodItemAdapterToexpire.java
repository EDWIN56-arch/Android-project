package com.example.foodwastereductionapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/**
 * Adapter for displaying food items that are nearing expiration in a RecyclerView.
 *
 * @since 9
 */
public class FoodItemAdapterToexpire extends RecyclerView.Adapter<FoodItemAdapterToexpire.FoodItemViewHolder> {

    private final List<FoodItemToexpire> foodItemList;

    /**
     * Constructs the adapter with a list of food items.
     *
     * @param foodItemList List of food items nearing expiration.
     * @since 9
     */
    public FoodItemAdapterToexpire(List<FoodItemToexpire> foodItemList) {
        this.foodItemList = foodItemList;
    }

    /**
     * Called when RecyclerView needs a new {@link FoodItemViewHolder}.
     *
     * @param parent   The parent view group.
     * @param viewType The view type of the new view.
     * @return A new instance of {@link FoodItemViewHolder}.
     * @since 9
     */
    @Override
    public FoodItemViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.food_item_to_expire, parent, false);
        return new FoodItemViewHolder(view);
    }

    /**
     * Binds the data of a food item to the view holder.
     *
     * @param holder   The view holder.
     * @param position The position of the item in the list.
     * @since 9
     */
    @Override
    public void onBindViewHolder(FoodItemViewHolder holder, int position) {
        FoodItemToexpire foodItem = foodItemList.get(position);
        holder.foodNameTextView.setText(foodItem.getName());
        holder.expirationDateTextView.setText(formatExpirationDate(foodItem.getExpirationDate()));
    }

    /**
     * Returns the total number of food items in the list.
     *
     * @return The number of food items.
     * @since 9
     */
    @Override
    public int getItemCount() {
        return foodItemList.size();
    }

    /**
     * Formats the expiration date to yyyy/MM/dd.
     *
     * @param rawDate The raw expiration date string.
     * @return The formatted expiration date string.
     * @since 9
     */
    private String formatExpirationDate(String rawDate) {
        // Assuming rawDate is already in yyyy/MM/dd, no changes needed. Otherwise, adjust here.
        return rawDate;
    }

    /**
     * View holder class for food items.
     *
     * @since 9
     */
    public static class FoodItemViewHolder extends RecyclerView.ViewHolder {
        public TextView foodNameTextView;
        public TextView expirationDateTextView;

        /**
         * Constructs the view holder.
         *
         * @param itemView The view representing a single food item.
         * @since 9
         */
        public FoodItemViewHolder(View itemView) {
            super(itemView);
            foodNameTextView = itemView.findViewById(R.id.foodNameTextView);
            expirationDateTextView = itemView.findViewById(R.id.expirationDateTextView);
        }
    }
}
