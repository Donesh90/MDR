
package com.mdrhub.entities;

import java.util.Base64;
import java.util.List;

import jakarta.persistence.*;

@Entity
public class Post {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String caption;

	private int likes;

	@ElementCollection
	private List<String> comments;

	@ManyToOne
	private User user;

	@Lob
	@Basic(fetch = FetchType.LAZY)
	@Column(columnDefinition = "LONGBLOB")
	private byte[] photo;

	private String photoContentType;

	// Default constructor
	public Post() {
		super();
	}

	// Parameterized constructor
	public Post(Long id, String caption, int likes,
				List<String> comments, User user, byte[] photo) {

		this.id = id;
		this.caption = caption;
		this.likes = likes;
		this.comments = comments;
		this.user = user;
		this.photo = photo;
	}

	// Convert image bytes into a complete Base64 image URL
	public String getPhotoBase64() {

		if (photo == null || photo.length == 0) {
			return null;
		}

		String contentType = photoContentType;

		if (contentType == null || !contentType.startsWith("image/")) {
			contentType = "image/jpeg";
		}

		return "data:" + contentType + ";base64,"
				+ Base64.getEncoder().encodeToString(photo);
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getCaption() {
		return caption;
	}

	public void setCaption(String caption) {
		this.caption = caption;
	}

	public int getLikes() {
		return likes;
	}

	public void setLikes(int likes) {
		this.likes = likes;
	}

	public List<String> getComments() {
		return comments;
	}

	public void setComments(List<String> comments) {
		this.comments = comments;
	}

	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
	}

	public byte[] getPhoto() {
		return photo;
	}

	public void setPhoto(byte[] photo) {
		this.photo = photo;
	}

	public String getPhotoContentType() {
		return photoContentType;
	}

	public void setPhotoContentType(String photoContentType) {
		this.photoContentType = photoContentType;
	}

	@Override
	public String toString() {

		return "Post [id=" + id
				+ ", caption=" + caption
				+ ", likes=" + likes
				+ ", comments=" + comments
				+ ", user=" + (user != null ? user.getUsername() : null)
				+ "]";
	}

}
