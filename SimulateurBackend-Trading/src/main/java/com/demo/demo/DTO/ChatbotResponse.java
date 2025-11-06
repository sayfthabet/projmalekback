package com.demo.demo.DTO;

public class ChatbotResponse {
    private String message;
    private String advice;
    private String riskLevel; // FAIBLE, MOYEN, ELEVE
    private String recommendation; // ACHETER, VENDRE, CONSERVER
    private Double confidence; // Niveau de confiance de 0 à 1
    
    // Constructeurs
    public ChatbotResponse() {}
    
    public ChatbotResponse(String message, String advice, String riskLevel, String recommendation, Double confidence) {
        this.message = message;
        this.advice = advice;
        this.riskLevel = riskLevel;
        this.recommendation = recommendation;
        this.confidence = confidence;
    }
    
    // Builder statique
    public static ChatbotResponseBuilder builder() {
        return new ChatbotResponseBuilder();
    }
    
    // Getters
    public String getMessage() { return message; }
    public String getAdvice() { return advice; }
    public String getRiskLevel() { return riskLevel; }
    public String getRecommendation() { return recommendation; }
    public Double getConfidence() { return confidence; }
    
    // Setters
    public void setMessage(String message) { this.message = message; }
    public void setAdvice(String advice) { this.advice = advice; }
    public void setRiskLevel(String riskLevel) { this.riskLevel = riskLevel; }
    public void setRecommendation(String recommendation) { this.recommendation = recommendation; }
    public void setConfidence(Double confidence) { this.confidence = confidence; }
    
    // Builder class
    public static class ChatbotResponseBuilder {
        private String message;
        private String advice;
        private String riskLevel;
        private String recommendation;
        private Double confidence;
        
        public ChatbotResponseBuilder message(String message) {
            this.message = message;
            return this;
        }
        
        public ChatbotResponseBuilder advice(String advice) {
            this.advice = advice;
            return this;
        }
        
        public ChatbotResponseBuilder riskLevel(String riskLevel) {
            this.riskLevel = riskLevel;
            return this;
        }
        
        public ChatbotResponseBuilder recommendation(String recommendation) {
            this.recommendation = recommendation;
            return this;
        }
        
        public ChatbotResponseBuilder confidence(Double confidence) {
            this.confidence = confidence;
            return this;
        }
        
        public ChatbotResponse build() {
            return new ChatbotResponse(message, advice, riskLevel, recommendation, confidence);
        }
    }
}

