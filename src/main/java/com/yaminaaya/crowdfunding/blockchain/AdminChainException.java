package com.yaminaaya.crowdfunding.blockchain;

public class AdminChainException extends Exception {
    private static final long serialVersionUID = 1L;

    private final String userMessage;

    public AdminChainException(String userMessage) {
        super(userMessage);
        this.userMessage = userMessage;
    }

    public AdminChainException(String userMessage, Throwable cause) {
        super(userMessage, cause);
        this.userMessage = userMessage;
    }

    public String getUserMessage() {
        return userMessage;
    }
}
