package com.example.almostfree;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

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

public class MyProductsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private SwipeRefreshLayout swipeRefresh;
    private TextView emptyView;
    private ProgressBar progressBar;
    private Toolbar toolbar;

    private FirebaseAuth auth;
    private ProductAdapter adapter;

    private final List<Product> myList = new ArrayList<>();
    private final Map<String, Boolean> favoritesMap = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_products);

        auth = FirebaseAuth.getInstance();

        toolbar = findViewById(R.id.myProductsToolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("המוצרים שלי");
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        recyclerView = findViewById(R.id.recyclerViewMyProducts);
        swipeRefresh = findViewById(R.id.swipeRefreshMyProducts);
        emptyView = findViewById(R.id.emptyMyProductsView);
        progressBar = findViewById(R.id.progressBarMyProducts);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        String currentUserId = auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : null;

        adapter = new ProductAdapter(this, myList, favoritesMap, currentUserId, true, new ProductAdapter.OnProductClickListener() {
            @Override
            public void onProductClick(Product product) {
                Intent intent = new Intent(MyProductsActivity.this, ProductDetailsActivity.class);
                intent.putExtra("product", product);
                startActivity(intent);
            }

            @Override
            public void onFavoriteClick(Product product, boolean isFavorite) {}

            @Override
            public void onEditClick(Product product) {
                Intent intent = new Intent(MyProductsActivity.this, AddProductActivity.class);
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
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_about) {
            startActivity(new Intent(this, ViewPagerActivity.class));
            return true;
        } else if (id == R.id.action_refresh) {
            loadMyProducts();
            Toast.makeText(this, "המוצרים רועננו", Toast.LENGTH_SHORT).show();
            return true;
        }
        return super.onOptionsItemSelected(item);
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
                        Toast.makeText(MyProductsActivity.this, "שגיאה בטעינת המוצרים: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void confirmDeleteProduct(Product product) {
        new AlertDialog.Builder(this)
                .setTitle("מחיקת מוצר")
                .setMessage("האם אתה בטוח שברצונך למחוק את \"" + product.getTitle() + "\"?")
                .setPositiveButton("מחק", (dialog, which) -> deleteProduct(product))
                .setNegativeButton("ביטול", null)
                .show();
    }

    private void deleteProduct(Product product) {
        if (product.getId() == null) return;

        progressBar.setVisibility(View.VISIBLE);
        DatabaseReference productsRef = FirebaseDatabase.getInstance().getReference("products");
        productsRef.child(product.getId())
                .removeValue()
                .addOnSuccessListener(aVoid -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(MyProductsActivity.this, "המוצר נמחק בהצלחה", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(MyProductsActivity.this, "שגיאה במחיקת מוצר: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}
