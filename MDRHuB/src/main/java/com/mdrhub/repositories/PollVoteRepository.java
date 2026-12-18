package com.mdrhub.repositories;
import com.mdrhub.entities.*; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface PollVoteRepository extends JpaRepository<PollVote,Long>{
 Optional<PollVote> findByPollAndVoter(Poll p,User u); long countByPollAndOptionIndex(Poll p,int i);
}