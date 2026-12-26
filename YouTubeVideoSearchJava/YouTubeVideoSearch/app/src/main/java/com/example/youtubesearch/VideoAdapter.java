package com.example.youtubesearch;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.util.ArrayList;
import java.util.List;

public class VideoAdapter extends RecyclerView.Adapter<VideoAdapter.Holder> {
    private final List<Video> videos = new ArrayList<>();
    public void replace(List<Video> items) {
        videos.clear(); videos.addAll(items); notifyDataSetChanged();
    }
    @NonNull @Override public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_video, parent, false));
    }
    @Override public void onBindViewHolder(@NonNull Holder h, int position) {
        Video v = videos.get(position);
        h.title.setText(v.title); h.channel.setText("Channel: " + v.channelTitle);
        h.published.setText("Published: " + v.publishedAt);
        h.description.setText(v.description);
        Glide.with(h.image).load(v.thumbnail).centerCrop().placeholder(android.R.drawable.ic_menu_gallery).error(android.R.drawable.ic_menu_report_image).into(h.image);
        h.itemView.setOnClickListener(view -> {
            Context c = view.getContext();
            try { c.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/watch?v=" + Uri.encode(v.id)))); }
            catch (android.content.ActivityNotFoundException e) { Toast.makeText(c, "No app can open this video.", Toast.LENGTH_SHORT).show(); }
        });
    }
    @Override public int getItemCount() { return videos.size(); }
    static class Holder extends RecyclerView.ViewHolder {
        ImageView image; TextView title, channel, published, description;
        Holder(View v) { super(v); image=v.findViewById(R.id.thumbnail); title=v.findViewById(R.id.title);
            channel=v.findViewById(R.id.channel); published=v.findViewById(R.id.published); description=v.findViewById(R.id.description); }
    }
}
