package com.demo.demo.controllers;

import com.demo.demo.DTO.PortfolioNotificationDto;
import com.demo.demo.entities.PortfolioNotification;
import com.demo.demo.repository.PortfolioNotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/notifications")
@CrossOrigin(origins = "http://localhost:4200")
public class NotificationController {

    @Autowired
    private PortfolioNotificationRepository notificationRepository;

    @GetMapping
    public ResponseEntity<List<PortfolioNotificationDto>> getNotifications() {
        try {
            // Pour le MVP, on retourne toutes les notifications
            List<PortfolioNotification> notifications = notificationRepository.findAll();
            
            List<PortfolioNotificationDto> notificationDtos = notifications.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
            
            return ResponseEntity.ok(notificationDtos);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/unread-count")
    public ResponseEntity<Long> getUnreadCount() {
        try {
            // Pour le MVP, on retourne 0 (pas d'utilisateur connecté)
            Long unreadCount = 0L;
            return ResponseEntity.ok(unreadCount);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    private PortfolioNotificationDto convertToDto(PortfolioNotification notification) {
        PortfolioNotificationDto dto = new PortfolioNotificationDto();
        dto.setId(notification.getId());
        dto.setTitre(notification.getTitle());
        dto.setMessage(notification.getMessage());
        dto.setType(notification.getType().name());
        dto.setGravite(notification.getSeverity().name());
        dto.setEstLu(notification.getIsRead());
        dto.setDateCreation(notification.getCreatedAt());
        dto.setDateLecture(notification.getReadAt());
        dto.setActionRequise(notification.getActionRequired());
        dto.setUrlAction(notification.getActionUrl());
        return dto;
    }
}
