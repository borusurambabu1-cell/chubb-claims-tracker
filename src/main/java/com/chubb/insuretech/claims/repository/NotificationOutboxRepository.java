package com.chubb.insuretech.claims.repository;

import com.chubb.insuretech.claims.entity.NotificationOutbox;
import com.chubb.insuretech.claims.entity.NotificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationOutboxRepository
        extends JpaRepository<NotificationOutbox, Long> {

    List<NotificationOutbox> findByStatus(NotificationStatus status);

}