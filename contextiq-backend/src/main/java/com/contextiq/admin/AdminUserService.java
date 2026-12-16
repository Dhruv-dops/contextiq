package com.contextiq.admin;

import com.contextiq.audit.AuditService;
import com.contextiq.common.PageResponse;
import com.contextiq.user.Role;
import com.contextiq.user.UserEntity;
import com.contextiq.user.UserRepo;
import com.contextiq.user.dto.AdminUserResponse;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AdminUserService {

    private final UserRepo userRepo;
    private final AuditService audit;

    public AdminUserService(UserRepo userRepo, AuditService audit) {
        this.userRepo = userRepo;
        this.audit = audit;
    }

    @Transactional(readOnly = true)
    public PageResponse<AdminUserResponse> list(String q, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0),
                Math.min(Math.max(size, 1), 50), Sort.by("id"));
        Page<UserEntity> result;
        if (q == null || q.isBlank()) {
            result = userRepo.findAll(pageable);
        } else {
            String text = q.trim();
            result = userRepo.findByEmailContainingIgnoreCaseOrFullNameContainingIgnoreCase(
                    text, text, pageable);
        }
        return PageResponse.from(result.map(AdminUserResponse::from));
    }

    @Transactional
    @CacheEvict(value = "dashboardStats", allEntries = true)
    public AdminUserResponse changeRole(String actorEmail, Long id, Role newRole) {
        UserEntity user = find(id);
        if (user.getEmail().equalsIgnoreCase(actorEmail)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "You cannot change your own role");
        }
        Role old = user.getRole();
        user.setRole(newRole);
        userRepo.save(user);
        audit.log(actorEmail, "ROLE_CHANGED", "USER", String.valueOf(id),
                user.getEmail() + ": " + old + " -> " + newRole);
        return AdminUserResponse.from(user);
    }

    @Transactional
    public AdminUserResponse setEnabled(String actorEmail, Long id, boolean enabled) {
        UserEntity user = find(id);
        if (user.getEmail().equalsIgnoreCase(actorEmail)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "You cannot disable your own account");
        }
        user.setEnabled(enabled);
        userRepo.save(user);
        audit.log(actorEmail, enabled ? "USER_ENABLED" : "USER_DISABLED", "USER",
                String.valueOf(id), user.getEmail());
        return AdminUserResponse.from(user);
    }

    private UserEntity find(Long id) {
        return userRepo.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }
}