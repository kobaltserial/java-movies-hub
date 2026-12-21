
package ru.practicum.moviehub.http;

import org.junit.jupiter.api.Test;

import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.*;

class MoviesGetTest extends BaseMoviesApiTest {

    @Test
    void getMovies_whenEmpty_returnsEmptyArray() throws Exception {
        HttpRequest request = request("/movies").GET().build();

        HttpResponse<String> response = send(request);

        assertEquals(200, response.statusCode());
        assertEquals("[]", response.body());
        assertEquals(
                "application/json; charset=UTF-8",
                response.headers().firstValue("Content-Type").orElse("")
        );
    }

    @Test
    void getMovies_returnsAllMovies() throws Exception {
        store.add("Интерстеллар", 2014);
        store.add("Начало", 2010);

        HttpRequest request = request("/movies").GET().build();

        HttpResponse<String> response = send(request);

        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("Интерстеллар"));
        assertTrue(response.body().contains("Начало"));
    }

    @Test
    void getMoviesByYear_returnsMatchingMovies() throws Exception {
        store.add("Интерстеллар", 2014);
        store.add("Начало", 2010);

        HttpRequest request = request("/movies?year=2014").GET().build();

        HttpResponse<String> response = send(request);

        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("Интерстеллар"));
        assertFalse(response.body().contains("Начало"));
    }

    @Test
    void getMoviesByYear_whenYearIsNotNumber_returns400() throws Exception {
        HttpRequest request = request("/movies?year=abc").GET().build();

        HttpResponse<String> response = send(request);

        assertEquals(400, response.statusCode());
    }
}
