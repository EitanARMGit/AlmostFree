package com.example.almostfree.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.almostfree.AddProductActivity;
import com.example.almostfree.ProductDetailsActivity;
import com.example.almostfree.R;
import com.example.almostfree.adapter.ProductAdapter;
import com.example.almostfree.model.Product;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MyProductsFragment extends Fragment {

    private RecyclerView recyclerView;
    private SwipeRefreshLayout swipeRefresh;
    private TextView emptyView;
    private ProgressBar progressBar;
    private Button addNewButton;

    private FirebaseAuth auth;
    private ProductAdapter adapter;

    private List<Product> myList = new ArrayList<>();
    private Map<String, Boolean> favoritesMap = new HashMap<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_my_products, container, false);

        auth = FirebaseAuth.getInstance();

        recyclerView = view.findViewById(R.id.recyclerViewMyProducts);
        swipeRefresh = view.findViewById(R.id.swipeRefreshMyProducts);
        emptyView = view.findViewById(R.id.emptyMyProductsView);
        progressBar = view.findViewById(R.id.progressBarMyProducts);
        addNewButton = view.findViewById(R.id.addNewProductButton);

        addNewButton.setOnClickListener(v -> {
            startActivity(new Intent(getContext(), AddProductActivity.class));
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        String currentUserId = auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : null;

        adapter = new ProductAdapter(getContext(), myList, favoritesMap, currentUserId, true, new ProductAdapter.OnProductClickListener() {
            @Override
            public void onProductClick(Product product) {
                Intent intent = new Intent(getContext(), ProductDetailsActivity.class);
                intent.putExtra("product", product);
                startActivity(intent);
            }

            @Override
            public void onFavoriteClick(Product product, boolean isFavorite) {
                // Toggle favorite in my products if desired
            }

            @Override
            public void onEditClick(Product product) {
                Intent intent = new Intent(getContext(), AddProductActivity.class);
                intent.putExtra("product", product);
                startActivity(intent);
            }

            @Override
            public void onDeleteClick(Product product) {
                confirmDeleteProduct(product);
            }
        });

        recyclerView.setAdapter(adapter);

        swipeRefresh.setOnRefreshListener(this::loadMyProducts);

        loadFavorites();
        loadMyProducts();

        return view;
    }

    private void loadFavorites() {
        if (auth.getCurrentUser() == null) return;
        String uid = auth.getCurrentUser().getUid();

        DatabaseReference favoritesRef = FirebaseDatabase.getInstance().getReference("users").child(uid).child("favorites");
        favoritesRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                favoritesMap.clear();
                for (DataSnapshot doc : snapshot.getChildren()) {
                    favoritesMap.put(doc.getKey(), true);
                }
                adapter.updateData(myList, favoritesMap);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void loadMyProducts() {
        if (auth.getCurrentUser() == null) {
            swipeRefresh.setRefreshing(false);
            emptyView.setVisibility(View.VISIBLE);
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        String currentUserId = auth.getCurrentUser().getUid();

        DatabaseReference productsRef = FirebaseDatabase.getInstance().getReference("products");
        productsRef.orderByChild("sellerId").equalTo(currentUserId)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        swipeRefresh.setRefreshing(false);
                        progressBar.setVisibility(View.GONE);

                        myList.clear();
                        for (DataSnapshot doc : snapshot.getChildren()) {
                            Product product = doc.getValue(Product.class);
                            if (product != null) {
                                product.setId(doc.getKey());
                                myList.add(product);
                            }
                        }

                        adapter.updateData(myList, favoritesMap);

                        if (myList.isEmpty()) {
                            emptyView.setVisibility(View.VISIBLE);
                        } else {
                            emptyView.setVisibility(View.GONE);
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        swipeRefresh.setRefreshing(false);
                        progressBar.setVisibility(View.GONE);
                        if (getContext() != null) {
                            Toast.makeText(getContext(), "שגיאה בטעינת המוצרים שלי: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

    private void confirmDeleteProduct(Product product) {
        if (getContext() == null) return;
        new AlertDialog.Builder(getContext())
                .setTitle("מחיקת מוצר")
                .setMessage("האם אתה בטוח שברצונך למחוק את \"" + product.getTitle() + "\"?")
                .setPositiveButton("מחק", (dialog, which) -> deleteProduct(product))
                .setNegativeButton("ביטול", null)
                .show();
    }

    private void deleteProduct(Product product) {
        if (product.getId() == null) return;

        progressBar.setVisibility(View.VISIBLE);

        // Delete image from storage if exists
        if (product.getImageUrl() != null && !product.getImageUrl().isEmpty()) {
            try {
                StorageReference photoRef = FirebaseStorage.getInstance().getReferenceFromUrl(product.getImageUrl());
                photoRef.delete().addOnCompleteListener(task -> {
                    // Proceed to delete product regardless of storage delete success
                });
            } catch (Exception ignored) {}
        }

        DatabaseReference productsRef = FirebaseDatabase.getInstance().getReference("products");
        productsRef.child(product.getId())
                .removeValue()
                .addOnSuccessListener(aVoid -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(getContext(), "המוצר נמחק בהצלחה", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(getContext(), "שגיאה במחיקת מוצר: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}
