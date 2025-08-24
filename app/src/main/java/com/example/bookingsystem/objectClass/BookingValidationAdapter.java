package com.example.bookingsystem.objectClass;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bookingsystem.R;
import com.example.bookingsystem.admin.AdminValidateBookingPage;

import java.util.List;

public class BookingValidationAdapter extends RecyclerView.Adapter<BookingValidationAdapter.ValidationViewHolder> {
    private Context context;
    private List<BookingInformation> bookingList;

    public BookingValidationAdapter(Context context, List<BookingInformation> bookingList) {
        this.context = context;
        this.bookingList = bookingList;
    }


    @NonNull
    @Override
    public BookingValidationAdapter.ValidationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.room_validation_items_admin_page, parent, false);
        return new ValidationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookingValidationAdapter.ValidationViewHolder holder, int position) {
        BookingInformation bookingInformation = bookingList.get(position);

        holder.name.setText(bookingInformation.getName());
        holder.roomName.setText(bookingInformation.getRoomName());
        holder.checkInDate.setText(bookingInformation.getCheckInDate());
        holder.checkInTime.setText(bookingInformation.getCheckInTime());
        holder.validation.setText(bookingInformation.getValidation());
        holder.bookingNumber.setText(bookingInformation.getBookingNumber());

        // Set background color based on the validation status
        String status = bookingInformation.getValidation();
        if ("Confirmed".equalsIgnoreCase(status)) {
            holder.validation.setBackgroundColor(holder.itemView.getContext().getResources().getColor(R.color.green));
        } else if ("Cancelled".equalsIgnoreCase(status)) {
            holder.validation.setBackgroundColor(holder.itemView.getContext().getResources().getColor(R.color.red));
        } else {
            // Default background color for other statuses
            holder.validation.setBackgroundColor(holder.itemView.getContext().getResources().getColor(R.color.beige));
        }

        holder.itemView.setOnClickListener(v -> {
            // Check if the booking status is confirmed
            if ("Confirmed".equalsIgnoreCase(bookingInformation.getValidation())) {
                // If confirmed, do not allow the admin to change it, and show a message or toast
                Toast.makeText(context, "This booking is already confirmed and cannot be changed.", Toast.LENGTH_SHORT).show();

            } else {
                // If not confirmed, navigate to the validation page
                Intent intent = new Intent(context, AdminValidateBookingPage.class);
                intent.putExtra("name", bookingInformation.getName());
                intent.putExtra("roomName", bookingInformation.getRoomName());
                intent.putExtra("checkInDate", bookingInformation.getCheckInDate());
                intent.putExtra("checkInTime", bookingInformation.getCheckInTime());
                intent.putExtra("validation", bookingInformation.getValidation());
                intent.putExtra("bookingNumber", bookingInformation.getBookingNumber());
                intent.putExtra("checkOutDate", bookingInformation.getCheckOutDate());
                intent.putExtra("checkOutTime", bookingInformation.getCheckOutTime());

                context.startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return bookingList.size();
    }

    public static final class ValidationViewHolder extends RecyclerView.ViewHolder {
        TextView name, roomName, checkInDate, checkInTime, validation, bookingNumber;

        public ValidationViewHolder(@NonNull View itemView) {
            super(itemView);

            name = itemView.findViewById(R.id.name);
            roomName = itemView.findViewById(R.id.roomName);
            checkInDate = itemView.findViewById(R.id.checkInDate);
            checkInTime = itemView.findViewById(R.id.checkInTime);
            validation = itemView.findViewById(R.id.validation);
            bookingNumber = itemView.findViewById(R.id.bookingNumber);
        }
    }
}
