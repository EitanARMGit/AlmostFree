package com.example.almostfree.fragment;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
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
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HomeFragment extends Fragment {

    private EditText searchInput;
    private Spinner categorySpinner, sortSpinner;
    private RecyclerView recyclerView;
    private SwipeRefreshLayout swipeRefresh;
    private TextView emptyView, countdownTimerView;
    private ProgressBar progressBar;

    private FirebaseAuth auth;
    private ProductAdapter adapter;

    private final List<Product> allProducts = new ArrayList<>();
    private final List<Product> displayedProducts = new ArrayList<>();
    private final Map<String, Boolean> favoritesMap = new HashMap<>();

    private String currentCategory = "הכל";
    private int currentSort = 0; // 0: Newest, 1: Low to High, 2: High to Low
    private String searchQuery = "";
    private CountDownTimer countDownTimer;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        auth = FirebaseAuth.getInstance();

        searchInput = view.findViewById(R.id.searchInput);
        categorySpinner = view.findViewById(R.id.categorySpinner);
        sortSpinner = view.findViewById(R.id.sortSpinner);
        recyclerView = view.findViewById(R.id.recyclerViewProducts);
        swipeRefresh = view.findViewById(R.id.swipeRefresh);
        emptyView = view.findViewById(R.id.emptyView);
        progressBar = view.findViewById(R.id.progressBar);
        countdownTimerView = view.findViewById(R.id.countdownTimerView);

        startCountdownTimer();

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new ProductAdapter(getContext(), displayedProducts, favoritesMap,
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
                toggleFavorite(product, isFavorite);
            }

            @Override
            public void onEditClick(Product product) {}

            @Override
            public void onDeleteClick(Product product) {}
        });

        recyclerView.setAdapter(adapter);

        setupSpinners();
        setupSearch();

        swipeRefresh.setOnRefreshListener(this::loadData);

        loadFavorites();
        loadData();

        return view;
    }

    private void startCountdownTimer() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }

        SharedPreferences prefs = requireContext().getSharedPreferences("almostfree_prefs", Context.MODE_PRIVATE);
        long now = System.currentTimeMillis();
        long endTime = prefs.getLong("promo_end_time", 0L);

        if (endTime <= now) {
            endTime = now + 86400000L; // 24 hours from first start
            prefs.edit().putLong("promo_end_time", endTime).apply();
        }

        long millisRemaining = endTime - now;

        countDownTimer = new CountDownTimer(millisRemaining, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                long hours = (millisUntilFinished / (1000 * 60 * 60)) % 24;
                long minutes = (millisUntilFinished / (1000 * 60)) % 60;
                long seconds = (millisUntilFinished / 1000) % 60;
                if (countdownTimerView != null) {
                    countdownTimerView.setText(String.format("⏰ מבצע יומי מוגבל: %02d:%02d:%02d", hours, minutes, seconds));
                }
            }

            @Override
            public void onFinish() {
                if (countdownTimerView != null) {
                    countdownTimerView.setText("⏰ המבצע הסתיים!");
                }
            }
        }.start();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (countDownTimer != null) {
            countDownTimer.cancel();
            countDownTimer = null;
        }
    }

    private void setupSpinners() {
        String[] categories = {"הכל", "אלקטרוניקה", "אופנה וביגוד", "ריהוט ובית", "ספורט ופנאי", "אחר"};
        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, categories);
        catAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categorySpinner.setAdapter(catAdapter);

        categorySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                currentCategory = categories[position];
                filterAndSortProducts();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        String[] sorts = {"החדשים ביותר", "מחיר: נמוך לגבוה", "מחיר: גבוה לנמוך"};
        ArrayAdapter<String> sortAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, sorts);
        sortAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        sortSpinner.setAdapter(sortAdapter);

        sortSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                currentSort = position;
                filterAndSortProducts();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void setupSearch() {
        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchQuery = s.toString().trim().toLowerCase();
                filterAndSortProducts();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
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
                adapter.updateData(displayedProducts, favoritesMap);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void loadData() {
        progressBar.setVisibility(View.VISIBLE);

        DatabaseReference productsRef = FirebaseDatabase.getInstance().getReference("products");
        productsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                swipeRefresh.setRefreshing(false);
                progressBar.setVisibility(View.GONE);

                allProducts.clear();
                for (DataSnapshot doc : snapshot.getChildren()) {
                    Product product = doc.getValue(Product.class);
                    if (product != null) {
                        product.setId(doc.getKey());
                        allProducts.add(product);
                    }
                }
                filterAndSortProducts();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                swipeRefresh.setRefreshing(false);
                progressBar.setVisibility(View.GONE);
                if (getContext() != null) {
                    Toast.makeText(getContext(), "שגיאה בטעינת מוצרים: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void filterAndSortProducts() {
        displayedProducts.clear();

        for (Product p : allProducts) {
            // Category filter
            if (!currentCategory.equals("הכל")) {
                if (p.getCategory() == null || !p.getCategory().equals(currentCategory)) {
                    continue;
                }
            }

            // Search filter
            if (!searchQuery.isEmpty()) {
                boolean matchTitle = p.getTitle() != null && p.getTitle().toLowerCase().contains(searchQuery);
                boolean matchDesc = p.getDescription() != null && p.getDescription().toLowerCase().contains(searchQuery);
                if (!matchTitle && !matchDesc) {
                    continue;
                }
            }

            displayedProducts.add(p);
        }

        // Sorting
        if (currentSort == 1) { // Low to High
            Collections.sort(displayedProducts, (p1, p2) -> Double.compare(p1.getPrice(), p2.getPrice()));
        } else if (currentSort == 2) { // High to Low
            Collections.sort(displayedProducts, (p1, p2) -> Double.compare(p2.getPrice(), p1.getPrice()));
        } else { // Newest
            Collections.sort(displayedProducts, (p1, p2) -> Long.compare(p2.getCreatedAt(), p1.getCreatedAt()));
        }

        adapter.updateData(displayedProducts, favoritesMap);

        if (displayedProducts.isEmpty()) {
            emptyView.setVisibility(View.VISIBLE);
        } else {
            emptyView.setVisibility(View.GONE);
        }
    }

    private void toggleFavorite(Product product, boolean isFavorite) {
        if (auth.getCurrentUser() == null) {
            Toast.makeText(getContext(), "יש להתחבר כדי לשמור מועדפים", Toast.LENGTH_SHORT).show();
            return;
        }
        String uid = auth.getCurrentUser().getUid();
        String productId = product.getId();

        DatabaseReference favRef = FirebaseDatabase.getInstance().getReference("users").child(uid).child("favorites").child(productId);

        if (isFavorite) {
            favRef.setValue(product)
                    .addOnSuccessListener(aVoid -> Toast.makeText(getContext(), "נוסף למועדפים", Toast.LENGTH_SHORT).show())
                    .addOnFailureListener(e -> Toast.makeText(getContext(), "שגיאה: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        } else {
            favRef.removeValue()
                    .addOnSuccessListener(aVoid -> Toast.makeText(getContext(), "הוסר מהמועדפים", Toast.LENGTH_SHORT).show())
                    .addOnFailureListener(e -> Toast.makeText(getContext(), "שגיאה: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        }
    }
}
