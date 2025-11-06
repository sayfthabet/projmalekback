package com.demo.demo.DTO;

public class CVaRResultDto {
    private Double cvar;
    private Double cvarPercentage;
    private Double confidenceLevel;
    private Double expectedLoss;
    
    // Constructeurs
    public CVaRResultDto() {}
    
    // Getters & Setters
    public Double getCvar() { return cvar; }
    public void setCvar(Double cvar) { this.cvar = cvar; }
    
    public Double getCvarPercentage() { return cvarPercentage; }
    public void setCvarPercentage(Double cvarPercentage) { this.cvarPercentage = cvarPercentage; }
    
    public Double getConfidenceLevel() { return confidenceLevel; }
    public void setConfidenceLevel(Double confidenceLevel) { this.confidenceLevel = confidenceLevel; }
    
    public Double getExpectedLoss() { return expectedLoss; }
    public void setExpectedLoss(Double expectedLoss) { this.expectedLoss = expectedLoss; }
}

