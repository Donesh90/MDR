package com.mdrhub.entities;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity
@Table(name="user_follows", uniqueConstraints=@UniqueConstraint(columnNames={"follower_id","following_id"}))
public class Follow {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) private User follower;
 @ManyToOne(optional=false) private User following;
 private LocalDateTime createdAt=LocalDateTime.now();
 public Long getId(){return id;} public User getFollower(){return follower;} public void setFollower(User u){follower=u;}
 public User getFollowing(){return following;} public void setFollowing(User u){following=u;}
 public LocalDateTime getCreatedAt(){return createdAt;}
}
