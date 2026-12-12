package com.example.almostfree;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.almostfree.adapter.ConversationAdapter;
import com.example.almostfree.model.Conversation;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class ConversationListActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TextView emptyView;
    private ProgressBar progressBar;
    private Button backButton;

    private DatabaseReference convsRef;
    private FirebaseAuth auth;
    private ConversationAdapter adapter;
    private List<Conversation> conversationList = new ArrayList<>();
    private String currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_conversation_list);

        convsRef = FirebaseDatabase.getInstance().getReference("conversations");
        auth = FirebaseAuth.getInstance();

        if (auth.getCurrentUser() == null) {
            Toast.makeText(this, "יש להתחבר כדי לצפות בהודעות", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        currentUserId = auth.getCurrentUser().getUid();

        recyclerView = findViewById(R.id.recyclerViewConversations);
        emptyView = findViewById(R.id.emptyConversationsView);
        progressBar = findViewById(R.id.progressBarConversations);
        backButton = findViewById(R.id.backButton);

        backButton.setOnClickListener(v -> finish());

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ConversationAdapter(this, conversationList, currentUserId, conversation -> {
            boolean isBuyer = currentUserId.equals(conversation.getBuyerId());
            String otherUserId = isBuyer ? conversation.getSellerId() : conversation.getBuyerId();
            String otherUserName = isBuyer ? conversation.getSellerName() : conversation.getBuyerName();

            Intent intent = new Intent(ConversationListActivity.this, ChatActivity.class);
            intent.putExtra("conversationId", conversation.getConversationId());
            intent.putExtra("otherUserId", otherUserId);
            intent.putExtra("otherUserName", otherUserName);
            intent.putExtra("productTitle", conversation.getProductTitle());
            startActivity(intent);
        });

        recyclerView.setAdapter(adapter);

        loadConversations();
    }

    private void loadConversations() {
        progressBar.setVisibility(View.VISIBLE);

        convsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                progressBar.setVisibility(View.GONE);

                conversationList.clear();
                for (DataSnapshot doc : snapshot.getChildren()) {
                    try {
                        Conversation c = doc.getValue(Conversation.class);
                        if (c != null) {
                            c.setConversationId(doc.getKey());
                            if (currentUserId.equals(c.getBuyerId()) || currentUserId.equals(c.getSellerId())) {
                                conversationList.add(c);
                            }
                        }
                    } catch (Exception ignored) {}
                }

                // Sort by lastTimestamp descending
                conversationList.sort((c1, c2) -> Long.compare(c2.getLastTimestamp(), c1.getLastTimestamp()));

                adapter.updateData(conversationList);

                if (conversationList.isEmpty()) {
                    emptyView.setVisibility(View.VISIBLE);
                } else {
                    emptyView.setVisibility(View.GONE);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(ConversationListActivity.this, "שגיאה בטעינת שיחות: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
