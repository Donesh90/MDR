package com.mdrhub.repositories;
import com.mdrhub.entities.*; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface FollowRepository extends JpaRepository<Follow,Long>{
 boolean existsByFollowerAndFollowing(User a,User b);
 Optional<Follow> findByFollowerAndFollowing(User a,User b);
 long countByFollowing(User u); long countByFollower(User u);
 List<Follow> findByFollower(User u);
}