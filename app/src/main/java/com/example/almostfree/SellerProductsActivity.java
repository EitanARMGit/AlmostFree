package com.example.almostfree;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.almostfree.adapter.ProductAdapter;
import com.example.almostfree.model.Product;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SellerProductsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private Toolbar toolbar;
    private DatabaseReference productsRef;
    private ProductAdapter adapter;
    private final List<Product> productList = new ArrayList<>();
    private final Map<String, Boolean> favoritesMap = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_seller_products);

        String sellerId = getIntent().getStringExtra("sellerId");
        String sellerName = getIntent().getStringExtra("sellerName");

        toolbar = findViewById(R.id.sellerToolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("המוצרים של " + (sellerName != null ? sellerName : "המוכר"));
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        recyclerView = findViewById(R.id.recyclerViewSellerProducts);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        productsRef = FirebaseDatabase.getInstance().getReference("products");

        adapter = new ProductAdapter(this, productList, favoritesMap, null, false, new ProductAdapter.OnProductClickListener() {
            @Override
            public void onProductClick(Product product) {
                Intent intent = new Intent(SellerProductsActivity.this, ProductDetailsActivity.class);
                intent.putExtra("product", product);
                startActivity(intent);
            }

            @Override
            public void onFavoriteClick(Product product, boolean isFavorite) {}

            @Override
            public void onEditClick(Product product) {}

            @Override
            public void onDeleteClick(Product product) {}
        });

        recyclerView.setAdapter(adapter);

        if (sellerId != null) {
            loadSellerProducts(sellerId);
        }
    }

    private void loadSellerProducts(String sellerId) {
        productsRef.orderByChild("sellerId").equalTo(sellerId)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        productList.clear();
                        for (DataSnapshot doc : snapshot.getChildren()) {
                            Product p = doc.getValue(Product.class);
                            if (p != null) {
                                p.setId(doc.getKey());
                                productList.add(p);
                            }
                        }
                        adapter.updateData(productList, favoritesMap);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(SellerProductsActivity.this, "שגיאה בטעינת מוצרי המוכר: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
