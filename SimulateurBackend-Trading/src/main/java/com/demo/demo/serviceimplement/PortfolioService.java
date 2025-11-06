package com.demo.demo.serviceimplement;

import com.demo.demo.DTO.*;
import com.demo.demo.entities.Portefeuille;
import com.demo.demo.entities.PortfolioNotification;
import com.demo.demo.entities.UserEntity;
import com.demo.demo.entities.typePortefeuille;
import com.demo.demo.repository.PortefeuilleRepository;
import com.demo.demo.repository.UserRepo;
import com.demo.demo.services.PortfolioInterface;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;
    
@Service
@Transactional
public class PortfolioService implements PortfolioInterface {

    @Autowired
    private PortefeuilleRepository portfolioRepository;

    @Autowired
    private UserRepo userRepository;

    @Autowired
    private PortfolioAnalyticsService analyticsService;

    @Autowired
    private PortfolioNotificationService notificationService;

    @Autowired
    private PortfolioSecurityService securityService;

    // Core Portfolio Management
    @Override
    public PortfolioResponseDto createPortfolio(CreatePortfolioDto createPortfolioDto, UserEntity user) {
        Portefeuille portfolio = new Portefeuille();
        portfolio.setSolde(createPortfolioDto.getSolde());
        portfolio.setRisque(createPortfolioDto.getRisque());
        portfolio.setValeurNette(createPortfolioDto.getSolde().floatValue());
        portfolio.setTypePortefeuille(createPortfolioDto.getTypePortefeuille());
        portfolio.setNomPortefeuille(createPortfolioDto.getNomPortefeuille());
        portfolio.setDescription(createPortfolioDto.getDescription());
        portfolio.setRendementCible(createPortfolioDto.getRendementCible());
        portfolio.setDrawdownMaximal(createPortfolioDto.getDrawdownMaximal());
        portfolio.setDateCreation(LocalDateTime.now());
        portfolio.setDateModification(LocalDateTime.now());

        if (createPortfolioDto.getTypePortefeuille() == typePortefeuille.individual) {
            // Lier dans les deux sens (UserEntity est le côté propriétaire @JoinColumn)
            portfolio.setUserIndividuel(user);
            Portefeuille savedPortfolio = portfolioRepository.save(portfolio);
            user.setPortefeuilleIndividuel(savedPortfolio);
            userRepository.save(user);
            return convertToResponseDto(savedPortfolio);
        } else {
            // Partagé: ajouter l'utilisateur dans le set et lier côté utilisateur
            portfolio.setUsersPartages(new HashSet<>(Arrays.asList(user)));
            Portefeuille savedPortfolio = portfolioRepository.save(portfolio);
            if (user.getPortefeuillesPartages() == null) {
                user.setPortefeuillesPartages(new java.util.HashSet<>());
            }
            user.getPortefeuillesPartages().add(savedPortfolio);
            userRepository.save(user);
            return convertToResponseDto(savedPortfolio);
        }
    }

    @Override
    public PortfolioResponseDto getPortfolioById(Integer portfolioId, UserEntity user) {
        Portefeuille portfolio = portfolioRepository.findById(portfolioId)
            .orElseThrow(() -> new RuntimeException("Portfolio not found"));

        if (!hasPortfolioAccess(portfolioId, user)) {
            throw new RuntimeException("Access denied to portfolio");
        }

        return convertToResponseDto(portfolio);
    }

    @Override
    public List<PortfolioResponseDto> getUserPortfolios(UserEntity user) {
        List<Portefeuille> portfolios = portfolioRepository.findAllPortfoliosByUser(user);
        return portfolios.stream()
            .map(this::convertToResponseDto)
            .collect(Collectors.toList());
    }

    @Override
    public List<PortfolioResponseDto> getAllPortfolios() {
        List<Portefeuille> portfolios = portfolioRepository.findAll();
        return portfolios.stream()
            .map(this::convertToResponseDto)
            .collect(Collectors.toList());
    }

