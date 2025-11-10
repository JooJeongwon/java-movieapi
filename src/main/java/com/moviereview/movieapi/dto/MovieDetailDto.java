package com.moviereview.movieapi.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record MovieDetailDto(
        @JsonProperty("id") Integer id,
        @JsonProperty("title") String title,
        @JsonProperty("overview") String overview,

        @JsonProperty("poster_path") String posterUrl,
        @JsonProperty("release_date") String releaseDate,
        @JsonProperty("vote_average") Double voteAverage,

        // ⭐️ 핵심: 검색 DTO의 List<Integer> genreIds 대신
        // ⭐️ 위에서 만든 GenreDto의 리스트가 들어옵니다.
        @JsonProperty("genres") List<GenreDto> genres,

        @JsonProperty("runtime") Integer runtime // 상영 시간 등 추가 정보
) {
    // TMDB 상세 API는 더 많은 정보를 주지만 (예: homepage, status)
    // 지금 당장 필요한 필드만 DTO에 선언했습니다.
}