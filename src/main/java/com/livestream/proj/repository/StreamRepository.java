package com.livestream.proj.repository;

import com.livestream.proj.model.Stream;
import com.livestream.proj.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface StreamRepository extends JpaRepository<Stream,Long> {

    List<Stream> findByActiveIsTrue();
    List<Stream> findByActiveIsFalse();

    boolean existsByStreamId(String streamId);


    Stream findByStreamId(String streamKey);

    List<Stream> findByUser(User user);

    @Query("SELECT s FROM Stream s WHERE FUNCTION('DATE_FORMAT', s.startTime, '%Y-%m-%d %H:%i') = FUNCTION('DATE_FORMAT', CURRENT_TIMESTAMP, '%Y-%m-%d %H:%i') AND s.isScheduled = true")
    List<Stream> findStreamsScheduledForCurrentTime();
}
