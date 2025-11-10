package com.moviereview.movieapi.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

// 'record'는 Java 17+에서 DTO를 만드는 매우 간결한 방식입니다.
// 괄호 안에 필드를 선언하면, getter와 생성자가 자동으로 만들어집니다.
public record MovieResultDto(
        @JsonProperty("id") Integer id,
        @JsonProperty("title") String title,
        @JsonProperty("original_title") String originalTitle,
        @JsonProperty("overview") String overview,

        // JSON의 "poster_path"를 Java의 posterUrl 변수에 매핑
        @JsonProperty("poster_path") String posterUrl,

        @JsonProperty("release_date") String releaseDate,
        @JsonProperty("vote_average") Double voteAverage,
        @JsonProperty("genre_ids") List<Integer> genreIds) {
    // 우리는 JSON의 모든 필드가 필요 없습니다.
    // 'adult', 'popularity' 등 React에서 안 쓸 필드는 그냥 생략하면 됩니다.
}