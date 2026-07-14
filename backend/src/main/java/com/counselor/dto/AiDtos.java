package com.counselor.dto;

import lombok.Data;

import java.util.List;

public class AiDtos {
    @Data
    public static class ProfileReport {
        private Integer score;
        private String level;
        private List<String> highlights;
        private List<String> risks;
        private List<String> suggestions;
    }

    @Data
    public static class TextRequest {
        private String text;
        private String scene;
    }

    @Data
    public static class TextResult {
        private String original;
        private String polished;
        private List<String> reasons;
    }

    @Data
    public static class AssistantRequest {
        private String question;
    }

    @Data
    public static class AssistantAnswer {
        private String answer;
        private List<String> recommendedActions;
    }
}