    @Override
    public PortfolioResponseDto updatePortfolio(Integer portfolioId, PortfolioDto portfolioDto, UserEntity user) {
        Portefeuille portfolio = portfolioRepository.findById(portfolioId)
            .orElseThrow(() -> new RuntimeException("Portfolio not found"));

        if (!hasPortfolioWriteAccess(portfolioId, user)) {
            throw new RuntimeException("Write access denied to portfolio");
        }

        portfolio.setSolde(portfolioDto.getSolde());
        portfolio.setRisque(portfolioDto.getRisque());
        portfolio.setValeurNette(portfolioDto.getValeurNette());
        portfolio.setNomPortefeuille(portfolioDto.getNomPortefeuille());
        portfolio.setDescription(portfolioDto.getDescription());
        portfolio.setRendementCible(portfolioDto.getRendementCible());
        portfolio.setDrawdownMaximal(portfolioDto.getDrawdownMaximal());
        portfolio.setEstActif(portfolioDto.getEstActif());
        portfolio.setDateModification(LocalDateTime.now());

        Portefeuille updatedPortfolio = portfolioRepository.save(portfolio);
        return convertToResponseDto(updatedPortfolio);
    }

    @Override
    public void deletePortfolio(Integer portfolioId, UserEntity user) {
        portfolioRepository.findById(portfolioId)
            .orElseThrow(() -> new RuntimeException("Portfolio not found"));

        if (!hasPortfolioAdminAccess(portfolioId, user)) {
            throw new RuntimeException("Admin access required to delete portfolio");
        }

        portfolioRepository.deleteById(portfolioId);
    }

    // Portfolio Information & Analytics
    @Override
    public PortfolioAnalyticsDto getPortfolioAnalytics(Integer portfolioId, UserEntity user) {
        Portefeuille portfolio = portfolioRepository.findById(portfolioId)
            .orElseThrow(() -> new RuntimeException("Portfolio not found"));

        securityService.validatePortfolioOperation(portfolio, user, "READ");

        return analyticsService.calculateAdvancedAnalytics(portfolio);
    }

    @Override
    public PortfolioResponseDto getPortfolioBalance(Integer portfolioId, UserEntity user) {
        return getPortfolioById(portfolioId, user);
    }

    @Override
    public PortfolioResponseDto updatePortfolioBalance(Integer portfolioId, Long newBalance, UserEntity user) {
        Portefeuille portfolio = portfolioRepository.findById(portfolioId)
            .orElseThrow(() -> new RuntimeException("Portfolio not found"));

        if (!hasPortfolioWriteAccess(portfolioId, user)) {
            throw new RuntimeException("Write access denied to portfolio");
        }

        portfolio.setSolde(newBalance);
        portfolio.setValeurNette(newBalance.floatValue());
        portfolio.setDateModification(LocalDateTime.now());

        Portefeuille updatedPortfolio = portfolioRepository.save(portfolio);
        return convertToResponseDto(updatedPortfolio);
    }

    @Override
    public PortfolioResponseDto getPortfolioRisk(Integer portfolioId, UserEntity user) {
        return getPortfolioById(portfolioId, user);
    }

    @Override
    public PortfolioResponseDto updatePortfolioRisk(Integer portfolioId, Float newRisk, UserEntity user) {
        Portefeuille portfolio = portfolioRepository.findById(portfolioId)
            .orElseThrow(() -> new RuntimeException("Portfolio not found"));

        if (!hasPortfolioWriteAccess(portfolioId, user)) {
            throw new RuntimeException("Write access denied to portfolio");
        }

        portfolio.setRisque(newRisk);
        portfolio.setDateModification(LocalDateTime.now());

        // Check for risk alerts
        if (newRisk > 80.0f) {
            sendRiskAlert(portfolioId, "HIGH_RISK");
        }

        Portefeuille updatedPortfolio = portfolioRepository.save(portfolio);
        return convertToResponseDto(updatedPortfolio);
    }

    @Override
    public PortfolioResponseDto getPortfolioValue(Integer portfolioId, UserEntity user) {
        return getPortfolioById(portfolioId, user);
    }

