package com.example.bookingsystem.admin;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.bookingsystem.R;
import com.example.bookingsystem.objectClass.DeleteRoomAdapter;
import com.example.bookingsystem.objectClass.RoomDetailsAndInformation;
import com.google.firebase.firestore.DocumentChange;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

public class DeleteRoomPage extends AppCompatActivity implements SwipeRefreshLayout.OnRefreshListener {

    TextView cancel;
    RecyclerView roomLists;
    DeleteRoomAdapter adapter;
    List<RoomDetailsAndInformation> roomInfo;
    SwipeRefreshLayout swipeRefreshLayout;
    FirebaseFirestore firestore = FirebaseFirestore.getInstance();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.admin_delete_room_page);

        cancel = findViewById(R.id.cancel);
        roomLists = findViewById(R.id.displayRooms);
        swipeRefreshLayout = findViewById(R.id.swipe);

        swipeRefreshLayout.setOnRefreshListener(this);

        cancel.setOnClickListener(v -> {
            startActivity(new Intent(getApplicationContext(), AdminHomePage.class));
            finish();
        });

        roomList();
    }

    private void roomList() {
        roomInfo = new ArrayList<>();
        adapter = new DeleteRoomAdapter(this, roomInfo);

        roomLists.setHasFixedSize(true);
        roomLists.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false));
        roomLists.setAdapter(adapter);

        firestore.collection("Rooms")
                .addSnapshotListener(new EventListener<QuerySnapshot>() {
                    @Override
                    public void onEvent(@Nullable QuerySnapshot value, @Nullable FirebaseFirestoreException error) {
                        if (error != null) {
                            Log.e("Firestore Error", error.getMessage());
                            return;
                        }

                        roomInfo.clear(); // Clear the previous data
                        for (DocumentSnapshot snapshot: value.getDocuments()) {
                            RoomDetailsAndInformation room = snapshot.toObject(RoomDetailsAndInformation.class);
                            roomInfo.add(room);  // Add new room data
                        }

                        adapter.notifyDataSetChanged();  // Notify the adapter for first floor
                    }
                });
    }

    @Override
    public void onRefresh() {
        roomList();
        swipeRefreshLayout.setRefreshing(false);
    }
}
