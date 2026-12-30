package io.github.kosmaliczi.songover.account.api;

import io.github.kosmaliczi.songover.account.api.dto.RoleRequestResponse;
import io.github.kosmaliczi.songover.account.application.RoleRequestService;
import io.github.kosmaliczi.songover.account.domain.model.RoleRequestStatus;
import io.github.kosmaliczi.songover.common.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/role-requests")
@RequiredArgsConstructor
public class AdminRoleRequestController {

    private final RoleRequestService roleRequestService;

    @GetMapping
    public ResponseEntity<List<RoleRequestResponse>> getRoleRequests(
            @RequestParam(required = false) RoleRequestStatus status) {
        return ResponseEntity.ok(roleRequestService.getRequests(status));
    }

    @PostMapping("/{requestId}/approve")
    public ResponseEntity<RoleRequestResponse> approveRoleRequest(CurrentUser currentUser,
                                                                  @PathVariable UUID requestId) {
        return ResponseEntity.ok(roleRequestService.approveRequest(currentUser, requestId));
    }

    @PostMapping("/{requestId}/reject")
    public ResponseEntity<RoleRequestResponse> rejectRoleRequest(CurrentUser currentUser,
                                                                 @PathVariable UUID requestId) {
        return ResponseEntity.ok(roleRequestService.rejectRequest(currentUser, requestId));
    }
}
