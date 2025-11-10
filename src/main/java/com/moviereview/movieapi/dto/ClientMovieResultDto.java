package com.moviereview.movieapi.dto;

import java.util.List;

// ⭐️ 클라이언트(React)에게 '반환'할 DTO
public record ClientMovieResultDto(
        Integer id,
        String title,
        String originalTitle,
        String overview,
        String posterUrl, // 이미 2단계에서 posterUrl로 변경해 둠
        String releaseDate,
        Double voteAverage,

        // ⭐️ 유일한 차이점: ID 리스트가 아닌 '이름' 리스트
        List<String> genres) {
}