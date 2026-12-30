package com.lymyni.shop.controller;

import com.lymyni.shop.dto.MeResponse;
import com.lymyni.shop.service.CurrentUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@Tag(name = "Auth", description = "Check a login and see who is logged in")
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final CurrentUserService currentUserService;

    public AuthController(CurrentUserService currentUserService) {
        this.currentUserService = currentUserService;
    }

    @Operation(summary = "Who am I?", description = "Returns the logged-in user's username, role and profile id. "
            + "React calls this to verify a login.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Logged in"),
            @ApiResponse(responseCode = "401", description = "Not logged in, or wrong username/password")
    })
    @GetMapping("/me")
    public MeResponse me(Principal principal) {
        return currentUserService.me(principal.getName());
    }
}
