package com.example.ecocamp;

import android.graphics.Typeface;
import android.text.Html;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class ChatAdapter extends RecyclerView.Adapter<ChatAdapter.ChatViewHolder> {

    public interface OnQuickReplyListener {
        void onQuickReplyClicked(String value);
    }

    private final ArrayList<ChatMessage> messages;
    private OnQuickReplyListener quickReplyListener;

    public ChatAdapter(ArrayList<ChatMessage> messages) {
        this.messages = messages;
    }

    public void setQuickReplyListener(OnQuickReplyListener listener) {
        this.quickReplyListener = listener;
    }

    @NonNull
    @Override
    public ChatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        int layout = viewType == 1 ? R.layout.item_user_message : R.layout.item_bot_message;
        View view = LayoutInflater.from(parent.getContext()).inflate(layout, parent, false);
        return new ChatViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ChatViewHolder holder, int position) {
        ChatMessage msg = messages.get(position);

        // Clear previous content to avoid view recycling issues
        holder.messageText.setVisibility(View.GONE);
        if (holder.quickRepliesLayout != null) {
            holder.quickRepliesLayout.setVisibility(View.GONE);
            holder.quickRepliesLayout.removeAllViews();
        }
        if (holder.propositionsLayout != null) {
            holder.propositionsLayout.setVisibility(View.GONE);
            holder.propositionsLayout.removeAllViews();
        }

        switch (msg.getMessageType()) {
            case TEXT:
                holder.messageText.setVisibility(View.VISIBLE);
                holder.messageText.setText(msg.getMessage());
                break;
            case RICH_TEXT:
                holder.messageText.setVisibility(View.VISIBLE);
                // For rich text, we can use Html.fromHtml or a Markdown library
                // For simplicity, let's assume basic HTML for now
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
                    holder.messageText.setText(Html.fromHtml(msg.getRichContent(), Html.FROM_HTML_MODE_COMPACT));
                } else {
                    holder.messageText.setText(Html.fromHtml(msg.getRichContent()));
                }
                break;
            case PROPOSITIONS:
                if (holder.propositionsLayout != null) {
                    holder.propositionsLayout.setVisibility(View.VISIBLE);
                    List<String> propositions = msg.getPropositions();
                    for (int i = 0; i < propositions.size(); i++) {
                        int finalIndex = i;
                        String propositionText = (finalIndex + 1) + ". " + propositions.get(finalIndex);
                        TextView propTextView = new TextView(holder.itemView.getContext());
                        propTextView.setText(propositionText);
                        propTextView.setTextSize(16);
                        propTextView.setPadding(0, 8, 0, 8);
                        propTextView.setTypeface(null, Typeface.BOLD);
                        propTextView.setOnClickListener(v -> {
                            if (quickReplyListener != null) {
                                // Send the selected proposition number as a string
                                quickReplyListener.onQuickReplyClicked(String.valueOf(finalIndex + 1));
                            }
                        });
                        holder.propositionsLayout.addView(propTextView);
                    }
                }
                break;
        }

        // Handle Quick Replies (remains similar, but only for TEXT messages initially or specific rich messages)
        if (holder.quickRepliesLayout != null && msg.hasQuickReplies() && msg.getMessageType() == ChatMessage.MessageType.TEXT) {
            holder.quickRepliesLayout.setVisibility(View.VISIBLE);
            holder.quickRepliesLayout.removeAllViews();

            List<String> replies = msg.getQuickReplies();
            List<String> values = msg.getQuickReplyValues();

            for (int i = 0; i < replies.size(); i++) {
                String replyText = replies.get(i);
                String replyValue = (values != null && i < values.size()) ? values.get(i) : replyText;

                Button btn = new Button(holder.itemView.getContext());
                btn.setText(replyText);
                btn.setTextSize(14);
                btn.setAllCaps(false);

                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );
                params.setMargins(0, 0, 0, 8);
                btn.setLayoutParams(params);

                btn.setOnClickListener(v -> {
                    if (quickReplyListener != null) {
                        quickReplyListener.onQuickReplyClicked(replyValue);
                    }
                });

                holder.quickRepliesLayout.addView(btn);
            }
        }
    }

    @Override
    public int getItemCount() {
        return messages.size();
    }

    @Override
    public int getItemViewType(int position) {
        return messages.get(position).isUser() ? 1 : 0;
    }

    static class ChatViewHolder extends RecyclerView.ViewHolder {
        TextView messageText;
        LinearLayout quickRepliesLayout;
        LinearLayout propositionsLayout; // New layout for propositions

        ChatViewHolder(@NonNull View itemView) {
            super(itemView);
            messageText = itemView.findViewById(R.id.tvMessage);
            quickRepliesLayout = itemView.findViewById(R.id.quick_replies_layout);
            propositionsLayout = itemView.findViewById(R.id.propositions_layout); // Initialize new layout
        }
    }
}