package com.demo.demo.serviceimplement;

import com.demo.demo.DTO.PortfolioAnalyticsDto;
import com.demo.demo.entities.Portefeuille;
import com.demo.demo.entities.PortfolioHistory;
import com.demo.demo.repository.PortefeuilleRepository;
import com.demo.demo.repository.PortfolioHistoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class PortfolioAnalyticsService {
    
    @Autowired
    private PortefeuilleRepository portfolioRepository;
    
    @Autowired
    private PortfolioHistoryRepository historyRepository;
    
    public PortfolioAnalyticsDto calculateAdvancedAnalytics(Portefeuille portfolio) {
        PortfolioAnalyticsDto analytics = new PortfolioAnalyticsDto();
        
        analytics.setIdPortefeuille(portfolio.getId());
        analytics.setNomPortefeuille(portfolio.getNomPortefeuille());
        analytics.setRendementTotal(portfolio.getRendementTotal());
        analytics.setRendementAnnuel(portfolio.getRendementAnnuel());
        analytics.setVolatilite(portfolio.getVolatilite());
        analytics.setRatioSharpe(portfolio.getRatioSharpe());
        analytics.setDrawdownMaximal(portfolio.getDrawdownMaximalReel());
        analytics.setNiveauRisque(calculateRiskLevel(portfolio.getRisque()));
        analytics.setBeta(calculateBeta(portfolio));
        analytics.setAlpha(calculateAlpha(portfolio));
        analytics.setValeurARisque(calculateValueAtRisk(portfolio));
        analytics.setPerteAttendue(calculateExpectedShortfall(portfolio));
        analytics.setRisqueConcentration(calculateConcentrationRisk(portfolio));
        analytics.setNombreActifs(calculateNumberOfAssets(portfolio));
        analytics.setTotalTransactions(countTransactions(portfolio));
        analytics.setTailleMoyenneTransaction(calculateAverageTransactionSize(portfolio));
        analytics.setTauxReussite(calculateWinRate(portfolio));
        analytics.setGainMoyen(calculateAverageWin(portfolio));
        analytics.setPerteMoyenne(calculateAverageLoss(portfolio));
        analytics.setRendementReference(calculateBenchmarkReturn(portfolio));
        analytics.setErreurSuivi(calculateTrackingError(portfolio));
        analytics.setRatioInformation(calculateInformationRatio(portfolio));
        analytics.setDerniereMiseAJour(LocalDateTime.now());
        analytics.setDateAnalyse(LocalDateTime.now());
        
        return analytics;
    }
    
    public List<PortfolioAnalyticsDto> generatePortfolioComparison(List<Portefeuille> portfolios) {
        return portfolios.stream()
            .map(this::calculateAdvancedAnalytics)
            .sorted(Comparator.comparing(PortfolioAnalyticsDto::getRatioSharpe).reversed())
            .collect(Collectors.toList());
    }
    
    public PortfolioAnalyticsDto calculateRiskMetrics(Portefeuille portfolio) {
        Float risk = portfolio.getRisque();
        
        PortfolioAnalyticsDto analytics = new PortfolioAnalyticsDto();
        analytics.setIdPortefeuille(portfolio.getId());
        analytics.setNiveauRisque(calculateRiskLevel(risk));
        analytics.setVolatilite(risk / 10.0f); // Calcul simplifié
        analytics.setValeurARisque(calculateValueAtRisk(portfolio));
        analytics.setPerteAttendue(calculateExpectedShortfall(portfolio));
        analytics.setBeta(calculateBeta(portfolio));
        analytics.setAlpha(calculateAlpha(portfolio));
        analytics.setRisqueConcentration(calculateConcentrationRisk(portfolio));
        
        return analytics;
    }
    
    public Map<String, Object> generatePerformanceReport(Portefeuille portfolio, String period) {
        Map<String, Object> report = new HashMap<>();
        
        report.put("idPortefeuille", portfolio.getId());
        report.put("nomPortefeuille", portfolio.getNomPortefeuille());
        report.put("periode", period);
        report.put("rendementTotal", portfolio.getRendementTotal());
        report.put("rendementAnnuel", portfolio.getRendementAnnuel());
        report.put("volatilite", portfolio.getVolatilite());
        report.put("ratioSharpe", portfolio.getRatioSharpe());
        report.put("drawdownMaximal", portfolio.getDrawdownMaximalReel());
        report.put("niveauRisque", calculateRiskLevel(portfolio.getRisque()));
        
        // Add performance comparison
        List<PortfolioHistory> history = historyRepository.findPortfolioHistorySince(
            portfolio, LocalDateTime.now().minusDays(30));
        report.put("recentActivity", history.size());
        
        return report;
    }
    
    // ANCIENNE VERSION (commentée pour référence):
    // public List<PortfolioAnalyticsDto> getTopPerformers(int limit) {
    //     return portfolioRepository.findAll().stream()
    //         .sorted(Comparator.comparing(Portefeuille::getRendementTotal, Comparator.nullsLast(Comparator.reverseOrder())))
    //         .limit(limit)
    //         .map(this::calculateAdvancedAnalytics)
    //         .collect(Collectors.toList());
    // }
    
    // NOUVELLE VERSION: Méthode pour obtenir toutes les analytics
    public List<PortfolioAnalyticsDto> getAllPortfolioAnalytics() {
        return portfolioRepository.findAll().stream()
            .map(this::calculateAdvancedAnalytics)
            .collect(Collectors.toList());
    }
    
    public List<PortfolioAnalyticsDto> getTopPerformers(int limit) {
        return portfolioRepository.findAll().stream()
            .sorted(Comparator.comparing(Portefeuille::getRendementTotal, Comparator.nullsLast(Comparator.reverseOrder())))
            .limit(limit)
            .map(this::calculateAdvancedAnalytics)
            .collect(Collectors.toList());
    }
    
    public Map<String, Double> calculateMarketMetrics() {
        Map<String, Double> metrics = new HashMap<>();
        
        List<Portefeuille> allPortfolios = portfolioRepository.findAll();
        
        if (!allPortfolios.isEmpty()) {
            Double averageReturn = allPortfolios.stream()
                .mapToDouble(p -> p.getRendementTotal() != null ? p.getRendementTotal() : 0.0)
                .average()
                .orElse(0.0);
            
            Double averageRisk = allPortfolios.stream()
                .mapToDouble(p -> p.getRisque() != null ? p.getRisque() : 0.0)
                .average()
                .orElse(0.0);
            
            Double averageSharpe = allPortfolios.stream()
                .mapToDouble(p -> p.getRatioSharpe() != null ? p.getRatioSharpe() : 0.0)
                .average()
                .orElse(0.0);
            
            metrics.put("averageReturn", averageReturn);
            metrics.put("averageRisk", averageRisk);
            metrics.put("averageSharpe", averageSharpe);
            metrics.put("totalPortfolios", (double) allPortfolios.size());
        }
        
        return metrics;
    }
    
    // Helper methods for calculations
    private String calculateRiskLevel(Float risk) {
        if (risk == null) return "INCONNU";
        if (risk < 30) return "FAIBLE";
        if (risk < 70) return "MOYEN";
        return "ELEVE";
    }
    
    private Float calculateBeta(Portefeuille portfolio) {
        //  market data
        return portfolio.getRisque() / 100.0f;
    }
    
    private Float calculateAlpha(Portefeuille portfolio) {
        // Calcul simplifié de l'alpha
        Float expectedReturn = portfolio.getRisque() * 0.5f; // Rendement attendu simplifié
        Float actualReturn = portfolio.getRendementTotal() != null ? portfolio.getRendementTotal() : 0.0f;
        return actualReturn - expectedReturn;
    }
    
    private Float calculateValueAtRisk(Portefeuille portfolio) {
        // Simplified VaR calculation (95% confidence level)
        Float portfolioValue = portfolio.getValeurNette() != null ? portfolio.getValeurNette() : 0.0f;
        Float volatility = portfolio.getRisque() / 100.0f;
        return portfolioValue * volatility * 1.645f; // 95% VaR
    }
    
    private Float calculateExpectedShortfall(Portefeuille portfolio) {
        // Simplified Expected Shortfall calculation
        Float var = calculateValueAtRisk(portfolio);
        return var * 1.3f; // Simplified ES as 1.3 * VaR
    }
    
    private Float calculateConcentrationRisk(Portefeuille portfolio) {
        // Simplified concentration risk calculation
        return Math.min(portfolio.getRisque() / 10.0f, 1.0f);
    }
    
    private Integer calculateNumberOfAssets(Portefeuille portfolio) {
        // Simplified - in real implementation, this would count actual assets
        return Math.max(1, (int) (portfolio.getRisque() / 10.0f));
    }
    
    private Long countTransactions(Portefeuille portfolio) {
        List<PortfolioHistory> transactions = historyRepository.findByPortfolioAndAction(
            portfolio, PortfolioHistory.HistoryAction.FUNDS_ADDED);
        transactions.addAll(historyRepository.findByPortfolioAndAction(
            portfolio, PortfolioHistory.HistoryAction.FUNDS_WITHDRAWN));
        return (long) transactions.size();
    }
    
    private Float calculateAverageTransactionSize(Portefeuille portfolio) {
        // Simplified calculation
        Long totalTransactions = countTransactions(portfolio);
        if (totalTransactions == 0) return 0.0f;
        
        Float totalValue = portfolio.getValeurNette() != null ? portfolio.getValeurNette() : 0.0f;
        return totalValue / totalTransactions;
    }
    
    private Float calculateWinRate(Portefeuille portfolio) {
        // Calcul simplifié du taux de réussite
        Float totalReturn = portfolio.getRendementTotal() != null ? portfolio.getRendementTotal() : 0.0f;
        return totalReturn > 0 ? 1.0f : 0.0f;
    }
    
    private Float calculateAverageWin(Portefeuille portfolio) {
        // Calcul simplifié
        Float totalReturn = portfolio.getRendementTotal() != null ? portfolio.getRendementTotal() : 0.0f;
        return Math.max(0, totalReturn);
    }
    
    private Float calculateAverageLoss(Portefeuille portfolio) {
        // Calcul simplifié
        Float totalReturn = portfolio.getRendementTotal() != null ? portfolio.getRendementTotal() : 0.0f;
        return Math.min(0, totalReturn);
    }
    
    private Float calculateBenchmarkReturn(Portefeuille portfolio) {
        // Simplified benchmark return (market average)
        return 8.0f; // 8% annual return as benchmark
    }
    
    private Float calculateTrackingError(Portefeuille portfolio) {
        // Calcul simplifié de l'erreur de suivi
        Float portfolioReturn = portfolio.getRendementAnnuel() != null ? portfolio.getRendementAnnuel() : 0.0f;
        Float benchmarkReturn = calculateBenchmarkReturn(portfolio);
        return Math.abs(portfolioReturn - benchmarkReturn);
    }
    
    private Float calculateInformationRatio(Portefeuille portfolio) {
        // Calcul simplifié du ratio d'information
        Float trackingError = calculateTrackingError(portfolio);
        if (trackingError == 0) return 0.0f;
        
        Float portfolioReturn = portfolio.getRendementAnnuel() != null ? portfolio.getRendementAnnuel() : 0.0f;
        Float benchmarkReturn = calculateBenchmarkReturn(portfolio);
        return (portfolioReturn - benchmarkReturn) / trackingError;
    }
}
