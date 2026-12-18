package com.mdrhub.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mdrhub.entities.User;

public interface UserRepository 
		extends JpaRepository<User, Long>{

	User findByUsername(String username);

	User findByEmail(String email);

	java.util.List<User> findTop30ByUsernameContainingIgnoreCase(String username);

}
