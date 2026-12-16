package com.contextiq.admin;

import com.contextiq.common.PageResponse;
import com.contextiq.user.dto.AdminUserResponse;
import com.contextiq.user.dto.ChangeRoleRequest;
import com.contextiq.user.dto.SetEnabledRequest;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

    private final AdminUserService service;

    public AdminUserController(AdminUserService service) {
        this.service = service;
    }

    @GetMapping
    public PageResponse<AdminUserResponse> list(@RequestParam(required = false) String q,
                                                @RequestParam(defaultValue = "0") int page,
                                                @RequestParam(defaultValue = "10") int size) {
        return service.list(q, page, size);
    }

    @PatchMapping("/{id}/role")
    public AdminUserResponse changeRole(@PathVariable Long id,
                                        @Valid @RequestBody ChangeRoleRequest request,
                                        Authentication authentication) {
        return service.changeRole(authentication.getName(), id, request.role());
    }

    @PatchMapping("/{id}/enabled")
    public AdminUserResponse setEnabled(@PathVariable Long id,
                                        @Valid @RequestBody SetEnabledRequest request,
                                        Authentication authentication) {
        return service.setEnabled(authentication.getName(), id, request.enabled());
    }
}