package com.example.bookingsystem.admin;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.bookingsystem.R;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class EditRoomPage extends AppCompatActivity {

    EditText roomName, roomPrice, roomLocation, roomDetails;
    ImageView roomImageEdit;
    Button saveButton, backPage;
    FirebaseFirestore firestore;
    String originalRoomName;
    Uri newImageUri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.admin_edit_room_page);

        roomName = findViewById(R.id.roomName);
        roomPrice = findViewById(R.id.roomPrice);
        roomLocation = findViewById(R.id.roomLocation);
        roomDetails = findViewById(R.id.roomDetails);
        roomImageEdit = findViewById(R.id.roomImage);
        saveButton = findViewById(R.id.saveButton);
        backPage = findViewById(R.id.backButtonAdmin);

        backPage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(getApplicationContext(), DeleteRoomPage.class));
                finish();
            }
        });

        firestore = FirebaseFirestore.getInstance();

        // Retrieve the room details passed from the adapter
        Intent intent = getIntent();
        originalRoomName = intent.getStringExtra("roomName");
        roomName.setText(originalRoomName);
        roomPrice.setText(intent.getStringExtra("roomPrice"));
        roomLocation.setText(intent.getStringExtra("roomLocation"));
        roomDetails.setText(intent.getStringExtra("roomDetails"));

        String roomImage = intent.getStringExtra("roomImage");
        Glide.with(this).load(roomImage).into(roomImageEdit);  // Display the current image

        // Set up the upload image button
        roomImageEdit.setOnClickListener(v -> openImagePicker());

        // Save updated room details and image
        saveButton.setOnClickListener(v -> saveUpdatedRoomInfo());
    }

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        startActivityForResult(intent, 101);  // You can define your request code
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 101 && resultCode == RESULT_OK && data != null) {
            newImageUri = data.getData();  // Get the selected image URI
            roomImageEdit.setImageURI(newImageUri);  // Display the new image in ImageView
        }
    }

    private void saveUpdatedRoomInfo() {
        // Get the updated data from EditText fields
        String updatedRoomName = roomName.getText().toString();
        String updatedRoomPrice = roomPrice.getText().toString();
        String updatedRoomLocation = roomLocation.getText().toString();
        String updatedRoomDetails = roomDetails.getText().toString();

        if (updatedRoomName.isEmpty() || updatedRoomPrice.isEmpty() || updatedRoomLocation.isEmpty() || updatedRoomDetails.isEmpty()) {
            Toast.makeText(EditRoomPage.this, "All fields are required!", Toast.LENGTH_SHORT).show();
            return;
        }

        // If a new image has been selected, upload it
        if (newImageUri != null) {
            StorageReference storageRef = FirebaseStorage.getInstance().getReference();
            // Create a new reference based on the new room name to avoid collisions
            StorageReference roomImageRef = storageRef.child("Room Uploads/" + updatedRoomName);

            roomImageRef.putFile(newImageUri).addOnSuccessListener(taskSnapshot -> {
                roomImageRef.getDownloadUrl().addOnSuccessListener(uri -> {
                    String newImageUrl = uri.toString();
                    updateRoomInFirestore(updatedRoomName, updatedRoomPrice, updatedRoomLocation, updatedRoomDetails, newImageUrl, true);
                });
            }).addOnFailureListener(e -> {
                Toast.makeText(EditRoomPage.this, "Image upload failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            });
        } else {
            // If no new image is uploaded, keep the old image URL
            updateRoomInFirestore(updatedRoomName, updatedRoomPrice, updatedRoomLocation, updatedRoomDetails, null, false);
        }
    }



    private void updateRoomInFirestore(String updatedRoomName, String updatedRoomPrice, String updatedRoomLocation, String updatedRoomDetails, String imageUrl, boolean isImageUpdated) {
        firestore.collection("Rooms").whereEqualTo("roomName", originalRoomName).get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && !task.getResult().isEmpty()) {
                        // Get the document ID of the room to update
                        String documentID = task.getResult().getDocuments().get(0).getId();

                        // Create a new document with the updated room name
                        Map<String, Object> updatedRoomData = new HashMap<>();
                        updatedRoomData.put("roomName", updatedRoomName);
                        updatedRoomData.put("roomPrice", updatedRoomPrice);
                        updatedRoomData.put("roomLocation", updatedRoomLocation);
                        updatedRoomData.put("roomDetails", updatedRoomDetails);
                        if (isImageUpdated && imageUrl != null) {
                            updatedRoomData.put("roomImage", imageUrl);
                        }

                        // Add the updated room data as a new document
                        firestore.collection("Rooms").document(documentID)
                                .set(updatedRoomData)
                                .addOnSuccessListener(aVoid -> {
                                    // Once new document is created, delete the old document
                                    firestore.collection("Rooms").document(documentID).delete()
                                            .addOnSuccessListener(aVoid1 -> {
                                                Toast.makeText(EditRoomPage.this, "Room details updated and old document deleted.", Toast.LENGTH_SHORT).show();
                                                finish(); // Close the activity and go back
                                            })
                                            .addOnFailureListener(e -> {
                                                Toast.makeText(EditRoomPage.this, "Error deleting old document: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                            });
                                })
                                .addOnFailureListener(e -> {
                                    Toast.makeText(EditRoomPage.this, "Error updating room: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                });
                    } else {
                        Toast.makeText(EditRoomPage.this, "Room not found", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
