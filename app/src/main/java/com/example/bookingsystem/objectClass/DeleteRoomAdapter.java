package com.example.bookingsystem.objectClass;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.bookingsystem.R;
import com.example.bookingsystem.admin.EditRoomPage;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.List;

public class DeleteRoomAdapter extends RecyclerView.Adapter<DeleteRoomAdapter.DeleteRoomViewHolder> {

    private Context context;
    private List<RoomDetailsAndInformation> roomList;

    public DeleteRoomAdapter(Context context, List<RoomDetailsAndInformation> roomList) {
        this.context = context;
        this.roomList = roomList;
    }

    @NonNull
    @Override
    public DeleteRoomViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.room_items_admin_delete_page, parent, false);
        return new DeleteRoomViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DeleteRoomViewHolder holder, int position) {
        RoomDetailsAndInformation room = roomList.get(position);

        holder.roomName.setText(room.getRoomName());
        holder.roomPrice.setText(room.getRoomPrice());
        holder.roomLocation.setText(room.getRoomLocation());
        holder.roomDetails.setText(room.getRoomDetails());
        Glide.with(context).load(room.getRoomImage()).into(holder.image);

        // Go to room details when clicked
        holder.edit.setOnClickListener(v -> {
            Intent intent = new Intent(context, EditRoomPage.class);
            intent.putExtra("roomName", room.getRoomName());
            intent.putExtra("roomPrice", room.getRoomPrice());
            intent.putExtra("roomDetails", room.getRoomDetails());
            intent.putExtra("roomLocation", room.getRoomLocation());
            intent.putExtra("roomImage", room.getRoomImage());
            context.startActivity(intent);
        });

        holder.delete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String roomTitle = room.getRoomName();

                FirebaseFirestore firestore = FirebaseFirestore.getInstance();

                firestore.collection("Rooms").whereEqualTo("roomName", roomTitle).get().addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful() && !task.getResult().isEmpty()) {
                            for (QueryDocumentSnapshot documentSnapshot: task.getResult()) {
                                String documentID = documentSnapshot.getId();

                                firestore.collection("Rooms").document(documentID).delete().addOnSuccessListener(new OnSuccessListener<Void>() {
                                    @Override
                                    public void onSuccess(Void unused) {
                                        StorageReference storage =  FirebaseStorage.getInstance().getReferenceFromUrl(room.getRoomImage());
                                        storage.delete();

                                        int adapterPosition = holder.getAdapterPosition();

                                        if (adapterPosition != RecyclerView.NO_POSITION) {
                                            roomList.remove(adapterPosition);
                                            notifyItemRemoved(adapterPosition);
                                            notifyItemRangeChanged(adapterPosition, roomList.size());

                                            Toast.makeText(context, "Room Deleted Successfully", Toast.LENGTH_SHORT).show();
                                        }
                                    }
                                }).addOnFailureListener(new OnFailureListener() {
                                    @Override
                                    public void onFailure(@NonNull Exception e) {
                                        Toast.makeText(context, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                    }
                                }).addOnFailureListener(new OnFailureListener() {
                                    @Override
                                    public void onFailure(@NonNull Exception e) {
                                        Toast.makeText(context, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                    }
                                });
                            }
                        }
                    }
                });
            }
        });
    }

    @Override
    public int getItemCount() {
        return roomList.size();
    }

    public static final class DeleteRoomViewHolder extends RecyclerView.ViewHolder {
        ImageView image, edit, delete;
        TextView roomName, roomLocation, roomDetails, roomPrice;

        public DeleteRoomViewHolder(@NonNull View itemView) {
            super(itemView);

            image = itemView.findViewById(R.id.roomImage);
            roomName = itemView.findViewById(R.id.roomTitle);
            roomPrice = itemView.findViewById(R.id.roomPrice);
            roomLocation = itemView.findViewById(R.id.roomLocation);
            roomDetails = itemView.findViewById(R.id.roomDetails);
            edit = itemView.findViewById(R.id.edit);
            delete = itemView.findViewById(R.id.delete);
        }
    }
}



