
package ru.practicum.moviehub.http;

import org.junit.jupiter.api.Test;

import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.*;

class MoviesPostTest extends BaseMoviesApiTest {

    private HttpResponse<String> post(String contentType, String body) throws Exception {
        HttpRequest request = request("/movies")
                .header("Content-Type", contentType)
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        return send(request);
    }

    @Test
    void postMovie_whenValid_returns201AndCreatedMovie() throws Exception {
        HttpResponse<String> response = post(
                "application/json",
                """
                {
                    "title": "Интерстеллар",
                    "year": 2014
                }
                """
        );

        assertEquals(201, response.statusCode());
        assertTrue(response.body().contains("Интерстеллар"));
        assertTrue(response.body().contains("2014"));
        assertTrue(response.body().contains("\"id\":1"));
    }

    @Test
    void postMovie_whenContentTypeIsWrong_returns415() throws Exception {
        HttpResponse<String> response = post(
                "text/plain",
                "title=Интерстеллар"
        );

        assertEquals(415, response.statusCode());
    }

    @Test
    void postMovie_whenJsonIsInvalid_returns400() throws Exception {
        HttpResponse<String> response = post(
                "application/json",
                "{invalid json}"
        );

        assertEquals(400, response.statusCode());
    }

    @Test
    void postMovie_whenTitleIsEmpty_returns422() throws Exception {
        HttpResponse<String> response = post(
                "application/json",
                """
                {
                    "title": "   ",
                    "year": 2014
                }
                """
        );

        assertEquals(422, response.statusCode());
    }

    @Test
    void postMovie_whenTitleIsTooLong_returns422() throws Exception {
        String title = "А".repeat(101);

        HttpResponse<String> response = post(
                "application/json",
                mapperJson(title, 2014)
        );

        assertEquals(422, response.statusCode());
    }

    @Test
    void postMovie_whenYearIsOutOfRange_returns422() throws Exception {
        HttpResponse<String> responseBefore1888 = post(
                "application/json",
                mapperJson("Фильм", 1887)
        );

        HttpResponse<String> responseAfterAllowedYear = post(
                "application/json",
                mapperJson("Фильм", java.time.Year.now().getValue() + 2)
        );

        assertEquals(422, responseBefore1888.statusCode());
        assertEquals(422, responseAfterAllowedYear.statusCode());
    }

    private String mapperJson(String title, int year) {
        return """
                {
                    "title": "%s",
                    "year": %d
                }
                """.formatted(title, year);
    }
}
