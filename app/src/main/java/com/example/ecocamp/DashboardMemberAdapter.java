package com.example.ecocamp;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class DashboardMemberAdapter extends RecyclerView.Adapter<DashboardMemberAdapter.ViewHolder> {

    private Context context;
    private List<DashboardImageItem> imageList;

    public DashboardMemberAdapter(Context context, List<DashboardImageItem> imageList) {
        this.context = context;
        this.imageList = imageList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_dashboard_member, parent, false);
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
        
        if (item.getName() != null && !item.getName().isEmpty()) {
            holder.txtName.setText(item.getName());
            holder.txtName.setVisibility(View.VISIBLE);
        } else {
            holder.txtName.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return imageList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        TextView txtName;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.img_dash_member_item);
            txtName = itemView.findViewById(R.id.txt_dash_member_name);
        }
    }
}
