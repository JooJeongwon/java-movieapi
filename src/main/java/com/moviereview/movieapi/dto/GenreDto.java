package com.moviereview.movieapi.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

// 영화 상세 정보의 'genres' 필드 안에 들어갈 객체
public record GenreDto(
        @JsonProperty("id") Integer id,
        @JsonProperty("name") String name) {
}