package com.example.ecocamp;

import java.util.ArrayList;
import java.util.List;

public class ChatMessage {
    public enum MessageType {
        TEXT,
        RICH_TEXT,
        PROPOSITIONS
    }

    private final String message;
    private final boolean isUser;
    private final List<String> quickReplies;
    private final List<String> quickReplyValues;
    private final MessageType messageType;
    private final String richContent; // For rich text messages
    private final List<String> propositions; // For numbered propositions

    // Constructor for plain text messages (existing functionality)
    public ChatMessage(String message, boolean isUser) {
        this(message, isUser, new ArrayList<>(), new ArrayList<>(), MessageType.TEXT, null, null);
    }

    // Constructor for plain text messages with quick replies (existing functionality)
    public ChatMessage(String message, boolean isUser, List<String> quickReplies) {
        this(message, isUser, quickReplies, new ArrayList<>(), MessageType.TEXT, null, null);
    }

    // Constructor for plain text messages with quick replies and their values (existing functionality)
    public ChatMessage(String message, boolean isUser, List<String> quickReplies, List<String> quickReplyValues) {
        this(message, isUser, quickReplies, quickReplyValues, MessageType.TEXT, null, null);
    }

    // New constructor for rich text messages
    public ChatMessage(String message, boolean isUser, MessageType messageType, String richContent) {
        this(message, isUser, new ArrayList<>(), new ArrayList<>(), messageType, richContent, null);
    }

    // New constructor for proposition messages
    public ChatMessage(String message, boolean isUser, MessageType messageType, List<String> propositions) {
        this(message, isUser, new ArrayList<>(), new ArrayList<>(), messageType, null, propositions);
    }

    // Private full constructor
    private ChatMessage(String message, boolean isUser, List<String> quickReplies, List<String> quickReplyValues,
                        MessageType messageType, String richContent, List<String> propositions) {
        this.message = message;
        this.isUser = isUser;
        this.quickReplies = quickReplies != null ? quickReplies : new ArrayList<>();
        this.quickReplyValues = quickReplyValues != null ? quickReplyValues : new ArrayList<>();
        this.messageType = messageType;
        this.richContent = richContent;
        this.propositions = propositions != null ? propositions : new ArrayList<>();
    }

    public String getMessage() { return message; }
    public boolean isUser() { return isUser; }
    public List<String> getQuickReplies() { return quickReplies; }
    public List<String> getQuickReplyValues() { return quickReplyValues; }
    public boolean hasQuickReplies() { return !quickReplies.isEmpty(); }
    public MessageType getMessageType() { return messageType; }
    public String getRichContent() { return richContent; }
    public List<String> getPropositions() { return propositions; }
}

