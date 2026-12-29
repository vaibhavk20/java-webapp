package com.vfk.javawebapp.dto;

public record ChunkMatchResponse(Long documentId, String fileName, int position, double similarity, String content) {

}