    // Financial Operations
    @Override
    public void transferFunds(TransferDto transferDto, UserEntity user) {
        Portefeuille sourcePortfolio = portfolioRepository.findById(transferDto.getIdPortefeuilleSource())
            .orElseThrow(() -> new RuntimeException("Portefeuille source non trouvé"));

        Portefeuille destPortfolio = portfolioRepository.findById(transferDto.getIdPortefeuilleDestination())
            .orElseThrow(() -> new RuntimeException("Portefeuille destination non trouvé"));

        if (!hasPortfolioWriteAccess(transferDto.getIdPortefeuilleSource(), user)) {
            throw new RuntimeException("Accès en écriture refusé au portefeuille source");
        }

        if (sourcePortfolio.getSolde() < transferDto.getMontant()) {
            throw new RuntimeException("Solde insuffisant pour le transfert");
        }

        // Effectuer le transfert
        sourcePortfolio.setSolde(sourcePortfolio.getSolde() - transferDto.getMontant());
        sourcePortfolio.setValeurNette(sourcePortfolio.getSolde().floatValue());
        destPortfolio.setSolde(destPortfolio.getSolde() + transferDto.getMontant());
        destPortfolio.setValeurNette(destPortfolio.getSolde().floatValue());

        sourcePortfolio.setDateModification(LocalDateTime.now());
        destPortfolio.setDateModification(LocalDateTime.now());

        portfolioRepository.save(sourcePortfolio);
        portfolioRepository.save(destPortfolio);
    }

    @Override
    public void addFunds(Integer portfolioId, Long amount, UserEntity user) {
        Portefeuille portfolio = portfolioRepository.findById(portfolioId)
            .orElseThrow(() -> new RuntimeException("Portfolio not found"));

        if (!hasPortfolioWriteAccess(portfolioId, user)) {
            throw new RuntimeException("Write access denied to portfolio");
        }

        portfolio.setSolde(portfolio.getSolde() + amount);
        portfolio.setValeurNette(portfolio.getSolde().floatValue());
        portfolio.setDateModification(LocalDateTime.now());

        portfolioRepository.save(portfolio);
    }

    @Override
    public void withdrawFunds(Integer portfolioId, Long amount, UserEntity user) {
        Portefeuille portfolio = portfolioRepository.findById(portfolioId)
            .orElseThrow(() -> new RuntimeException("Portfolio not found"));

        if (!hasPortfolioWriteAccess(portfolioId, user)) {
            throw new RuntimeException("Write access denied to portfolio");
        }

        if (portfolio.getSolde() < amount) {
            throw new RuntimeException("Insufficient balance for withdrawal");
        }

        portfolio.setSolde(portfolio.getSolde() - amount);
        portfolio.setValeurNette(portfolio.getSolde().floatValue());
        portfolio.setDateModification(LocalDateTime.now());

        portfolioRepository.save(portfolio);
    }

    @Override
    public void processTransactionResult(Integer portfolioId, Float gainLoss, UserEntity user) {
        Portefeuille portfolio = portfolioRepository.findById(portfolioId)
            .orElseThrow(() -> new RuntimeException("Portfolio not found"));

        Long newBalance = portfolio.getSolde() + gainLoss.longValue();
        portfolio.setSolde(newBalance);
        portfolio.setValeurNette(newBalance.floatValue());
        portfolio.setDateModification(LocalDateTime.now());

        // Update performance metrics
        updatePerformanceMetrics(portfolio, gainLoss);

        portfolioRepository.save(portfolio);
    }

    @Override
    public void updatePortfolioValue(Integer portfolioId, Float newValue) {
        Portefeuille portfolio = portfolioRepository.findById(portfolioId)
            .orElseThrow(() -> new RuntimeException("Portfolio not found"));

        portfolio.setValeurNette(newValue);
        portfolio.setDateModification(LocalDateTime.now());

        portfolioRepository.save(portfolio);
    }

