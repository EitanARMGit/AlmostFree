package com.example.almostfree;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.almostfree.model.Product;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class ProductDetailsActivity extends AppCompatActivity {

    private ImageView imageView;
    private TextView titleView, priceView, categoryView, locationView, descriptionView, sellerView, favoriteButton;
    private Button contactButton, backButton;

    private Product product;
    private DatabaseReference favoritesRef;
    private FirebaseAuth auth;
    private boolean isFavorite = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_details);

        auth = FirebaseAuth.getInstance();
        if (auth.getCurrentUser() != null) {
            favoritesRef = FirebaseDatabase.getInstance().getReference("users")
                    .child(auth.getCurrentUser().getUid())
                    .child("favorites");
        }

        product = (Product) getIntent().getSerializableExtra("product");

        imageView = findViewById(R.id.detailImageView);
        titleView = findViewById(R.id.detailTitleView);
        priceView = findViewById(R.id.detailPriceView);
        categoryView = findViewById(R.id.detailCategoryView);
        locationView = findViewById(R.id.detailLocationView);
        descriptionView = findViewById(R.id.detailDescriptionView);
        sellerView = findViewById(R.id.detailSellerView);
        favoriteButton = findViewById(R.id.detailFavoriteButton);
        contactButton = findViewById(R.id.contactButton);
        backButton = findViewById(R.id.backButton);

        if (product != null) {
            titleView.setText(product.getTitle());
            priceView.setText(product.getPrice() + " ₪");
            categoryView.setText("קטגוריה: " + (product.getCategory() != null ? product.getCategory() : "כללי"));
            locationView.setText(" | מיקום: " + (product.getLocation() != null ? product.getLocation() : "לא צוין"));
            descriptionView.setText(product.getDescription() != null ? product.getDescription() : "אין תיאור");
            sellerView.setText("👤 מוכר: " + (product.getSellerName() != null ? product.getSellerName() : "אנונימי") + " (לחץ לצפייה בכל המוצרים)");

            if (product.getImageUrl() != null && !product.getImageUrl().isEmpty()) {
                Glide.with(this)
                        .load(product.getImageUrl())
                        .centerCrop()
                        .placeholder(R.drawable.ic_launcher_background)
                        .into(imageView);
            } else {
                imageView.setImageResource(R.drawable.ic_launcher_background);
            }

            checkIfFavorite();
        }

        // Fullscreen image zoom on click
        imageView.setOnClickListener(v -> {
            if (product != null && product.getImageUrl() != null && !product.getImageUrl().isEmpty()) {
                android.app.Dialog dialog = new android.app.Dialog(this, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
                dialog.setContentView(R.layout.dialog_fullscreen_image);
                ImageView zoomedImageView = dialog.findViewById(R.id.zoomedImageView);
                Glide.with(this).load(product.getImageUrl()).into(zoomedImageView);
                dialog.findViewById(R.id.closeZoomButton).setOnClickListener(view -> dialog.dismiss());
                dialog.show();
            }
        });

        // Clickable seller profile to view all products by this seller
        sellerView.setOnClickListener(v -> {
            if (product != null && product.getSellerId() != null) {
                Intent intent = new Intent(ProductDetailsActivity.this, SellerProductsActivity.class);
                intent.putExtra("sellerId", product.getSellerId());
                intent.putExtra("sellerName", product.getSellerName());
                startActivity(intent);
            }
        });

        favoriteButton.setOnClickListener(v -> toggleFavorite());

        contactButton.setOnClickListener(v -> contactSeller());

        backButton.setOnClickListener(v -> finish());
    }

    private void checkIfFavorite() {
        if (favoritesRef == null || product == null || product.getId() == null) return;

        favoritesRef.child(product.getId()).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                isFavorite = snapshot.exists();
                updateFavoriteIcon();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void updateFavoriteIcon() {
        if (isFavorite) {
            favoriteButton.setText("❤️");
        } else {
            favoriteButton.setText("🤍");
        }
    }

    private void toggleFavorite() {
        if (auth.getCurrentUser() == null || product == null || product.getId() == null) {
            Toast.makeText(this, "יש להתחבר כדי לשמור מועדפים", Toast.LENGTH_SHORT).show();
            return;
        }

        if (favoritesRef == null) {
            favoritesRef = FirebaseDatabase.getInstance().getReference("users")
                    .child(auth.getCurrentUser().getUid())
                    .child("favorites");
        }

        if (isFavorite) {
            favoritesRef.child(product.getId()).removeValue()
                    .addOnSuccessListener(aVoid -> {
                        isFavorite = false;
                        updateFavoriteIcon();
                        Toast.makeText(this, "הוסר מהמועדפים", Toast.LENGTH_SHORT).show();
                    });
        } else {
            favoritesRef.child(product.getId()).setValue(product)
                    .addOnSuccessListener(aVoid -> {
                        isFavorite = true;
                        updateFavoriteIcon();
                        Toast.makeText(this, "נוסף למועדפים", Toast.LENGTH_SHORT).show();
                    });
        }
    }

    private void contactSeller() {
        if (auth.getCurrentUser() == null || product == null) {
            Toast.makeText(this, "יש להתחבר כדי לשוחח עם המוכר", Toast.LENGTH_SHORT).show();
            return;
        }

        String currentUserId = auth.getCurrentUser().getUid();
        String currentUserName = auth.getCurrentUser().getDisplayName() != null ? auth.getCurrentUser().getDisplayName() : "משתמש";

        if (currentUserId.equals(product.getSellerId())) {
            Toast.makeText(this, "זהו המוצר שלך", Toast.LENGTH_SHORT).show();
            return;
        }

        String sellerId = product.getSellerId();
        String sellerName = product.getSellerName();
        String productId = product.getId();

        // Use deterministic conversationId to avoid missing index errors
        String conversationId = productId + "_" + currentUserId;

        DatabaseReference convRef = FirebaseDatabase.getInstance().getReference("conversations").child(conversationId);
        convRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    openChat(conversationId, sellerId, sellerName);
                } else {
                    com.example.almostfree.model.Conversation conv = new com.example.almostfree.model.Conversation(
                            conversationId, productId, product.getTitle(),
                            currentUserId, currentUserName, sellerId, sellerName,
                            "התחלת שיחה לגבי המוצר", System.currentTimeMillis()
                    );

                    convRef.setValue(conv)
                            .addOnSuccessListener(aVoid -> openChat(conversationId, sellerId, sellerName))
                            .addOnFailureListener(e -> Toast.makeText(ProductDetailsActivity.this, "שגיאה בפתיחת שיחה: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ProductDetailsActivity.this, "שגיאה: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void openChat(String conversationId, String otherUserId, String otherUserName) {
        Intent intent = new Intent(ProductDetailsActivity.this, ChatActivity.class);
        intent.putExtra("conversationId", conversationId);
        intent.putExtra("otherUserId", otherUserId);
        intent.putExtra("otherUserName", otherUserName);
        intent.putExtra("productTitle", product.getTitle());
        startActivity(intent);
    }
}
