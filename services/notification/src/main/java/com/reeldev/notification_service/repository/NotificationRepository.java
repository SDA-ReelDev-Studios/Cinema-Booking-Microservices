package com.reeldev.notification_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

import com.reeldev.notification_service.model.Notification;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long>{

    //Find notification by userId
    List<Notification> findByUserId(Long userId);

    //Find notification by status
    List<Notification> findByStatus(String status);

     long countByUserIdAndStatus(Long userId, String status);
}