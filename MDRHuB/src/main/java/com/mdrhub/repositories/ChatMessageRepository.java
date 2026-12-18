package com.mdrhub.repositories;
import com.mdrhub.entities.*; import org.springframework.data.jpa.repository.JpaRepository; import org.springframework.data.jpa.repository.Query; import org.springframework.data.repository.query.Param; import java.util.*;
public interface ChatMessageRepository extends JpaRepository<ChatMessage,Long>{
 @Query("select m from ChatMessage m where (m.sender=:a and m.recipient=:b) or (m.sender=:b and m.recipient=:a) order by m.sentAt")
 List<ChatMessage> conversation(@Param("a") User a,@Param("b") User b);
}