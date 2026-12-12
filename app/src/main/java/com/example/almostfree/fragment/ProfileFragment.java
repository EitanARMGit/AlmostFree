package com.example.almostfree.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.almostfree.AddProductActivity;
import com.example.almostfree.ConversationListActivity;
import com.example.almostfree.LoginActivity;
import com.example.almostfree.MyProductsActivity;
import com.example.almostfree.R;
import com.example.almostfree.ViewPagerActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ProfileFragment extends Fragment {

    private TextView nameView, emailView, dateView;
    private Button btnMyProducts, btnMessages, btnAddProduct, btnViewPagerDemo, btnLogout;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        nameView = view.findViewById(R.id.profileNameView);
        emailView = view.findViewById(R.id.profileEmailView);
        dateView = view.findViewById(R.id.profileDateView);

        btnMyProducts = view.findViewById(R.id.btnMyProducts);
        btnMessages = view.findViewById(R.id.btnMessages);
        btnAddProduct = view.findViewById(R.id.btnAddProduct);
        btnViewPagerDemo = view.findViewById(R.id.btnViewPagerDemo);
        btnLogout = view.findViewById(R.id.btnLogout);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            nameView.setText(user.getDisplayName() != null && !user.getDisplayName().isEmpty() ? user.getDisplayName() : "משתמש AlmostFree");
            emailView.setText(user.getEmail() != null ? user.getEmail() : "");

            if (user.getMetadata() != null) {
                long creationTimestamp = user.getMetadata().getCreationTimestamp();
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                dateView.setText("חבר/ה מאז: " + sdf.format(new Date(creationTimestamp)));
            } else {
                dateView.setText("חבר/ה מאז: לא ידוע");
            }
        }

        btnMyProducts.setOnClickListener(v -> {
            startActivity(new Intent(getContext(), MyProductsActivity.class));
        });

        btnMessages.setOnClickListener(v -> {
            startActivity(new Intent(getContext(), ConversationListActivity.class));
        });

        btnAddProduct.setOnClickListener(v -> {
            startActivity(new Intent(getContext(), AddProductActivity.class));
        });

        btnViewPagerDemo.setOnClickListener(v -> {
            startActivity(new Intent(getContext(), ViewPagerActivity.class));
        });

        btnLogout.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(getContext(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        return view;
    }
}
