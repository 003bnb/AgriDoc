package com.agridoc.ui;

import android.graphics.BitmapFactory;
import android.view.LayoutInflater;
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
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        EntityHistorique item = historiqueList.get(position);

        String dateStr = new SimpleDateFormat("dd MMM yyyy", Locale.FRENCH)
                .format(new Date(item.getDateTimestamp()));
        holder.tvDate.setText(dateStr);

        holder.tvMaladie.setText(item.getNomMaladie() + " (" + item.getNomPlante() + ")");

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
    }

    @Override
    public int getItemCount() {
        return historiqueList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivImage;
        TextView tvMaladie, tvDate;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivImage = itemView.findViewById(R.id.ivItemImage);
            tvMaladie = itemView.findViewById(R.id.tvItemMaladie);
            tvDate = itemView.findViewById(R.id.tvItemDate);
        }
    }
}
