package com.demo.demo.serviceimplement;

import com.demo.demo.entities.Portefeuille;
import com.demo.demo.repository.PortefeuilleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class PortfolioOptimizationService {
    
    @Autowired
    private PortefeuilleRepository portfolioRepository;
     
    // === SIMULATION MONTE CARLO ===
    
    /**
     * Simule l'évolution d'un portefeuille avec Monte Carlo
     * @param portfolioId ID du portefeuille
     * @param numberOfSimulations Nombre de simulations (1000 par défaut)
     * @param timeHorizonMonths Horizon temporel en mois
     * @return Map avec les résultats de simulation
     */
    public Map<String, Object> runMonteCarloSimulation(Integer portfolioId, int numberOfSimulations, int timeHorizonMonths) {
        Optional<Portefeuille> portfolioOpt = portfolioRepository.findById(portfolioId);
        if (!portfolioOpt.isPresent()) {
            throw new RuntimeException("Portefeuille non trouvé");
        }
        
        Portefeuille portfolio = portfolioOpt.get();
        
        // Valeurs initiales
        double initialValue = portfolio.getSolde() != null ? portfolio.getSolde() : 10000;
        double expectedReturn = portfolio.getRendementAnnuel() != null ? portfolio.getRendementAnnuel() / 100.0 : 0.08;
        double volatility = portfolio.getVolatilite() != null ? portfolio.getVolatilite() / 100.0 : 0.15;
        
        // Simulation Monte Carlo
        List<Double> finalValues = new ArrayList<>();
        List<List<Double>> simulationPaths = new ArrayList<>();
        Random random = new Random();
        
        for (int sim = 0; sim < numberOfSimulations; sim++) {
            List<Double> path = new ArrayList<>();
            double currentValue = initialValue;
            path.add(currentValue);
            
            for (int month = 0; month < timeHorizonMonths; month++) {
                // Random walk avec drift et volatilité
                double monthlyReturn = (expectedReturn / 12) + (volatility / Math.sqrt(12)) * random.nextGaussian();
                currentValue = currentValue * (1 + monthlyReturn);
                path.add(currentValue);
            }
            
            finalValues.add(currentValue);
            if (sim < 10) { // Stocker les 10 premières simulations pour visualisation
                simulationPaths.add(path);
            }
        }
        
        // Calcul des statistiques
        double meanFinalValue = finalValues.stream().mapToDouble(Double::doubleValue).average().orElse(0);
        double medianFinalValue = calculateMedian(finalValues);
        
        // Calcul des percentiles pour VaR (Value at Risk)
        Collections.sort(finalValues);
        double var95 = calculatePercentile(finalValues, 0.05);
        double var99 = calculatePercentile(finalValues, 0.01);
        
        // Calcul de la probabilité de perte
        long lossCount = finalValues.stream().filter(v -> v < initialValue).count();
        double lossProbability = (double) lossCount / numberOfSimulations * 100;
        
        // Construction du résultat
        Map<String, Object> result = new HashMap<>();
        result.put("initialValue", initialValue);
        result.put("meanFinalValue", meanFinalValue);
        result.put("medianFinalValue", medianFinalValue);
        result.put("expectedReturn", expectedReturn);
        result.put("volatility", volatility);
        result.put("var95", var95);
        result.put("var99", var99);
        result.put("lossProbability", lossProbability);
        result.put("simulationPaths", simulationPaths);
        result.put("finalValues", finalValues);
        result.put("numberOfSimulations", numberOfSimulations);
        result.put("timeHorizonMonths", timeHorizonMonths);
        
        return result;
    }
    
    /**
     * Calcule le rendement optimal d'un portefeuille
     * @param portfolioId ID du portefeuille
     * @return Map avec les recommandations d'optimisation
     */
    public Map<String, Object> optimizePortfolio(Integer portfolioId) {
        Optional<Portefeuille> portfolioOpt = portfolioRepository.findById(portfolioId);
        if (!portfolioOpt.isPresent()) {
            throw new RuntimeException("Portefeuille non trouvé");
        }
        
        Portefeuille portfolio = portfolioOpt.get();
        
        // Analyse actuelle
        double currentRisk = portfolio.getRisque() != null ? portfolio.getRisque() : 50;
        double currentReturn = portfolio.getRendementAnnuel() != null ? portfolio.getRendementAnnuel() : 8;
        double currentSharpe = portfolio.getRatioSharpe() != null ? portfolio.getRatioSharpe() : 0.5;
        
        // Scénarios d'optimisation
        Map<String, Map<String, Double>> scenarios = new HashMap<>();
        
        // Scénario conservateur
        Map<String, Double> conservative = new HashMap<>();
        conservative.put("risk", currentRisk * 0.6);
        conservative.put("return", currentReturn * 0.7);
        conservative.put("sharpeRatio", 1.2);
        conservative.put("recommendation", 1.0);
        scenarios.put("conservative", conservative);
        
        // Scénario équilibré
        Map<String, Double> balanced = new HashMap<>();
        balanced.put("risk", currentRisk * 0.8);
        balanced.put("return", currentReturn * 0.9);
        balanced.put("sharpeRatio", 1.0);
        balanced.put("recommendation", 2.0);
        scenarios.put("balanced", balanced);
        
        // Scénario agressif
        Map<String, Double> aggressive = new HashMap<>();
        aggressive.put("risk", currentRisk * 1.2);
        aggressive.put("return", currentReturn * 1.3);
        aggressive.put("sharpeRatio", 0.8);
        aggressive.put("recommendation", 3.0);
        scenarios.put("aggressive", aggressive);
        
        // Recommandation basée sur le ratio Sharpe
        String bestScenario = "balanced";
        double bestScore = currentSharpe;
        
        for (Map.Entry<String, Map<String, Double>> entry : scenarios.entrySet()) {
            double score = entry.getValue().get("sharpeRatio");
            if (score > bestScore) {
                bestScore = score;
                bestScenario = entry.getKey();
            }
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("currentRisk", currentRisk);
        result.put("currentReturn", currentReturn);
        result.put("currentSharpeRatio", currentSharpe);
        result.put("scenarios", scenarios);
        result.put("bestScenario", bestScenario);
        result.put("improvementPotential", ((bestScore - currentSharpe) / currentSharpe) * 100);
        
        return result;
    }
    
    /**
     * Calcule le risque ajusté (CVaR - Conditional Value at Risk)
     * @param portfolioId ID du portefeuille
     * @param confidenceLevel Niveau de confiance (0.95 ou 0.99)
     * @return Valeur du CVaR
     */
    public Map<String, Object> calculateCVaR(Integer portfolioId, double confidenceLevel) {
        Optional<Portefeuille> portfolioOpt = portfolioRepository.findById(portfolioId);
        if (!portfolioOpt.isPresent()) {
            throw new RuntimeException("Portefeuille non trouvé");
        }
        
        Portefeuille portfolio = portfolioOpt.get();
        double initialValue = portfolio.getSolde() != null ? portfolio.getSolde() : 10000;
        
        // Simulation rapide pour CVaR
        int simulations = 5000;
        List<Double> losses = new ArrayList<>();
        Random random = new Random();
        
        double expectedReturn = portfolio.getRendementAnnuel() != null ? portfolio.getRendementAnnuel() / 100.0 : 0.08;
        double volatility = portfolio.getVolatilite() != null ? portfolio.getVolatilite() / 100.0 : 0.15;
        
        for (int i = 0; i < simulations; i++) {
            double returnValue = (expectedReturn) + volatility * random.nextGaussian();
            double finalValue = initialValue * (1 + returnValue);
            double loss = initialValue - finalValue;
            if (loss > 0) {
                losses.add(loss);
            }
        }
        
        Collections.sort(losses, Collections.reverseOrder()); // Tri décroissant
        int index = (int) (losses.size() * confidenceLevel);
        double cvar = losses.subList(0, index).stream().mapToDouble(Double::doubleValue).average().orElse(0);
        
        Map<String, Object> result = new HashMap<>();
        result.put("cvar", cvar);
        result.put("cvarPercentage", (cvar / initialValue) * 100);
        result.put("confidenceLevel", confidenceLevel);
        result.put("expectedLoss", cvar);
        
        return result;
    }
    
    /**
     * Analyse la sensibilité du portefeuille
     * @param portfolioId ID du portefeuille
     * @return Map avec l'analyse de sensibilité
     */
    public Map<String, Object> analyzeSensitivity(Integer portfolioId) {
        Optional<Portefeuille> portfolioOpt = portfolioRepository.findById(portfolioId);
        if (!portfolioOpt.isPresent()) {
            throw new RuntimeException("Portefeuille non trouvé");
        }
        
        Portefeuille portfolio = portfolioOpt.get();
        double baseReturn = portfolio.getRendementAnnuel() != null ? portfolio.getRendementAnnuel() : 8;
        double baseVolatility = portfolio.getVolatilite() != null ? portfolio.getVolatilite() : 15;
        
        // Test de sensibilité à différents scénarios de volatilité
        Map<String, Object> sensitivity = new HashMap<>();
        List<Map<String, Object>> scenarios = new ArrayList<>();
        
        for (double volChange = -0.3; volChange <= 0.3; volChange += 0.1) {
            double newVol = baseVolatility * (1 + volChange);
            Map<String, Object> scenario = new HashMap<>();
            scenario.put("volatilityChange", volChange * 100);
            scenario.put("newVolatility", newVol);
            
            // Calcul du rendement ajusté (hypothèse: relation linéaire simplifiée)
            double adjustedReturn = baseReturn * (1 - volChange * 0.5);
            scenario.put("adjustedReturn", adjustedReturn);
            
            // Calcul du nouveau ratio Sharpe
            double sharpeRatio = (adjustedReturn / 100.0) / (newVol / 100.0);
            scenario.put("sharpeRatio", sharpeRatio);
            
            scenarios.add(scenario);
        }
        
        sensitivity.put("baseReturn", baseReturn);
        sensitivity.put("baseVolatility", baseVolatility);
        sensitivity.put("scenarios", scenarios);
        
        return sensitivity;
    }
    
    // === MÉTHODES UTILITAIRES ===
    
    private double calculateMedian(List<Double> values) {
        List<Double> sorted = new ArrayList<>(values);
        Collections.sort(sorted);
        int size = sorted.size();
        if (size % 2 == 0) {
            return (sorted.get(size / 2 - 1) + sorted.get(size / 2)) / 2.0;
        } else {
            return sorted.get(size / 2);
        }
    }
    
    private double calculatePercentile(List<Double> sortedValues, double percentile) {
        int index = (int) (sortedValues.size() * percentile);
        if (index >= sortedValues.size()) {
            index = sortedValues.size() - 1;
        }
        return sortedValues.get(index);
    }
}

