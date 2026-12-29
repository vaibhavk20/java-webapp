package com.vfk.javawebapp.dto;

import java.util.List;

public record AnswerResponse(
        String answer,
        List<SourceCitation> sources
) {
}
