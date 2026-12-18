package com.mdrhub.entities;
import jakarta.persistence.*; import java.time.LocalDateTime;
@Entity
public class Story {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) private User user;
 @Lob @Column(columnDefinition="LONGBLOB") private byte[] media;
 private String contentType;
 private LocalDateTime createdAt=LocalDateTime.now();
 private LocalDateTime expiresAt=LocalDateTime.now().plusHours(24);
 public Long getId(){return id;} public User getUser(){return user;} public void setUser(User u){user=u;}
 public byte[] getMedia(){return media;} public void setMedia(byte[] b){media=b;}
 public String getContentType(){return contentType;} public void setContentType(String s){contentType=s;}
 public LocalDateTime getCreatedAt(){return createdAt;} public LocalDateTime getExpiresAt(){return expiresAt;}
 public String getMediaBase64(){return media==null?null:"data:"+contentType+";base64,"+java.util.Base64.getEncoder().encodeToString(media);}
}
