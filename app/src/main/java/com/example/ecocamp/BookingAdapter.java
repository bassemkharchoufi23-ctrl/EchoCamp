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
import com.bumptech.glide.Glide;
import java.util.List;

public class BookingAdapter extends RecyclerView.Adapter<BookingAdapter.ViewHolder> {

    private Context context;
    private List<Camping> campingList;
    private OnReserveClickListener listener;

    public interface OnReserveClickListener {
        void onReserveClick(Camping camping);
    }

    public BookingAdapter(Context context, List<Camping> campingList, OnReserveClickListener listener) {
        this.context = context;
        this.campingList = campingList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_booking, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Camping camping = campingList.get(position);
        holder.textName.setText(camping.getName());
        holder.textPrice.setText("Prix : " + camping.getPrice() + " DT/nuit");

        // 🔥 تحميل الصورة من قاعدة البيانات
        loadImageFromDatabase(holder.imageCamping, camping.getImageUri());

        holder.btnReserve.setOnClickListener(v -> listener.onReserveClick(camping));
    }

    // دالة لتحميل الصورة من قاعدة البيانات
    private void loadImageFromDatabase(ImageView imageView, String imageUri) {
        if (imageUri != null && !imageUri.isEmpty()) {
            try {
                // إذا كان الرابط من الإنترنت
                if (imageUri.startsWith("http")) {
                    Glide.with(context)
                            .load(imageUri)
                            .placeholder(android.R.drawable.ic_menu_gallery) // استخدام رمز أندرويد
                            .error(android.R.drawable.ic_dialog_alert) // استخدام رمز أندرويد للخطأ
                            .into(imageView);
                }
                // إذا كان URI محلي من الجهاز
                else if (imageUri.startsWith("content://") || imageUri.startsWith("file://")) {
                    Glide.with(context)
                            .load(Uri.parse(imageUri))
                            .placeholder(android.R.drawable.ic_menu_gallery)
                            .error(android.R.drawable.ic_dialog_alert)
                            .into(imageView);
                }
                // إذا كان مسار ملف مباشر
                else {
                    Glide.with(context)
                            .load(Uri.parse("file://" + imageUri))
                            .placeholder(android.R.drawable.ic_menu_gallery)
                            .error(android.R.drawable.ic_dialog_alert)
                            .into(imageView);
                }
            } catch (Exception e) {
                // في حالة الخطأ، عرض صورة افتراضية من أندرويد
                imageView.setImageResource(android.R.drawable.ic_dialog_alert);
            }
        } else {
            // إذا لم توجد صورة في قاعدة البيانات
            imageView.setImageResource(android.R.drawable.ic_menu_gallery);
        }
    }

    @Override
    public int getItemCount() {
        return campingList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imageCamping;
        TextView textName, textPrice;
        Button btnReserve;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imageCamping = itemView.findViewById(R.id.image_camping);
            textName = itemView.findViewById(R.id.text_name);
            textPrice = itemView.findViewById(R.id.text_price);
            btnReserve = itemView.findViewById(R.id.btn_reserve);
        }
    }

    public void setCampingList(List<Camping> campingList) {
        this.campingList = campingList;
    }
}