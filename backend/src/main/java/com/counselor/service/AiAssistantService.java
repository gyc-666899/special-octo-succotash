package com.counselor.service;

import com.counselor.dto.AiDtos;

public interface AiAssistantService {
    AiDtos.ProfileReport profileReport(Long userId);

    AiDtos.TextResult polish(AiDtos.TextRequest request);

    AiDtos.AssistantAnswer answer(Long userId, AiDtos.AssistantRequest request);
}
