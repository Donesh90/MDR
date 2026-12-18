
package com.mdrhub.entities;

import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
public class Reel {

 @Id
 @GeneratedValue(strategy = GenerationType.IDENTITY)
 private Long id;

 @ManyToOne(optional = false)
 private User user;

 @Column(length = 500)
 private String caption;

 @Column(length = 500)
 private String videoPath;

 private String contentType;

 // Music selected from library or uploaded by user
 @Column(length = 500)
 private String musicPath;

 private String musicContentType;

 // Filter and frame choices
 private String filterName;

 private String frameName;

 // Lyrics with timestamps, stored as text
 @Column(columnDefinition = "TEXT")
 private String lyricsData;

 private LocalDateTime createdAt = LocalDateTime.now();

 public Long getId() {
  return id;
 }

 public void setId(Long id) {
  this.id = id;
 }

 public User getUser() {
  return user;
 }

 public void setUser(User user) {
  this.user = user;
 }

 public String getCaption() {
  return caption;
 }

 public void setCaption(String caption) {
  this.caption = caption;
 }

 public String getVideoPath() {
  return videoPath;
 }

 public void setVideoPath(String videoPath) {
  this.videoPath = videoPath;
 }

 public String getContentType() {
  return contentType;
 }

 public void setContentType(String contentType) {
  this.contentType = contentType;
 }

 public String getMusicPath() {
  return musicPath;
 }

 public void setMusicPath(String musicPath) {
  this.musicPath = musicPath;
 }

 public String getMusicContentType() {
  return musicContentType;
 }

 public void setMusicContentType(String musicContentType) {
  this.musicContentType = musicContentType;
 }

 public String getFilterName() {
  return filterName;
 }

 public void setFilterName(String filterName) {
  this.filterName = filterName;
 }

 public String getFrameName() {
  return frameName;
 }

 public void setFrameName(String frameName) {
  this.frameName = frameName;
 }

 public String getLyricsData() {
  return lyricsData;
 }

 public void setLyricsData(String lyricsData) {
  this.lyricsData = lyricsData;
 }

 public LocalDateTime getCreatedAt() {
  return createdAt;
 }
}
