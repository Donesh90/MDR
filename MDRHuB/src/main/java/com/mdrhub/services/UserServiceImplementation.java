
package com.mdrhub.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mdrhub.entities.Post;
import com.mdrhub.entities.User;
import com.mdrhub.repositories.UserRepository;

@Service
public class UserServiceImplementation implements UserService {

	@Autowired
	UserRepository repo;

	@Override
	public void addUser(User user) {
		repo.save(user);
	}

	@Override
	public boolean userExists(String username, String email) {

		User user1 = repo.findByUsername(username);
		User user2 = repo.findByEmail(email);

		return user1 != null || user2 != null;
	}

	@Override
	public boolean validateUser(String username, String password) {

		User user = repo.findByUsername(username);

		return user != null && password.equals(user.getPassword());
	}

	@Override
	@Transactional(readOnly = true)
	public User getUser(String username) {

		User user = repo.findByUsername(username);

		if (user != null && user.getPosts() != null) {

			// Initialize user's posts
			user.getPosts().size();

			// Initialize each post's lazy-loaded data
			for (Post post : user.getPosts()) {

				if (post.getComments() != null) {
					post.getComments().size();
				}

				post.getPhotoBase64();

				if (post.getUser() != null) {
					post.getUser().getUsername();
					post.getUser().getPhotoBase64();
				}
			}

			user.getPhotoBase64();
		}

		return user;
	}

	@Override
	public void updateUser(User user) {
		repo.save(user);
	}
}
