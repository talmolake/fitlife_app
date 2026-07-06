package com.example.fitmeapp.MainActivity.Adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fitmeapp.MainActivity.Adapters.BaseAdapter;
import com.example.fitmeapp.R;

import java.util.List;

public class EquipmentAdapter extends BaseAdapter<String, EquipmentAdapter.EquipmentViewHolder> {

    public EquipmentAdapter(List<String> items) {
        super(items);
    }

    public static class EquipmentViewHolder extends RecyclerView.ViewHolder {
        TextView equipmentName;
        public EquipmentViewHolder(@NonNull View itemView) {
            super(itemView);
            equipmentName = itemView.findViewById(R.id.checkboxEquipment);
        }
    }

    @NonNull
    @Override
    public EquipmentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.equipment_checbox, parent, false);
        return new EquipmentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EquipmentViewHolder holder, int position) {
        String equipment = items.get(position);
        holder.equipmentName.setText(equipment.equalsIgnoreCase("other") ? "Other" : equipment);
    }
}
