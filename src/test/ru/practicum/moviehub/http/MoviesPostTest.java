
package ru.practicum.moviehub.http;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Year;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Добавление фильма")
class MoviesPostTest extends BaseMoviesApiTest {

    private HttpResponse<String> post(String contentType, String body) throws Exception {
        HttpRequest request = request("/movies")
                .header("Content-Type", contentType)
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        return send(request);
    }

    @Test
    @DisplayName("Создать фильм и вернуть 201")
    void postMovie_whenValid_returns201AndCreatedMovie() throws Exception {
        HttpResponse<String> response = post(
                "application/json",
                mapperJson("Интерстеллар", 2014)
        );

        assertEquals(201, response.statusCode());
        assertTrue(response.body().contains("Интерстеллар"));
        assertTrue(response.body().contains("2014"));
        assertTrue(response.body().contains("\"id\":1"));
    }

    @Test
    @DisplayName("Вернуть 415 при неподдерживаемом Content-Type")
    void postMovie_whenContentTypeIsWrong_returns415() throws Exception {
        HttpResponse<String> response = post(
                "text/plain",
                "title=Интерстеллар"
        );

        assertEquals(415, response.statusCode());
    }

    @Test
    @DisplayName("Вернуть 400 при некорректном JSON")
    void postMovie_whenJsonIsInvalid_returns400() throws Exception {
        HttpResponse<String> response = post(
                "application/json",
                "{invalid json}"
        );

        assertEquals(400, response.statusCode());
    }

    @Test
    @DisplayName("Вернуть 422, если название фильма пустое")
    void postMovie_whenTitleIsEmpty_returns422() throws Exception {
        HttpResponse<String> response = post(
                "application/json",
                mapperJson("   ", 2014)
        );

        assertEquals(422, response.statusCode());
    }

    @Test
    @DisplayName("Вернуть 422, если название длиннее 100 символов")
    void postMovie_whenTitleIsTooLong_returns422() throws Exception {
        String title = "А".repeat(101);

        HttpResponse<String> response = post(
                "application/json",
                mapperJson(title, 2014)
        );

        assertEquals(422, response.statusCode());
    }

    @Test
    @DisplayName("Вернуть 422, если год выходит за допустимые границы")
    void postMovie_whenYearIsOutOfRange_returns422() throws Exception {
        HttpResponse<String> responseBefore1888 = post(
                "application/json",
                mapperJson("Фильм", 1887)
        );

        HttpResponse<String> responseAfterAllowedYear = post(
                "application/json",
                mapperJson("Фильм", Year.now().getValue() + 2)
        );

        assertEquals(422, responseBefore1888.statusCode());
        assertEquals(422, responseAfterAllowedYear.statusCode());
    }

    private String mapperJson(String title, int year) {
        return "{\"title\": \"" + title + "\", \"year\": " + year + "}";
    }
}
