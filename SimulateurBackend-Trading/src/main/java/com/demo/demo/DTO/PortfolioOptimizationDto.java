package com.demo.demo.DTO;

import java.util.Map;

public class PortfolioOptimizationDto {
    private Double currentRisk;
    private Double currentReturn;
    private Double currentSharpeRatio;
    private Map<String, Map<String, Double>> scenarios;
    private String bestScenario;
    private Double improvementPotential;
    
    // Constructeurs
    public PortfolioOptimizationDto() {}
    
    // Getters & Setters
    public Double getCurrentRisk() { return currentRisk; }
    public void setCurrentRisk(Double currentRisk) { this.currentRisk = currentRisk; }
    
    public Double getCurrentReturn() { return currentReturn; }
    public void setCurrentReturn(Double currentReturn) { this.currentReturn = currentReturn; }
    
    public Double getCurrentSharpeRatio() { return currentSharpeRatio; }
    public void setCurrentSharpeRatio(Double currentSharpeRatio) { this.currentSharpeRatio = currentSharpeRatio; }
    
    public Map<String, Map<String, Double>> getScenarios() { return scenarios; }
    public void setScenarios(Map<String, Map<String, Double>> scenarios) { this.scenarios = scenarios; }
    
    public String getBestScenario() { return bestScenario; }
    public void setBestScenario(String bestScenario) { this.bestScenario = bestScenario; }
    
    public Double getImprovementPotential() { return improvementPotential; }
    public void setImprovementPotential(Double improvementPotential) { this.improvementPotential = improvementPotential; }
}

