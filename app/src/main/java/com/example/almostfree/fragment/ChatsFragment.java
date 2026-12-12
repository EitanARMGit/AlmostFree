package com.example.almostfree.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.almostfree.ChatActivity;
import com.example.almostfree.R;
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

public class ChatsFragment extends Fragment {

    private RecyclerView recyclerView;
    private TextView emptyView;
    private ProgressBar progressBar;

    private DatabaseReference convsRef;
    private FirebaseAuth auth;
    private ConversationAdapter adapter;
    private List<Conversation> conversationList = new ArrayList<>();
    private String currentUserId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_chats, container, false);

        convsRef = FirebaseDatabase.getInstance().getReference("conversations");
        auth = FirebaseAuth.getInstance();

        if (auth.getCurrentUser() != null) {
            currentUserId = auth.getCurrentUser().getUid();
        }

        recyclerView = view.findViewById(R.id.recyclerViewConversations);
        emptyView = view.findViewById(R.id.emptyConversationsView);
        progressBar = view.findViewById(R.id.progressBarConversations);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new ConversationAdapter(getContext(), conversationList, currentUserId, conversation -> {
            boolean isBuyer = currentUserId != null && currentUserId.equals(conversation.getBuyerId());
            String otherUserId = isBuyer ? conversation.getSellerId() : conversation.getBuyerId();
            String otherUserName = isBuyer ? conversation.getSellerName() : conversation.getBuyerName();

            Intent intent = new Intent(getContext(), ChatActivity.class);
            intent.putExtra("conversationId", conversation.getConversationId());
            intent.putExtra("otherUserId", otherUserId);
            intent.putExtra("otherUserName", otherUserName);
            intent.putExtra("productTitle", conversation.getProductTitle());
            startActivity(intent);
        });

        recyclerView.setAdapter(adapter);

        loadConversations();

        return view;
    }

    private void loadConversations() {
        if (currentUserId == null) return;
        progressBar.setVisibility(View.VISIBLE);

        convsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (getContext() == null) return;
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
                if (getContext() == null) return;
                progressBar.setVisibility(View.GONE);
            }
        });
    }
}
