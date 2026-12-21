
package ru.practicum.moviehub.http;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Удаление фильма")
class MovieDeleteTest extends BaseMoviesApiTest {

    @Test
    @DisplayName("Удалить существующий фильм и вернуть 204")
    void deleteMovie_whenMovieExists_returns204() throws Exception {
        store.add("Интерстеллар", 2014);

        HttpRequest request = request("/movies/1").DELETE().build();

        HttpResponse<String> response = send(request);

        assertEquals(204, response.statusCode());
        assertEquals("", response.body());
    }

    @Test
    @DisplayName("Вернуть 404 при удалении несуществующего фильма")
    void deleteMovie_whenMovieDoesNotExist_returns404() throws Exception {
        HttpRequest request = request("/movies/999").DELETE().build();

        HttpResponse<String> response = send(request);

        assertEquals(404, response.statusCode());
    }

    @Test
    @DisplayName("Вернуть 400, если ID не является числом")
    void deleteMovie_whenIdIsNotNumber_returns400() throws Exception {
        HttpRequest request = request("/movies/abc").DELETE().build();

        HttpResponse<String> response = send(request);

        assertEquals(400, response.statusCode());
    }

    @Test
    @DisplayName("Вернуть 405 для неподдерживаемого метода")
    void request_whenMethodIsNotSupported_returns405() throws Exception {
        HttpRequest request = request("/movies")
                .method("PATCH", HttpRequest.BodyPublishers.noBody())
                .build();

        HttpResponse<String> response = send(request);

        assertEquals(405, response.statusCode());
    }
}
