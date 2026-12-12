package com.example.ecocamp;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class DashboardImageAdapter extends RecyclerView.Adapter<DashboardImageAdapter.ViewHolder> {

    private Context context;
    private List<DashboardImageItem> imageList;
    private OnDeleteClickListener listener;

    public interface OnDeleteClickListener {
        void onDeleteClick(DashboardImageItem item);
    }

    public DashboardImageAdapter(Context context, List<DashboardImageItem> imageList, OnDeleteClickListener listener) {
        this.context = context;
        this.imageList = imageList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_dashboard_image, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DashboardImageItem item = imageList.get(position);
        try {
            holder.imageView.setImageURI(Uri.parse(item.getImageUri()));
        } catch (Exception e) {
            holder.imageView.setImageResource(R.drawable.camping);
        }

        holder.btnDelete.setOnClickListener(v -> listener.onDeleteClick(item));
    }

    @Override
    public int getItemCount() {
        return imageList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        Button btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.img_dash_item);
            btnDelete = itemView.findViewById(R.id.btn_delete_dash_item);
        }
    }
}
