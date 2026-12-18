package com.mdrhub.repositories;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.mdrhub.entities.LiveRoom;

public interface LiveRoomRepository extends JpaRepository<LiveRoom, Long> {
    Optional<LiveRoom> findByRoomName(String roomName);
    List<LiveRoom> findTop50ByVisibilityAndActiveTrueOrderByCreatedAtDesc(String visibility);
}
