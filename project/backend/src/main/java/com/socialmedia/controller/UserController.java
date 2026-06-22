package com.socialmedia.controller;

import com.socialmedia.dto.MessageResponse;
import com.socialmedia.dto.UpdateProfileDTO;
import com.socialmedia.dto.UserDTO;
import com.socialmedia.security.SecurityUtils;
import com.socialmedia.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    /** The logged-in user's own profile. */
    @GetMapping("/profile")
    public ResponseEntity<UserDTO> getProfile() {
        String email = SecurityUtils.getCurrentUserEmail();
        return ResponseEntity.ok(userService.getCurrentUserProfile(email));
    }

    @GetMapping("/search")
    public ResponseEntity<List<UserDTO>> searchUsers(@RequestParam String query) {
        String email = SecurityUtils.getCurrentUserEmail();
        return ResponseEntity.ok(userService.searchUsers(query, email));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserDTO> getUser(@PathVariable Long id) {
        String email = SecurityUtils.getCurrentUserEmail();
        return ResponseEntity.ok(userService.getUserById(id, email));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserDTO> updateUser(@PathVariable Long id, @Valid @RequestBody UpdateProfileDTO request) {
        String email = SecurityUtils.getCurrentUserEmail();
        return ResponseEntity.ok(userService.updateProfile(id, request, email));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<MessageResponse> deleteUser(@PathVariable Long id) {
        String email = SecurityUtils.getCurrentUserEmail();
        userService.deleteUser(id, email);
        return ResponseEntity.ok(new MessageResponse("User deleted successfully"));
    }
}
