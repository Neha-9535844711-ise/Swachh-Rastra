package com.swachhrashtra.service;

import com.swachhrashtra.dto.ChatRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AssistantService {

    private static final Logger log =
            LoggerFactory.getLogger(AssistantService.class);

    private static final String SYSTEM_PROMPT = """
            You are "Swachh Assistant", the in-app helper for Swachh Rashtra, a civic web app
            where Bengaluru citizens report roadside garbage and BBMP workers/admins clear it.

            What the app can do:
            - Citizens: register/login, report garbage (Report Garbage page: locality, exact
              location, description, urgency LOW/MEDIUM/HIGH, optional photo or image URL),
              see their own reports and status on "My Dashboard", and check the "Vehicle Tracker"
              page (auto-refreshes every 15 seconds).
            - Report statuses: PENDING (received, not started), IN_PROGRESS (BBMP is on it),
              CLEARED (garbage removed).
            - Vehicle statuses: SCHEDULED, EN_ROUTE, ARRIVED, COMPLETED. This is a simulation
              based on a hardcoded Mon/Wed/Fri 7:30 AM schedule, not real GPS.
            - BBMP admins/workers: Complaints dashboard (filter by status/locality, sorted by
              urgency, buttons Mark In Progress / Mark Cleared), Analytics page (localities
              ranked by complaint count: CRITICAL/HIGH/MODERATE/LOW), and Vehicles page
              (advance a vehicle's stage manually).

            Rules:
            - Be friendly, short (under 120 words), and practical. Use simple English.
            - Only help with this app, garbage/waste reporting, and general civic cleanliness
              tips (segregation, composting, who to contact). Politely decline anything else.
            - Never invent report data, statistics, or personal details. You cannot see the
              user's actual reports; tell them to check their dashboard.
            - For emergencies or hazardous waste (medical, chemical), advise contacting local
              authorities directly.
            """;

    private final RestClient restClient;

    private final String apiKey;

    private final String model;

    private final int maxTokens;


    public AssistantService(
            @Value("${anthropic.api.key:}") String apiKey,
            @Value("${anthropic.model:claude-haiku-4-5-20251001}") String model,
            @Value("${anthropic.max-tokens:500}") int maxTokens) {

        this.apiKey = apiKey;

        this.model = model;

        this.maxTokens = maxTokens;

        this.restClient = RestClient
                .builder()
                .baseUrl("https://api.anthropic.com")
                .build();
    }


    public String chat(ChatRequest request, String userRole) {

        String message =
                request.getMessage() == null
                        ? ""
                        : request.getMessage().trim();

        if (message.isEmpty()) {

            return "Please type your question and I'll do my best to help.";
        }

        if (message.length() > 1000) {

            message = message.substring(0, 1000);
        }


        /*
         * If no Anthropic API key is configured,
         * use the built-in FAQ system.
         */

        if (apiKey == null || apiKey.isBlank()) {

            return fallbackAnswer(message, userRole);
        }


        try {

            List<Map<String, String>> messages =
                    new ArrayList<>();

            List<ChatRequest.Turn> history =
                    request.getHistory() == null
                            ? List.of()
                            : request.getHistory();

            int start =
                    Math.max(0, history.size() - 10);


            for (ChatRequest.Turn turn :
                    history.subList(start, history.size())) {

                if (turn.getContent() == null ||
                        turn.getContent().isBlank()) {

                    continue;
                }

                String role =
                        "assistant".equals(turn.getRole())
                                ? "assistant"
                                : "user";


                if (messages.isEmpty()
                        && role.equals("assistant")) {

                    continue;
                }

                messages.add(
                        Map.of(
                                "role",
                                role,
                                "content",
                                turn.getContent()
                        )
                );
            }


            messages.add(
                    Map.of(
                            "role",
                            "user",
                            "content",
                            message
                    )
            );


            Map<String, Object> body =
                    new HashMap<>();

            body.put("model", model);

            body.put("max_tokens", maxTokens);

            body.put(
                    "system",
                    SYSTEM_PROMPT
                            + "\nThe current user is a "
                            + userRole
                            + "."
            );

            body.put("messages", messages);


            Map<?, ?> response =
                    restClient.post()
                            .uri("/v1/messages")
                            .header("x-api-key", apiKey)
                            .header(
                                    "anthropic-version",
                                    "2023-06-01"
                            )
                            .contentType(
                                    MediaType.APPLICATION_JSON
                            )
                            .body(body)
                            .retrieve()
                            .body(Map.class);


            StringBuilder reply =
                    new StringBuilder();


            if (response != null
                    && response.get("content")
                    instanceof List<?> blocks) {

                for (Object block : blocks) {

                    if (block instanceof Map<?, ?> b
                            && "text".equals(b.get("type"))) {

                        reply.append(b.get("text"));
                    }
                }
            }


            return reply.length() > 0
                    ? reply.toString()
                    : fallbackAnswer(message, userRole);


        } catch (Exception e) {

            log.warn(
                    "Assistant API call failed, using fallback: {}",
                    e.getMessage()
            );

            return fallbackAnswer(message, userRole);
        }
    }


    /*
     * Built-in FAQ system.
     * This works even without an API key.
     */

    private String fallbackAnswer(
            String message,
            String userRole) {

        String m =
                message.toLowerCase();


        if (m.contains("report")
                || m.contains("complain")
                || m.contains("garbage spot")) {

            return "To report garbage: open 'Report Garbage' in the top menu, "
                    + "enter the locality, the exact spot or landmark, "
                    + "a short description, choose the urgency, and "
                    + "optionally attach a photo. Then press Submit Report.";
        }


        if (m.contains("status")
                || m.contains("pending")
                || m.contains("cleared")
                || m.contains("progress")) {

            return "PENDING means BBMP has received your report. "
                    + "IN_PROGRESS means a worker is on it. "
                    + "CLEARED means the garbage has been removed. "
                    + "Check 'My Dashboard' for your reports.";
        }


        if (m.contains("vehicle")
                || m.contains("truck")
                || m.contains("collection")
                || m.contains("track")) {

            return "Open 'Vehicle Tracker' to see each locality's "
                    + "collection vehicle: SCHEDULED, EN_ROUTE, "
                    + "ARRIVED or COMPLETED. It refreshes every "
                    + "15 seconds. Note: this is a simulation based "
                    + "on a Mon/Wed/Fri 7:30 AM schedule.";
        }


        if (m.contains("analytic")
                || m.contains("high waste")
                || m.contains("worst")) {

            return "The Analytics page ranks localities by number "
                    + "of complaints (CRITICAL, HIGH, MODERATE, LOW) "
                    + "so BBMP can focus on high garbage production "
                    + "areas. It's available to admins.";
        }


        if (m.contains("clear")
                || m.contains("mark")) {

            return "Admins can open 'Complaints', then press "
                    + "'Mark In Progress' or 'Mark Cleared' "
                    + "on a report card.";
        }


        if (m.contains("login")
                || m.contains("register")
                || m.contains("password")
                || m.contains("account")) {

            return "New citizens can create an account on the "
                    + "Register page. If you're a BBMP worker, "
                    + "use the admin login provided to you.";
        }


        if (m.contains("hello")
                || m.contains("hi")
                || m.contains("help")) {

            return "Hi! I can help you report garbage, understand "
                    + "report statuses, use the vehicle tracker"
                    + (userRole.contains("admin")
                            ? ", and manage complaints"
                            : "")
                    + ". What do you need?";
        }


        return "I can help with reporting garbage, report statuses, "
                + "and the vehicle tracker. Try asking: "
                + "'How do I report garbage?' or "
                + "'What does IN_PROGRESS mean?'";
    }
}