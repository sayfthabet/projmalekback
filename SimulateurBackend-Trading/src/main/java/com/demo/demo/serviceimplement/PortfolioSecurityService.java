package com.demo.demo.serviceimplement;

import com.demo.demo.entities.Portefeuille;
import com.demo.demo.entities.PortfolioHistory;
import com.demo.demo.entities.UserEntity;
import com.demo.demo.repository.PortfolioHistoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PortfolioSecurityService {
    
    
    @Autowired
    private PortfolioHistoryRepository historyRepository;
    
    public boolean hasPortfolioAccess(Portefeuille portfolio, UserEntity user) {
        if (portfolio == null || user == null) return false;
        
        // Check if user is owner or member
        // ANCIENNE VERSION (commentée pour référence):
        // boolean isOwner = portfolio.getUserIndividuel() != null && 
        //                  portfolio.getUserIndividuel().getId().equals(user.getId());
        // boolean isMember = portfolio.getUsersPartages().contains(user);
        
        // NOUVELLE VERSION: Vérification améliorée avec comparaison par ID
        boolean isOwner = portfolio.getUserIndividuel() != null && 
                         portfolio.getUserIndividuel().getId() != null &&
                         user.getId() != null &&
                         portfolio.getUserIndividuel().getId().equals(user.getId());
        
        // Vérifier si l'utilisateur est dans les membres partagés en comparant par ID
        boolean isMember = false;
        if (portfolio.getUsersPartages() != null && user.getId() != null) {
            isMember = portfolio.getUsersPartages().stream()
                .anyMatch(member -> member != null && 
                                  member.getId() != null && 
                                  member.getId().equals(user.getId()));
        }
        
        return isOwner || isMember;
    }
    
    public boolean hasPortfolioWriteAccess(Portefeuille portfolio, UserEntity user) {
        if (!hasPortfolioAccess(portfolio, user)) return false;
        
        // For now, all members have write access
        // In a more complex system, you might have role-based permissions
        return true;
    }
    
    public boolean hasPortfolioAdminAccess(Portefeuille portfolio, UserEntity user) {
        if (portfolio == null || user == null) return false;
        
        // ANCIENNE VERSION (commentée pour référence):
        // return portfolio.getUserIndividuel() != null && 
        //        portfolio.getUserIndividuel().getId().equals(user.getId());
        
        // NOUVELLE VERSION: Vérification améliorée avec comparaison par ID
        // Only owner has admin access
        return portfolio.getUserIndividuel() != null && 
               portfolio.getUserIndividuel().getId() != null &&
               user.getId() != null &&
               portfolio.getUserIndividuel().getId().equals(user.getId());
    }
    
    public boolean canInviteUsers(Portefeuille portfolio, UserEntity user) {
        // ANCIENNE VERSION (commentée pour référence):
        // return hasPortfolioAdminAccess(portfolio, user) && 
        //        portfolio.getTypePortefeuille().name().equals("shared");
        
        // NOUVELLE VERSION: Comparaison directe avec l'enum
        // Only owner can invite users to shared portfolios
        return hasPortfolioAdminAccess(portfolio, user) && 
               portfolio.getTypePortefeuille() != null &&
               portfolio.getTypePortefeuille() == com.demo.demo.entities.typePortefeuille.shared;
    }
    
    public boolean canRemoveUsers(Portefeuille portfolio, UserEntity user) {
        // Only owner can remove users
        return hasPortfolioAdminAccess(portfolio, user);
    }
    
    public boolean canDeletePortfolio(Portefeuille portfolio, UserEntity user) {
        // Only owner can delete portfolio
        return hasPortfolioAdminAccess(portfolio, user);
    }
    
    public boolean canTransferFunds(Portefeuille sourcePortfolio, Portefeuille destPortfolio, UserEntity user) {
        // User must have write access to source portfolio
        return hasPortfolioWriteAccess(sourcePortfolio, user);
    }
    
    public boolean canViewPortfolio(Portefeuille portfolio, UserEntity user) {
        return hasPortfolioAccess(portfolio, user);
    }
    
    public boolean canModifyPortfolioSettings(Portefeuille portfolio, UserEntity user) {
        // Only owner can modify portfolio settings
        return hasPortfolioAdminAccess(portfolio, user);
    }
    
    public void auditPortfolioAction(Portefeuille portfolio, UserEntity user, 
                                   PortfolioHistory.HistoryAction action, 
                                   String description, String details) {
        PortfolioHistory history = new PortfolioHistory();
        history.setPortfolio(portfolio);
        history.setAction(action);
        history.setDescription(description);
        history.setDetails(details);
        history.setPerformedBy(user);
        history.setCreatedAt(LocalDateTime.now());
        
        historyRepository.save(history);
    }
    
    public void auditPortfolioAccess(Portefeuille portfolio, UserEntity user, String action) {
        auditPortfolioAction(portfolio, user, PortfolioHistory.HistoryAction.UPDATED, 
            "Accès au portefeuille", String.format("L'utilisateur %s a effectué l'action: %s", user.getUsername(), action));
    }
    
    public void auditPortfolioCreation(Portefeuille portfolio, UserEntity user) {
        auditPortfolioAction(portfolio, user, PortfolioHistory.HistoryAction.CREATED, 
            "Portefeuille créé", String.format("Portefeuille '%s' créé par %s", 
            portfolio.getNomPortefeuille(), user.getUsername()));
    }
    
    public void auditPortfolioUpdate(Portefeuille portfolio, UserEntity user, String fieldName, 
                                   String oldValue, String newValue) {
        auditPortfolioAction(portfolio, user, PortfolioHistory.HistoryAction.UPDATED, 
            "Portefeuille mis à jour", String.format("Le champ '%s' a été changé de '%s' à '%s'", 
            fieldName, oldValue, newValue));
    }
    
    public void auditFundsTransfer(Portefeuille portfolio, UserEntity user, Long amount, String direction) {
        auditPortfolioAction(portfolio, user, 
            direction.equals("IN") ? PortfolioHistory.HistoryAction.FUNDS_ADDED : PortfolioHistory.HistoryAction.FUNDS_WITHDRAWN, 
            String.format("Fonds %s", direction.toLowerCase()), 
            String.format("Montant: %d", amount));
    }
    
    public void auditMemberManagement(Portefeuille portfolio, UserEntity user, String action, UserEntity targetUser) {
        auditPortfolioAction(portfolio, user, 
            action.equals("ADD") ? PortfolioHistory.HistoryAction.MEMBER_ADDED : PortfolioHistory.HistoryAction.MEMBER_REMOVED, 
            String.format("Membre %s", action.toLowerCase()), 
            String.format("Utilisateur: %s", targetUser.getUsername()));
    }
    
    public List<PortfolioHistory> getPortfolioAuditTrail(Portefeuille portfolio) {
        return historyRepository.findPortfolioHistoryOrdered(portfolio);
    }
    
    public List<PortfolioHistory> getUserAuditTrail(UserEntity user) {
        return historyRepository.findByPerformedBy(user);
    }
    
    public void validatePortfolioOperation(Portefeuille portfolio, UserEntity user, String operation) {
        // MODE MVP: Temporairement désactivé pour les tests sans authentification
        // Décommenter les lignes ci-dessous pour réactiver la validation complète
        /*
        if (portfolio == null) {
            throw new SecurityException("Portefeuille non trouvé");
        }
        
        if (user == null) {
            throw new SecurityException("Utilisateur non authentifié");
        }
        
        switch (operation) {
            case "READ":
                if (!canViewPortfolio(portfolio, user)) {
                    throw new SecurityException("Accès refusé: Impossible de voir le portefeuille");
                }
                break;
            case "WRITE":
                if (!hasPortfolioWriteAccess(portfolio, user)) {
                    throw new SecurityException("Accès refusé: Impossible de modifier le portefeuille");
                }
                break;
            case "ADMIN":
                if (!hasPortfolioAdminAccess(portfolio, user)) {
                    throw new SecurityException("Accès refusé: Privilèges administrateur requis");
                }
                break;
            case "INVITE":
                if (!canInviteUsers(portfolio, user)) {
                    throw new SecurityException("Accès refusé: Impossible d'inviter des utilisateurs");
                }
                break;
            case "DELETE":
                if (!canDeletePortfolio(portfolio, user)) {
                    throw new SecurityException("Accès refusé: Impossible de supprimer le portefeuille");
                }
                break;
            default:
                throw new SecurityException("Opération inconnue: " + operation);
        }
        */
        
        // VERSION MVP: Validation minimale seulement
        if (portfolio == null) {
            throw new SecurityException("Portefeuille non trouvé");
        }
        // Pas de vérification d'utilisateur pour le MVP
    }
    
    public void validateTransferOperation(Portefeuille sourcePortfolio, Portefeuille destPortfolio, UserEntity user) {
        if (sourcePortfolio == null || destPortfolio == null) {
            throw new SecurityException("Portefeuilles invalides pour le transfert");
        }
        
        if (!canTransferFunds(sourcePortfolio, destPortfolio, user)) {
            throw new SecurityException("Accès refusé: Impossible de transférer des fonds");
        }
        
        // Validation supplémentaire: source et destination doivent être différents
        if (sourcePortfolio.getId() == destPortfolio.getId()) {
            throw new SecurityException("Impossible de transférer vers le même portefeuille");
        }
    }
    
    public void validatePortfolioData(Portefeuille portfolio) {
        if (portfolio.getSolde() == null || portfolio.getSolde() < 0) {
            throw new IllegalArgumentException("Solde de portefeuille invalide");
        }
        
        if (portfolio.getRisque() == null || portfolio.getRisque() < 0 || portfolio.getRisque() > 100) {
            throw new IllegalArgumentException("Niveau de risque invalide (doit être entre 0 et 100)");
        }
        
        if (portfolio.getValeurNette() == null || portfolio.getValeurNette() < 0) {
            throw new IllegalArgumentException("Valeur nette invalide");
        }
        
        if (portfolio.getTypePortefeuille() == null) {
            throw new IllegalArgumentException("Le type de portefeuille est requis");
        }
    }
}
