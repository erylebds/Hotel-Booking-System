package com.example.bookingsystem.objectClass;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bookingsystem.R;

import java.util.List;

public class BookingNotificationAdapter extends RecyclerView.Adapter<BookingNotificationAdapter.NotificationViewHolder> {
    private Context context;
    private List<BookingInformation> notificationsList;

    public BookingNotificationAdapter(Context context, List<BookingInformation> notificationsList) {
        this.context = context;
        this.notificationsList = notificationsList;
    }


    @NonNull
    @Override
    public NotificationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.notification_booking_items, parent, false);
        return new NotificationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NotificationViewHolder holder, int position) {
        BookingInformation notifications = notificationsList.get(position);

        // Default message for pending status
        String message = "";
        if ("pending".equalsIgnoreCase(notifications.getValidation())) {
            message = "Hello, " + notifications.getName() + "! Your booking for room " + notifications.getRoomName() +
                    " booking number " + notifications.getBookingNumber() + "is under review.";
            
        } else if ("confirmed".equalsIgnoreCase(notifications.getValidation())) {
            message = "Hello, " + notifications.getName() + "! Your booking for "
                    + notifications.getRoomName() + "  booking number "
                    + notifications.getBookingNumber() + " is confirmed.";
            
        } else if ("cancelled".equalsIgnoreCase(notifications.getValidation())){
            message = "Hello, " + notifications.getName() + "! Your booking for : " + notifications.getRoomName() + 
                    " booking number " + notifications.getBookingNumber() + " is cancelled.";
        }
        
        holder.notificationMessage.setText(message);


            String status = "Booking request is " + notifications.getValidation();
            holder.bookingStatus.setText(status);

    }

    @Override
    public int getItemCount() {
        return notificationsList.size();
    }

    public static final class NotificationViewHolder extends RecyclerView.ViewHolder {
        TextView bookingStatus, notificationMessage;

        public NotificationViewHolder(@NonNull View itemView) {
            super(itemView);

            bookingStatus = itemView.findViewById(R.id.notificationTitle);
            notificationMessage = itemView.findViewById(R.id.notificationMessage);
        }
    }
}
