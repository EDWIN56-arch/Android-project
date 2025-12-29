package com.example.foodwastereductionapp;

import android.content.Context;

import androidx.work.Worker;
import androidx.work.WorkerParameters;

import java.util.List;

public class CheckExpiringItemsWorker extends Worker {

    private final FoodWasteDatabaseHelper dbHelper;

    public CheckExpiringItemsWorker(Context context, WorkerParameters workerParams) {
        super(context, workerParams);
        dbHelper = new FoodWasteDatabaseHelper(context);
    }

    @Override
    public Result doWork() {
        // Check for expiring items
        List<FoodItem> expiringItems = dbHelper.getExpiringItems();

        // Send notifications for each expiring item
        for (FoodItem item : expiringItems) {
            // You can add a method here to send a notification for each expiring item
            // For now, we'll just log the expiring items
            System.out.println("Expiring Item: " + item.getName() + " expires on " + item.getExpirationDate());
        }

        // Return the result of the worker task
        return Result.success();
    }
}
