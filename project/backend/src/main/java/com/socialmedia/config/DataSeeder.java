package com.socialmedia.config;

import com.socialmedia.model.*;
import com.socialmedia.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Seeds a handful of demo users, posts, follows, likes and comments the first
 * time the app starts against an empty database. This makes it possible to
 * log in and see a populated feed immediately, without needing Postman.
 *
 * Demo accounts (password for all of them is "password123"):
 *   alice@example.com
 *   bob@example.com
 *   carol@example.com
 */
@Component
public class DataSeeder implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private FollowRepository followRepository;

    @Autowired
    private LikeRepository likeRepository;

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private ActivityFeedRepository activityFeedRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return; // Already seeded (or real data exists) - don't touch it.
        }

        String demoPassword = passwordEncoder.encode("password123");

        User alice = userRepository.save(new User("alice", "alice@example.com", demoPassword));
        alice.setBio("Coffee, code, and weekend hikes.");
        User bob = userRepository.save(new User("bob", "bob@example.com", demoPassword));
        bob.setBio("Building things with Spring Boot and React.");
        User carol = userRepository.save(new User("carol", "carol@example.com", demoPassword));
        carol.setBio("Photographer. Always exploring.");
        userRepository.saveAll(java.util.List.of(alice, bob, carol));

        Post p1 = postRepository.save(new Post("Just shipped the JWT auth flow for our social app! 🎉", null, alice));
        Post p2 = postRepository.save(new Post("Morning hike turned into an accidental 10-miler.", null, alice));
        Post p3 = postRepository.save(new Post("Spring Security + JWT finally clicked for me today.", null, bob));
        Post p4 = postRepository.save(new Post("New camera, who dis. First shots looking great.", null, carol));

        followRepository.save(new Follow(bob, alice));
        followRepository.save(new Follow(carol, alice));
        followRepository.save(new Follow(alice, bob));
        followRepository.save(new Follow(alice, carol));

        likeRepository.save(new Like(bob, p1));
        likeRepository.save(new Like(carol, p1));
        likeRepository.save(new Like(alice, p3));

        commentRepository.save(new Comment("Nice work! Clean implementation.", bob, p1));
        commentRepository.save(new Comment("Welcome to the JWT club 🙌", alice, p3));

        activityFeedRepository.save(new ActivityFeed("LIKE", "bob liked your post", alice));
        activityFeedRepository.save(new ActivityFeed("LIKE", "carol liked your post", alice));
        activityFeedRepository.save(new ActivityFeed("COMMENT", "bob commented on your post", alice));
        activityFeedRepository.save(new ActivityFeed("FOLLOW", "alice started following you", bob));
        activityFeedRepository.save(new ActivityFeed("FOLLOW", "alice started following you", carol));
        activityFeedRepository.save(new ActivityFeed("COMMENT", "alice commented on your post", bob));

        System.out.println("============================================================");
        System.out.println(" Demo data seeded. Try logging in with:");
        System.out.println("   email: alice@example.com   password: password123");
        System.out.println("   email: bob@example.com     password: password123");
        System.out.println("   email: carol@example.com   password: password123");
        System.out.println("============================================================");
    }
}
