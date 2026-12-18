package com.mdrhub.entities;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import jakarta.persistence.*;

@Entity
@Table(name = "live_rooms")
public class LiveRoom {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 80)
    private String roomName;

    @Column(nullable = false, length = 120)
    private String title;

    @Column(nullable = false, length = 12)
    private String visibility; // PUBLIC or PRIVATE

    @Column(nullable = false)
    private String hostUsername;

    @Column(nullable = false)
    private boolean active = true;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "live_room_members", joinColumns = @JoinColumn(name = "live_room_id"))
    @Column(name = "username", nullable = false)
    private Set<String> allowedUsernames = new HashSet<>();

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public Long getId() { return id; }
    public String getRoomName() { return roomName; }
    public void setRoomName(String roomName) { this.roomName = roomName; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getVisibility() { return visibility; }
    public void setVisibility(String visibility) { this.visibility = visibility; }
    public String getHostUsername() { return hostUsername; }
    public void setHostUsername(String hostUsername) { this.hostUsername = hostUsername; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public Set<String> getAllowedUsernames() { return allowedUsernames; }
    public void setAllowedUsernames(Set<String> allowedUsernames) { this.allowedUsernames = allowedUsernames; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
