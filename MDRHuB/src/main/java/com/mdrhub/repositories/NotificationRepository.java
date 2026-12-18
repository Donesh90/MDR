package com.mdrhub.repositories;
import com.mdrhub.entities.*; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface NotificationRepository extends JpaRepository<Notification,Long>{
 List<Notification> findTop100ByRecipientOrderByCreatedAtDesc(User u);
 long countByRecipientAndReadFlagFalse(User u);
}