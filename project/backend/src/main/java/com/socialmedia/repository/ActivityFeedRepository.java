package com.socialmedia.repository;

import com.socialmedia.model.ActivityFeed;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ActivityFeedRepository extends JpaRepository<ActivityFeed, Long> {

    List<ActivityFeed> findByUserIdOrderByCreatedAtDesc(Long userId);
}
