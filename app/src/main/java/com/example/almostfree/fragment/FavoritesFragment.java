package com.example.almostfree.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FavoritesFragment extends Fragment {

    private RecyclerView recyclerView;
    private SwipeRefreshLayout swipeRefresh;
    private TextView emptyView;
    private ProgressBar progressBar;

    private FirebaseAuth auth;
    private ProductAdapter adapter;

    private List<Product> favoriteList = new ArrayList<>();
    private Map<String, Boolean> favoritesMap = new HashMap<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_favorites, container, false);

        auth = FirebaseAuth.getInstance();

        recyclerView = view.findViewById(R.id.recyclerViewFavorites);
        swipeRefresh = view.findViewById(R.id.swipeRefreshFavorites);
        emptyView = view.findViewById(R.id.emptyFavoritesView);
        progressBar = view.findViewById(R.id.progressBarFavorites);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new ProductAdapter(getContext(), favoriteList, favoritesMap,
                auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : null,
                false, new ProductAdapter.OnProductClickListener() {
            @Override
            public void onProductClick(Product product) {
                Intent intent = new Intent(getContext(), ProductDetailsActivity.class);
                intent.putExtra("product", product);
                startActivity(intent);
            }

            @Override
            public void onFavoriteClick(Product product, boolean isFavorite) {
                removeFavorite(product);
            }

            @Override
            public void onEditClick(Product product) {}

            @Override
            public void onDeleteClick(Product product) {}
        });

        recyclerView.setAdapter(adapter);

        swipeRefresh.setOnRefreshListener(this::loadFavorites);

        loadFavorites();

        return view;
    }

    private void loadFavorites() {
        if (auth.getCurrentUser() == null) {
            swipeRefresh.setRefreshing(false);
            emptyView.setVisibility(View.VISIBLE);
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        String uid = auth.getCurrentUser().getUid();

        DatabaseReference favoritesRef = FirebaseDatabase.getInstance().getReference("users").child(uid).child("favorites");
        favoritesRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                swipeRefresh.setRefreshing(false);
                progressBar.setVisibility(View.GONE);

                favoriteList.clear();
                favoritesMap.clear();

                for (DataSnapshot doc : snapshot.getChildren()) {
                    Product product = doc.getValue(Product.class);
                    if (product != null) {
                        product.setId(doc.getKey());
                        favoriteList.add(product);
                        favoritesMap.put(doc.getKey(), true);
                    }
                }

                adapter.updateData(favoriteList, favoritesMap);

                if (favoriteList.isEmpty()) {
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
                    Toast.makeText(getContext(), "שגיאה בטעינת מועדפים: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void removeFavorite(Product product) {
        if (auth.getCurrentUser() == null || product.getId() == null) return;
        String uid = auth.getCurrentUser().getUid();

        DatabaseReference favoritesRef = FirebaseDatabase.getInstance().getReference("users").child(uid).child("favorites");
        favoritesRef.child(product.getId())
                .removeValue()
                .addOnSuccessListener(aVoid -> Toast.makeText(getContext(), "הוסר מהמועדפים", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(getContext(), "שגיאה: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}
