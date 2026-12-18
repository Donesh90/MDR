
package com.mdrhub.controllers;

import com.mdrhub.entities.*;
import com.mdrhub.repositories.*;

import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.*;

@Controller
public class FeatureController {

 @Autowired
 UserRepository users;

 @Autowired
 FollowRepository follows;

 @Autowired
 NotificationRepository notifications;

 @Autowired
 StoryRepository stories;

 @Autowired
 PollRepository polls;

 @Autowired
 PollVoteRepository votes;

 @Autowired
 ReelRepository reels;

 private User current(HttpSession session) {
  Object username = session.getAttribute("username");

  return username == null
          ? null
          : users.findByUsername(username.toString());
 }

 private String login(HttpSession session) {
  return session.getAttribute("username") == null
          ? "redirect:/"
          : "redirect:/features";
 }

 private void notify(User recipient, User actor, String message) {

  if (recipient == null || actor == null
          || recipient.getId().equals(actor.getId())) {
   return;
  }

  Notification notification = new Notification();
  notification.setRecipient(recipient);
  notification.setActor(actor);
  notification.setMessage(message);

  notifications.save(notification);
 }

 // ================= FEATURES PAGE =================

 @GetMapping("/features")
 @Transactional(readOnly = true)
 public String features(
         @RequestParam(required = false) String q,
         HttpSession session,
         Model model) {

  User me = current(session);

  if (me == null) {
   return "redirect:/";
  }

  model.addAttribute("me", me);
  model.addAttribute("query", q == null ? "" : q);

  model.addAttribute(
          "searchResults",
          q == null || q.isBlank()
                  ? List.of()
                  : users.findTop30ByUsernameContainingIgnoreCase(q.trim())
  );

  List<Notification> userNotifications =
          notifications.findTop100ByRecipientOrderByCreatedAtDesc(me);

  for (Notification notification : userNotifications) {
   if (notification.getActor() != null) {
    notification.getActor().getUsername();
   }
  }

  model.addAttribute("notifications", userNotifications);

  model.addAttribute(
          "unreadCount",
          notifications.countByRecipientAndReadFlagFalse(me)
  );

  List<Story> activeStories =
          stories.findByExpiresAtAfterOrderByCreatedAtDesc(
                  LocalDateTime.now()
          );

  for (Story story : activeStories) {
   story.getUser().getUsername();
  }

  model.addAttribute("stories", activeStories);

  List<Poll> allPolls = polls.findAllWithOptionsAndUser();

  model.addAttribute("polls", allPolls);

  List<Reel> allReels =
          reels.findTop100ByOrderByCreatedAtDesc();

  for (Reel reel : allReels) {
   if (reel.getUser() != null) {
    reel.getUser().getUsername();
   }
  }

  model.addAttribute("reels", allReels);

  Map<Long, Long> pollCounts = new HashMap<>();
  Map<Long, List<Long>> optionCounts = new HashMap<>();

  for (Poll poll : allPolls) {

   long total = 0;
   List<Long> counts = new ArrayList<>();

   for (int i = 0; i < poll.getOptions().size(); i++) {

    long count =
            votes.countByPollAndOptionIndex(poll, i);

    counts.add(count);
    total += count;
   }

   pollCounts.put(poll.getId(), total);
   optionCounts.put(poll.getId(), counts);
  }

  model.addAttribute("pollCounts", pollCounts);
  model.addAttribute("optionCounts", optionCounts);

  return "features";
 }

 // ================= FOLLOW / UNFOLLOW =================

 @PostMapping("/followUser")
 @Transactional
 public String followUser(
         @RequestParam String username,
         HttpSession session,
         RedirectAttributes flash) {

  User me = current(session);
  User target = users.findByUsername(username);

  if (me == null) {
   return "redirect:/";
  }

  if (target == null || target.getId().equals(me.getId())) {

   flash.addFlashAttribute(
           "error",
           "That user cannot be followed."
   );

   return "redirect:/features";
  }

  Optional<Follow> existing =
          follows.findByFollowerAndFollowing(me, target);

  if (existing.isPresent()) {

   follows.delete(existing.get());

  } else {

   Follow follow = new Follow();
   follow.setFollower(me);
   follow.setFollowing(target);

   follows.save(follow);

   notify(target, me, "started following you.");
  }

  return "redirect:/features";
 }

 // ================= NOTIFICATIONS =================

