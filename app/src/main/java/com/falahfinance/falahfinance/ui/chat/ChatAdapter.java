package com.falahfinance.falahfinance.ui.chat;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.falahfinance.falahfinance.R;

import java.util.List;

public class ChatAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private final List<ChatMessage> items;

    public ChatAdapter(List<ChatMessage> items) {
        this.items = items;
    }

    @Override
    public int getItemViewType(int position) {
        return items.get(position).type;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inf = LayoutInflater.from(parent.getContext());
        if (viewType == ChatMessage.USER) {
            View v = inf.inflate(R.layout.item_chat_user, parent, false);
            return new MsgVH(v);
        } else {
            View v = inf.inflate(R.layout.item_chat_bot, parent, false);
            return new MsgVH(v);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        ChatMessage msg = items.get(position);
        ((MsgVH) holder).tvMsg.setText(msg.text);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class MsgVH extends RecyclerView.ViewHolder {
        TextView tvMsg;
        MsgVH(@NonNull View itemView) {
            super(itemView);
            tvMsg = itemView.findViewById(R.id.tvMsg);
        }
    }
}
