
package ru.practicum.moviehub.http;

import org.junit.jupiter.api.Test;

import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.*;

class MovieDeleteTest extends BaseMoviesApiTest {

    @Test
    void deleteMovie_whenMovieExists_returns204() throws Exception {
        store.add("Интерстеллар", 2014);

        HttpRequest request = request("/movies/1").DELETE().build();

        HttpResponse<String> response = send(request);

        assertEquals(204, response.statusCode());
        assertEquals("", response.body());
    }

    @Test
    void deleteMovie_whenMovieDoesNotExist_returns404() throws Exception {
        HttpRequest request = request("/movies/999").DELETE().build();

        HttpResponse<String> response = send(request);

        assertEquals(404, response.statusCode());
    }

    @Test
    void deleteMovie_whenIdIsNotNumber_returns400() throws Exception {
        HttpRequest request = request("/movies/abc").DELETE().build();

        HttpResponse<String> response = send(request);

        assertEquals(400, response.statusCode());
    }

    @Test
    void request_whenMethodIsNotSupported_returns405() throws Exception {
        HttpRequest request = request("/movies")
                .method("PATCH", HttpRequest.BodyPublishers.noBody())
                .build();

        HttpResponse<String> response = send(request);

        assertEquals(405, response.statusCode());
    }
}