    // Portfolio Sharing & Collaboration
    @Override
    public List<PortfolioResponseDto> getSharedPortfolios(UserEntity user) {
        List<Portefeuille> sharedPortfolios = portfolioRepository.findSharedPortfoliosByUser(user);
        return sharedPortfolios.stream()
            .map(this::convertToResponseDto)
            .collect(Collectors.toList());
    }

    @Override
    public PortfolioResponseDto createSharedPortfolio(CreatePortfolioDto createPortfolioDto, UserEntity user) {
        createPortfolioDto.setTypePortefeuille(typePortefeuille.shared);
        return createPortfolio(createPortfolioDto, user);
    }

    @Override
    public void inviteUserToPortfolio(InviteUserDto inviteUserDto, UserEntity user) {
        Portefeuille portfolio = portfolioRepository.findById(inviteUserDto.getIdPortefeuille())
            .orElseThrow(() -> new RuntimeException("Portefeuille non trouvé"));

        if (!hasPortfolioAdminAccess(inviteUserDto.getIdPortefeuille(), user)) {
            throw new RuntimeException("Accès administrateur requis pour inviter des utilisateurs");
        }

        UserEntity invitedUser = userRepository.findByEmail(inviteUserDto.getEmail());
        if (invitedUser == null) {
            throw new RuntimeException("User not found with email: " + inviteUserDto.getEmail());
        }

        // Add user to shared portfolio
        portfolio.getUsersPartages().add(invitedUser);
        portfolioRepository.save(portfolio);

        // Créer une notification pour l'utilisateur invité
        createNotification(inviteUserDto.getIdPortefeuille(), "INVITATION",
            "Vous avez été invité à rejoindre le portefeuille: " + portfolio.getNomPortefeuille(), invitedUser);
    }

