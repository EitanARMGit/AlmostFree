package com.example.almostfree.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.almostfree.R;
import com.example.almostfree.model.Product;

import java.util.List;
import java.util.Map;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    private Context context;
    private List<Product> productList;
    private Map<String, Boolean> favoritesMap; // productId -> true
    private String currentUserId;
    private boolean showOwnerActions;

    private OnProductClickListener listener;

    public interface OnProductClickListener {
        void onProductClick(Product product);
        void onFavoriteClick(Product product, boolean isFavorite);
        void onEditClick(Product product);
        void onDeleteClick(Product product);
    }

    public ProductAdapter(Context context, List<Product> productList, Map<String, Boolean> favoritesMap, String currentUserId, boolean showOwnerActions, OnProductClickListener listener) {
        this.context = context;
        this.productList = productList;
        this.favoritesMap = favoritesMap;
        this.currentUserId = currentUserId;
        this.showOwnerActions = showOwnerActions;
        this.listener = listener;
    }

    public void updateData(List<Product> newProducts, Map<String, Boolean> newFavorites) {
        this.productList = newProducts;
        if (newFavorites != null) {
            this.favoritesMap = newFavorites;
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = productList.get(position);

        holder.titleView.setText(product.getTitle());
        holder.priceView.setText(product.getPrice() + " ₪");
        holder.locationView.setText("מיקום: " + (product.getLocation() != null ? product.getLocation() : "לא צוין"));
        holder.sellerView.setText("מוכר: " + (product.getSellerName() != null ? product.getSellerName() : "אנונימי"));

        if (product.getImageUrl() != null && !product.getImageUrl().isEmpty()) {
            Glide.with(context)
                    .load(product.getImageUrl())
                    .centerCrop()
                    .placeholder(R.drawable.ic_launcher_background)
                    .into(holder.imageView);
        } else {
            holder.imageView.setImageResource(R.drawable.ic_launcher_background);
        }

        // Favorite state (Heart)
        boolean isFav = favoritesMap != null && Boolean.TRUE.equals(favoritesMap.get(product.getId()));
        if (isFav) {
            holder.favoriteButton.setText("❤️");
        } else {
            holder.favoriteButton.setText("🤍");
        }

        holder.favoriteButton.setOnClickListener(v -> {
            if (listener != null) {
                boolean newState = !(favoritesMap != null && Boolean.TRUE.equals(favoritesMap.get(product.getId())));
                listener.onFavoriteClick(product, newState);
            }
        });

        // Owner actions (shown only when explicitly enabled, e.g., in My Products)
        if (showOwnerActions && (currentUserId == null || currentUserId.equals(product.getSellerId()))) {
            holder.editButton.setVisibility(View.VISIBLE);
            holder.deleteButton.setVisibility(View.VISIBLE);

            holder.editButton.setOnClickListener(v -> {
                if (listener != null) listener.onEditClick(product);
            });
            holder.deleteButton.setOnClickListener(v -> {
                if (listener != null) listener.onDeleteClick(product);
            });
        } else {
            holder.editButton.setVisibility(View.GONE);
            holder.deleteButton.setVisibility(View.GONE);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onProductClick(product);
        });
    }

    @Override
    public int getItemCount() {
        return productList != null ? productList.size() : 0;
    }

    public static class ProductViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        TextView titleView, priceView, locationView, sellerView, favoriteButton;
        ImageButton editButton, deleteButton;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.productImageView);
            titleView = itemView.findViewById(R.id.productTitleView);
            priceView = itemView.findViewById(R.id.productPriceView);
            locationView = itemView.findViewById(R.id.productLocationView);
            sellerView = itemView.findViewById(R.id.productSellerView);
            favoriteButton = itemView.findViewById(R.id.favoriteButton);
            editButton = itemView.findViewById(R.id.editButton);
            deleteButton = itemView.findViewById(R.id.deleteButton);
        }
    }
}
