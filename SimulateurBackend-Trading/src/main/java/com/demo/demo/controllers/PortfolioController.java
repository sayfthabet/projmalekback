package com.demo.demo.controllers;

import com.demo.demo.DTO.*;
import com.demo.demo.entities.UserEntity;
import com.demo.demo.repository.UserRepo;
import com.demo.demo.security.CustoUserDetailsService;
import com.demo.demo.services.PortfolioInterface;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/portfolios")
@CrossOrigin(origins = "*")
public class PortfolioController {
    
    @Autowired
    private PortfolioInterface portfolioService;
    
    @Autowired
    private CustoUserDetailsService userDetailsService;
    
    @Autowired
    private UserRepo userRepository;
    
    // Endpoint de test pour vérifier la configuration
    @GetMapping("/test")
    public ResponseEntity<String> test() {
        return ResponseEntity.ok("Portfolio controller is working! No authentication required.");
    }
    
    // Endpoint de test pour vérifier la sécurité
    @GetMapping("/security-test")
    public ResponseEntity<String> securityTest() {
        return ResponseEntity.ok("Security test: endpoints require authentication (current user).");
    }
    
    // Endpoint pour créer un utilisateur de test (MVP)
    @PostMapping("/create-test-user")
    public ResponseEntity<String> createTestUser() {
        try {
            UserEntity testUser = getDefaultUserForMVP();
            return ResponseEntity.ok("Test user created successfully: " + testUser.getUsername());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Error creating test user: " + e.getMessage());
        }
    }
    