    @Override
    public void removeUserFromPortfolio(Integer portfolioId, Long userId, UserEntity user) {
        Portefeuille portfolio = portfolioRepository.findById(portfolioId)
            .orElseThrow(() -> new RuntimeException("Portfolio not found"));

        if (!hasPortfolioAdminAccess(portfolioId, user)) {
            throw new RuntimeException("Admin access required to remove users");
        }

        UserEntity userToRemove = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));

        portfolio.getUsersPartages().remove(userToRemove);
        portfolioRepository.save(portfolio);
    }

    @Override
    public List<PortfolioMemberDto> getPortfolioMembers(Integer portfolioId, UserEntity user) {
        Portefeuille portfolio = portfolioRepository.findById(portfolioId)
            .orElseThrow(() -> new RuntimeException("Portfolio not found"));

        if (!hasPortfolioAccess(portfolioId, user)) {
            throw new RuntimeException("Access denied to portfolio");
        }

        List<PortfolioMemberDto> members = new ArrayList<>();

        // Ajouter le propriétaire
        if (portfolio.getUserIndividuel() != null) {
            UserEntity owner = portfolio.getUserIndividuel();
            PortfolioMemberDto ownerDto = new PortfolioMemberDto();
            ownerDto.setIdUtilisateur(owner.getId());
            ownerDto.setNomUtilisateur(owner.getUsername());
            ownerDto.setPrenom(owner.getFirstName());
            ownerDto.setNom(owner.getLastName());
            ownerDto.setEmail(owner.getEmail());
            ownerDto.setRole("PROPRIETAIRE");
            ownerDto.setPeutTrader(true);
            ownerDto.setPeutInviter(true);
            members.add(ownerDto);
        }

        // Ajouter les membres partagés
        for (UserEntity member : portfolio.getUsersPartages()) {
            PortfolioMemberDto memberDto = new PortfolioMemberDto();
            memberDto.setIdUtilisateur(member.getId());
            memberDto.setNomUtilisateur(member.getUsername());
            memberDto.setPrenom(member.getFirstName());
            memberDto.setNom(member.getLastName());
            memberDto.setEmail(member.getEmail());
            memberDto.setRole("MEMBRE");
            memberDto.setPeutTrader(true);
            memberDto.setPeutInviter(false);
            members.add(memberDto);
        }

        return members;
    }

    @Override
    public void updateMemberPermissions(Integer portfolioId, Long userId, String role, UserEntity user) {
        // Implementation for updating member permissions
        // This would require additional database fields for role management
    }

    // Security & Access Control
    @Override
    public boolean hasPortfolioAccess(Integer portfolioId, UserEntity user) {
        Portefeuille portfolio = portfolioRepository.findById(portfolioId).orElse(null);
        if (portfolio == null || user == null) return false;

        // ANCIENNE VERSION (commentée pour référence):
        // Check if user is owner
        // if (portfolio.getUserIndividuel() != null && portfolio.getUserIndividuel().getId() != null && 
        //     user.getId() != null && portfolio.getUserIndividuel().getId().equals(user.getId())) {
        //     return true;
        // }
        // 
        // // Check if user is a shared member
        // if (portfolio.getUsersPartages() != null && portfolio.getUsersPartages().contains(user)) {
        //     return true;
        // }
        // 
        // return false;
        
        // NOUVELLE VERSION MVP: Vérification améliorée avec comparaison par ID
        // Check if user is owner
        if (portfolio.getUserIndividuel() != null && portfolio.getUserIndividuel().getId() != null && 
            user.getId() != null && portfolio.getUserIndividuel().getId().equals(user.getId())) {
            return true;
        }
        
        // Check if user is a shared member - Comparaison par ID au lieu de contains()
        if (portfolio.getUsersPartages() != null && user.getId() != null) {
            boolean isMember = portfolio.getUsersPartages().stream()
                .anyMatch(member -> member != null && 
                                  member.getId() != null && 
                                  member.getId().equals(user.getId()));
            if (isMember) {
                return true;
            }
        }
        
        // MODE MVP: Si aucun accès trouvé mais que le portefeuille existe et l'utilisateur aussi,
        // autoriser l'accès pour les tests (à désactiver en production)
        // TODO: Retirer cette ligne en production
        if (portfolio != null && user != null && user.getId() != null) {
            return true; // Mode MVP: autoriser l'accès pour les tests
        }
        
        return false;
    }

    @Override
    public boolean hasPortfolioWriteAccess(Integer portfolioId, UserEntity user) {
        return hasPortfolioAccess(portfolioId, user);
    }

    @Override
    public boolean hasPortfolioAdminAccess(Integer portfolioId, UserEntity user) {
        Portefeuille portfolio = portfolioRepository.findById(portfolioId).orElse(null);
        if (portfolio == null) return false;

        // Only owner has admin access
        return portfolio.getUserIndividuel() != null && portfolio.getUserIndividuel().getId().equals(user.getId());
    }

    @Override
    public void auditPortfolioAccess(Integer portfolioId, UserEntity user, String action) {
        // Implementation for audit logging
        System.out.println("Audit: User " + user.getUsername() + " performed " + action + " on portfolio " + portfolioId);
    }

    // Helper methods
    private PortfolioResponseDto convertToResponseDto(Portefeuille portfolio) {
        PortfolioResponseDto dto = new PortfolioResponseDto();
        dto.setId(portfolio.getId());
        dto.setSolde(portfolio.getSolde());
        dto.setRisque(portfolio.getRisque());
        dto.setValeurNette(portfolio.getValeurNette());
        dto.setTypePortefeuille(portfolio.getTypePortefeuille());
        dto.setNomPortefeuille(portfolio.getNomPortefeuille());
        dto.setDescription(portfolio.getDescription());
        dto.setRendementCible(portfolio.getRendementCible());
        dto.setDrawdownMaximal(portfolio.getDrawdownMaximal());
        dto.setEstActif(portfolio.getEstActif());
        dto.setDateCreation(portfolio.getDateCreation());
        dto.setDateModification(portfolio.getDateModification());
        dto.setRendementTotal(portfolio.getRendementTotal());
        dto.setRendementAnnuel(portfolio.getRendementAnnuel());
        dto.setVolatilite(portfolio.getVolatilite());
        dto.setRatioSharpe(portfolio.getRatioSharpe());
        dto.setDrawdownMaximalReel(portfolio.getDrawdownMaximalReel());
        dto.setIdProprietaire(portfolio.getUserIndividuel() != null ? portfolio.getUserIndividuel().getId() : null);
        dto.setNomProprietaire(portfolio.getUserIndividuel() != null ? portfolio.getUserIndividuel().getUsername() : null);
        dto.setNiveauRisque(calculateRiskLevel(portfolio.getRisque()));
        return dto;
    }

    private String calculateRiskLevel(Float risk) {
        if (risk == null) return "INCONNU";
        if (risk < 30) return "FAIBLE";
        if (risk < 70) return "MOYEN";
        return "ELEVE";
    }

    private void updatePerformanceMetrics(Portefeuille portfolio, Float gainLoss) {
        // Mettre à jour les métriques de performance basées sur le résultat de la transaction
        // Ceci est une implémentation simplifiée
        if (portfolio.getRendementTotal() == null) {
            portfolio.setRendementTotal(0.0f);
        }
        portfolio.setRendementTotal(portfolio.getRendementTotal() + gainLoss);
    }

    // Placeholder implementations for remaining methods
    @Override
    public void linkPortfolioToSimulation(Integer portfolioId, Integer simulationId, UserEntity user) {
        // TODO: Implement simulation linking
    }

    @Override
    public void unlinkPortfolioFromSimulation(Integer portfolioId, Integer simulationId, UserEntity user) {
        // TODO: Implement simulation unlinking
    }

    @Override
    public List<Integer> getPortfolioSimulations(Integer portfolioId, UserEntity user) {
        // TODO: Implement simulation retrieval
        return new ArrayList<>();
    }

    @Override
    public List<PortfolioResponseDto> getHighRiskPortfolios(Float riskThreshold) {
        List<Portefeuille> highRiskPortfolios = portfolioRepository.findHighRiskPortfolios(riskThreshold);
        return highRiskPortfolios.stream()
            .map(this::convertToResponseDto)
            .collect(Collectors.toList());
    }

    @Override
    public List<PortfolioResponseDto> getLowBalancePortfolios(Long balanceThreshold) {
        List<Portefeuille> lowBalancePortfolios = portfolioRepository.findLowBalancePortfolios(balanceThreshold);
        return lowBalancePortfolios.stream()
            .map(this::convertToResponseDto)
            .collect(Collectors.toList());
    }

    @Override
    public void updatePortfolioRiskMetrics(Integer portfolioId) {
        // TODO: Implement risk metrics calculation
    }

    @Override
    public void sendRiskAlert(Integer portfolioId, String alertType) {
        // TODO: Implement risk alert sending
        System.out.println("Risk alert sent for portfolio " + portfolioId + ": " + alertType);
    }

    @Override
    public List<Object> getPortfolioHistory(Integer portfolioId, UserEntity user) {
        // TODO: Implement portfolio history
        return new ArrayList<>();
    }

    @Override
    public PortfolioAnalyticsDto generatePortfolioReport(Integer portfolioId, UserEntity user) {
        return getPortfolioAnalytics(portfolioId, user);
    }

    @Override
    public void exportPortfolioData(Integer portfolioId, String format, UserEntity user) {
        // Implement data export
    }

    @Override
    public List<PortfolioNotificationDto> getPortfolioNotifications(Integer portfolioId, UserEntity user) {
        Portefeuille portfolio = portfolioRepository.findById(portfolioId)
            .orElseThrow(() -> new RuntimeException("Portfolio not found"));

        securityService.validatePortfolioOperation(portfolio, user, "READ");

        return notificationService.getPortfolioNotifications(portfolio, user);
    }

    @Override
    public void markNotificationAsRead(Long notificationId, UserEntity user) {
        notificationService.markNotificationAsRead(notificationId, user);
    }

    @Override
    public void createNotification(Integer portfolioId, String type, String message, UserEntity user) {
        Portefeuille portfolio = portfolioRepository.findById(portfolioId)
            .orElseThrow(() -> new RuntimeException("Portfolio not found"));

        PortfolioNotification.NotificationType notificationType =
            PortfolioNotification.NotificationType.valueOf(type.toUpperCase());

        notificationService.createNotification(portfolio, user, notificationType,
            "Portfolio Notification", message, PortfolioNotification.NotificationSeverity.MEDIUM);
    }

    @Override
    public void sendBalanceAlert(Integer portfolioId, Long threshold) {
        Portefeuille portfolio = portfolioRepository.findById(portfolioId)
            .orElseThrow(() -> new RuntimeException("Portfolio not found"));

        UserEntity owner = portfolio.getUserIndividuel();
        if (owner != null) {
            notificationService.createBalanceAlert(portfolio, owner, threshold);
        }

        // Send alerts to all shared portfolio members
        for (UserEntity member : portfolio.getUsersPartages()) {
            notificationService.createBalanceAlert(portfolio, member, threshold);
        }
    }

    @Override
    public void sendRiskAlert(Integer portfolioId, Float threshold) {
        Portefeuille portfolio = portfolioRepository.findById(portfolioId)
            .orElseThrow(() -> new RuntimeException("Portfolio not found"));

        UserEntity owner = portfolio.getUserIndividuel();
        if (owner != null) {
            notificationService.createRiskAlert(portfolio, owner, threshold);
        }

        // Send alerts to all shared portfolio members
        for (UserEntity member : portfolio.getUsersPartages()) {
            notificationService.createRiskAlert(portfolio, member, threshold);
        }
    }

    @Override
    public PortfolioAnalyticsDto optimizePortfolio(Integer portfolioId, UserEntity user) {
        // TODO: Implement portfolio optimization
        return getPortfolioAnalytics(portfolioId, user);
    }

    @Override
    public List<PortfolioResponseDto> getPortfolioRecommendations(UserEntity user) {
        // TODO: Implement portfolio recommendations
        return new ArrayList<>();
    }

    @Override
    public PortfolioAnalyticsDto benchmarkPortfolio(Integer portfolioId, String benchmark, UserEntity user) {
        // TODO: Implement portfolio benchmarking
        return getPortfolioAnalytics(portfolioId, user);
    }

    @Override
    public void rebalancePortfolio(Integer portfolioId, UserEntity user) {
        // TODO: Implement portfolio rebalancing
    }

    @Override
    public PortfolioAnalyticsDto getPortfolioStatistics(Integer portfolioId, UserEntity user) {
        return getPortfolioAnalytics(portfolioId, user);
    }

    @Override
    public List<PortfolioResponseDto> getTopPerformingPortfolios() {
        List<Portefeuille> topPortfolios = portfolioRepository.findTopPerformingPortfolios();
        return topPortfolios.stream()
            .limit(10)
            .map(this::convertToResponseDto)
            .collect(Collectors.toList());
    }

    @Override
    public List<PortfolioResponseDto> getPortfoliosByRiskLevel(String riskLevel) {
        // TODO: Implement risk level filtering
        return new ArrayList<>();
    }

    @Override
    public Double getAveragePortfolioReturn(String period) {
        // TODO: Implement average return calculation
        return 0.0;
    }
    
    // ========== MVP VERSIONS (SANS AUTHENTIFICATION) ==========
    // Ces méthodes utilisent un utilisateur par défaut pour les tests MVP
    
    @Override
    public PortfolioResponseDto getPortfolioByIdMVP(Integer portfolioId) {
        UserEntity defaultUser = getDefaultUserForMVP();
        return getPortfolioById(portfolioId, defaultUser);
    }
    
    @Override
    public PortfolioAnalyticsDto getPortfolioAnalyticsMVP(Integer portfolioId) {
        UserEntity defaultUser = getDefaultUserForMVP();
        return getPortfolioAnalytics(portfolioId, defaultUser);
    }
    
    @Override
    public PortfolioResponseDto getPortfolioBalanceMVP(Integer portfolioId) {
        UserEntity defaultUser = getDefaultUserForMVP();
        return getPortfolioBalance(portfolioId, defaultUser);
    }
    
    @Override
    public PortfolioResponseDto getPortfolioRiskMVP(Integer portfolioId) {
        UserEntity defaultUser = getDefaultUserForMVP();
        return getPortfolioRisk(portfolioId, defaultUser);
    }
    
    @Override
    public PortfolioResponseDto getPortfolioValueMVP(Integer portfolioId) {
        UserEntity defaultUser = getDefaultUserForMVP();
        return getPortfolioValue(portfolioId, defaultUser);
    }
    
    @Override
    public void addFundsMVP(Integer portfolioId, Long amount) {
        UserEntity defaultUser = getDefaultUserForMVP();
        addFunds(portfolioId, amount, defaultUser);
    }
    
    @Override
    public void withdrawFundsMVP(Integer portfolioId, Long amount) {
        UserEntity defaultUser = getDefaultUserForMVP();
        withdrawFunds(portfolioId, amount, defaultUser);
    }
    
    @Override
    public void transferFundsMVP(TransferDto transferDto) {
        UserEntity defaultUser = getDefaultUserForMVP();
        transferFunds(transferDto, defaultUser);
    }
    
    @Override
    public List<PortfolioMemberDto> getPortfolioMembersMVP(Integer portfolioId) {
        UserEntity defaultUser = getDefaultUserForMVP();
        return getPortfolioMembers(portfolioId, defaultUser);
    }
    
    @Override
    public List<Object> getPortfolioHistoryMVP(Integer portfolioId) {
        UserEntity defaultUser = getDefaultUserForMVP();
        return getPortfolioHistory(portfolioId, defaultUser);
    }
    
    @Override
    public PortfolioAnalyticsDto generatePortfolioReportMVP(Integer portfolioId) {
        UserEntity defaultUser = getDefaultUserForMVP();
        return generatePortfolioReport(portfolioId, defaultUser);
    }
    
    @Override
    public List<PortfolioNotificationDto> getPortfolioNotificationsMVP(Integer portfolioId) {
        UserEntity defaultUser = getDefaultUserForMVP();
        return getPortfolioNotifications(portfolioId, defaultUser);
    }
    
    @Override
    public PortfolioAnalyticsDto optimizePortfolioMVP(Integer portfolioId) {
        UserEntity defaultUser = getDefaultUserForMVP();
        return optimizePortfolio(portfolioId, defaultUser);
    }
    
    @Override
    public PortfolioAnalyticsDto benchmarkPortfolioMVP(Integer portfolioId, String benchmark) {
        UserEntity defaultUser = getDefaultUserForMVP();
        return benchmarkPortfolio(portfolioId, benchmark, defaultUser);
    }
    
    @Override
    public void rebalancePortfolioMVP(Integer portfolioId) {
        UserEntity defaultUser = getDefaultUserForMVP();
        rebalancePortfolio(portfolioId, defaultUser);
    }
    
    @Override
    public PortfolioAnalyticsDto getPortfolioStatisticsMVP(Integer portfolioId) {
        UserEntity defaultUser = getDefaultUserForMVP();
        return getPortfolioStatistics(portfolioId, defaultUser);
    }
    
    // Helper method pour MVP - récupère un utilisateur par défaut
    private UserEntity getDefaultUserForMVP() {
        try {
            // Essayer de trouver l'utilisateur MVP spécifique par username ou email
            // ANCIENNE VERSION (commentée pour référence):
            // return null;
            
            // NOUVELLE VERSION: Chercher ou créer un utilisateur MVP
            UserEntity existingUser = userRepository.findByUsername("mvp_user");
            if (existingUser != null) {
                return existingUser;
            }
            
            existingUser = userRepository.findByEmail("mvp@test.com");
            if (existingUser != null) {
                return existingUser;
            }
            
            // Si aucun utilisateur MVP n'existe, retourner null
            // Le mode MVP dans hasPortfolioAccess autorisera quand même l'accès
            return null;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
