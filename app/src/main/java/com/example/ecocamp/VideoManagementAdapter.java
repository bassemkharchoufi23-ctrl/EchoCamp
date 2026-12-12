package com.example.ecocamp;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.io.File;
import java.util.List;

public class VideoManagementAdapter extends RecyclerView.Adapter<VideoManagementAdapter.ViewHolder> {

    private Context context;
    private List<CampingSite> list;
    private OnManageClickListener listener;

    public interface OnManageClickListener {
        void onManageClick(CampingSite site);
    }

    public VideoManagementAdapter(Context context, List<CampingSite> list, OnManageClickListener listener) {
        this.context = context;
        this.list = list;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_video_management, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CampingSite site = list.get(position);
        
        holder.name.setText(site.getName());
        holder.coords.setText("Lat: " + site.getLatitude() + "\nLon: " + site.getLongitude());

        String imagePath = site.getImageUri();
        if (imagePath != null && !imagePath.isEmpty()) {
            try {
                if (imagePath.startsWith("/")) {
                    holder.image.setImageURI(Uri.fromFile(new File(imagePath)));
                } else {
                    holder.image.setImageURI(Uri.parse(imagePath));
                }
            } catch (Exception e) {
                holder.image.setImageResource(R.drawable.camping);
            }
        } else {
            holder.image.setImageResource(R.drawable.camping);
        }

        holder.btnManage.setOnClickListener(v -> listener.onManageClick(site));
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView image;
        TextView name, coords;
        Button btnManage;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            image = itemView.findViewById(R.id.item_image);
            name = itemView.findViewById(R.id.item_name);
            coords = itemView.findViewById(R.id.item_coords);
            btnManage = itemView.findViewById(R.id.btn_manage_video);
        }
    }
}
