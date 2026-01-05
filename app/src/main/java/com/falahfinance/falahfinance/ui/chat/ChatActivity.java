package com.falahfinance.falahfinance.ui.chat;

import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.falahfinance.falahfinance.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONObject;

import java.util.ArrayList;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;

public class ChatActivity extends AppCompatActivity {

    // Use your PC LAN IP (same as backend host) + ws route
    private static final String WS_URL = "ws://192.168.18.138:8000/ws/chat";

    private OkHttpClient client;
    private WebSocket webSocket;

    private RecyclerView rvChat;
    private TextInputEditText etMsg;
    private MaterialButton btnSend;

    private final ArrayList<ChatMessage> messages = new ArrayList<>();
    private ChatAdapter adapter;

    // Index of the bot message currently receiving streaming tokens
    private int streamingBotIndex = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        // Root must exist in activity_chat.xml: android:id="@+id/chatRoot"
        View root = findViewById(R.id.chatRoot);

        // Keyboard/IME handling: pushes UI up like ChatGPT (input stays above keyboard)
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets ime = insets.getInsets(WindowInsetsCompat.Type.ime());
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, Math.max(ime.bottom, bars.bottom));
            return insets;
        }); // WindowInsetsCompat approach recommended for avoiding overlap with IME/system bars. [web:1677][web:2227]

        rvChat = findViewById(R.id.rvChat);
        etMsg = findViewById(R.id.etMsg);
        btnSend = findViewById(R.id.btnSend);

        adapter = new ChatAdapter(messages);
        LinearLayoutManager lm = new LinearLayoutManager(this);
        lm.setStackFromEnd(true);
        rvChat.setLayoutManager(lm);
        rvChat.setAdapter(adapter); // RecyclerView is the standard way to render dynamic chat message lists. [web:1009]

        client = new OkHttpClient();
        Request request = new Request.Builder().url(WS_URL).build();
        webSocket = client.newWebSocket(request, new WebSocketListener() {
            @Override
            public void onMessage(WebSocket webSocket, String text) {
                // OkHttp callbacks are not on main thread; update UI via runOnUiThread. [web:2012]
                runOnUiThread(() -> handleServerMessage(text));
            }
        }); // OkHttp WebSocketListener receives text frames in onMessage(String). [web:2224]

        btnSend.setOnClickListener(v -> sendMessage());
    }

    private void sendMessage() {
        String msg = etMsg.getText() != null ? etMsg.getText().toString().trim() : "";
        if (msg.isEmpty()) return;

        etMsg.setText("");

        // 1) Add user message bubble
        messages.add(new ChatMessage(ChatMessage.USER, msg));
        adapter.notifyItemInserted(messages.size() - 1);
        rvChat.scrollToPosition(messages.size() - 1);

        // 2) Add empty bot bubble that we will fill as deltas arrive
        messages.add(new ChatMessage(ChatMessage.BOT, ""));
        streamingBotIndex = messages.size() - 1;
        adapter.notifyItemInserted(streamingBotIndex);
        rvChat.scrollToPosition(streamingBotIndex);

        // 3) Send JSON to backend ws
        try {
            JSONObject obj = new JSONObject();
            obj.put("message", msg);
            webSocket.send(obj.toString());
        } catch (Exception ignored) {}
    }

    private void handleServerMessage(String text) {
        try {
            JSONObject obj = new JSONObject(text);
            String type = obj.optString("type", "");

            if ("delta".equals(type)) {
                String delta = obj.optString("value", "");

                if (streamingBotIndex >= 0 && streamingBotIndex < messages.size()) {
                    ChatMessage bot = messages.get(streamingBotIndex);
                    bot.text = bot.text + delta;
                    adapter.notifyItemChanged(streamingBotIndex);
                    rvChat.scrollToPosition(streamingBotIndex);
                }
            } else if ("error".equals(type)) {
                String err = obj.optString("value", "Unknown error");
                messages.add(new ChatMessage(ChatMessage.BOT, "Error: " + err));
                adapter.notifyItemInserted(messages.size() - 1);
                rvChat.scrollToPosition(messages.size() - 1);
                streamingBotIndex = -1;
            } else if ("done".equals(type)) {
                streamingBotIndex = -1;
            }
        } catch (Exception ignored) {
            // Ignore non-JSON frames
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (webSocket != null) {
            webSocket.close(1000, "bye");
        }
    }
}
