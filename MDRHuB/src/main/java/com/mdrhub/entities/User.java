
package com.mdrhub.entities;

import java.util.Base64;
import java.util.List;

import jakarta.persistence.Basic;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.OneToMany;

@Entity
public class User {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String username;
	private String email;
	private String password;
	private String dob;
	private String gender;
	private String city;
	private String bio;
	private String college;
	private String linkedIn;
	private String gitHub;

	@OneToMany
	private List<Post> posts;

	// Profile photo
	@Lob
	@Basic(fetch = FetchType.LAZY)
	@Column(columnDefinition = "LONGBLOB")
	private byte[] profilePic;

	// Profile photo content type
	private String profilePicContentType;

	// Default constructor
	public User() {
		super();
	}

	// Parameterized constructor (keeps your existing signature)
	public User(Long id, String username, String email,
				String password, String dob, String gender,
				String city, String bio, String college,
				String linkedIn, String gitHub,
				List<Post> posts, byte[] profilePic) {

		super();

		this.id = id;
		this.username = username;
		this.email = email;
		this.password = password;
		this.dob = dob;
		this.gender = gender;
		this.city = city;
		this.bio = bio;
		this.college = college;
		this.linkedIn = linkedIn;
		this.gitHub = gitHub;
		this.posts = posts;
		this.profilePic = profilePic;
	}

	// Get Base64 image with correct content type
	public String getPhotoBase64() {

		if (profilePic == null || profilePic.length == 0) {
			return null;
		}

		String contentType = profilePicContentType;

		if (contentType == null ||
				!contentType.startsWith("image/")) {
			contentType = "image/jpeg";
		}

		return "data:" + contentType + ";base64,"
				+ Base64.getEncoder().encodeToString(profilePic);
	}

	// ID
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	// Username
	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	// Email
	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	// Password
	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	// Date of birth
	public String getDob() {
		return dob;
	}

	public void setDob(String dob) {
		this.dob = dob;
	}

	// Gender
	public String getGender() {
		return gender;
	}

	public void setGender(String gender) {
		this.gender = gender;
	}

	// City
	public String getCity() {
		return city;
	}

	public void setCity(String city) {
		this.city = city;
	}

	// Bio
	public String getBio() {
		return bio;
	}

	public void setBio(String bio) {
		this.bio = bio;
	}

	// College
	public String getCollege() {
		return college;
	}

	public void setCollege(String college) {
		this.college = college;
	}

	// LinkedIn
	public String getLinkedIn() {
		return linkedIn;
	}

	public void setLinkedIn(String linkedIn) {
		this.linkedIn = linkedIn;
	}

	// GitHub
	public String getGitHub() {
		return gitHub;
	}

	public void setGitHub(String gitHub) {
		this.gitHub = gitHub;
	}

	// Posts
	public List<Post> getPosts() {
		return posts;
	}

	public void setPosts(List<Post> posts) {
		this.posts = posts;
	}

	// Profile photo bytes
	public byte[] getProfilePic() {
		return profilePic;
	}

	public void setProfilePic(byte[] profilePic) {
		this.profilePic = profilePic;
	}

	// Profile photo content type
	public String getProfilePicContentType() {
		return profilePicContentType;
	}

	public void setProfilePicContentType(String profilePicContentType) {
		this.profilePicContentType = profilePicContentType;
	}

	@Override
	public String toString() {
		return "User [id=" + id
				+ ", username=" + username
				+ ", email=" + email
				+ ", dob=" + dob
				+ ", gender=" + gender
				+ ", city=" + city
				+ ", bio=" + bio
				+ ", college=" + college
				+ ", linkedIn=" + linkedIn
				+ ", gitHub=" + gitHub
				+ "]";
	}
}
