package com.demo.demo.services;

import com.demo.demo.DTO.*;
import com.demo.demo.entities.UserEntity;

import java.util.List;

public interface PortfolioInterface {
    
    // Core Portfolio Management
    PortfolioResponseDto createPortfolio(CreatePortfolioDto createPortfolioDto, UserEntity user);
    PortfolioResponseDto getPortfolioById(Integer portfolioId, UserEntity user);
    List<PortfolioResponseDto> getUserPortfolios(UserEntity user);
    List<PortfolioResponseDto> getAllPortfolios();
    PortfolioResponseDto updatePortfolio(Integer portfolioId, PortfolioDto portfolioDto, UserEntity user);
    void deletePortfolio(Integer portfolioId, UserEntity user);
    
    // Portfolio Information & Analytics
    PortfolioAnalyticsDto getPortfolioAnalytics(Integer portfolioId, UserEntity user);
    PortfolioResponseDto getPortfolioBalance(Integer portfolioId, UserEntity user);
    PortfolioResponseDto updatePortfolioBalance(Integer portfolioId, Long newBalance, UserEntity user);
    PortfolioResponseDto getPortfolioRisk(Integer portfolioId, UserEntity user);
    PortfolioResponseDto updatePortfolioRisk(Integer portfolioId, Float newRisk, UserEntity user);
    PortfolioResponseDto getPortfolioValue(Integer portfolioId, UserEntity user);
    
    // Financial Operations
    void transferFunds(TransferDto transferDto, UserEntity user);
    void addFunds(Integer portfolioId, Long amount, UserEntity user);
    void withdrawFunds(Integer portfolioId, Long amount, UserEntity user);
    void processTransactionResult(Integer portfolioId, Float gainLoss, UserEntity user);
    void updatePortfolioValue(Integer portfolioId, Float newValue);
    
    // Portfolio Sharing & Collaboration
    List<PortfolioResponseDto> getSharedPortfolios(UserEntity user);
    PortfolioResponseDto createSharedPortfolio(CreatePortfolioDto createPortfolioDto, UserEntity user);
    void inviteUserToPortfolio(InviteUserDto inviteUserDto, UserEntity user);
    void removeUserFromPortfolio(Integer portfolioId, Long userId, UserEntity user);
    List<PortfolioMemberDto> getPortfolioMembers(Integer portfolioId, UserEntity user);
    void updateMemberPermissions(Integer portfolioId, Long userId, String role, UserEntity user);
    
    // Simulation Integration
    void linkPortfolioToSimulation(Integer portfolioId, Integer simulationId, UserEntity user);
    void unlinkPortfolioFromSimulation(Integer portfolioId, Integer simulationId, UserEntity user);
    List<Integer> getPortfolioSimulations(Integer portfolioId, UserEntity user);
    
    // Risk Management
    List<PortfolioResponseDto> getHighRiskPortfolios(Float riskThreshold);
    List<PortfolioResponseDto> getLowBalancePortfolios(Long balanceThreshold);
    void updatePortfolioRiskMetrics(Integer portfolioId);
    void sendRiskAlert(Integer portfolioId, String alertType);
    
    // Portfolio History & Reporting
    List<Object> getPortfolioHistory(Integer portfolioId, UserEntity user);
    PortfolioAnalyticsDto generatePortfolioReport(Integer portfolioId, UserEntity user);
    void exportPortfolioData(Integer portfolioId, String format, UserEntity user);
    
    // Notifications & Alerts
    List<PortfolioNotificationDto> getPortfolioNotifications(Integer portfolioId, UserEntity user);
    void markNotificationAsRead(Long notificationId, UserEntity user);
    void createNotification(Integer portfolioId, String type, String message, UserEntity user);
    void sendBalanceAlert(Integer portfolioId, Long threshold);
    void sendRiskAlert(Integer portfolioId, Float threshold);
    
    // Security & Access Control
    boolean hasPortfolioAccess(Integer portfolioId, UserEntity user);
    boolean hasPortfolioWriteAccess(Integer portfolioId, UserEntity user);
    boolean hasPortfolioAdminAccess(Integer portfolioId, UserEntity user);
    void auditPortfolioAccess(Integer portfolioId, UserEntity user, String action);
    
    // Advanced Features
    PortfolioAnalyticsDto optimizePortfolio(Integer portfolioId, UserEntity user);
    List<PortfolioResponseDto> getPortfolioRecommendations(UserEntity user);
    PortfolioAnalyticsDto benchmarkPortfolio(Integer portfolioId, String benchmark, UserEntity user);
    void rebalancePortfolio(Integer portfolioId, UserEntity user);
    
    // Statistics & Analytics
    PortfolioAnalyticsDto getPortfolioStatistics(Integer portfolioId, UserEntity user);
    List<PortfolioResponseDto> getTopPerformingPortfolios();
    List<PortfolioResponseDto> getPortfoliosByRiskLevel(String riskLevel);
    Double getAveragePortfolioReturn(String period);
    
    // ========== MVP VERSIONS (SANS AUTHENTIFICATION) ==========
    // Ces méthodes sont pour les tests MVP sans login, elles utilisent un utilisateur par défaut
    PortfolioResponseDto getPortfolioByIdMVP(Integer portfolioId);
    PortfolioAnalyticsDto getPortfolioAnalyticsMVP(Integer portfolioId);
    PortfolioResponseDto getPortfolioBalanceMVP(Integer portfolioId);
    PortfolioResponseDto getPortfolioRiskMVP(Integer portfolioId);
    PortfolioResponseDto getPortfolioValueMVP(Integer portfolioId);
    void addFundsMVP(Integer portfolioId, Long amount);
    void withdrawFundsMVP(Integer portfolioId, Long amount);
    void transferFundsMVP(TransferDto transferDto);
    List<PortfolioMemberDto> getPortfolioMembersMVP(Integer portfolioId);
    List<Object> getPortfolioHistoryMVP(Integer portfolioId);
    PortfolioAnalyticsDto generatePortfolioReportMVP(Integer portfolioId);
    List<PortfolioNotificationDto> getPortfolioNotificationsMVP(Integer portfolioId);
    PortfolioAnalyticsDto optimizePortfolioMVP(Integer portfolioId);
    PortfolioAnalyticsDto benchmarkPortfolioMVP(Integer portfolioId, String benchmark);
    void rebalancePortfolioMVP(Integer portfolioId);
    PortfolioAnalyticsDto getPortfolioStatisticsMVP(Integer portfolioId);
}