 @GetMapping("/notifications")
 @Transactional
 public String notificationsPage(
         HttpSession session,
         Model model) {

  User me = current(session);

  if (me == null) {
   return "redirect:/";
  }

  List<Notification> list =
          notifications.findTop100ByRecipientOrderByCreatedAtDesc(me);

  for (Notification notification : list) {
   notification.setReadFlag(true);
  }

  notifications.saveAll(list);

  for (Notification notification : list) {
   if (notification.getActor() != null) {
    notification.getActor().getUsername();
   }
  }

  model.addAttribute("me", me);
  model.addAttribute("notifications", list);
  model.addAttribute("unreadCount", 0L);
  model.addAttribute("searchResults", List.of());
  model.addAttribute("query", "");

  List<Story> activeStories =
          stories.findByExpiresAtAfterOrderByCreatedAtDesc(
                  LocalDateTime.now()
          );

  for (Story story : activeStories) {
   story.getUser().getUsername();
  }

  model.addAttribute("stories", activeStories);

  List<Poll> allPolls = polls.findAllWithOptionsAndUser();

  model.addAttribute("polls", allPolls);

  List<Reel> allReels =
          reels.findTop100ByOrderByCreatedAtDesc();

  for (Reel reel : allReels) {
   if (reel.getUser() != null) {
    reel.getUser().getUsername();
   }
  }

  model.addAttribute("reels", allReels);

  Map<Long, Long> pollCounts = new HashMap<>();
  Map<Long, List<Long>> optionCounts = new HashMap<>();

  for (Poll poll : allPolls) {

   long total = 0;
   List<Long> counts = new ArrayList<>();

   for (int i = 0; i < poll.getOptions().size(); i++) {

    long count =
            votes.countByPollAndOptionIndex(poll, i);

    counts.add(count);
    total += count;
   }

   pollCounts.put(poll.getId(), total);
   optionCounts.put(poll.getId(), counts);
  }

  model.addAttribute("pollCounts", pollCounts);
  model.addAttribute("optionCounts", optionCounts);

  return "features";
 }

 // ================= CREATE STORY =================

 @PostMapping("/stories/create")
 public String createStory(
         @RequestParam MultipartFile media,
         HttpSession session,
         RedirectAttributes flash) throws IOException {

  User me = current(session);

  if (me == null) {
   return "redirect:/";
  }

  String type = media.getContentType();

  if (media.isEmpty()
          || type == null
          || !type.matches("image/(jpeg|png|gif|webp)")
          || media.getSize() > 10L * 1024 * 1024) {

   flash.addFlashAttribute(
           "error",
           "Choose a JPG, PNG, GIF or WEBP image up to 10 MB."
   );

   return "redirect:/features";
  }

  Story story = new Story();
  story.setUser(me);
  story.setMedia(media.getBytes());
  story.setContentType(type);

  stories.save(story);

  return "redirect:/features";
 }

 // ================= CREATE POLL =================

 @PostMapping("/polls/create")
 public String createPoll(
         @RequestParam String question,
         @RequestParam("option") List<String> options,
         HttpSession session,
         RedirectAttributes flash) {

  User me = current(session);

  if (me == null) {
   return "redirect:/";
  }

  List<String> clean = new ArrayList<>();

  for (String option : options) {
   if (option != null && !option.isBlank()) {
    clean.add(option.trim());
   }
  }

  if (question == null
          || question.isBlank()
          || clean.size() < 2
          || clean.size() > 6) {

   flash.addFlashAttribute(
           "error",
           "Enter a question and between 2 and 6 options."
   );

   return "redirect:/features";
  }

  Poll poll = new Poll();
  poll.setUser(me);
  poll.setQuestion(question.trim());
  poll.setOptions(clean);

  polls.save(poll);

  return "redirect:/features";
 }

 // ================= VOTE POLL =================

 @PostMapping("/polls/vote")
 @Transactional
 public String vote(
         @RequestParam Long pollId,
         @RequestParam int optionIndex,
         HttpSession session,
         RedirectAttributes flash) {

  User me = current(session);

  if (me == null) {
   return "redirect:/";
  }

  Poll poll = polls.findById(pollId).orElse(null);

  if (poll == null
          || optionIndex < 0
          || optionIndex >= poll.getOptions().size()) {

   flash.addFlashAttribute(
           "error",
           "Invalid poll option."
   );

   return "redirect:/features";
  }

  if (votes.findByPollAndVoter(poll, me).isPresent()) {

   flash.addFlashAttribute(
           "error",
           "You have already voted in this poll."
   );

   return "redirect:/features";
  }

  PollVote vote = new PollVote();
  vote.setPoll(poll);
  vote.setVoter(me);
  vote.setOptionIndex(optionIndex);

  votes.save(vote);

  return "redirect:/features";
 }

