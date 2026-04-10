package com.example.photosalbum.Application;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.photosalbum.Controller.CurrentPhotoController;
import com.example.photosalbum.R;

import java.util.ArrayList;

public class RecyclerAdapter extends RecyclerView.Adapter<RecyclerAdapter.ViewHolder> {

    private final Context context;
    private final ArrayList<photos> items;
    private String albumName;

    public RecyclerAdapter(Context context, ArrayList<photos> items, String albumName) {
        this.context = context;
        this.items = items;
        this.albumName = albumName;
        setHasStableIds(true);
    }

    public void setAlbumName(String albumName) {
        this.albumName = albumName;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        View view = inflater.inflate(R.layout.custom_single_image, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.imageView.setImageURI(items.get(position).getlocation());
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    @Override
    public long getItemId(int position) {
        return items.get(position).hashCode();
    }

    class ViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        final ImageView imageView;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.Photo);
            itemView.setOnClickListener(this);
        }

        @Override
        public void onClick(View view) {
            int position = getAdapterPosition();
            if (position == RecyclerView.NO_POSITION || albumName == null) {
                return;
            }

            Intent intent = new Intent(context, CurrentPhotoController.class);
            intent.putExtra("albumName", albumName);
            intent.putExtra("position", position);
            context.startActivity(intent);
        }
    }
}
