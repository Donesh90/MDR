package com.mdrhub.entities;
import jakarta.persistence.*; import java.time.LocalDateTime;
@Entity
public class ChatMessage {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) private User sender;
 @ManyToOne(optional=false) private User recipient;
 @Column(nullable=false,length=4000) private String content;
 private LocalDateTime sentAt=LocalDateTime.now();
 public Long getId(){return id;} public User getSender(){return sender;} public void setSender(User u){sender=u;}
 public User getRecipient(){return recipient;} public void setRecipient(User u){recipient=u;}
 public String getContent(){return content;} public void setContent(String s){content=s;}
 public LocalDateTime getSentAt(){return sentAt;}
}
