package com.example.androidcw2;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;

public class HikeAdapter extends RecyclerView.Adapter<HikeAdapter.HikeViewHolder> {

    private Context context;
    private ArrayList<Hike> hikeList;
    MaterialButton detailHikeButton;

    public HikeAdapter(Context context,ArrayList<Hike> hikeList) {
        this.context = context;
        this.hikeList = hikeList;
    }

    @NonNull
    @Override
    public HikeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.hike_card, parent, false);
        return new HikeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HikeViewHolder holder, int position) {
        Hike hike = hikeList.get(position);

        holder.txtHikeName.setText(hike.name);
        holder.txtLocation.setText("Location: " + hike.location);
        holder.txtDate.setText("Date: " + hike.date);
        holder.txtDifficulty.setText("Difficulty: " + hike.difficulty);
        holder.txtWeather.setText("Weather: " + hike.weather);
        holder.txtParking.setText("Parking: " + hike.parking);
        holder.txtLengthDuration.setText(
                "Length: " + hike.length + " km - " +
                        "Duration: " + hike.duration + " hours"
        );

        if (hike.description == null || hike.description.trim().isEmpty()) {
            holder.txtDescription.setText("Description: (none)");
        } else {
            holder.txtDescription.setText("Description: " + hike.description);
        }

        // View details button – wiring for later (you can stub it for now)
        holder.btnViewDetails.setOnClickListener(v -> {
            int pos = holder.getAdapterPosition();
            if (pos == RecyclerView.NO_POSITION) return;

            Hike clicked = hikeList.get(pos);

            Intent intent = new Intent(context, DetailHikeActivity.class);
            intent.putExtra("hike_id", clicked.id);   // only ID
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return hikeList.size();
    }

    static class HikeViewHolder extends RecyclerView.ViewHolder {

        TextView txtHikeName, txtLocation, txtDate, txtDifficulty,
                txtWeather, txtParking, txtLengthDuration, txtDescription;
        MaterialButton btnViewDetails;

        public HikeViewHolder(@NonNull View itemView) {
            super(itemView);

            txtHikeName = itemView.findViewById(R.id.txtHikeName);
            txtLocation = itemView.findViewById(R.id.txtLocation);
            txtDate = itemView.findViewById(R.id.txtDate);
            txtDifficulty = itemView.findViewById(R.id.txtDifficulty);
            txtWeather = itemView.findViewById(R.id.txtWeather);
            txtParking = itemView.findViewById(R.id.txtParking);
            txtLengthDuration = itemView.findViewById(R.id.txtLengthDuration);
            txtDescription = itemView.findViewById(R.id.txtDescription);
            btnViewDetails = itemView.findViewById(R.id.btnViewDetails);
        }
    }
}