package com.demo.demo.repository;

import com.demo.demo.entities.Portefeuille;
import com.demo.demo.entities.PortfolioHistory;
import com.demo.demo.entities.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PortfolioHistoryRepository extends JpaRepository<PortfolioHistory, Long> {
    
    List<PortfolioHistory> findByPortfolio(Portefeuille portfolio);
    List<PortfolioHistory> findByPerformedBy(UserEntity user);
    
    @Query("SELECT h FROM PortfolioHistory h WHERE h.portfolio = :portfolio ORDER BY h.createdAt DESC")
    List<PortfolioHistory> findPortfolioHistoryOrdered(@Param("portfolio") Portefeuille portfolio);
    
    @Query("SELECT h FROM PortfolioHistory h WHERE h.portfolio = :portfolio AND h.createdAt >= :since")
    List<PortfolioHistory> findPortfolioHistorySince(@Param("portfolio") Portefeuille portfolio, @Param("since") LocalDateTime since);
    
    @Query("SELECT h FROM PortfolioHistory h WHERE h.portfolio = :portfolio AND h.action = :action")
    List<PortfolioHistory> findByPortfolioAndAction(@Param("portfolio") Portefeuille portfolio, @Param("action") PortfolioHistory.HistoryAction action);
    
    @Query("SELECT COUNT(h) FROM PortfolioHistory h WHERE h.portfolio = :portfolio")
    Long countHistoryByPortfolio(@Param("portfolio") Portefeuille portfolio);
    
    void deleteByPortfolio(Portefeuille portfolio);
    void deleteByPerformedBy(UserEntity user);
}
