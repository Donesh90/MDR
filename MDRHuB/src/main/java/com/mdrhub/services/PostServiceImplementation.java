
package com.mdrhub.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mdrhub.entities.Post;
import com.mdrhub.entities.User;
import com.mdrhub.repositories.PostRepository;

@Service
public class PostServiceImplementation implements PostService {

	@Autowired
	private PostRepository repo;

	@Override
	public void createPost(Post post) {
		repo.save(post);
	}

	@Override
	@Transactional(readOnly = true)
	public List<Post> getAllPosts() {
		return fetchAllPosts();
	}

	@Override
	@Transactional(readOnly = true)
	public List<Post> fetchAllPosts() {

		List<Post> posts = repo.findAllWithComments();

		for (Post post : posts) {

			if (post.getComments() != null) {
				post.getComments().size();
			}

			post.getPhotoBase64();

			User user = post.getUser();

			if (user != null) {
				user.getUsername();
				user.getPhotoBase64();
			}
		}

		return posts;
	}

	@Override
	@Transactional(readOnly = true)
	public Post getPost(Long id) {

		Post post = repo.findById(id).orElse(null);

		if (post != null) {

			if (post.getComments() != null) {
				post.getComments().size();
			}

			if (post.getUser() != null) {
				post.getUser().getUsername();
				post.getUser().getId();
			}
		}

		return post;
	}

	@Override
	public void updatePost(Post post) {
		repo.save(post);
	}

	// Only the post owner can delete their post
	@Override
	@Transactional
	public boolean deletePost(Long id, String username) {

		if (id == null || username == null || username.trim().isEmpty()) {
			return false;
		}

		Post post = repo.findById(id).orElse(null);

		if (post == null || post.getUser() == null) {
			return false;
		}

		User owner = post.getUser();

		// Verify logged-in username with post owner's username
		if (owner.getUsername() == null ||
				!owner.getUsername().equals(username)) {
			return false;
		}

		// Remove post from owner's post list
		if (owner.getPosts() != null) {
			owner.getPosts().removeIf(userPost ->
					userPost != null &&
							userPost.getId() != null &&
							userPost.getId().equals(id));
		}

		// Delete post from database
		repo.delete(post);

		return true;
	}
}
