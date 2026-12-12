package com.example.almostfree.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.almostfree.R;
import com.example.almostfree.model.Conversation;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ConversationAdapter extends RecyclerView.Adapter<ConversationAdapter.ConversationViewHolder> {

    private Context context;
    private List<Conversation> conversationList;
    private String currentUserId;
    private OnConversationClickListener listener;

    public interface OnConversationClickListener {
        void onConversationClick(Conversation conversation);
    }

    public ConversationAdapter(Context context, List<Conversation> conversationList, String currentUserId, OnConversationClickListener listener) {
        this.context = context;
        this.conversationList = conversationList;
        this.currentUserId = currentUserId;
        this.listener = listener;
    }

    public void updateData(List<Conversation> newList) {
        this.conversationList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ConversationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_conversation, parent, false);
        return new ConversationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ConversationViewHolder holder, int position) {
        Conversation conv = conversationList.get(position);

        boolean isBuyer = currentUserId != null && currentUserId.equals(conv.getBuyerId());
        String otherName = isBuyer ? conv.getSellerName() : conv.getBuyerName();

        holder.otherUserNameView.setText(otherName != null ? otherName : "משתמש");
        holder.productTitleView.setText("מוצר: " + (conv.getProductTitle() != null ? conv.getProductTitle() : ""));
        holder.lastMessageView.setText(conv.getLastMessage() != null ? conv.getLastMessage() : "");

        if (conv.getLastTimestamp() > 0) {
            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
            holder.timestampView.setText(sdf.format(new Date(conv.getLastTimestamp())));
        } else {
            holder.timestampView.setText("");
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onConversationClick(conv);
        });
    }

    @Override
    public int getItemCount() {
        return conversationList != null ? conversationList.size() : 0;
    }

    public static class ConversationViewHolder extends RecyclerView.ViewHolder {
        TextView otherUserNameView, productTitleView, lastMessageView, timestampView;

        public ConversationViewHolder(@NonNull View itemView) {
            super(itemView);
            otherUserNameView = itemView.findViewById(R.id.otherUserNameView);
            productTitleView = itemView.findViewById(R.id.productTitleChatView);
            lastMessageView = itemView.findViewById(R.id.lastMessageView);
            timestampView = itemView.findViewById(R.id.timestampView);
        }
    }
}
