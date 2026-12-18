
package com.mdrhub.services;

import java.util.List;

import com.mdrhub.entities.Post;

public interface PostService {

	void createPost(Post post);

	List<Post> getAllPosts();

	List<Post> fetchAllPosts();

	Post getPost(Long id);

	void updatePost(Post post);

	boolean deletePost(Long id, String username);
}
