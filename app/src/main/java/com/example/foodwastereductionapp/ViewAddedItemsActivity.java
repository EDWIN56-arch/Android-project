package com.example.foodwastereductionapp;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class ViewAddedItemsActivity extends AppCompatActivity {

    private FoodWasteDatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_added_items);

        dbHelper = new FoodWasteDatabaseHelper(this);

        TableLayout tableLayout = findViewById(R.id.itemsTable);

        // Retrieve data from the database
        Cursor cursor = dbHelper.getAllFoodItems();

        int rowNumber = 1; // Start numbering from 1

        if (cursor != null) {
            while (cursor.moveToNext()) {
                TableRow tableRow = new TableRow(this);

                // Create columns for each field
                TextView numberColumn = new TextView(this);
                numberColumn.setText(String.valueOf(rowNumber++));
                numberColumn.setPadding(8, 8, 8, 8);

                TextView nameColumn = new TextView(this);
                nameColumn.setText(cursor.getString(cursor.getColumnIndexOrThrow(FoodWasteDatabaseHelper.COLUMN_NAME)));
                nameColumn.setPadding(8, 8, 8, 8);

                TextView manufactureDateColumn = new TextView(this);
                manufactureDateColumn.setText(cursor.getString(cursor.getColumnIndexOrThrow(FoodWasteDatabaseHelper.COLUMN_MANUFACTURE_DATE)));
                manufactureDateColumn.setPadding(8, 8, 8, 8);

                TextView expirationDateColumn = new TextView(this);
                expirationDateColumn.setText(cursor.getString(cursor.getColumnIndexOrThrow(FoodWasteDatabaseHelper.COLUMN_EXPIRATION_DATE)));
                expirationDateColumn.setPadding(8, 8, 8, 8);

                TextView quantityColumn = new TextView(this);
                quantityColumn.setText(cursor.getString(cursor.getColumnIndexOrThrow(FoodWasteDatabaseHelper.COLUMN_QUANTITY)) + " " +
                        cursor.getString(cursor.getColumnIndexOrThrow(FoodWasteDatabaseHelper.COLUMN_UNIT)));
                quantityColumn.setPadding(8, 8, 8, 8);

                TextView descriptionColumn = new TextView(this);
                descriptionColumn.setText(cursor.getString(cursor.getColumnIndexOrThrow(FoodWasteDatabaseHelper.COLUMN_DESCRIPTION)));
                descriptionColumn.setPadding(8, 8, 8, 8);

                // Add columns to the row
                tableRow.addView(numberColumn);
                tableRow.addView(nameColumn);
                tableRow.addView(manufactureDateColumn);
                tableRow.addView(expirationDateColumn);
                tableRow.addView(quantityColumn);
                tableRow.addView(descriptionColumn);

                // Add row to the table
                tableLayout.addView(tableRow);
            }
            cursor.close(); // Close the cursor after use
        }
    }
}
