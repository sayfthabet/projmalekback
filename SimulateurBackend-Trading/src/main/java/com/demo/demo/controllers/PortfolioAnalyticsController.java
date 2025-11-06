package com.demo.demo.controllers;

import com.demo.demo.DTO.PortfolioAnalyticsDto;
import com.demo.demo.entities.UserEntity;
import com.demo.demo.security.CustoUserDetailsService;
import com.demo.demo.serviceimplement.PortfolioAnalyticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/portfolio-analytics")
@CrossOrigin(origins = "*")
public class PortfolioAnalyticsController {
    
    @Autowired
    private PortfolioAnalyticsService analyticsService;
    
    @Autowired
    private CustoUserDetailsService userDetailsService;
    
    private UserEntity getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        return (UserEntity) userDetailsService.loadUserByUsername(username);
    }
    
    // Endpoint pour obtenir toutes les analytics (MVP)
    @GetMapping
    public ResponseEntity<List<PortfolioAnalyticsDto>> getAllAnalytics() {
        try {
            List<PortfolioAnalyticsDto> allAnalytics = analyticsService.getAllPortfolioAnalytics();
            return ResponseEntity.ok(allAnalytics);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).build();
        }
    }
    
    @GetMapping("/top-performers")
    public ResponseEntity<List<PortfolioAnalyticsDto>> getTopPerformers(@RequestParam(defaultValue = "10") int limit) {
        try {
            List<PortfolioAnalyticsDto> topPerformers = analyticsService.getTopPerformers(limit);
            return ResponseEntity.ok(topPerformers);
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }
    
    @GetMapping("/market-metrics")
    public ResponseEntity<Map<String, Double>> getMarketMetrics() {
        try {
            Map<String, Double> metrics = analyticsService.calculateMarketMetrics();
            return ResponseEntity.ok(metrics);
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }
    
    @GetMapping("/benchmark")
    public ResponseEntity<Map<String, Object>> getBenchmarkData() {
        try {
            Map<String, Double> metrics = analyticsService.calculateMarketMetrics();
            return ResponseEntity.ok(Map.of(
                "benchmarkReturn", 8.0,
                "marketVolatility", 15.0,
                "riskFreeRate", 2.0,
                "marketMetrics", metrics
            ));
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }
}
