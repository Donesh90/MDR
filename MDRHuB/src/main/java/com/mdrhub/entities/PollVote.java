package com.mdrhub.entities;
import jakarta.persistence.*; import java.time.LocalDateTime;
@Entity @Table(name="poll_votes",uniqueConstraints=@UniqueConstraint(columnNames={"poll_id","voter_id"}))
public class PollVote {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) private Poll poll;
 @ManyToOne(optional=false) private User voter;
 private int optionIndex;
 private LocalDateTime createdAt=LocalDateTime.now();
 public Long getId(){return id;} public Poll getPoll(){return poll;} public void setPoll(Poll p){poll=p;}
 public User getVoter(){return voter;} public void setVoter(User u){voter=u;}
 public int getOptionIndex(){return optionIndex;} public void setOptionIndex(int i){optionIndex=i;}
}
