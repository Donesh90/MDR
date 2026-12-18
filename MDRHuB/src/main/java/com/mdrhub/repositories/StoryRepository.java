package com.mdrhub.repositories;
import com.mdrhub.entities.*; import org.springframework.data.jpa.repository.JpaRepository; import java.time.*; import java.util.*;
public interface StoryRepository extends JpaRepository<Story,Long>{
 List<Story> findByExpiresAtAfterOrderByCreatedAtDesc(LocalDateTime now);
 List<Story> findByUserAndExpiresAtAfterOrderByCreatedAtDesc(User u,LocalDateTime now);
 List<Story> findByExpiresAtBefore(LocalDateTime now);
}