 // ================= CREATE REEL =================

 @PostMapping("/reels/create")
 public String createReel(
         @RequestParam MultipartFile video,
         @RequestParam(defaultValue = "") String caption,
         HttpSession session,
         RedirectAttributes flash) throws IOException {

  User me = current(session);

  if (me == null) {
   return "redirect:/";
  }

  String type = video.getContentType();

  if (video.isEmpty()
          || type == null
          || !type.startsWith("video/")) {

   flash.addFlashAttribute(
           "error",
           "Choose a valid video file."
   );

   return "redirect:/features";
  }

  if (video.getSize() > 100L * 1024 * 1024) {

   flash.addFlashAttribute(
           "error",
           "Video must be 100 MB or smaller."
   );

   return "redirect:/features";
  }

  Path uploadDir = Path.of("uploads", "reels")
          .toAbsolutePath()
          .normalize();

  Files.createDirectories(uploadDir);

  String originalName = video.getOriginalFilename();
  String extension = ".mp4";

  if (originalName != null && originalName.contains(".")) {

   String ext = originalName.substring(
           originalName.lastIndexOf(".")
   ).toLowerCase();

   if (ext.matches("\\.[a-z0-9]{1,8}")) {
    extension = ext;
   }
  }

  String fileName = UUID.randomUUID() + extension;

  Path destination = uploadDir.resolve(fileName).normalize();

  if (!destination.startsWith(uploadDir)) {
   throw new IOException("Invalid upload path.");
  }

  Files.copy(
          video.getInputStream(),
          destination,
          StandardCopyOption.REPLACE_EXISTING
  );

  Reel reel = new Reel();
  reel.setUser(me);
  reel.setCaption(caption);
  reel.setVideoPath(fileName);
  reel.setContentType(type);

  reels.save(reel);

  flash.addFlashAttribute(
          "success",
          "Reel uploaded successfully!"
  );

  return "redirect:/features";
 }

 // ================= STORY MEDIA =================

 @GetMapping("/media/story/{id}")
 @ResponseBody
 public org.springframework.http.ResponseEntity<byte[]> storyMedia(
         @PathVariable Long id) {

  Story story = stories.findById(id).orElse(null);

  if (story == null
          || story.getExpiresAt().isBefore(LocalDateTime.now())) {

   return org.springframework.http.ResponseEntity
           .notFound()
           .build();
  }

  return org.springframework.http.ResponseEntity
          .ok()
          .contentType(MediaType.parseMediaType(story.getContentType()))
          .body(story.getMedia());
 }

 // ================= REEL VIDEO MEDIA =================

 @GetMapping("/media/reel/{id}")
 @ResponseBody
 public org.springframework.http.ResponseEntity<Resource> reelMedia(
         @PathVariable Long id) {

  Reel reel = reels.findById(id).orElse(null);

  if (reel == null || reel.getVideoPath() == null) {
   return org.springframework.http.ResponseEntity
           .notFound()
           .build();
  }

  try {

   Path uploadDir = Path.of("uploads", "reels")
           .toAbsolutePath()
           .normalize();

   Path videoFile = uploadDir
           .resolve(reel.getVideoPath())
           .normalize();

   if (!videoFile.startsWith(uploadDir)
           || !Files.exists(videoFile)
           || !Files.isRegularFile(videoFile)) {

    return org.springframework.http.ResponseEntity
            .notFound()
            .build();
   }

   Resource resource = new UrlResource(videoFile.toUri());

   MediaType mediaType = MediaType.APPLICATION_OCTET_STREAM;

   if (reel.getContentType() != null
           && !reel.getContentType().isBlank()) {

    mediaType = MediaType.parseMediaType(
            reel.getContentType()
    );
   }

   return org.springframework.http.ResponseEntity
           .ok()
           .contentType(mediaType)
           .header(
                   HttpHeaders.CONTENT_DISPOSITION,
                   "inline; filename=\"" + reel.getVideoPath() + "\""
           )
           .body(resource);

  } catch (Exception e) {

   e.printStackTrace();

   return org.springframework.http.ResponseEntity
           .notFound()
           .build();
  }
 }
}
