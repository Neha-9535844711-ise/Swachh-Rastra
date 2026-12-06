package com.swachhrashtra.controller;

import com.swachhrashtra.dto.ChatRequest;
import com.swachhrashtra.service.AssistantService;

import org.springframework.http.ResponseEntity;

import org.springframework.security.core.Authentication;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/assistant")
public class AssistantApiController {

    private final AssistantService assistantService;


    public AssistantApiController(
            AssistantService assistantService) {

        this.assistantService = assistantService;
    }


    @PostMapping("/chat")
    public ResponseEntity<Map<String, String>> chat(
            @RequestBody ChatRequest request,
            Authentication authentication) {


        boolean isAdmin =
                authentication.getAuthorities()
                        .stream()
                        .anyMatch(
                                a -> a.getAuthority()
                                        .equals("ROLE_ADMIN")
                        );


        String role =
                isAdmin
                        ? "BBMP admin/worker"
                        : "citizen";


        return ResponseEntity.ok(
                Map.of(
                        "reply",
                        assistantService.chat(
                                request,
                                role
                        )
                )
        );
    }
}