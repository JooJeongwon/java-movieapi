package com.moviereview.movieapi.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import com.moviereview.movieapi.dto.*; // DTO 전체 import
import jakarta.annotation.PostConstruct; // ⭐️ @PostConstruct
import java.util.List;
import java.util.Map; // ⭐️ Map
import java.util.concurrent.ConcurrentHashMap; // ⭐️ ConcurrentHashMap

@Service
public class MovieService {

    private final WebClient webClient;

    @Value("${tmdb.api.key}")
    private String apiKey;

    @Value("${tmdb.api.imagebaseurl}")
    private String imageBaseUrl;

    // ⭐️ 1. 장르 ID(Integer)와 이름(String)을 저장할 캐시(Map)
    private Map<Integer, String> genreMap = new ConcurrentHashMap<>();

    public MovieService(WebClient webClient) {
        this.webClient = webClient;
    }

    // ⭐️ 2. @PostConstruct: MovieService가 생성된 직후(앱 시작 시) 딱 한 번 실행
    @PostConstruct
    public void loadGenres() {
        webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/genre/movie/list")
                        .queryParam("api_key", apiKey)
                        .queryParam("language", "ko-KR")
                        .build())
                .retrieve()
                .bodyToMono(GenreListResponseDto.class) // 1단계에서 만든 DTO 사용
                .map(GenreListResponseDto::genres) // DTO에서 장르 리스트만 추출
                .subscribe(genres -> // ⭐️ 비동기 응답이 오면
                genres.forEach(genre -> genreMap.put(genre.id(), genre.name())) // Map에 저장
                );

        System.out.println("장르 맵 로딩 시작...");
    }

    // ⭐️ 3. searchMovies 메소드 수정
    // ⭐️ 반환 타입을 'ClientMovieSearchResponseDto'로 변경
    public Mono<ClientMovieSearchResponseDto> searchMovies(String query) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/search/movie")
                        .queryParam("api_key", apiKey)
                        .queryParam("query", query)
                        .queryParam("language", "ko-KR")
                        .build())
                .retrieve()
                // ⭐️ 3-1. TMDB에서 받는 것은 여전히 'MovieSearchResponseDto' (ID 포함)
                .bodyToMono(MovieSearchResponseDto.class)
                // ⭐️ 3-2. .map()을 사용해 응답 DTO를 'ClientMovieSearchResponseDto'로 변환
                .map(responseDto -> {

                    // 3-3. 영화 목록(results)을 가져와 stream으로 변환
                    List<ClientMovieResultDto> transformedResults = responseDto.results().stream()
                            .map(movie -> {
                                // ⭐️ 3-4. 장르 ID 리스트를 장르 '이름' 리스트로 변환
                                List<String> genreNames = movie.genreIds().stream()
                                        // ⭐️ genreMap에서 ID로 이름을 찾고, 없으면 "Unknown"
                                        .map(id -> genreMap.getOrDefault(id, "Unknown"))
                                        .toList();

                                // ⭐️ 3-5. 'ClientMovieResultDto' (이름 포함) 생성
                                return new ClientMovieResultDto(
                                        movie.id(),
                                        movie.title(),
                                        movie.originalTitle(),
                                        movie.overview(),
                                        // ⭐️ 2단계에서 구현한 URL 변환
                                        movie.posterUrl() == null ? null : imageBaseUrl + movie.posterUrl(),
                                        movie.releaseDate(),
                                        movie.voteAverage(),
                                        genreNames // ⭐️ 변환된 이름 리스트
                                );
                            })
                            .toList();

                    // ⭐️ 3-6. 가공된 list를 포함하는 'ClientMovieSearchResponseDto'를 반환
                    return new ClientMovieSearchResponseDto(
                            responseDto.page(),
                            transformedResults,
                            responseDto.totalPages(),
                            responseDto.totalResults());
                });
    }

    // ⭐️ 3. getMovieDetail 메소드 수정
    public Mono<MovieDetailDto> getMovieDetail(String movieId) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/movie/" + movieId)
                        .queryParam("api_key", apiKey)
                        .queryParam("language", "ko-KR")
                        .build())
                .retrieve()
                .bodyToMono(MovieDetailDto.class)
                // ⭐️ 3-1. .map()을 사용해 응답 DTO를 가공합니다.
                .map(movie -> new MovieDetailDto( // 3-2. 새 MovieDetailDto 레코드를 생성
                        movie.id(),
                        movie.title(),
                        movie.overview(),
                        // ⭐️ 3-3. 포스터 URL이 null인지 확인하고, null이 아니면 imageBaseUrl을 붙임
                        movie.posterUrl() == null ? null : imageBaseUrl + movie.posterUrl(),
                        movie.releaseDate(),
                        movie.voteAverage(),
                        movie.genres(),
                        movie.runtime()));
    }
}