package com.example.almostfree;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.almostfree.adapter.MessageAdapter;
import com.example.almostfree.model.Message;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class ChatActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private RecyclerView recyclerViewMessages;
    private EditText messageInput;
    private Button sendButton;

    private DatabaseReference convRef;
    private DatabaseReference messagesRef;
    private FirebaseAuth auth;
    private MessageAdapter messageAdapter;
    private List<Message> messageList = new ArrayList<>();

    private String conversationId;
    private String otherUserId;
    private String otherUserName;
    private String productTitle;
    private String currentUserId;
    private String currentUserName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        auth = FirebaseAuth.getInstance();

        if (auth.getCurrentUser() == null) {
            Toast.makeText(this, "יש להתחבר", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        currentUserId = auth.getCurrentUser().getUid();
        currentUserName = auth.getCurrentUser().getDisplayName() != null ? auth.getCurrentUser().getDisplayName() : "משתמש";

        conversationId = getIntent().getStringExtra("conversationId");
        otherUserId = getIntent().getStringExtra("otherUserId");
        otherUserName = getIntent().getStringExtra("otherUserName");
        productTitle = getIntent().getStringExtra("productTitle");

        if (conversationId != null) {
            convRef = FirebaseDatabase.getInstance().getReference("conversations").child(conversationId);
            messagesRef = FirebaseDatabase.getInstance().getReference("messages").child(conversationId);
        }

        toolbar = findViewById(R.id.chatToolbar);
        recyclerViewMessages = findViewById(R.id.recyclerViewMessages);
        messageInput = findViewById(R.id.messageInput);
        sendButton = findViewById(R.id.sendButton);

        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(otherUserName != null ? otherUserName : "צ'אט");
            if (productTitle != null) {
                getSupportActionBar().setSubtitle(productTitle);
            }
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true);
        recyclerViewMessages.setLayoutManager(layoutManager);

        messageAdapter = new MessageAdapter(this, messageList, currentUserId);
        recyclerViewMessages.setAdapter(messageAdapter);

        sendButton.setOnClickListener(v -> sendMessage());

        loadMessages();
    }

    private void loadMessages() {
        if (messagesRef == null) return;

        messagesRef.orderByChild("timestamp")
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        messageList.clear();
                        for (DataSnapshot doc : snapshot.getChildren()) {
                            try {
                                Message msg = doc.getValue(Message.class);
                                if (msg != null) {
                                    msg.setMessageId(doc.getKey());
                                    messageList.add(msg);
                                }
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }

                        messageAdapter.updateData(messageList);
                        if (!messageList.isEmpty()) {
                            recyclerViewMessages.scrollToPosition(messageList.size() - 1);
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(ChatActivity.this, "שגיאה בטעינת הודעות: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void sendMessage() {
        String text = messageInput.getText().toString().trim();
        if (TextUtils.isEmpty(text)) return;

        if (messagesRef == null || convRef == null) return;

        messageInput.setText("");

        String messageId = messagesRef.push().getKey();
        if (messageId == null) return;

        long timestamp = System.currentTimeMillis();
        Message message = new Message(messageId, currentUserId, currentUserName, text, timestamp);

        messagesRef.child(messageId).setValue(message)
                .addOnSuccessListener(aVoid -> {
                    convRef.child("lastMessage").setValue(text);
                    convRef.child("lastTimestamp").setValue(timestamp);
                })
                .addOnFailureListener(e -> Toast.makeText(this, "שגיאה בשליחת הודעה: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}
