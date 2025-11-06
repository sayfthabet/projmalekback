package com.demo.demo.repository;

import com.demo.demo.entities.Portefeuille;
import com.demo.demo.entities.UserEntity;
import com.demo.demo.entities.typePortefeuille;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PortefeuilleRepository extends JpaRepository<Portefeuille, Integer> {
    
    // Find portfolios by type
    List<Portefeuille> findByTypePortefeuille(typePortefeuille type);
    
    // Find individual portfolio by user
    @Query("SELECT p FROM Portefeuille p WHERE p.userIndividuel = :user")
    Optional<Portefeuille> findIndividualPortfolioByUser(@Param("user") UserEntity user);
    
    // Find shared portfolios by user
    @Query("SELECT p FROM Portefeuille p JOIN p.usersPartages u WHERE u = :user")
    List<Portefeuille> findSharedPortfoliosByUser(@Param("user") UserEntity user);
    
    // Find all portfolios for a user (individual + shared)
    @Query("SELECT p FROM Portefeuille p WHERE p.userIndividuel = :user OR :user MEMBER OF p.usersPartages")
    List<Portefeuille> findAllPortfoliosByUser(@Param("user") UserEntity user);
    
    // Find portfolios by balance range
    List<Portefeuille> findBySoldeBetween(Long minBalance, Long maxBalance);
    
    // Find portfolios by risk level
    List<Portefeuille> findByRisqueBetween(Float minRisk, Float maxRisk);
    
    // Find portfolios by net value range
    List<Portefeuille> findByValeurNetteBetween(Float minValue, Float maxValue);
    
    // Check if user is member of shared portfolio
    @Query("SELECT CASE WHEN COUNT(p) > 0 THEN true ELSE false END FROM Portefeuille p WHERE p.id = :portfolioId AND :user MEMBER OF p.usersPartages")
    boolean isUserMemberOfPortfolio(@Param("portfolioId") Integer portfolioId, @Param("user") UserEntity user);
    
    // Find portfolios created by user (for shared portfolios)
    @Query("SELECT p FROM Portefeuille p WHERE p.userIndividuel = :user AND p.typePortefeuille = 'shared'")
    List<Portefeuille> findSharedPortfoliosCreatedByUser(@Param("user") UserEntity user);
    
    // Get portfolio performance statistics
    @Query("SELECT AVG(p.valeurNette) FROM Portefeuille p WHERE p.typePortefeuille = :type")
    Double getAverageNetValueByType(@Param("type") typePortefeuille type);
    
    // Get top performing portfolios
    @Query("SELECT p FROM Portefeuille p ORDER BY p.valeurNette DESC")
    List<Portefeuille> findTopPerformingPortfolios();
    
    // Count portfolios by type
    long countByTypePortefeuille(typePortefeuille type);
    
    // Find portfolios with high risk
    @Query("SELECT p FROM Portefeuille p WHERE p.risque > :threshold")
    List<Portefeuille> findHighRiskPortfolios(@Param("threshold") Float riskThreshold);
    
    // Find portfolios with low balance
    @Query("SELECT p FROM Portefeuille p WHERE p.solde < :threshold")
    List<Portefeuille> findLowBalancePortfolios(@Param("threshold") Long balanceThreshold);
}
