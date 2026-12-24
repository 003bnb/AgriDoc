package com.agridoc.ui;

import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.agridoc.R;
import com.agridoc.data.local.EntityHistorique;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HistoriqueAdapter extends RecyclerView.Adapter<HistoriqueAdapter.ViewHolder> {

    private List<EntityHistorique> historiqueList = new ArrayList<>();
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(EntityHistorique item);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void setHistoriqueList(List<EntityHistorique> list) {
        this.historiqueList = list != null ? list : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_historique, parent, false);
        return new ViewHolder(view);
    }

    @Override
    @SuppressWarnings("DefaultLocale")
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        EntityHistorique item = historiqueList.get(position);

        holder.tvMaladie.setText(item.getNomMaladie());

        String dateStr = new SimpleDateFormat("dd MMM yyyy • HH:mm", Locale.FRENCH)
                .format(new Date(item.getDateTimestamp()));
        holder.tvDate.setText(dateStr);

        int confidencePercent = (int) (item.getScoreConfiance() * 100);
        holder.tvConfiance.setText(confidencePercent + "%");

        if (item.getImagePath() != null && !item.getImagePath().isEmpty()) {
            File imgFile = new File(item.getImagePath());
            if (imgFile.exists()) {
                holder.ivImage.setImageBitmap(BitmapFactory.decodeFile(imgFile.getAbsolutePath()));
            } else {
                holder.ivImage.setImageResource(android.R.drawable.ic_menu_camera);
            }
        } else {
            holder.ivImage.setImageResource(android.R.drawable.ic_menu_camera);
        }

        // Effet tactile dynamique (Zoom + Changement de couleur au clic)
        holder.itemView.setOnTouchListener((v, event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    v.animate().scaleX(0.97f).scaleY(0.97f).setDuration(80).start();
                    v.setBackgroundColor(Color.parseColor("#E8F5E9")); // Vert très clair perceptible au toucher
                    return true;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    v.animate().scaleX(1.0f).scaleY(1.0f).setDuration(80).start();
                    v.setBackgroundColor(Color.parseColor("#FFFFFF"));
                    if (event.getAction() == MotionEvent.ACTION_UP) {
                        v.performClick();
                        if (listener != null) {
                            listener.onItemClick(item);
                        }
                    }
                    return true;
            }
            return false;
        });
    }

    @Override
    public int getItemCount() {
        return historiqueList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivImage;
        TextView tvMaladie, tvDate, tvConfiance;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivImage = itemView.findViewById(R.id.ivItemImage);
            tvMaladie = itemView.findViewById(R.id.tvItemMaladie);
            tvDate = itemView.findViewById(R.id.tvItemDate);
            tvConfiance = itemView.findViewById(R.id.tvItemConfiance);
        }
    }
}