    // Helper method to get current user
    private UserEntity getCurrentUser() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || !authentication.isAuthenticated() || 
                authentication.getName() == null || authentication.getName().equals("anonymousUser")) {
                throw new RuntimeException("User not authenticated");
            }
            String username = authentication.getName();
            // Utiliser directement le repository pour récupérer UserEntity
            UserEntity user = userRepository.findByUsername(username);
            if (user == null) {
                throw new RuntimeException("User not found: " + username);
            }
            return user;
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to get current user: " + e.getMessage(), e);
        }
    }
    
    // Helper method pour MVP - utilise un utilisateur par défaut
    private UserEntity getDefaultUserForMVP() {
        try {
            // Essayer de trouver l'utilisateur MVP spécifique par username ou email
            UserEntity existingUser = userRepository.findByUsername("mvp_user");
            if (existingUser != null) {
                return existingUser; // Retourner l'utilisateur MVP existant
            }
            
            // Essayer avec l'email si le username n'a pas fonctionné
            existingUser = userRepository.findByEmail("mvp@test.com");
            if (existingUser != null) {
                return existingUser; // Retourner l'utilisateur MVP existant
            }
            
            // Si l'utilisateur MVP n'existe pas, créer un utilisateur par défaut avec tous les champs requis
            UserEntity defaultUser = new UserEntity();
            defaultUser.setUsername("mvp_user");
            defaultUser.setEmail("mvp@test.com");
            defaultUser.setPassword("password"); // En production, il faudrait hasher
            defaultUser.setFirstName("MVP");
            defaultUser.setLastName("User");
            defaultUser.setAddress("123 Test Street");
            defaultUser.setCin(12345678);
            defaultUser.setTelephone(123456789);
            defaultUser.setAge(25);
            defaultUser.setNiveau(com.demo.demo.entities.niveau.DEBUTANT);
            defaultUser.setBadge(com.demo.demo.entities.badge.BRONZE);
            defaultUser.setTsi(0.0f);
            defaultUser.setDateInscription(new java.util.Date());
            
            // Pour le MVP, on peut créer l'utilisateur sans rôle pour l'instant
            // Le rôle sera géré par la base de données si nécessaire
            
            return userRepository.save(defaultUser);
        } catch (Exception e) {
            e.printStackTrace(); // Pour debug
            // En cas d'erreur, créer un utilisateur minimal pour le MVP
            UserEntity defaultUser = new UserEntity();
            defaultUser.setUsername("mvp_user");
            defaultUser.setEmail("mvp@test.com");
            defaultUser.setPassword("password");
            defaultUser.setFirstName("MVP");
            defaultUser.setLastName("User");
            defaultUser.setCin(12345678);
            defaultUser.setTelephone(123456789);
            defaultUser.setAge(25);
            defaultUser.setNiveau(com.demo.demo.entities.niveau.DEBUTANT);
            defaultUser.setBadge(com.demo.demo.entities.badge.BRONZE);
            defaultUser.setTsi(0.0f);
            defaultUser.setDateInscription(new java.util.Date());
            return defaultUser;
        }
    }
    
    // Core Portfolio Management Endpoints
    @PostMapping
    public ResponseEntity<PortfolioResponseDto> createPortfolio(@Valid @RequestBody CreatePortfolioDto createPortfolioDto) {
        try {
            UserEntity currentUser = getCurrentUser();
            PortfolioResponseDto portfolio = portfolioService.createPortfolio(createPortfolioDto, currentUser);
            return ResponseEntity.status(HttpStatus.CREATED).body(portfolio);
        } catch (RuntimeException e) {
            if (e.getMessage() != null && e.getMessage().contains("not authenticated")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    // (MVP endpoints supprimés)
    
    @GetMapping("/{id}")
    public ResponseEntity<PortfolioResponseDto> getPortfolio(@PathVariable Integer id) {
        try {
            UserEntity currentUser = getCurrentUser();
            PortfolioResponseDto portfolio = portfolioService.getPortfolioById(id, currentUser);
            return ResponseEntity.ok(portfolio);
        } catch (RuntimeException e) {
            if (e.getMessage() != null && e.getMessage().contains("not authenticated")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }
    
    // ANCIENNE VERSION (commentée pour référence):
    // @GetMapping
    // public ResponseEntity<List<PortfolioResponseDto>> getUserPortfolios() {
    //     try {
    //         UserEntity defaultUser = getDefaultUserForMVP();
    //         List<PortfolioResponseDto> portfolios = portfolioService.getUserPortfolios(defaultUser);
    //         return ResponseEntity.ok(portfolios);
    //     } catch (Exception e) {
    //         e.printStackTrace(); // Pour debug
    //         return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
    //     }
    // }
    
    @GetMapping
    public ResponseEntity<List<PortfolioResponseDto>> getUserPortfolios() {
        try {
            UserEntity currentUser = getCurrentUser();
            List<PortfolioResponseDto> portfolios = portfolioService.getUserPortfolios(currentUser);
            return ResponseEntity.ok(portfolios);
        } catch (RuntimeException e) {
            if (e.getMessage() != null && e.getMessage().contains("not authenticated")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping("/all")
    public ResponseEntity<List<PortfolioResponseDto>> getAllPortfolios() {
        try {
            List<PortfolioResponseDto> portfolios = portfolioService.getAllPortfolios();
            return ResponseEntity.ok(portfolios);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    // (Endpoints MVP supprimés)
    
    @PutMapping("/{id}")
    public ResponseEntity<PortfolioResponseDto> updatePortfolio(@PathVariable Integer id, @Valid @RequestBody PortfolioDto portfolioDto) {
        try {
            UserEntity currentUser = getCurrentUser();
            PortfolioResponseDto portfolio = portfolioService.updatePortfolio(id, portfolioDto, currentUser);
            return ResponseEntity.ok(portfolio);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePortfolio(@PathVariable Integer id) {
        try {
            UserEntity currentUser = getCurrentUser();
            portfolioService.deletePortfolio(id, currentUser);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
    }
    
    // Portfolio Information & Analytics Endpoints
    @GetMapping("/{id}/analytics")
    public ResponseEntity<PortfolioAnalyticsDto> getPortfolioAnalytics(@PathVariable Integer id) {
        try {
            UserEntity currentUser = getCurrentUser();
            PortfolioAnalyticsDto analytics = portfolioService.getPortfolioAnalytics(id, currentUser);
            return ResponseEntity.ok(analytics);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }
    
    @GetMapping("/{id}/balance")
    public ResponseEntity<PortfolioResponseDto> getPortfolioBalance(@PathVariable Integer id) {
        try {
            UserEntity currentUser = getCurrentUser();
            PortfolioResponseDto portfolio = portfolioService.getPortfolioBalance(id, currentUser);
            return ResponseEntity.ok(portfolio);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }
    
    @PutMapping("/{id}/balance")
    public ResponseEntity<PortfolioResponseDto> updatePortfolioBalance(@PathVariable Integer id, @RequestParam Long balance) {
        try {
            UserEntity currentUser = getCurrentUser();
            PortfolioResponseDto portfolio = portfolioService.updatePortfolioBalance(id, balance, currentUser);
            return ResponseEntity.ok(portfolio);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    @GetMapping("/{id}/risk")
    public ResponseEntity<PortfolioResponseDto> getPortfolioRisk(@PathVariable Integer id) {
        try {
            UserEntity currentUser = getCurrentUser();
            PortfolioResponseDto portfolio = portfolioService.getPortfolioRisk(id, currentUser);
            return ResponseEntity.ok(portfolio);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }
    
    @PutMapping("/{id}/risk")
    public ResponseEntity<PortfolioResponseDto> updatePortfolioRisk(@PathVariable Integer id, @RequestParam Float risk) {
        try {
            UserEntity currentUser = getCurrentUser();
            PortfolioResponseDto portfolio = portfolioService.updatePortfolioRisk(id, risk, currentUser);
            return ResponseEntity.ok(portfolio);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    @GetMapping("/{id}/value")
    public ResponseEntity<PortfolioResponseDto> getPortfolioValue(@PathVariable Integer id) {
        try {
            UserEntity currentUser = getCurrentUser();
            PortfolioResponseDto portfolio = portfolioService.getPortfolioValue(id, currentUser);
            return ResponseEntity.ok(portfolio);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }
    
    // Financial Operations Endpoints
    @PostMapping("/transfer")
    public ResponseEntity<Void> transferFunds(@Valid @RequestBody TransferDto transferDto) {
        try {
            UserEntity currentUser = getCurrentUser();
            portfolioService.transferFunds(transferDto, currentUser);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    @PostMapping("/{id}/add-funds")
    public ResponseEntity<Void> addFunds(@PathVariable Integer id, @RequestParam Long amount) {
        try {
            UserEntity currentUser = getCurrentUser();
            portfolioService.addFunds(id, amount, currentUser);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    @PostMapping("/{id}/withdraw-funds")
    public ResponseEntity<Void> withdrawFunds(@PathVariable Integer id, @RequestParam Long amount) {
        try {
            UserEntity currentUser = getCurrentUser();
            portfolioService.withdrawFunds(id, amount, currentUser);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    @PostMapping("/{id}/transaction-result")
    public ResponseEntity<Void> processTransactionResult(@PathVariable Integer id, @RequestParam Float gainLoss) {
        try {
            UserEntity currentUser = getCurrentUser();
            portfolioService.processTransactionResult(id, gainLoss, currentUser);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    @PutMapping("/{id}/value")
    public ResponseEntity<Void> updatePortfolioValue(@PathVariable Integer id, @RequestParam Float value) {
        try {
            portfolioService.updatePortfolioValue(id, value);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    // Portfolio Sharing & Collaboration Endpoints
    @GetMapping("/shared")
    public ResponseEntity<List<PortfolioResponseDto>> getSharedPortfolios() {
        try {
            UserEntity currentUser = getCurrentUser();
            List<PortfolioResponseDto> portfolios = portfolioService.getSharedPortfolios(currentUser);
            return ResponseEntity.ok(portfolios);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @PostMapping("/shared")
    public ResponseEntity<PortfolioResponseDto> createSharedPortfolio(@Valid @RequestBody CreatePortfolioDto createPortfolioDto) {
        try {
            UserEntity currentUser = getCurrentUser();
            PortfolioResponseDto portfolio = portfolioService.createSharedPortfolio(createPortfolioDto, currentUser);
            return ResponseEntity.status(HttpStatus.CREATED).body(portfolio);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    @PostMapping("/invite")
    public ResponseEntity<Void> inviteUserToPortfolio(@Valid @RequestBody InviteUserDto inviteUserDto) {
        try {
            UserEntity currentUser = getCurrentUser();
            portfolioService.inviteUserToPortfolio(inviteUserDto, currentUser);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    @DeleteMapping("/{id}/members/{userId}")
    public ResponseEntity<Void> removeUserFromPortfolio(@PathVariable Integer id, @PathVariable Long userId) {
        try {
            UserEntity currentUser = getCurrentUser();
            portfolioService.removeUserFromPortfolio(id, userId, currentUser);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
    }
    
    @GetMapping("/{id}/members")
    public ResponseEntity<List<PortfolioMemberDto>> getPortfolioMembers(@PathVariable Integer id) {
        try {
            UserEntity currentUser = getCurrentUser();
            List<PortfolioMemberDto> members = portfolioService.getPortfolioMembers(id, currentUser);
            return ResponseEntity.ok(members);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }
    
    @PutMapping("/{id}/members/{userId}/permissions")
    public ResponseEntity<Void> updateMemberPermissions(@PathVariable Integer id, @PathVariable Long userId, @RequestParam String role) {
        try {
            UserEntity currentUser = getCurrentUser();
            portfolioService.updateMemberPermissions(id, userId, role, currentUser);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
    }
    
    // Simulation Integration Endpoints
    @PostMapping("/{id}/simulations/{simulationId}")
    public ResponseEntity<Void> linkPortfolioToSimulation(@PathVariable Integer id, @PathVariable Integer simulationId) {
        try {
            UserEntity currentUser = getCurrentUser();
            portfolioService.linkPortfolioToSimulation(id, simulationId, currentUser);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    @DeleteMapping("/{id}/simulations/{simulationId}")
    public ResponseEntity<Void> unlinkPortfolioFromSimulation(@PathVariable Integer id, @PathVariable Integer simulationId) {
        try {
            UserEntity currentUser = getCurrentUser();
            portfolioService.unlinkPortfolioFromSimulation(id, simulationId, currentUser);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    @GetMapping("/{id}/simulations")
    public ResponseEntity<List<Integer>> getPortfolioSimulations(@PathVariable Integer id) {
        try {
            UserEntity currentUser = getCurrentUser();
            List<Integer> simulations = portfolioService.getPortfolioSimulations(id, currentUser);
            return ResponseEntity.ok(simulations);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }
    
    // Risk Management Endpoints
    @GetMapping("/high-risk")
    public ResponseEntity<List<PortfolioResponseDto>> getHighRiskPortfolios(@RequestParam(defaultValue = "80") Float threshold) {
        try {
            List<PortfolioResponseDto> portfolios = portfolioService.getHighRiskPortfolios(threshold);
            return ResponseEntity.ok(portfolios);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping("/low-balance")
    public ResponseEntity<List<PortfolioResponseDto>> getLowBalancePortfolios(@RequestParam(defaultValue = "1000") Long threshold) {
        try {
            List<PortfolioResponseDto> portfolios = portfolioService.getLowBalancePortfolios(threshold);
            return ResponseEntity.ok(portfolios);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @PostMapping("/{id}/risk-metrics")
    public ResponseEntity<Void> updatePortfolioRiskMetrics(@PathVariable Integer id) {
        try {
            portfolioService.updatePortfolioRiskMetrics(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    @PostMapping("/{id}/risk-alert")
    public ResponseEntity<Void> sendRiskAlert(@PathVariable Integer id, @RequestParam String alertType) {
        try {
            portfolioService.sendRiskAlert(id, alertType);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    // Portfolio History & Reporting Endpoints
    @GetMapping("/{id}/history")
    public ResponseEntity<List<Object>> getPortfolioHistory(@PathVariable Integer id) {
        try {
            UserEntity currentUser = getCurrentUser();
            List<Object> history = portfolioService.getPortfolioHistory(id, currentUser);
            return ResponseEntity.ok(history);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }
    
    @GetMapping("/{id}/report")
    public ResponseEntity<PortfolioAnalyticsDto> generatePortfolioReport(@PathVariable Integer id) {
        try {
            UserEntity currentUser = getCurrentUser();
            PortfolioAnalyticsDto report = portfolioService.generatePortfolioReport(id, currentUser);
            return ResponseEntity.ok(report);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }
    
    @PostMapping("/{id}/export")
    public ResponseEntity<Void> exportPortfolioData(@PathVariable Integer id, @RequestParam String format) {
        try {
            UserEntity currentUser = getCurrentUser();
            portfolioService.exportPortfolioData(id, format, currentUser);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    // Notifications & Alerts Endpoints
    @GetMapping("/{id}/notifications")
    public ResponseEntity<List<PortfolioNotificationDto>> getPortfolioNotifications(@PathVariable Integer id) {
        try {
            UserEntity currentUser = getCurrentUser();
            List<PortfolioNotificationDto> notifications = portfolioService.getPortfolioNotifications(id, currentUser);
            return ResponseEntity.ok(notifications);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }
    
    @PutMapping("/notifications/{notificationId}/read")
    public ResponseEntity<Void> markNotificationAsRead(@PathVariable Long notificationId) {
        try {
            UserEntity currentUser = getCurrentUser();
            portfolioService.markNotificationAsRead(notificationId, currentUser);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    @PostMapping("/{id}/balance-alert")
    public ResponseEntity<Void> sendBalanceAlert(@PathVariable Integer id, @RequestParam Long threshold) {
        try {
            portfolioService.sendBalanceAlert(id, threshold);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    // Advanced Features Endpoints
    @GetMapping("/{id}/optimize")
    public ResponseEntity<PortfolioAnalyticsDto> optimizePortfolio(@PathVariable Integer id) {
        try {
            UserEntity currentUser = getCurrentUser();
            PortfolioAnalyticsDto analytics = portfolioService.optimizePortfolio(id, currentUser);
            return ResponseEntity.ok(analytics);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    @GetMapping("/recommendations")
    public ResponseEntity<List<PortfolioResponseDto>> getPortfolioRecommendations() {
        try {
            UserEntity currentUser = getCurrentUser();
            List<PortfolioResponseDto> recommendations = portfolioService.getPortfolioRecommendations(currentUser);
            return ResponseEntity.ok(recommendations);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping("/{id}/benchmark")
    public ResponseEntity<PortfolioAnalyticsDto> benchmarkPortfolio(@PathVariable Integer id, @RequestParam String benchmark) {
        try {
            UserEntity currentUser = getCurrentUser();
            PortfolioAnalyticsDto analytics = portfolioService.benchmarkPortfolio(id, benchmark, currentUser);
            return ResponseEntity.ok(analytics);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    @PostMapping("/{id}/rebalance")
    public ResponseEntity<Void> rebalancePortfolio(@PathVariable Integer id) {
        try {
            UserEntity currentUser = getCurrentUser();
            portfolioService.rebalancePortfolio(id, currentUser);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    // Statistics & Analytics Endpoints
    @GetMapping("/{id}/statistics")
    public ResponseEntity<PortfolioAnalyticsDto> getPortfolioStatistics(@PathVariable Integer id) {
        try {
            UserEntity currentUser = getCurrentUser();
            PortfolioAnalyticsDto statistics = portfolioService.getPortfolioStatistics(id, currentUser);
            return ResponseEntity.ok(statistics);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }
    
    @GetMapping("/top-performing")
    public ResponseEntity<List<PortfolioResponseDto>> getTopPerformingPortfolios() {
        try {
            List<PortfolioResponseDto> portfolios = portfolioService.getTopPerformingPortfolios();
            return ResponseEntity.ok(portfolios);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping("/by-risk-level")
    public ResponseEntity<List<PortfolioResponseDto>> getPortfoliosByRiskLevel(@RequestParam String riskLevel) {
        try {
            List<PortfolioResponseDto> portfolios = portfolioService.getPortfoliosByRiskLevel(riskLevel);
            return ResponseEntity.ok(portfolios);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping("/average-return")
    public ResponseEntity<Double> getAveragePortfolioReturn(@RequestParam String period) {
        try {
            Double averageReturn = portfolioService.getAveragePortfolioReturn(period);
            return ResponseEntity.ok(averageReturn);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
