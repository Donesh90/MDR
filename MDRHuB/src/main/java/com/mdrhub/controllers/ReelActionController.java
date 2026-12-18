
package com.mdrhub.controllers;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.mdrhub.entities.Reel;
import com.mdrhub.entities.User;
import com.mdrhub.repositories.ReelRepository;
import com.mdrhub.repositories.UserRepository;

import jakarta.servlet.http.HttpSession;

@Controller
public class ReelActionController {

    @Autowired
    private ReelRepository reelRepository;

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/deleteReel")
    public String deleteReel(
            @RequestParam Long id,
            @RequestParam(defaultValue = "features") String source,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        // Check login
        String username = (String) session.getAttribute("username");

        if (username == null) {
            return "redirect:/";
        }

        // Get logged-in user
        User loggedInUser = userRepository.findByUsername(username);

        if (loggedInUser == null) {
            return "redirect:/";
        }

        // Find reel
        Reel reel = reelRepository.findById(id).orElse(null);

        if (reel == null) {
            redirectAttributes.addFlashAttribute(
                    "error", "Reel not found.");
            return getRedirect(source);
        }

        // Verify reel owner
        if (reel.getUser() == null ||
                !loggedInUser.getId().equals(reel.getUser().getId())) {

            redirectAttributes.addFlashAttribute(
                    "error", "You are not allowed to delete this Reel.");

            return getRedirect(source);
        }

        // Delete video file safely
        try {

            if (reel.getVideoPath() != null &&
                    !reel.getVideoPath().trim().isEmpty()) {

                Path uploadDirectory = Path.of(
                                "uploads", "reels")
                        .toAbsolutePath()
                        .normalize();

                Path videoFile = uploadDirectory
                        .resolve(reel.getVideoPath())
                        .normalize();

                // Prevent path traversal
                if (videoFile.startsWith(uploadDirectory)) {
                    Files.deleteIfExists(videoFile);
                }
            }

        } catch (IOException e) {

            e.printStackTrace();

            redirectAttributes.addFlashAttribute(
                    "error", "Unable to delete Reel video file.");

            return getRedirect(source);
        }

        // Delete reel from database
        reelRepository.delete(reel);

        redirectAttributes.addFlashAttribute(
                "success", "Reel deleted successfully.");

        return getRedirect(source);
    }

    private String getRedirect(String source) {

        if ("profile".equals(source)) {
            return "redirect:/openMyProfile";
        }

        return "redirect:/features";
    }
}
