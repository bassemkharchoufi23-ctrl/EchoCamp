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

public class MemberAlbumAdapter extends RecyclerView.Adapter<MemberAlbumAdapter.ViewHolder> {

    private Context context;
    private List<AlbumItem> albumList;

    public MemberAlbumAdapter(Context context, List<AlbumItem> albumList) {
        this.context = context;
        this.albumList = albumList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_album_member, parent, false);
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
    }

    @Override
    public int getItemCount() {
        return albumList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgAlbum;
        TextView txtName;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgAlbum = itemView.findViewById(R.id.img_album_member);
            txtName = itemView.findViewById(R.id.txt_album_name_member);
        }
    }
}
