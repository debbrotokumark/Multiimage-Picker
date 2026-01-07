package com.dkk.multipleimagepicker;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.dkk.multipleimagepicker.Data.UriEntity;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class PickedImageAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_PICKER = 0;
    private static final int TYPE_IMAGE = 1;

    private final Context context;
    private final ArrayList<UriEntity> images = new ArrayList<>();
    private final OnPickerClick pickerListener;
    private final OnImageClick imageClickListener;
    private final OnImageDelete onImageDelete;

    public interface OnPickerClick {
        void onPickerClick();
    }

    public interface OnImageClick {
        void onImageClick(int imageIndex);
    }

    public interface OnImageDelete {
        void onDelete(int imgid);
    }

    public PickedImageAdapter(Context context,
                              OnPickerClick pickerListener,
                              OnImageClick imageClickListener,
                              OnImageDelete onImageDelete) {
        this.context = context;
        this.pickerListener = pickerListener;
        this.imageClickListener = imageClickListener;
        this.onImageDelete = onImageDelete;
    }

    // ✅ update data from ViewModel
    public void submitList(List<UriEntity> newList) {
        images.clear();
        if (newList != null) images.addAll(newList);
        notifyDataSetChanged();
    }

    @Override
    public int getItemViewType(int position) {
        return (position == 0) ? TYPE_PICKER : TYPE_IMAGE;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == TYPE_PICKER) {
            View v = LayoutInflater.from(context).inflate(R.layout.image_picker, parent, false);
            return new PickerVH(v);
        } else {
            View v = LayoutInflater.from(context).inflate(R.layout.item, parent, false);
            return new ImageVH(v);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (getItemViewType(position) == TYPE_PICKER) {
            PickerVH vh = (PickerVH) holder;
            vh.pickImage.setOnClickListener(v -> {
                if (pickerListener != null) pickerListener.onPickerClick();
            });
        } else {
            int index = position - 1;

            UriEntity entity = images.get(index);
         //   Uri uri = Uri.parse(entity.getUri()); // ✅ FIX

            ImageVH vh = (ImageVH) holder;
            //   method one
            //  Glide.with(context).load(uri).into(vh.imageView);

            Glide.with(context)
                    .load(new File(entity.getUri())) // entity.getUri() = local file path
                    .placeholder(R.drawable.ic_launcher_background)
                    .error(R.drawable.ic_launcher_foreground)
                    .into(vh.imageView);

            vh.imageView.setOnClickListener(v -> {
                if (imageClickListener != null) imageClickListener.onImageClick(index);
            });
            vh.imgDelete.setOnClickListener(v -> {
                if (onImageDelete != null) onImageDelete.onDelete(entity.getId());
            });
        }
    }

    @Override
    public int getItemCount() {
        return images.size() + 1;
    }

    static class PickerVH extends RecyclerView.ViewHolder {
        ImageView pickImage;

        PickerVH(@NonNull View itemView) {
            super(itemView);
            pickImage = itemView.findViewById(R.id.pickImage);
        }
    }

    static class ImageVH extends RecyclerView.ViewHolder {
        ImageView imageView, imgDelete;

        ImageVH(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.imageView);
            imgDelete = itemView.findViewById(R.id.imgDelete);
        }
    }
}
