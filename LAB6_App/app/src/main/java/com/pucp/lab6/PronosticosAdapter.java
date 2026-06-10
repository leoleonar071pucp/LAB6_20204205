package com.pucp.lab6;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class PronosticosAdapter extends RecyclerView.Adapter<PronosticosAdapter.ViewHolder> {

    private List<Pronostico> pronosticos;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Pronostico pronostico);
    }

    public PronosticosAdapter(List<Pronostico> pronosticos, OnItemClickListener listener) {
        this.pronosticos = pronosticos;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_pronostico, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Pronostico pronostico = pronosticos.get(position);
        holder.bind(pronostico, listener);
    }

    @Override
    public int getItemCount() {
        return pronosticos.size();
    }

    public void setPronosticos(List<Pronostico> pronosticos) {
        this.pronosticos = pronosticos;
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        private TextView txtDate;
        private TextView txtStatus;
        private TextView txtTeamA;
        private TextView txtTeamB;
        private TextView txtScore;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtDate = itemView.findViewById(R.id.txtDate);
            txtStatus = itemView.findViewById(R.id.txtStatus);
            txtTeamA = itemView.findViewById(R.id.txtTeamA);
            txtTeamB = itemView.findViewById(R.id.txtTeamB);
            txtScore = itemView.findViewById(R.id.txtScore);
        }

        public void bind(final Pronostico pronostico, final OnItemClickListener listener) {
            txtDate.setText(pronostico.getFechaPartido());
            txtTeamA.setText(pronostico.getSeleccionA());
            txtTeamB.setText(pronostico.getSeleccionB());
            txtScore.setText("Pronóstico: " + pronostico.getGolesA() + " - " + pronostico.getGolesB());
            
            String status = pronostico.getEstado();
            txtStatus.setText(status);

            // Change colors based on state
            if ("Acertado".equalsIgnoreCase(status)) {
                txtStatus.setTextColor(Color.parseColor("#2E7D32"));
                txtStatus.setBackgroundColor(Color.parseColor("#E8F5E9"));
            } else if ("Fallado".equalsIgnoreCase(status)) {
                txtStatus.setTextColor(Color.parseColor("#C62828"));
                txtStatus.setBackgroundColor(Color.parseColor("#FFEBEE"));
            } else { // Pendiente
                txtStatus.setTextColor(Color.parseColor("#E65100"));
                txtStatus.setBackgroundColor(Color.parseColor("#FFE082"));
            }

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onItemClick(pronostico);
                }
            });
        }
    }
}
