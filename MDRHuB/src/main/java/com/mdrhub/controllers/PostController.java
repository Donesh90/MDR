
package com.mdrhub.controllers;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.mdrhub.entities.Post;
import com.mdrhub.entities.User;
import com.mdrhub.entities.Notification;
import com.mdrhub.services.PostService;
import com.mdrhub.services.UserService;
import com.mdrhub.repositories.NotificationRepository;

import jakarta.servlet.http.HttpSession;

@Controller
public class PostController {

	@Autowired
	private PostService service;

	@Autowired
	private UserService userService;

	@Autowired
	private NotificationRepository notificationRepository;

	// Create a new post
	@PostMapping("/createPost")
	public String createPost(
			@RequestParam("caption") String caption,
			@RequestParam("photo") MultipartFile photo,
			Model model,
			HttpSession session,
			RedirectAttributes redirectAttributes) {

		String username = (String) session.getAttribute("username");

		if (username == null) {
			return "redirect:/";
		}

		User user = userService.getUser(username);

		if (user == null) {
			return "redirect:/";
		}

		if (photo == null || photo.isEmpty()) {
			redirectAttributes.addFlashAttribute(
					"error", "Please select an image.");
			return "redirect:/openCreatePost";
		}

		String contentType = photo.getContentType();

		if (contentType == null ||
				!contentType.matches("image/(jpeg|png|gif|webp)")) {

			redirectAttributes.addFlashAttribute(
					"error",
					"Please upload a valid JPG, PNG, GIF or WEBP image.");

			return "redirect:/openCreatePost";
		}

		try {

			Post post = new Post();

			post.setUser(user);
			post.setCaption(caption);
			post.setPhoto(photo.getBytes());
			post.setPhotoContentType(contentType);

			service.createPost(post);

			List<Post> posts = user.getPosts();

			if (posts == null) {
				posts = new ArrayList<>();
			}

			posts.add(post);

			user.setPosts(posts);

			userService.updateUser(user);

			List<Post> allPosts = service.fetchAllPosts();

			model.addAttribute("allPosts", allPosts);

			return "home";

		} catch (IOException e) {

			e.printStackTrace();

			redirectAttributes.addFlashAttribute(
					"error",
					"Unable to upload image. Please try again.");

			return "redirect:/openCreatePost";
		}
	}

	// Like a post
	@PostMapping("/likePost")
	public String likePost(
			@RequestParam Long id,
			Model model,
			HttpSession session) {

		String actorName = (String) session.getAttribute("username");

		if (actorName == null) {
			return "redirect:/";
		}

		User actor = userService.getUser(actorName);

		if (actor == null) {
			return "redirect:/";
		}

		Post post = service.getPost(id);

		if (post == null) {
			return "redirect:/goHome";
		}

		post.setLikes(post.getLikes() + 1);

		service.updatePost(post);

		if (post.getUser() != null &&
				!actor.getId().equals(post.getUser().getId())) {

			Notification n = new Notification();

			n.setRecipient(post.getUser());
			n.setActor(actor);
			n.setMessage("liked your post.");

			notificationRepository.save(n);
		}

		List<Post> allPosts = service.fetchAllPosts();

		model.addAttribute("allPosts", allPosts);

		return "home";
	}

	// Add comment to a post
	@PostMapping("/addComment")
	public String addComment(
			@RequestParam Long id,
			@RequestParam String comment,
			Model model,
			HttpSession session) {

		String actorName = (String) session.getAttribute("username");

		if (actorName == null) {
			return "redirect:/";
		}

		User actor = userService.getUser(actorName);

		if (actor == null) {
			return "redirect:/";
		}

		Post post = service.getPost(id);

		if (post == null) {
			return "redirect:/goHome";
		}

		if (comment == null || comment.trim().isEmpty()) {
			return "redirect:/goHome";
		}

		List<String> comments = post.getComments();

		if (comments == null) {
			comments = new ArrayList<>();
		}

		comments.add(comment.trim());

		post.setComments(comments);

		service.updatePost(post);

		if (post.getUser() != null &&
				!actor.getId().equals(post.getUser().getId())) {

			Notification n = new Notification();

			n.setRecipient(post.getUser());
			n.setActor(actor);
			n.setMessage("commented on your post.");

			notificationRepository.save(n);
		}

		List<Post> allPosts = service.fetchAllPosts();

		model.addAttribute("allPosts", allPosts);

		return "home";
	}

	// Secure post deletion
	@PostMapping("/deletePost")
	public String deletePost(
			@RequestParam Long id,
			@RequestParam(defaultValue = "home") String source,
			HttpSession session,
			RedirectAttributes redirectAttributes) {

		// Check login
		String username = (String) session.getAttribute("username");

		if (username == null) {
			return "redirect:/";
		}

		// Verify that the logged-in user exists
		User loggedInUser = userService.getUser(username);

		if (loggedInUser == null) {
			return "redirect:/";
		}

		// Service verifies post ownership before deletion
		boolean deleted = service.deletePost(id, username);

		if (deleted) {

			redirectAttributes.addFlashAttribute(
					"success",
					"Post deleted successfully.");

		} else {

			redirectAttributes.addFlashAttribute(
					"error",
					"Post not found or you are not allowed to delete it.");
		}

		// Redirect to the correct page
		if ("profile".equals(source)) {
			return "redirect:/openMyProfile";
		}

		return "redirect:/goHome";
	}
}
