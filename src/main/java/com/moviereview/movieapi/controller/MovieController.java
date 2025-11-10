package com.moviereview.movieapi.controller;

import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;
import com.moviereview.movieapi.service.MovieService;

// ⭐️ 'ClientMovieSearchResponseDto'를 import
import com.moviereview.movieapi.dto.ClientMovieSearchResponseDto;
import com.moviereview.movieapi.dto.MovieDetailDto;
// (MovieSearchResponseDto는 이제 Controller에서 필요 없음)

@RestController
@RequestMapping("/movies")
public class MovieController {

    private final MovieService movieService;

    public MovieController(MovieService movieService) {
        this.movieService = movieService;
    }

    // ⭐️ 반환 타입을 'ClientMovieSearchResponseDto'로 변경
    @GetMapping("/search")
    public Mono<ClientMovieSearchResponseDto> searchMovies(@RequestParam("query") String query) {
        return movieService.searchMovies(query);
    }

    // 영화 상세 정보 API
    // ⭐️ 2. 반환 타입을 Mono<String>에서 Mono<MovieDetailDto>로 변경
    @GetMapping("/{movieId}")
    public Mono<MovieDetailDto> getMovieDetail(@PathVariable("movieId") String movieId) {
        return movieService.getMovieDetail(movieId);
    }
}