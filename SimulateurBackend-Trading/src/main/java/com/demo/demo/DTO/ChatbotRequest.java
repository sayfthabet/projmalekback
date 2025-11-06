package com.demo.demo.DTO;

public class ChatbotRequest {
    private String message;
    private Integer portfolioId; // Optionnel pour contexte du portefeuille
    private String context; // Contexte additionnel (ex: "conservative investor", "aggressive")
    
    // Constructeurs
    public ChatbotRequest() {}
    
    public ChatbotRequest(String message, Integer portfolioId, String context) {
        this.message = message;
        this.portfolioId = portfolioId;
        this.context = context;
    }
    
    // Getters
    public String getMessage() { return message; }
    public Integer getPortfolioId() { return portfolioId; }
    public String getContext() { return context; }
    
    // Setters
    public void setMessage(String message) { this.message = message; }
    public void setPortfolioId(Integer portfolioId) { this.portfolioId = portfolioId; }
    public void setContext(String context) { this.context = context; }
}

