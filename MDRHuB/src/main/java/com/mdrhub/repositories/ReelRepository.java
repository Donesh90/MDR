
package com.mdrhub.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mdrhub.entities.Reel;
import com.mdrhub.entities.User;

@Repository
public interface ReelRepository extends JpaRepository<Reel, Long> {

    // Fetch the latest 100 reels
    List<Reel> findTop100ByOrderByCreatedAtDesc();

    // Fetch all reels uploaded by a particular user
    List<Reel> findByUserOrderByCreatedAtDesc(User user);

    // Count reels uploaded by a particular user
    long countByUser(User user);
}
