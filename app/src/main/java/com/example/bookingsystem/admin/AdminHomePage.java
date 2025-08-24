package com.example.bookingsystem.admin;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.bookingsystem.R;
import com.example.bookingsystem.objectClass.BookingInformation;
import com.example.bookingsystem.objectClass.BookingValidationAdapter;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

public class AdminHomePage extends AppCompatActivity implements SwipeRefreshLayout.OnRefreshListener {

    Button add, delete;
    EditText searchBar;
    RecyclerView recyclerView;
    BookingValidationAdapter adapter;
    List<BookingInformation> bookingList;
    BookingInformation bookings;
    FirebaseFirestore firestore = FirebaseFirestore.getInstance();
    SwipeRefreshLayout swipeRefreshLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.admin_home_page);

        //Implement id functions to variables
        add = findViewById(R.id.addRoom);
        delete = findViewById(R.id.deleteRoom);
        recyclerView = findViewById(R.id.pendingRooms);
        swipeRefreshLayout = findViewById(R.id.swipe);

        swipeRefreshLayout.setOnRefreshListener(this);

        roomListValidations();

        add.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(AdminHomePage.this, AddRoomPage.class));
                finish();
            }
        });

        delete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(AdminHomePage.this, DeleteRoomPage.class));
                finish();
            }
        });

        BottomNavigationView bottomNavigationView = findViewById(R.id.admin_bottom_navigation);

        // Set the default selected item
        bottomNavigationView.setSelectedItemId(R.id.homeAdmin);

        bottomNavigationView.setOnItemSelectedListener(new NavigationBarView.OnItemSelectedListener() {
                @Override
                public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                    int id = item.getItemId();

                    if (id == R.id.homeAdmin) { //Home page by default
                        return true;

                    } else if (id == R.id.chatsAdmin) {
                        // Handle chats navigation
                        startActivity(new Intent(getApplicationContext(), AdminChatsPage.class));
                        overridePendingTransition(0, 0);
                        return true;

                    } else if (id == R.id.paymentsAdmin) {
                        // Handle payments navigation
                        startActivity(new Intent(getApplicationContext(), AdminPaymentsPage.class));
                        overridePendingTransition(0, 0);
                        return true;

                    } else if (id == R.id.profileAdmin) {
                        // Handle profile navigation
                        startActivity(new Intent(getApplicationContext(), AdminProfilePage.class));
                        overridePendingTransition(0, 0);
                        return true;
                    }

                    return false;
                }
            });
    }

    private void roomListValidations() {
        bookingList = new ArrayList<>();
        adapter = new BookingValidationAdapter(this, bookingList);

        recyclerView.setHasFixedSize(true);
        recyclerView.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false));
        recyclerView.setAdapter(adapter);

        firestore.collection("Bookings").addSnapshotListener(new EventListener<QuerySnapshot>() {
            @Override
            public void onEvent(@Nullable QuerySnapshot value, @Nullable FirebaseFirestoreException error) {
                if (error != null) {
                    Log.e("Database Error ", error.getMessage());
                    return;
                }

                bookingList.clear(); //Clear previous data

                for (DocumentSnapshot snapshot : value.getDocuments()) {
                    bookings = snapshot.toObject(BookingInformation.class);
                    bookingList.add(bookings);
                }

                adapter.notifyDataSetChanged();
            }
        });
    }

    @Override
    public void onRefresh() {
        roomListValidations();
        swipeRefreshLayout.setRefreshing(false);
    }
}


