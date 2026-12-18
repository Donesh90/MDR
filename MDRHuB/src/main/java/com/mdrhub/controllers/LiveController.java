package com.mdrhub.controllers;

import java.util.HashSet;
import java.util.Map;
import java.util.UUID;

import com.mdrhub.entities.LiveRoom;
import com.mdrhub.repositories.LiveRoomRepository;
import com.mdrhub.repositories.UserRepository;
import com.mdrhub.services.LiveKitTokenService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class LiveController {
    private final LiveRoomRepository rooms;
    private final UserRepository users;
    private final LiveKitTokenService tokens;

    public LiveController(LiveRoomRepository rooms, UserRepository users, LiveKitTokenService tokens) {
        this.rooms = rooms;
        this.users = users;
        this.tokens = tokens;
    }

    @GetMapping("/live")
    public String livePage(HttpSession session, Model model) {
        if (session.getAttribute("username") == null) return "redirect:/";
        model.addAttribute("publicRooms",
                rooms.findTop50ByVisibilityAndActiveTrueOrderByCreatedAtDesc("PUBLIC"));
        return "live";
    }

    @PostMapping("/api/live/rooms")
    @ResponseBody
    public ResponseEntity<?> createRoom(@RequestParam String title,
            @RequestParam(defaultValue = "PUBLIC") String visibility, HttpSession session) {
        String username = loggedIn(session);
        if (username == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        if (title == null || title.isBlank() || title.length() > 120) {
            return ResponseEntity.badRequest().body(Map.of("error", "Enter a title up to 120 characters."));
        }
        String mode = visibility.toUpperCase();
        if (!mode.equals("PUBLIC") && !mode.equals("PRIVATE")) {
            return ResponseEntity.badRequest().body(Map.of("error", "Invalid room visibility."));
        }
        LiveRoom room = new LiveRoom();
        room.setRoomName("mdrhub-" + UUID.randomUUID());
        room.setTitle(title.trim());
        room.setVisibility(mode);
        room.setHostUsername(username);
        room.setAllowedUsernames(new HashSet<>(java.util.Set.of(username)));
        rooms.save(room);
        return ResponseEntity.ok(Map.of("roomName", room.getRoomName(), "title", room.getTitle(),
                "visibility", room.getVisibility(), "host", username));
    }

    @PostMapping("/api/live/rooms/{roomName}/invite")
    @ResponseBody
    public ResponseEntity<?> invite(@PathVariable String roomName,
            @RequestParam String username, HttpSession session) {
        String current = loggedIn(session);
        if (current == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        LiveRoom room = rooms.findByRoomName(roomName).orElse(null);
        if (room == null || !room.isActive()) return ResponseEntity.notFound().build();
        if (!current.equals(room.getHostUsername()) || !"PRIVATE".equals(room.getVisibility())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Only the host can invite to a private room."));
        }
        if (users.findByUsername(username) == null) return ResponseEntity.badRequest().body(Map.of("error", "User not found."));
        room.getAllowedUsernames().add(username);
        rooms.save(room);
        return ResponseEntity.ok(Map.of("success", true));
    }

    @PostMapping("/api/live/rooms/{roomName}/token")
    @ResponseBody
    public ResponseEntity<?> token(@PathVariable String roomName, HttpSession session) {
        String username = loggedIn(session);
        if (username == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        LiveRoom room = rooms.findByRoomName(roomName).orElse(null);
        if (room == null || !room.isActive()) return ResponseEntity.notFound().build();
        boolean host = username.equals(room.getHostUsername());
        boolean allowed = "PUBLIC".equals(room.getVisibility()) || room.getAllowedUsernames().contains(username);
        if (!allowed) return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "This is a private live room."));
        try {
            String token = tokens.createJoinToken(username, roomName,
                    host || "PRIVATE".equals(room.getVisibility()));
            return ResponseEntity.ok(Map.of("serverUrl", requiredServerUrl(), "token", token,
                    "roomName", roomName, "canPublish", host || "PRIVATE".equals(room.getVisibility())));
        } catch (IllegalStateException ex) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of("error", ex.getMessage()));
        }
    }

    @PostMapping("/api/live/rooms/{roomName}/end")
    @ResponseBody
    public ResponseEntity<?> endRoom(@PathVariable String roomName, HttpSession session) {
        String username = loggedIn(session);
        if (username == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        LiveRoom room = rooms.findByRoomName(roomName).orElse(null);
        if (room == null) return ResponseEntity.notFound().build();
        if (!username.equals(room.getHostUsername())) return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        room.setActive(false);
        rooms.save(room);
        return ResponseEntity.ok(Map.of("success", true));
    }

    private String loggedIn(HttpSession session) {
        Object value = session.getAttribute("username");
        return value == null ? null : value.toString();
    }
    @org.springframework.beans.factory.annotation.Value("${livekit.url:}")
    private String livekitUrl;
    private String requiredServerUrl() {
        if (livekitUrl == null || livekitUrl.isBlank()) throw new IllegalStateException("Set LIVEKIT_URL in environment.");
        return livekitUrl;
    }
}
