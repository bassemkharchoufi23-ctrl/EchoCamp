package com.example.ecocamp;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class AdminReservationAdapter extends RecyclerView.Adapter<AdminReservationAdapter.ViewHolder> {

    private List<Reservation> reservationList;
    private Context context;
    private DatabaseHelper db;

    public AdminReservationAdapter(Context context, List<Reservation> reservationList) {
        this.context = context;
        this.reservationList = reservationList;
        this.db = new DatabaseHelper(context);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_admin_reservation, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Reservation reservation = reservationList.get(position);
        holder.tvCampName.setText(reservation.getCampName());
        holder.tvUserEmail.setText("User: " + reservation.getEmail());
        holder.tvDate.setText("Date: " + reservation.getDate());
        holder.tvPhone.setText("Phone: " + reservation.getPhone());
        
        if (reservation.getImageUri() != null) {
            holder.imgCampRes.setImageURI(android.net.Uri.parse(reservation.getImageUri()));
        } else {
            holder.imgCampRes.setImageResource(R.drawable.camping);
        }

        // Admin comment is stored in DB for the member view; not displayed here anymore.

        String status = reservation.getStatus();
        holder.tvStatus.setText("Status: " + status);
        if (status == null) status = "pending";
        if (status.equalsIgnoreCase("accepted")) {
            holder.tvStatus.setText("Status: Accepté (En attente de paiement)");
            holder.tvStatus.setTextColor(0xFF4CAF50);
            holder.btnAccept.setEnabled(false);
            holder.btnReject.setEnabled(false);
            holder.btnDelete.setVisibility(View.GONE);
        } else if (status.equalsIgnoreCase("rejected")) {
            holder.tvStatus.setText("Status: Refusé (Prêt à supprimer)");
            holder.tvStatus.setTextColor(0xFFF44336);
            holder.btnAccept.setEnabled(false);
            holder.btnReject.setEnabled(false);
            holder.btnDelete.setVisibility(View.VISIBLE);
        } else if (status.equalsIgnoreCase("paid")) {
            holder.tvStatus.setText("Status: Payé (Confirmé)");
            holder.tvStatus.setTextColor(0xFF2196F3);
            holder.btnAccept.setEnabled(false);
            holder.btnReject.setEnabled(false);
            holder.btnDelete.setVisibility(View.GONE);
        } else {
            holder.tvStatus.setTextColor(0xFFFF9800);
            holder.btnAccept.setEnabled(true);
            holder.btnReject.setEnabled(true);
            holder.btnDelete.setVisibility(View.GONE);
        }

        holder.btnAccept.setOnClickListener(v -> {
            boolean ok = db.updateReservationStatus(reservation.getEmail(), reservation.getCampName(), reservation.getDate(), "accepted");
            if (ok) {
                reservation.setStatus("accepted");
                notifyItemChanged(position);
            }
        });

        holder.btnReject.setOnClickListener(v -> {
            boolean ok = db.updateReservationStatus(reservation.getEmail(), reservation.getCampName(), reservation.getDate(), "rejected");
            if (ok) {
                reservation.setStatus("rejected");
                notifyItemChanged(position);
            }
        });

        holder.btnDelete.setOnClickListener(v -> {
            boolean ok = db.deleteReservation(reservation.getEmail(), reservation.getCampName(), reservation.getDate());
            if (ok) {
                reservationList.remove(position);
                notifyItemRemoved(position);
                notifyItemRangeChanged(position, reservationList.size());
            }
        });
    }

    @Override
    public int getItemCount() {
        return reservationList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvCampName, tvUserEmail, tvDate, tvPhone, tvStatus;
        Button btnAccept, btnReject, btnDelete;
        android.widget.ImageView imgCampRes;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgCampRes = itemView.findViewById(R.id.img_camp_res);
            tvCampName = itemView.findViewById(R.id.tv_camp_name);
            tvUserEmail = itemView.findViewById(R.id.tv_user_email);
            tvDate = itemView.findViewById(R.id.tv_reservation_date);
            tvPhone = itemView.findViewById(R.id.tv_user_phone);
            tvStatus = itemView.findViewById(R.id.tv_reservation_status);
            btnAccept = itemView.findViewById(R.id.btn_accept);
            btnReject = itemView.findViewById(R.id.btn_reject);
            btnDelete = itemView.findViewById(R.id.btn_delete);
        }
    }
}
