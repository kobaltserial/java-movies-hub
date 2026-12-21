
package ru.practicum.moviehub.http;

import org.junit.jupiter.api.Test;

import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.*;

class MovieByIdTest extends BaseMoviesApiTest {

    @Test
    void getMovieById_whenMovieExists_returnsMovie() throws Exception {
        store.add("Интерстеллар", 2014);

        HttpRequest request = request("/movies/1").GET().build();

        HttpResponse<String> response = send(request);

        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("Интерстеллар"));
    }

    @Test
    void getMovieById_whenMovieDoesNotExist_returns404() throws Exception {
        HttpRequest request = request("/movies/999").GET().build();

        HttpResponse<String> response = send(request);

        assertEquals(404, response.statusCode());
    }

    @Test
    void getMovieById_whenIdIsNotNumber_returns400() throws Exception {
        HttpRequest request = request("/movies/abc").GET().build();

        HttpResponse<String> response = send(request);

        assertEquals(400, response.statusCode());
    }
}
