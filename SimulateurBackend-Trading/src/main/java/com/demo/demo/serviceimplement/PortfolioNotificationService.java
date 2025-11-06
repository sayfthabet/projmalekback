package com.demo.demo.serviceimplement;

import com.demo.demo.DTO.PortfolioNotificationDto;
import com.demo.demo.entities.Portefeuille;
import com.demo.demo.entities.PortfolioNotification;
import com.demo.demo.entities.UserEntity;
import com.demo.demo.repository.PortfolioNotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PortfolioNotificationService {

    @Autowired
    private PortfolioNotificationRepository notificationRepository;

    public void createNotification(Portefeuille portfolio, UserEntity user,
                                 PortfolioNotification.NotificationType type,
                                 String title, String message,
                                 PortfolioNotification.NotificationSeverity severity) {
        PortfolioNotification notification = new PortfolioNotification();
        notification.setPortfolio(portfolio);
        notification.setUser(user);
        notification.setType(type);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setSeverity(severity);
        notification.setIsRead(false);
        notification.setCreatedAt(LocalDateTime.now());

        notificationRepository.save(notification);
    }

    public void createBalanceAlert(Portefeuille portfolio, UserEntity user, Long threshold) {
        String title = "Alerte de Solde";
        String message = String.format("Le solde du portefeuille (%d) est en dessous du seuil (%d)",
                portfolio.getSolde(), threshold);

        createNotification(portfolio, user, PortfolioNotification.NotificationType.BALANCE_ALERT,
                title, message, PortfolioNotification.NotificationSeverity.MEDIUM);
    }

    public void createRiskAlert(Portefeuille portfolio, UserEntity user, Float riskLevel) {
        String title = "Alerte de Risque";
        String message = String.format("Le niveau de risque du portefeuille (%s) est au-dessus du seuil recommandé",
                calculateRiskLevel(riskLevel));

        PortfolioNotification.NotificationSeverity severity =
                riskLevel > 80 ? PortfolioNotification.NotificationSeverity.HIGH :
                        riskLevel > 60 ? PortfolioNotification.NotificationSeverity.MEDIUM :
                                PortfolioNotification.NotificationSeverity.LOW;

        createNotification(portfolio, user, PortfolioNotification.NotificationType.RISK_WARNING,
                title, message, severity);
    }

    public void createPerformanceMilestone(Portefeuille portfolio, UserEntity user, String milestone) {
        String title = "Jalon de Performance";
        String message = String.format("Le portefeuille a atteint le jalon: %s", milestone);

        createNotification(portfolio, user, PortfolioNotification.NotificationType.PERFORMANCE_MILESTONE,
                title, message, PortfolioNotification.NotificationSeverity.LOW);
    }

    public void createInvitationNotification(Portefeuille portfolio, UserEntity invitedUser, UserEntity inviter) {
        String title = "Invitation au Portefeuille";
        String message = String.format("Vous avez été invité à rejoindre le portefeuille '%s' par %s",
                portfolio.getNomPortefeuille(), inviter.getUsername());

        createNotification(portfolio, invitedUser, PortfolioNotification.NotificationType.INVITATION,
                title, message, PortfolioNotification.NotificationSeverity.LOW);
    }

    public void createTransactionNotification(Portefeuille portfolio, UserEntity user, String transactionType, Long amount) {
        String title = "Alerte de Transaction";
        String message = String.format("%s de %d unités traité pour le portefeuille '%s'",
                transactionType, amount, portfolio.getNomPortefeuille());

        createNotification(portfolio, user, PortfolioNotification.NotificationType.TRANSACTION,
                title, message, PortfolioNotification.NotificationSeverity.LOW);
    }

    public void createPortfolioUpdateNotification(Portefeuille portfolio, UserEntity user, String updateType) {
        String title = "Portefeuille Mis à Jour";
        String message = String.format("Le portefeuille '%s' a été mis à jour: %s",
                portfolio.getNomPortefeuille(), updateType);

        createNotification(portfolio, user, PortfolioNotification.NotificationType.PORTFOLIO_UPDATE,
                title, message, PortfolioNotification.NotificationSeverity.LOW);
    }

    public List<PortfolioNotificationDto> getUserNotifications(UserEntity user) {
        List<PortfolioNotification> notifications = notificationRepository.findByUser(user);
        return notifications.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public List<PortfolioNotificationDto> getPortfolioNotifications(Portefeuille portfolio, UserEntity user) {
        List<PortfolioNotification> notifications = notificationRepository.findByUserAndPortfolio(user, portfolio);
        return notifications.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public List<PortfolioNotificationDto> getUnreadNotifications(UserEntity user) {
        List<PortfolioNotification> notifications = notificationRepository.findByUserAndIsReadFalse(user);
        return notifications.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public void markNotificationAsRead(Long notificationId, UserEntity user) {
        PortfolioNotification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification not found"));

        if (!notification.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Access denied to notification");
        }

        notification.setIsRead(true);
        notification.setReadAt(LocalDateTime.now());
        notificationRepository.save(notification);
    }

    public void markAllNotificationsAsRead(UserEntity user) {
        List<PortfolioNotification> unreadNotifications = notificationRepository.findByUserAndIsReadFalse(user);

        for (PortfolioNotification notification : unreadNotifications) {
            notification.setIsRead(true);
            notification.setReadAt(LocalDateTime.now());
        }

        notificationRepository.saveAll(unreadNotifications);
    }

    public Long getUnreadNotificationCount(UserEntity user) {
        return notificationRepository.countUnreadNotificationsByUser(user);
    }

    public void sendScheduledAlerts() {
        // This method would be called by a scheduled task to send periodic alerts
        // Implementation would check for various alert conditions and send notifications
        System.out.println("Sending scheduled portfolio alerts...");
    }

    public void cleanupOldNotifications() {
        // Remove notifications older than 30 days
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(30);
        List<PortfolioNotification> oldNotifications = notificationRepository.findAll()
                .stream()
                .filter(n -> n.getCreatedAt().isBefore(cutoffDate))
                .collect(Collectors.toList());

        notificationRepository.deleteAll(oldNotifications);
    }

    private PortfolioNotificationDto convertToDto(PortfolioNotification notification) {
        PortfolioNotificationDto dto = new PortfolioNotificationDto();

        dto.setId(notification.getId());
        dto.setIdPortefeuille(
            notification.getPortfolio() != null ? notification.getPortfolio().getId() : null
        );
        dto.setIdUtilisateur(
            notification.getUser() != null ? notification.getUser().getId() : null
        );
        dto.setType(
            notification.getType() != null ? notification.getType().name() : null
        );
        dto.setTitre(notification.getTitle());
        dto.setMessage(notification.getMessage());
        dto.setGravite(
            notification.getSeverity() != null ? notification.getSeverity().name() : null
        );
        dto.setEstLu(notification.getIsRead());
        dto.setDateCreation(notification.getCreatedAt());
        dto.setDateLecture(notification.getReadAt());
        dto.setActionRequise(notification.getActionRequired());
        dto.setUrlAction(notification.getActionUrl());

        return dto;
    }

    private String calculateRiskLevel(Float risk) {
        if (risk == null) return "INCONNU";
        if (risk < 30) return "FAIBLE";
        if (risk < 70) return "MOYEN";
        return "ELEVE";
    }
}
