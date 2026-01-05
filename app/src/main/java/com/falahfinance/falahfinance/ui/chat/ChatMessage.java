package com.falahfinance.falahfinance.ui.chat;

public class ChatMessage {
    public static final int USER = 1;
    public static final int BOT = 2;

    public final int type;
    public String text;

    public ChatMessage(int type, String text) {
        this.type = type;
        this.text = text;
    }
}
