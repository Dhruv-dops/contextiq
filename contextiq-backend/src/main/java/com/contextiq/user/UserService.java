package com.contextiq.user;

import com.contextiq.user.dto.RegisterRequest;
import com.contextiq.user.dto.UserResponse;
import jakarta.transaction.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private final UserRepo userRepo;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepo userRepo, PasswordEncoder passwordEncoder) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();

        if (userRepo.existsByEmail(email)) {
            throw new EmailAlreadyExistException(email);
        }

        UserEntity user = new UserEntity();
        user.setFullName(request.fullName().trim());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(Role.CUSTOMER);   // public sign-up is ALWAYS customer
        user.setEnabled(true);

        return UserResponse.from(userRepo.save(user));
    }

    public UserResponse getByEmail(String email) {
        return userRepo.findByEmail(email)
                .map(UserResponse::from)
                .orElseThrow(() -> new IllegalStateException("User not found"));
    }
}
