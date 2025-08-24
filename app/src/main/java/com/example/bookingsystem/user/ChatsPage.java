package com.example.bookingsystem.user;

import android.app.Notification;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.bookingsystem.R;
import com.example.bookingsystem.objectClass.BookingInformation;
import com.example.bookingsystem.objectClass.BookingNotificationAdapter;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

public class ChatsPage extends AppCompatActivity implements SwipeRefreshLayout.OnRefreshListener {

    FrameLayout messages;
    private RecyclerView recyclerView;
    private BookingNotificationAdapter notificationAdapter;
    private List<BookingInformation> bookingList; // Changed from Notifications to BookingInformation
    private FirebaseAuth mAuth;
    FirebaseFirestore firestore;
    SwipeRefreshLayout swipeRefreshLayout;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.user_chats_page);

        messages = findViewById(R.id.messages);
        recyclerView = findViewById(R.id.notifications);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        bookingList = new ArrayList<>(); // Updated to hold BookingInformation
        notificationAdapter = new BookingNotificationAdapter(this, bookingList); // Updated adapter
        recyclerView.setAdapter(notificationAdapter);
        swipeRefreshLayout = findViewById(R.id.swipe);

        firestore = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        loadNotifications();

        messages.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(getApplicationContext(), MessagesPage.class));
                finish();
            }
        });

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);

        // Set the default selected item
        bottomNavigationView.setSelectedItemId(R.id.chat);

        bottomNavigationView.setOnItemSelectedListener(new NavigationBarView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int id = item.getItemId();

                if (id == R.id.chat) { //Chat page by default
                    return true;

                } else if (id == R.id.home) {
                    // Handle chats navigation
                    startActivity(new Intent(getApplicationContext(), HomePage.class));
                    overridePendingTransition(0, 0);
                    return true;

                } else if (id == R.id.favorites) {
                    // Handle payments navigation
                    startActivity(new Intent(getApplicationContext(), FavoritesPage.class));
                    overridePendingTransition(0, 0);
                    return true;

                } else if (id == R.id.profile) {
                    // Handle profile navigation
                    startActivity(new Intent(getApplicationContext(), UserProfilePage.class));
                    overridePendingTransition(0, 0);
                    return true;
                }

                return false;
            }
        });

        swipeRefreshLayout.setOnRefreshListener(this);
    }

    @Override
    public void onRefresh() {
        loadNotifications();
        swipeRefreshLayout.setRefreshing(false);
    }

    private void loadNotifications() {
        String userEmail = mAuth.getCurrentUser().getEmail();
        CollectionReference bookings = firestore.collection("Bookings");

        bookings.whereEqualTo("email", userEmail).get().addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
            @Override
            public void onComplete(@NonNull Task<QuerySnapshot> task) {
                if (task.isSuccessful() && task.getResult() != null) {
                    bookingList.clear();  // Clear the list before adding new notifications

                    for (DocumentSnapshot document : task.getResult()) {
                        // Extract booking information from the document
                        String roomName = document.getString("roomName");
                        String bookingNumber = document.getString("bookingNumber");
                        String status = document.getString("validation"); // Assuming this field is "status"
                        String name = document.getString("name");

                        // Create a new BookingInformation object with the extracted data
                        BookingInformation bookingInfo = new BookingInformation(name, roomName, status, bookingNumber);

                        // Add the booking info to the list
                        bookingList.add(bookingInfo);
                    }

                    // Notify the adapter that the data set has changed
                    notificationAdapter.notifyDataSetChanged();
                } else {
                    Toast.makeText(ChatsPage.this, "Failed to load bookings", Toast.LENGTH_SHORT).show();
                }
                swipeRefreshLayout.setRefreshing(false);  // Stop the refresh animation after data is loaded
            }
        });
    }
}
