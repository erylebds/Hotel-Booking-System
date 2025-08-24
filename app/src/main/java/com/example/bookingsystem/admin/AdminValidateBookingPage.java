package com.example.bookingsystem.admin;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.bookingsystem.R;
import com.example.bookingsystem.startApp.SignUpPage;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Calendar;

public class AdminValidateBookingPage extends AppCompatActivity {

    Button backButton, validateButton;
    TextView name, roomName, validationStatus, bookingNumber, bookedCheckInTime, bookedCheckInDate, validatedCheckInDate, validatedCheckInTime, declineBooking;
    EditText checkInDate, checkInTime, checkOutDate, checkOutTime;
    FirebaseFirestore firestore;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.admin_validation_details_page);

        backButton = findViewById(R.id.backButtonAdmin);
        validateButton = findViewById(R.id.validateButton);
        name = findViewById(R.id.name);
        roomName = findViewById(R.id.roomName);
        validationStatus = findViewById(R.id.validation);
        bookingNumber = findViewById(R.id.bookingNumber);
        bookedCheckInTime = findViewById(R.id.bookedCheckInTime);
        bookedCheckInDate = findViewById(R.id.bookedCheckInDate);
        validatedCheckInDate = findViewById(R.id.validatedCheckInDate);
        validatedCheckInTime = findViewById(R.id.validatedCheckInTime);
        checkInDate = findViewById(R.id.checkInDate);
        checkInTime = findViewById(R.id.checkInTime);
        checkOutDate = findViewById(R.id.checkOutDate);
        checkOutTime = findViewById(R.id.checkOutTime);
        declineBooking = findViewById(R.id.decline);

        firestore = FirebaseFirestore.getInstance();

        //Retrieve data from the previous page
        Intent intent = getIntent();
        name.setText(intent.getStringExtra("name"));
        roomName.setText(intent.getStringExtra("roomName"));
        validationStatus.setText(intent.getStringExtra("validation"));
        bookingNumber.setText(intent.getStringExtra("bookingNumber"));
        bookedCheckInTime.setText(intent.getStringExtra("checkInTime"));
        bookedCheckInDate.setText(intent.getStringExtra("checkInDate"));
        checkInTime.setText(intent.getStringExtra("checkInTime"));
        checkInDate.setText(intent.getStringExtra("checkInDate"));
        checkOutTime.setText(intent.getStringExtra("checkOutTime"));
        checkOutDate.setText(intent.getStringExtra("checkOutDate"));

        checkInDate.setOnClickListener(v -> showDatePicker(checkInDate));
        checkOutDate.setOnClickListener(v -> showDatePicker(checkOutDate));
        checkInTime.setOnClickListener(v -> showTimePicker(checkInTime));
        checkOutTime.setOnClickListener(v -> showTimePicker(checkOutTime));

        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(AdminValidateBookingPage.this, AdminHomePage.class));
                finish();
            }
        });

        validateButton.setOnClickListener(v -> validateBooking());

        declineBooking.setOnClickListener(v -> declineBooking());
    }

    private void validateBooking() {
        String newCheckInDate = checkInDate.getText().toString();
        String newCheckInTime = checkInTime.getText().toString();
        String newCheckOutDate = checkOutDate.getText().toString();
        String newCheckOutTime = checkOutTime.getText().toString();

        validatedCheckInTime.setText(newCheckInTime);
        validatedCheckInDate.setText(newCheckInDate);

        String docID = bookingNumber.getText().toString();

        firestore.collection("Bookings").document(docID).update(
                "validation", "Confirmed",
                "checkInDate", newCheckInDate,
                "checkInTime", newCheckInTime,
                "checkOutDate", newCheckOutDate,
                "checkOutTime", newCheckOutTime

        ).addOnSuccessListener(aVoid -> {
            startActivity(new Intent(getApplicationContext(), AdminHomePage.class));
            finish();

        }).addOnFailureListener(e -> {
            Toast.makeText(getApplicationContext(), e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }

    private void showDatePicker(EditText data) {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this, android.R.style.Theme_DeviceDefault_Dialog, new DatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                month = month + 1;
                data.setText(getMonth(month) + "/" + dayOfMonth + "/" + year);
            }
        }, year, month, day);

        datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);

        // Set the maximum date to two years from now
        Calendar maxDate = Calendar.getInstance();
        maxDate.add(Calendar.YEAR, 1);
        datePickerDialog.getDatePicker().setMaxDate(maxDate.getTimeInMillis());

        datePickerDialog.show();
    }

    private void declineBooking() {
        String docID = bookingNumber.getText().toString();

        firestore.collection("Bookings").document(docID).update("validation", "Cancelled"
        ).addOnSuccessListener(aVoid -> {
            startActivity(new Intent(getApplicationContext(), AdminHomePage.class));
            validationStatus.setText("Cancelled");

        }).addOnFailureListener(e -> {
            Toast.makeText(getApplicationContext(), e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }

    private void showTimePicker(EditText data) {
        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);

        TimePickerDialog timePickerDialog = new TimePickerDialog(this, (view, selectedHour, selectedMinute) -> {
            String selectedTime = String.format("%02d:%02d", selectedHour, selectedMinute);
            data.setText(selectedTime);
        }, hour, minute, true);

        timePickerDialog.show();
    }

    /**
     * Converts the int value of months to string
     * @return  the string value of each month
     * @param month int value of each month
     */
    private String getMonth(int month) {
        if (month == 1)
            return "JAN";

        if (month == 2)
            return "FEB";

        if (month == 3)
            return "MAR";

        if (month == 4)
            return "APR";

        if (month == 5)
            return "MAY";

        if (month == 6)
            return "JUN";

        if (month == 7)
            return "JUL";

        if (month == 8)
            return "AUG";

        if (month == 9)
            return "SEP";

        if (month == 10)
            return "OCT";

        if (month == 11)
            return "NOV";

        if (month == 12)
            return "DEC";

        //Default
        return "JAN";
    }
}
