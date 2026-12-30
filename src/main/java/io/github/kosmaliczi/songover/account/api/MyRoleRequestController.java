package io.github.kosmaliczi.songover.account.api;

import io.github.kosmaliczi.songover.account.api.dto.RoleRequestRequest;
import io.github.kosmaliczi.songover.account.api.dto.RoleRequestResponse;
import io.github.kosmaliczi.songover.account.application.RoleRequestService;
import io.github.kosmaliczi.songover.common.security.CurrentUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/me/role-requests")
@RequiredArgsConstructor
public class MyRoleRequestController {

    private final RoleRequestService roleRequestService;

    @GetMapping
    public ResponseEntity<List<RoleRequestResponse>> getMyRoleRequests(CurrentUser currentUser) {
        return ResponseEntity.ok(roleRequestService.getOwnRequests(currentUser));
    }

    @PostMapping
    public ResponseEntity<RoleRequestResponse> submitRoleRequest(CurrentUser currentUser,
                                                                 @Valid @RequestBody RoleRequestRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(roleRequestService.submitRequest(currentUser, request));
    }
}
