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
import java.util.List;

public class AdminAlbumAdapter extends RecyclerView.Adapter<AdminAlbumAdapter.ViewHolder> {

    private Context context;
    private List<AlbumItem> albumList;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onEditClick(AlbumItem item);
        void onDeleteClick(AlbumItem item);
    }

    public AdminAlbumAdapter(Context context, List<AlbumItem> albumList, OnItemClickListener listener) {
        this.context = context;
        this.albumList = albumList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_album_admin, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AlbumItem item = albumList.get(position);
        holder.txtName.setText(item.getName());
        try {
            holder.imgAlbum.setImageURI(Uri.parse(item.getImageUri()));
        } catch (Exception e) {
            holder.imgAlbum.setImageResource(R.drawable.camping);
        }

        holder.btnEdit.setOnClickListener(v -> listener.onEditClick(item));
        holder.btnDelete.setOnClickListener(v -> listener.onDeleteClick(item));
    }

    @Override
    public int getItemCount() {
        return albumList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgAlbum;
        TextView txtName;
        Button btnEdit, btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgAlbum = itemView.findViewById(R.id.img_album_item);
            txtName = itemView.findViewById(R.id.txt_album_name);
            btnEdit = itemView.findViewById(R.id.btn_edit_album);
            btnDelete = itemView.findViewById(R.id.btn_delete_album);
        }
    }
}
