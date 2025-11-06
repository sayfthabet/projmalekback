package com.demo.demo.repository;

import com.demo.demo.entities.Portefeuille;
import com.demo.demo.entities.PortfolioNotification;
import com.demo.demo.entities.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PortfolioNotificationRepository extends JpaRepository<PortfolioNotification, Long> {
    List<PortfolioNotification> findByUserAndIsReadFalse(UserEntity user);
    Long countByUserAndIsReadFalse(UserEntity user);
    List<PortfolioNotification> findByUser(UserEntity user);
    List<PortfolioNotification> findByUserAndPortfolio(UserEntity user, Portefeuille portfolio);
    Long countUnreadNotificationsByUser(UserEntity user);
}