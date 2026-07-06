package com.example.fitmeapp.MainActivity.Adapters;

import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public abstract class BaseAdapter<T, VH extends RecyclerView.ViewHolder> extends RecyclerView.Adapter<VH>{
    protected List<T> items;

    public BaseAdapter(List<T> items){
        this.items = items;
    }

    @Override
    public int getItemCount(){
        return items.size();
    }
}
