
package com.mdrhub.controllers;

import java.util.List;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.transaction.annotation.Transactional;

import com.mdrhub.entities.Reel;
import com.mdrhub.entities.User;
import com.mdrhub.repositories.FollowRepository;
import com.mdrhub.repositories.ReelRepository;
import com.mdrhub.services.PostService;
import com.mdrhub.services.UserService;

import jakarta.servlet.http.HttpSession;

@Controller
public class NavigationController {

	@Autowired
	UserService service;

	@Autowired
	PostService postService;

	@Autowired
	FollowRepository followRepository;

	@Autowired
	ReelRepository reelRepository;


	// Open landing page
	@GetMapping("/")
	public String openIndex() {
		return "index";
	}


	// Open signup page
	@GetMapping("/openSignUp")
	public String openSignUp() {
		return "signUp";
	}


	// Open create post page
	@GetMapping("/openCreatePost")
	public String openCreatePost(HttpSession session) {

		if (session.getAttribute("username") == null) {
			return "redirect:/";
		}

		return "createPost";
	}


	// Open home page
	@GetMapping("/goHome")
	public String goHome(Model model, HttpSession session) {

		if (session.getAttribute("username") == null) {
			return "redirect:/";
		}

		model.addAttribute("posts", postService.fetchAllPosts());

		return "home";
	}


	// Open logged-in user's profile
	@GetMapping("/openMyProfile")
	@Transactional(readOnly = true)
	public String openMyProfile(Model model, HttpSession session) {

		String username = (String) session.getAttribute("username");

		if (username == null || username.isBlank()) {
			return "redirect:/";
		}

		User user = service.getUser(username);

		if (user == null) {
			session.invalidate();
			return "redirect:/";
		}

		// Load user's posts
		List<?> myPosts = user.getPosts() == null
				? List.of()
				: user.getPosts();

		// Load user's reels
		List<Reel> myReels = getUserReels(user);

		// Follower and following counts
		long followerCount =
				followRepository.countByFollowing(user);

		long followingCount =
				followRepository.countByFollower(user);

		model.addAttribute("user", user);
		model.addAttribute("myPosts", myPosts);
		model.addAttribute("myReels", myReels);

		model.addAttribute("followerCount", followerCount);
		model.addAttribute("followingCount", followingCount);

		return "myProfile";
	}


	// Open edit profile page
	@GetMapping("/openEditProfile")
	@Transactional(readOnly = true)
	public String openEditProfile(Model model, HttpSession session) {

		String username = (String) session.getAttribute("username");

		if (username == null || username.isBlank()) {
			return "redirect:/";
		}

		User user = service.getUser(username);

		if (user == null) {
			session.invalidate();
			return "redirect:/";
		}

		model.addAttribute("user", user);

		return "editProfile";
	}


	// Visit another user's profile
	@PostMapping("/visitProfile")
	@Transactional(readOnly = true)
	public String visitProfile(
			@RequestParam String profileName,
			Model model,
			HttpSession session) {

		if (session.getAttribute("username") == null) {
			return "redirect:/";
		}

		if (profileName == null || profileName.isBlank()) {
			return "redirect:/goHome";
		}

		User user = service.getUser(profileName);

		if (user == null) {
			return "redirect:/goHome";
		}

		// Load selected user's posts
		List<?> myPosts = user.getPosts() == null
				? List.of()
				: user.getPosts();

		// Load selected user's reels
		List<Reel> myReels = getUserReels(user);

		// Follower and following counts
		long followerCount =
				followRepository.countByFollowing(user);

		long followingCount =
				followRepository.countByFollower(user);

		model.addAttribute("user", user);
		model.addAttribute("myPosts", myPosts);
		model.addAttribute("myReels", myReels);

		model.addAttribute("followerCount", followerCount);
		model.addAttribute("followingCount", followingCount);

		return "showUserProfile";
	}


	// Get reels belonging to a particular user
	private List<Reel> getUserReels(User user) {

		return reelRepository.findTop100ByOrderByCreatedAtDesc()
				.stream()
				.filter(reel ->
						reel.getUser() != null
								&& Objects.equals(
								reel.getUser().getId(),
								user.getId()
						)
				)
				.toList();
	}


	// Logout
	@GetMapping("/logout")
	public String logout(HttpSession session) {

		session.invalidate();

		return "redirect:/";
	}
}
