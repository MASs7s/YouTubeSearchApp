package com.example.youtubesearch.ui;

import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.example.youtubesearch.R;
import com.example.youtubesearch.databinding.ItemVideoBinding;
import com.example.youtubesearch.model.Video;

public class VideoAdapter extends ListAdapter<Video, VideoAdapter.VideoViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(Video video);
    }

    private static final DiffUtil.ItemCallback<Video> DIFF = new DiffUtil.ItemCallback<Video>() {
        @Override
        public boolean areItemsTheSame(@NonNull Video oldItem, @NonNull Video newItem) {
            return oldItem.getId().equals(newItem.getId());
        }

        @Override
        public boolean areContentsTheSame(@NonNull Video oldItem, @NonNull Video newItem) {
            return oldItem.equals(newItem);
        }
    };

    private final OnItemClickListener listener;

    public VideoAdapter(OnItemClickListener listener) {
        super(DIFF);
        this.listener = listener;
    }

    static class VideoViewHolder extends RecyclerView.ViewHolder {
        final ItemVideoBinding binding;

        VideoViewHolder(ItemVideoBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }

    @NonNull
    @Override
    public VideoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemVideoBinding binding = ItemVideoBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new VideoViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull VideoViewHolder holder, int position) {
        Video video = getItem(position);
        ItemVideoBinding b = holder.binding;

        b.titleText.setText(video.getTitle());
        b.channelText.setText(video.getChannelTitle());
        b.publishedText.setText(video.getPublishedAt());
        b.descriptionText.setText(video.getDescription());
        b.descriptionText.setVisibility(video.getDescription().trim().isEmpty() ? View.GONE : View.VISIBLE);

        // تحميل الصورة المصغّرة وتخزينها مؤقتًا باستخدام Glide
        Glide.with(b.thumbnailImage)
                .load(video.getThumbnailUrl())
                .placeholder(new ColorDrawable(ContextCompat.getColor(b.getRoot().getContext(), R.color.thumb_placeholder)))
                .transition(DrawableTransitionOptions.withCrossFade())
                .into(b.thumbnailImage);

        b.getRoot().setOnClickListener(v -> listener.onItemClick(video));
    }
}
