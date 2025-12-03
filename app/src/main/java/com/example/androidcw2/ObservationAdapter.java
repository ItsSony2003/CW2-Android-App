package com.example.androidcw2;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class ObservationAdapter extends RecyclerView.Adapter<ObservationAdapter.ObsViewHolder> {

    private Context context;
    private ArrayList<Observation> list;

    public ObservationAdapter(Context context, ArrayList<Observation> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public ObsViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.observation_card, parent, false);
        return new ObsViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ObsViewHolder holder, int position) {
        Observation obs = list.get(position);

        holder.txtObsDate.setText(obs.date);

        if (obs.comment == null || obs.comment.trim().isEmpty()) {
            holder.txtObsComment.setText("No comment provided.");
        } else {
            holder.txtObsComment.setText(obs.comment);
        }

        holder.btnViewObservation.setOnClickListener(v -> {
            Intent intent = new Intent(context, DetailObservationActivity.class);
            intent.putExtra("observation_id", obs.id);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class ObsViewHolder extends RecyclerView.ViewHolder {
        TextView txtObsDate, txtObsComment;
        com.google.android.material.button.MaterialButton btnViewObservation;

        public ObsViewHolder(@NonNull View itemView) {
            super(itemView);
            txtObsDate = itemView.findViewById(R.id.txtObsDate);
            txtObsComment = itemView.findViewById(R.id.txtObsComment);
            btnViewObservation = itemView.findViewById(R.id.btnViewObservation);
        }
    }
}