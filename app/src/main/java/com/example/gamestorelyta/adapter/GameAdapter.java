package com.example.gamestorelyta.adapter;

import android.graphics.Bitmap;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.gamestorelyta.R;
import com.example.gamestorelyta.model.Game;
import com.example.gamestorelyta.util.ImageUtils;
import java.util.List;

public class GameAdapter extends RecyclerView.Adapter<GameAdapter.GameViewHolder> {
    private List<Game> games;
    private OnGameClickListener listener;

    public interface OnGameClickListener {
        void onGameClick(Game game, String action);
    }

    public GameAdapter(List<Game> games, OnGameClickListener listener) {
        this.games = games;
        this.listener = listener;
    }

    public void updateData(List<Game> newGames) {
        this.games = newGames;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public GameViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_game, parent, false);
        return new GameViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull GameViewHolder holder, int position) {
        Game game = games.get(position);
        holder.bind(game);
    }

    @Override
    public int getItemCount() {
        return games.size();
    }

    class GameViewHolder extends RecyclerView.ViewHolder {
        private ImageView ivThumbnail;
        private TextView tvTitle, tvCategory;
        private View btnView, btnEdit, btnDelete;

        public GameViewHolder(@NonNull View itemView) {
            super(itemView);
            ivThumbnail = itemView.findViewById(R.id.ivThumbnail);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            btnView = itemView.findViewById(R.id.btnView);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }

        public void bind(Game game) {
            tvTitle.setText(game.getTitle());
            tvCategory.setText(game.getCategory());

            // Set thumbnail
            if (game.getThumbnail() != null) {
                Bitmap bitmap = ImageUtils.byteArrayToBitmap(game.getThumbnail());
                ivThumbnail.setImageBitmap(bitmap);
            } else {
                ivThumbnail.setImageResource(R.drawable.image_placeholder);
            }

            // Set click listeners
            btnView.setOnClickListener(v -> listener.onGameClick(game, "VIEW"));
            btnEdit.setOnClickListener(v -> listener.onGameClick(game, "EDIT"));
            btnDelete.setOnClickListener(v -> listener.onGameClick(game, "DELETE"));
        }
    }
}