package com.socialmedia.service;

import com.socialmedia.dto.UpdateProfileDTO;
import com.socialmedia.dto.UserDTO;
import com.socialmedia.exception.BadRequestException;
import com.socialmedia.exception.ResourceNotFoundException;
import com.socialmedia.model.User;
import com.socialmedia.repository.FollowRepository;
import com.socialmedia.repository.PostRepository;
import com.socialmedia.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FollowRepository followRepository;

    @Autowired
    private PostRepository postRepository;

    public UserDTO getCurrentUserProfile(String currentUserEmail) {
        User user = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return mapToDTO(user, user.getId());
    }

    public UserDTO getUserById(Long id, String currentUserEmail) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        Long currentUserId = resolveCurrentUserId(currentUserEmail);
        return mapToDTO(user, currentUserId);
    }

    public List<UserDTO> searchUsers(String query, String currentUserEmail) {
        Long currentUserId = resolveCurrentUserId(currentUserEmail);
        return userRepository.findByUsernameContainingIgnoreCase(query).stream()
                .map(u -> mapToDTO(u, currentUserId))
                .toList();
    }

    public UserDTO updateProfile(Long id, UpdateProfileDTO dto, String currentUserEmail) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        if (!user.getEmail().equals(currentUserEmail)) {
            throw new AccessDeniedException("You can only edit your own profile");
        }

        if (dto.getBio() != null) {
            user.setBio(dto.getBio());
        }
        if (dto.getProfilePicture() != null) {
            user.setProfilePicture(dto.getProfilePicture());
        }

        User saved = userRepository.save(user);
        return mapToDTO(saved, saved.getId());
    }

    public void deleteUser(Long id, String currentUserEmail) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        if (!user.getEmail().equals(currentUserEmail)) {
            throw new AccessDeniedException("You can only delete your own account");
        }

        userRepository.delete(user);
    }

    private Long resolveCurrentUserId(String currentUserEmail) {
        if (currentUserEmail == null) {
            return null;
        }
        return userRepository.findByEmail(currentUserEmail).map(User::getId).orElse(null);
    }

    public UserDTO mapToDTO(User user, Long currentUserId) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setBio(user.getBio());
        dto.setProfilePicture(user.getProfilePicture());
        dto.setFollowersCount(followRepository.countByFollowingId(user.getId()));
        dto.setFollowingCount(followRepository.countByFollowerId(user.getId()));
        dto.setPostsCount(postRepository.findByUserIdOrderByCreatedAtDesc(user.getId()).size());

        if (currentUserId != null && !currentUserId.equals(user.getId())) {
            dto.setFollowedByCurrentUser(followRepository.existsByFollowerIdAndFollowingId(currentUserId, user.getId()));
        }

        return dto;
    }

    public User getEntityByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}
