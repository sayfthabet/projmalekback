package com.demo.demo.controllers;

import com.demo.demo.serviceimplement.PortfolioOptimizationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/portfolio-optimization")
@CrossOrigin(origins = "*")
public class PortfolioOptimizationController {
    
    @Autowired
    private PortfolioOptimizationService optimizationService;
    
    /**
     * Simulation Monte Carlo pour un portefeuille
     * GET /api/portfolio-optimization/{id}/monte-carlo?simulations=1000&horizon=12
     */
    @GetMapping("/{id}/monte-carlo")
    public ResponseEntity<Map<String, Object>> runMonteCarlo(
            @PathVariable Integer id,
            @RequestParam(defaultValue = "1000") int simulations,
            @RequestParam(defaultValue = "12") int horizon) {
        try {
            Map<String, Object> result = optimizationService.runMonteCarloSimulation(id, simulations, horizon);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * Optimiser un portefeuille
     * GET /api/portfolio-optimization/{id}/optimize
     */
    @GetMapping("/{id}/optimize")
    public ResponseEntity<Map<String, Object>> optimizePortfolio(@PathVariable Integer id) {
        try {
            Map<String, Object> result = optimizationService.optimizePortfolio(id);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * Calculer le CVaR (Conditional Value at Risk)
     * GET /api/portfolio-optimization/{id}/cvar?confidence=0.95
     */
    @GetMapping("/{id}/cvar")
    public ResponseEntity<Map<String, Object>> calculateCVaR(
            @PathVariable Integer id,
            @RequestParam(defaultValue = "0.95") double confidence) {
        try {
            Map<String, Object> result = optimizationService.calculateCVaR(id, confidence);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * Analyser la sensibilité d'un portefeuille
     * GET /api/portfolio-optimization/{id}/sensitivity
     */
    @GetMapping("/{id}/sensitivity")
    public ResponseEntity<Map<String, Object>> analyzeSensitivity(@PathVariable Integer id) {
        try {
            Map<String, Object> result = optimizationService.analyzeSensitivity(id);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }
}

