package com.mdrhub.entities;
import jakarta.persistence.*; import java.time.LocalDateTime;
@Entity
public class Notification {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) private User recipient;
 @ManyToOne private User actor;
 @Column(length=500) private String message;
 private boolean readFlag=false;
 private LocalDateTime createdAt=LocalDateTime.now();
 public Long getId(){return id;} public User getRecipient(){return recipient;} public void setRecipient(User u){recipient=u;}
 public User getActor(){return actor;} public void setActor(User u){actor=u;}
 public String getMessage(){return message;} public void setMessage(String s){message=s;}
 public boolean isReadFlag(){return readFlag;} public void setReadFlag(boolean b){readFlag=b;}
 public LocalDateTime getCreatedAt(){return createdAt;}
}
