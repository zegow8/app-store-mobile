package com.example.gamestorelyta.adapter;

import android.graphics.Bitmap;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.gamestorelyta.R;
import com.example.gamestorelyta.model.Screenshot;
import com.example.gamestorelyta.util.ImageUtils;
import java.util.ArrayList;
import java.util.List;

public class ScreenshotAdapter extends RecyclerView.Adapter<ScreenshotAdapter.ScreenshotViewHolder> {
    private List<Screenshot> screenshots;
    private OnScreenshotClickListener listener;

    public interface OnScreenshotClickListener {
        void onScreenshotClick(int position, String action);
    }

    public ScreenshotAdapter(List<Screenshot> screenshots, OnScreenshotClickListener listener) {
        this.screenshots = screenshots != null ? screenshots : new ArrayList<>();
        this.listener = listener;
    }

    public void updateData(List<Screenshot> newScreenshots) {
        this.screenshots = newScreenshots != null ? newScreenshots : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ScreenshotViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_screenshot, parent, false);
        return new ScreenshotViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ScreenshotViewHolder holder, int position) {
        Screenshot screenshot = screenshots.get(position);
        holder.bind(screenshot);
    }

    @Override
    public int getItemCount() {
        return screenshots.size();
    }

    class ScreenshotViewHolder extends RecyclerView.ViewHolder {
        private ImageView ivScreenshot;

        public ScreenshotViewHolder(@NonNull View itemView) {
            super(itemView);
            ivScreenshot = itemView.findViewById(R.id.ivScreenshot);
        }

        public void bind(Screenshot screenshot) {
            if (screenshot != null && screenshot.getImage() != null) {
                Bitmap bitmap = ImageUtils.byteArrayToBitmap(screenshot.getImage());
                ivScreenshot.setImageBitmap(bitmap);
            }
        }
    }
}