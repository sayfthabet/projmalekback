package com.demo.demo.DTO;

import java.util.List;

public class MonteCarloResultDto {
    private Double initialValue;
    private Double meanFinalValue;
    private Double medianFinalValue;
    private Double expectedReturn;
    private Double volatility;
    private Double var95; // Value at Risk à 95%
    private Double var99; // Value at Risk à 99%
    private Double lossProbability;
    private List<List<Double>> simulationPaths;
    private List<Double> finalValues;
    private Integer numberOfSimulations;
    private Integer timeHorizonMonths;
    
    // Constructeurs
    public MonteCarloResultDto() {}
    
    // Getters & Setters
    public Double getInitialValue() { return initialValue; }
    public void setInitialValue(Double initialValue) { this.initialValue = initialValue; }
    
    public Double getMeanFinalValue() { return meanFinalValue; }
    public void setMeanFinalValue(Double meanFinalValue) { this.meanFinalValue = meanFinalValue; }
    
    public Double getMedianFinalValue() { return medianFinalValue; }
    public void setMedianFinalValue(Double medianFinalValue) { this.medianFinalValue = medianFinalValue; }
    
    public Double getExpectedReturn() { return expectedReturn; }
    public void setExpectedReturn(Double expectedReturn) { this.expectedReturn = expectedReturn; }
    
    public Double getVolatility() { return volatility; }
    public void setVolatility(Double volatility) { this.volatility = volatility; }
    
    public Double getVar95() { return var95; }
    public void setVar95(Double var95) { this.var95 = var95; }
    
    public Double getVar99() { return var99; }
    public void setVar99(Double var99) { this.var99 = var99; }
    
    public Double getLossProbability() { return lossProbability; }
    public void setLossProbability(Double lossProbability) { this.lossProbability = lossProbability; }
    
    public List<List<Double>> getSimulationPaths() { return simulationPaths; }
    public void setSimulationPaths(List<List<Double>> simulationPaths) { this.simulationPaths = simulationPaths; }
    
    public List<Double> getFinalValues() { return finalValues; }
    public void setFinalValues(List<Double> finalValues) { this.finalValues = finalValues; }
    
    public Integer getNumberOfSimulations() { return numberOfSimulations; }
    public void setNumberOfSimulations(Integer numberOfSimulations) { this.numberOfSimulations = numberOfSimulations; }
    
    public Integer getTimeHorizonMonths() { return timeHorizonMonths; }
    public void setTimeHorizonMonths(Integer timeHorizonMonths) { this.timeHorizonMonths = timeHorizonMonths; }
}

