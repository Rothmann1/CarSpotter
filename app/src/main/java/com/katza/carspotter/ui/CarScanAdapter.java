package com.katza.carspotter.ui;

import android.graphics.Bitmap;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.katza.carspotter.R;
import com.katza.carspotter.models.CarRarity;
import com.katza.carspotter.models.CarScan;
import com.katza.carspotter.utils.ImageUtils;

import android.graphics.drawable.GradientDrawable;

import java.util.ArrayList;
import java.util.List;

public class CarScanAdapter extends RecyclerView.Adapter<CarScanAdapter.ScanViewHolder> {

    public interface OnItemLongClickListener {
        boolean onItemLongClick(CarScan scan, int position);
    }

    private final List<CarScan> scans = new ArrayList<CarScan>();
    private OnItemLongClickListener onItemLongClickListener;

    public void setOnItemLongClickListener(OnItemLongClickListener listener) {
        this.onItemLongClickListener = listener;
    }

    public void setScans(List<CarScan> newScans) {
        scans.clear();
        if (newScans != null) {
            scans.addAll(newScans);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ScanViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_car_scan_card, parent, false);
        return new ScanViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ScanViewHolder holder, int position) {
        CarScan scan = scans.get(position);
        Bitmap photo = scan.getPhoto();
        String name = (scan.getMake() != null ? scan.getMake() : "") + " "
                + (scan.getModel() != null ? scan.getModel() : "");
        holder.carNameTextView.setText(name.trim().isEmpty() ? "Unknown Car" : name.trim());

        CarRarity rarity = CarRarity.fromString(scan.getRarity());
        holder.rarityBadgeTextView.setText(rarity.getDisplayName().toUpperCase());
        GradientDrawable bgDrawable = (GradientDrawable) holder.rarityBadgeTextView.getBackground();
        if (bgDrawable != null) {
            bgDrawable.setColor(rarity.getColorHex());
        }

        if (photo == null && scan.getPhotoBase64() != null) {
            photo = ImageUtils.base64ToBitmap(scan.getPhotoBase64());
            scan.setPhoto(photo);
        }
        if (photo != null) {
            holder.carImageView.setImageBitmap(photo);
        } else {
            holder.carImageView.setImageDrawable(null);
        }

        holder.itemView.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                if (onItemLongClickListener != null) {
                    int pos = holder.getAdapterPosition();
                    if (pos != RecyclerView.NO_POSITION && pos < scans.size()) {
                        return onItemLongClickListener.onItemLongClick(scans.get(pos), pos);
                    }
                }
                return false;
            }
        });
    }

    @Override
    public int getItemCount() {
        return scans.size();
    }

    static class ScanViewHolder extends RecyclerView.ViewHolder {
        final ImageView carImageView;
        final TextView carNameTextView;
        final TextView rarityBadgeTextView;

        ScanViewHolder(@NonNull View itemView) {
            super(itemView);
            carImageView = itemView.findViewById(R.id.carImageView);
            carNameTextView = itemView.findViewById(R.id.carNameTextView);
            rarityBadgeTextView = itemView.findViewById(R.id.rarityBadgeTextView);
        }
    }
}