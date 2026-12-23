package io.github.kosmaliczi.songover.account.api;

import io.github.kosmaliczi.songover.account.api.dto.AccountResponse;
import io.github.kosmaliczi.songover.account.application.AccountService;
import io.github.kosmaliczi.songover.common.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/me")
@RequiredArgsConstructor
public class MeController {

    private final AccountService accountService;

    @GetMapping
    public ResponseEntity<AccountResponse> getMe(CurrentUser currentUser) {
        return ResponseEntity.ok(accountService.getProfile(currentUser));
    }
}
