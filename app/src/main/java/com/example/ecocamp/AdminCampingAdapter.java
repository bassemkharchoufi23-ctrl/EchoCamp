package com.example.ecocamp;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.util.Log;

import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class AdminCampingAdapter extends RecyclerView.Adapter<AdminCampingAdapter.ViewHolder> {

    private Context context;
    private List<CampingSite> campingList;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onEditClick(CampingSite site);
        void onDeleteClick(CampingSite site);
    }

    public AdminCampingAdapter(Context context, List<CampingSite> campingList, OnItemClickListener listener) {
        this.context = context;
        this.campingList = campingList;
        this.listener = listener;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_camping_admin, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        CampingSite site = campingList.get(position);
        holder.name.setText(site.getName());
        holder.price.setText("Prix: " + site.getPrice() + " DT");
        // Safe image loading: now images are stored as file paths in app's private storage
        // so we can load them directly without permission issues
        try {
            String imagePath = site.getImageUri();
            if (imagePath != null && !imagePath.isEmpty()) {
                // If it's a file path (from app storage), use File; otherwise try as URI
                if (imagePath.startsWith("/")) {
                    holder.image.setImageURI(Uri.fromFile(new java.io.File(imagePath)));
                } else {
                    holder.image.setImageURI(Uri.parse(imagePath));
                }
            } else {
                holder.image.setImageResource(android.R.drawable.ic_menu_report_image);
            }
        } catch (SecurityException se) {
            Log.w("AdminCampingAdapter", "No permission to read image: " + site.getImageUri(), se);
            holder.image.setImageResource(android.R.drawable.ic_menu_report_image);
        } catch (Exception e) {
            Log.e("AdminCampingAdapter", "Failed to load image: " + site.getImageUri(), e);
            holder.image.setImageResource(android.R.drawable.ic_menu_report_image);
        }

        holder.editButton.setOnClickListener(v -> listener.onEditClick(site));
        holder.deleteButton.setOnClickListener(v -> listener.onDeleteClick(site));
    }

    @Override
    public int getItemCount() {
        return campingList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView image;
        TextView name, price;
        Button editButton, deleteButton;

        public ViewHolder(View itemView) {
            super(itemView);
            image = itemView.findViewById(R.id.camping_image);
            name = itemView.findViewById(R.id.camping_name);
            price = itemView.findViewById(R.id.camping_price);
            editButton = itemView.findViewById(R.id.edit_button);
            deleteButton = itemView.findViewById(R.id.delete_button);
        }
    }
}
