package com.mdrhub.entities;
import jakarta.persistence.*; import java.time.LocalDateTime; import java.util.*;
@Entity
public class Poll {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) private User user;
 @Column(nullable=false,length=500) private String question;
 @ElementCollection @CollectionTable(name="poll_options",joinColumns=@JoinColumn(name="poll_id")) @Column(name="option_text",nullable=false) private List<String> options=new ArrayList<>();
 private LocalDateTime createdAt=LocalDateTime.now();
 public Long getId(){return id;} public User getUser(){return user;} public void setUser(User u){user=u;}
 public String getQuestion(){return question;} public void setQuestion(String s){question=s;}
 public List<String> getOptions(){return options;} public void setOptions(List<String> o){options=o;}
 public LocalDateTime getCreatedAt(){return createdAt;}
}
