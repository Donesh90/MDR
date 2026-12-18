package com.mdrhub.config;
import com.mdrhub.repositories.StoryRepository;
import org.springframework.scheduling.annotation.*; import org.springframework.stereotype.Component; import org.springframework.beans.factory.annotation.Autowired; import java.time.LocalDateTime;
@Component
public class StoryCleanup {
 @Autowired StoryRepository stories;
 @Scheduled(cron="0 0 * * * *")
 public void removeExpiredStories(){stories.deleteAll(stories.findByExpiresAtBefore(LocalDateTime.now()));}
}
