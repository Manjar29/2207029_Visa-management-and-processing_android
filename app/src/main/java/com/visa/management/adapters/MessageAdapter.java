package com.visa.management.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.visa.management.R;
import com.visa.management.models.Message;
import java.util.List;

public class MessageAdapter extends RecyclerView.Adapter<MessageAdapter.MessageViewHolder> {
    private List<Message> messages;
    private String currentUserType; // "Admin" or "Applicant"

    public MessageAdapter(List<Message> messages, String currentUserType) {
        this.messages = messages;
        this.currentUserType = currentUserType;
    }

    @NonNull
    @Override
    public MessageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_message, parent, false);
        return new MessageViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MessageViewHolder holder, int position) {
        Message message = messages.get(position);
        
        // Determine if this message is from the current user
        boolean isSentByCurrentUser = message.getSenderType().equals(currentUserType);
        
        // Show/hide appropriate message bubbles
        if (isSentByCurrentUser) {
            holder.layoutSentMessage.setVisibility(View.VISIBLE);
            holder.layoutReceivedMessage.setVisibility(View.GONE);
            holder.txtSentMessage.setText(message.getMessage());
            holder.txtSentTime.setText(message.getCreatedAt());
        } else {
            holder.layoutSentMessage.setVisibility(View.GONE);
            holder.layoutReceivedMessage.setVisibility(View.VISIBLE);
            holder.txtReceivedMessage.setText(message.getMessage());
            holder.txtSenderName.setText(message.getSenderName());
            holder.txtReceivedTime.setText(message.getCreatedAt());
        }
    }

    @Override
    public int getItemCount() {
        return messages.size();
    }

    public void updateMessages(List<Message> newMessages) {
        this.messages = newMessages;
        notifyDataSetChanged();
    }

    static class MessageViewHolder extends RecyclerView.ViewHolder {
        View layoutSentMessage;
        View layoutReceivedMessage;
        TextView txtSentMessage;
        TextView txtSentTime;
        TextView txtReceivedMessage;
        TextView txtSenderName;
        TextView txtReceivedTime;

        public MessageViewHolder(@NonNull View itemView) {
            super(itemView);
            layoutSentMessage = itemView.findViewById(R.id.layoutSentMessage);
            layoutReceivedMessage = itemView.findViewById(R.id.layoutReceivedMessage);
            txtSentMessage = itemView.findViewById(R.id.txtSentMessage);
            txtSentTime = itemView.findViewById(R.id.txtSentTime);
            txtReceivedMessage = itemView.findViewById(R.id.txtReceivedMessage);
            txtSenderName = itemView.findViewById(R.id.txtSenderName);
            txtReceivedTime = itemView.findViewById(R.id.txtReceivedTime);
        }
    }
}
