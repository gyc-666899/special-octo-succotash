package com.counselor.controller;

import com.counselor.dto.AiDtos;
import com.counselor.dto.Result;
import com.counselor.service.AiAssistantService;
import com.counselor.util.LoginUser;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ai")
public class AiController {
    private final AiAssistantService aiAssistantService;

    public AiController(AiAssistantService aiAssistantService) {
        this.aiAssistantService = aiAssistantService;
    }

    @GetMapping("/profile-report")
    public Result<AiDtos.ProfileReport> profileReport() {
        return Result.ok(aiAssistantService.profileReport(LoginUser.id()));
    }

    @PostMapping("/polish")
    public Result<AiDtos.TextResult> polish(@RequestBody AiDtos.TextRequest request) {
        return Result.ok(aiAssistantService.polish(request));
    }

    @PostMapping("/assistant")
    public Result<AiDtos.AssistantAnswer> assistant(@RequestBody AiDtos.AssistantRequest request) {
        return Result.ok(aiAssistantService.answer(LoginUser.id(), request));
    }
}
