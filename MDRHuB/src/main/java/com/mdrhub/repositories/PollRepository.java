package com.mdrhub.repositories;
import com.mdrhub.entities.*; import org.springframework.data.jpa.repository.JpaRepository; import org.springframework.data.jpa.repository.Query; import java.util.*;
public interface PollRepository extends JpaRepository<Poll,Long>{
 @Query("select distinct p from Poll p left join fetch p.options join fetch p.user order by p.createdAt desc")
 List<Poll> findAllWithOptionsAndUser();
}
