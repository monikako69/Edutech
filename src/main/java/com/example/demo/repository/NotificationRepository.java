package com.example.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import com.example.demo.model.Notification;
import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Integer> {
    

    List<Notification> findByCurso(String curso);
    

    List<Notification> findByLeidaFalse();

    @Query("SELECT COUNT(n) FROM Notification n WHERE n.leida = false")
    long countUnread();
    
    List<Notification> findAllByOrderByFechaCreacionDesc();
    
  
    List<Notification> findByLeidaFalseOrderByFechaCreacionDesc();
}