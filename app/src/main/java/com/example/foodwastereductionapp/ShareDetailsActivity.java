package com.example.foodwastereductionapp;

import android.Manifest;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.os.ParcelFileDescriptor;
import android.print.PageRange;
import android.print.PrintAttributes;
import android.print.PrintDocumentAdapter;
import android.print.PrintDocumentInfo;
import android.print.PrintManager;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.regex.Pattern;

public class ShareDetailsActivity extends AppCompatActivity {

    private EditText editSenderName, editReceiverName, editSenderPhoneNumber, editReceiverPhoneNumber;
    private EditText editPickupLocation, editPickupTime;
    private Button buttonShare, buttonViewSharedItem, buttonGenerateReceipt;

    private String senderName, receiverName, senderPhone, receiverPhone, pickupLocation, pickupTime, foodName;

    private final ArrayList<String> sharedFoodItems = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_share_details);

        // Initialize views
        editSenderName = findViewById(R.id.editSenderName);
        editReceiverName = findViewById(R.id.editReceiverName);
        editSenderPhoneNumber = findViewById(R.id.editSenderPhoneNumber);
        editReceiverPhoneNumber = findViewById(R.id.editReceiverPhoneNumber);
        editPickupLocation = findViewById(R.id.editPickupLocation);
        editPickupTime = findViewById(R.id.editPickupTime);
        buttonShare = findViewById(R.id.buttonShare);
        buttonViewSharedItem = findViewById(R.id.buttonViewSharedItem);
        buttonGenerateReceipt = findViewById(R.id.buttonGenerateReceipt);

        // Retrieve the food name from the intent
        foodName = getIntent().getStringExtra("food_name");

        // Display the food name (ensure there is a TextView with the correct ID in the layout)
        TextView foodNameTextView = findViewById(R.id.textViewFoodName);
        if (foodName != null) {
            foodNameTextView.setText(foodName); // Set the food name in the TextView
        } else {
            foodNameTextView.setText("No food item selected"); // Handle null case
        }

        // Request storage permission
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, 1);
        }

        // Set time picker for pickup time
        editPickupTime.setOnClickListener(v -> {
            TimePickerDialog timePickerDialog = new TimePickerDialog(this, (view, hourOfDay, minute) -> {
                // Determine AM or PM
                String period = (hourOfDay >= 12) ? "PM" : "AM";

                // Convert to 12-hour format
                int hour = (hourOfDay > 12) ? (hourOfDay - 12) : (hourOfDay == 0 ? 12 : hourOfDay);

                // Format the time without leading zeros for hours
                String formattedTime = String.format("%d:%02d %s", hour, minute, period);
                editPickupTime.setText(formattedTime);
            }, 12, 0, false); // Use 12-hour format

            timePickerDialog.show();
        });

        // Handle Share button click
        buttonShare.setOnClickListener(v -> {
            if (validateInputs()) {
                // Create a string with the food item details
                String foodItemDetails = "Sender Name: " + senderName + "\n" +
                        "Receiver Name: " + receiverName + "\n" +
                        "Sender Phone: " + senderPhone + "\n" +
                        "Receiver Phone: " + receiverPhone + "\n" +
                        "Pickup Location: " + pickupLocation + "\n" +
                        "Pickup Time: " + pickupTime;

                // Add the new food item details to the sharedFoodItems list
                sharedFoodItems.add(foodItemDetails);

                Toast.makeText(this, "Item shared successfully!\n" + foodItemDetails, Toast.LENGTH_LONG).show();
            }
        });

        // Handle View Shared Item button click
        buttonViewSharedItem.setOnClickListener(v -> {
            if (validateInputs()) {
                showDetailsDialog(getFormattedDetails());
            }
        });

        // Handle Generate Receipt button click
        buttonGenerateReceipt.setOnClickListener(v -> {
            if (validateInputs()) {
                displayReceipt(getFormattedDetails());
            }
        });
    }

    // Validate user inputs
    private boolean validateInputs() {
        senderName = editSenderName.getText().toString().trim();
        receiverName = editReceiverName.getText().toString().trim();
        senderPhone = editSenderPhoneNumber.getText().toString().trim();
        receiverPhone = editReceiverPhoneNumber.getText().toString().trim();
        pickupLocation = editPickupLocation.getText().toString().trim();
        pickupTime = editPickupTime.getText().toString().trim();

        if (senderName.isEmpty() || receiverName.isEmpty() ||
                senderPhone.isEmpty() || receiverPhone.isEmpty() || pickupLocation.isEmpty() ||
                pickupTime.isEmpty()) {
            Toast.makeText(this, "All fields are required.", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (!Pattern.matches("^\\d{10}$", senderPhone) || !Pattern.matches("^\\d{10}$", receiverPhone)) {
            Toast.makeText(this, "Phone numbers must be in the format 0758556123.", Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }

    // Get formatted details as a string for receipt
    private String getFormattedDetails() {
        return "Food Name: " + foodName + "\n" +
                "Sender Name: " + senderName + "\n" +
                "Receiver Name: " + receiverName + "\n" +
                "Sender Phone: " + senderPhone + "\n" +
                "Receiver Phone: " + receiverPhone + "\n" +
                "Pickup Location: " + pickupLocation + "\n" +
                "Pickup Time: " + pickupTime;
    }

    // Show details dialog
    private void showDetailsDialog(String details) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Shared Item Details");
        builder.setMessage(details);
        builder.setPositiveButton("Close", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    // Display receipt with formatted details and enhanced design
    private void displayReceipt(String receiptContent) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Receipt");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(20, 20, 20, 20);
        layout.setBackgroundColor(Color.parseColor("#f5f5f5")); // Light gray background for the layout

        // Add a decorative border
        LinearLayout receiptContainer = new LinearLayout(this);
        receiptContainer.setOrientation(LinearLayout.VERTICAL);
        receiptContainer.setBackgroundColor(Color.WHITE);
        receiptContainer.setPadding(15, 15, 15, 15);
        receiptContainer.setBackground(ContextCompat.getDrawable(this, R.drawable.border)); // Border drawable

        // Header for the receipt
        TextView header = new TextView(this);
        header.setText("Food Sharing Program");
        header.setTextSize(18);
        header.setTextColor(Color.parseColor("#4CAF50")); // Green color for header
        header.setPadding(10, 10, 10, 20);
        header.setGravity(Gravity.CENTER);
        header.setTypeface(null, Typeface.BOLD);

        // Receipt content section
        TextView textViewReceipt = new TextView(this);
        textViewReceipt.setText(receiptContent);
        textViewReceipt.setTextSize(14);
        textViewReceipt.setPadding(10, 10, 10, 10);
        textViewReceipt.setTextColor(Color.DKGRAY);

        // Footer for additional message
        TextView footer = new TextView(this);
        footer.setText("Thank you for sharing! Together, we reduce food waste.");
        footer.setTextSize(12);
        footer.setTextColor(Color.GRAY);
        footer.setPadding(10, 20, 10, 10);
        footer.setGravity(Gravity.CENTER);

        // Add components to receipt container
        receiptContainer.addView(header);
        receiptContainer.addView(textViewReceipt);
        receiptContainer.addView(footer);

        // Add buttons for Print and Download
        Button buttonPrint = new Button(this);
        buttonPrint.setText("Print");
        buttonPrint.setTextColor(Color.WHITE);
        buttonPrint.setBackgroundColor(Color.parseColor("#4CAF50")); // Green button
        buttonPrint.setOnClickListener(v -> printReceipt(receiptContent));

        // Add all components to the main layout
        layout.addView(receiptContainer);
        layout.addView(buttonPrint);

        builder.setView(layout);
        builder.setNegativeButton("Close", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    // Print receipt
    private void printReceipt(String receiptContent) {
        PrintManager printManager = (PrintManager) getSystemService(Context.PRINT_SERVICE);
        if (printManager != null) {
            printManager.print("Receipt", new PrintDocumentAdapter() {
                @Override
                public void onLayout(PrintAttributes oldAttributes, PrintAttributes newAttributes, CancellationSignal cancellationSignal, LayoutResultCallback callback, Bundle extras) {
                    PrintDocumentInfo info = new PrintDocumentInfo.Builder("receipt.pdf")
                            .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                            .setPageCount(1)
                            .build();
                    callback.onLayoutFinished(info, true);
                }

                @Override
                public void onWrite(PageRange[] pages, ParcelFileDescriptor destination, CancellationSignal cancellationSignal, WriteResultCallback callback) {
                    PdfDocument pdfDocument = new PdfDocument();
                    PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(300, 600, 1).create();
                    PdfDocument.Page page = pdfDocument.startPage(pageInfo);

                    Paint paint = new Paint();
                    Paint titlePaint = new Paint();
                    titlePaint.setTextSize(18);
                    titlePaint.setColor(Color.BLUE);
                    titlePaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));

                    Paint sectionPaint = new Paint();
                    sectionPaint.setTextSize(14);
                    sectionPaint.setColor(Color.BLACK);

                    int yPosition = 40; // Start position for the first line

                    // Draw the title
                    page.getCanvas().drawText("Food Sharing Program", 80, yPosition, titlePaint);
                    yPosition += 30;

                    // Draw a separator line
                    paint.setColor(Color.LTGRAY);
                    paint.setStrokeWidth(1);
                    page.getCanvas().drawLine(10, yPosition, 290, yPosition, paint);
                    yPosition += 20;

                    // Draw receipt content
                    for (String line : receiptContent.split("\n")) {
                        page.getCanvas().drawText(line, 20, yPosition, sectionPaint);
                        yPosition += 25;
                    }

                    pdfDocument.finishPage(page);

                    // Write the document to the provided file descriptor
                    try {
                        pdfDocument.writeTo(new FileOutputStream(destination.getFileDescriptor()));
                        callback.onWriteFinished(new PageRange[]{PageRange.ALL_PAGES});
                    } catch (IOException e) {
                        callback.onWriteFailed(e.getMessage());
                    } finally {
                        pdfDocument.close();
                    }
                }
            }, null);
        }
    }
}