
package ru.practicum.moviehub.http;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.sun.net.httpserver.HttpExchange;
import ru.practicum.moviehub.api.ErrorResponse;
import ru.practicum.moviehub.api.NewMovieRequest;
import ru.practicum.moviehub.model.Movie;
import ru.practicum.moviehub.store.MoviesStore;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;

public class MoviesHandler extends BaseHttpHandler {

    private final MoviesStore moviesStore;
    private final Gson gson = new Gson();

    public MoviesHandler(MoviesStore moviesStore) {
        this.moviesStore = moviesStore;
    }

    @Override
    public void handle(HttpExchange ex) throws IOException {
        String method = ex.getRequestMethod();
        String path = ex.getRequestURI().getPath();

        if (path.equals("/movies")) {

            if (method.equalsIgnoreCase("GET")) {
                String query = ex.getRequestURI().getQuery();
                List<Movie> movies;

                if (query == null) {
                    movies = moviesStore.getAll();
                } else if (query.startsWith("year=")) {
                    try {
                        int year = Integer.parseInt(query.substring(5));
                        movies = moviesStore.getByYear(year);
                    } catch (NumberFormatException e) {
                        sendError(ex, 400, "Некорректный год", List.of());
                        return;
                    }
                } else {
                    sendError(ex, 400, "Некорректный параметр запроса", List.of());
                    return;
                }

                sendJson(ex, 200, gson.toJson(movies));
                return;
            }

            if (method.equalsIgnoreCase("POST")) {
                String contentType = ex.getRequestHeaders().getFirst("Content-Type");

                if (contentType == null
                        || !contentType.split(";")[0].trim().equalsIgnoreCase("application/json")) {
                    sendError(ex, 415, "Поддерживается только JSON", List.of());
                    return;
                }

                NewMovieRequest request;

                try {
                    String body = new String(
                            ex.getRequestBody().readAllBytes(),
                            StandardCharsets.UTF_8
                    );

                    request = gson.fromJson(body, NewMovieRequest.class);

                } catch (JsonParseException e) {
                    sendError(ex, 400, "Некорректный JSON", List.of());
                    return;
                }

                if (request == null) {
                    sendError(ex, 400, "Некорректный JSON", List.of());
                    return;
                }

                List<String> errors = new ArrayList<>();

                if (request.getTitle() == null || request.getTitle().isBlank()) {
                    errors.add("Название фильма не должно быть пустым");
                } else if (request.getTitle().length() > 100) {
                    errors.add("Название фильма не должно превышать 100 символов");
                }

                int currentYear = Year.now().getValue();

                if (request.getYear() < 1888 || request.getYear() > currentYear + 1) {
                    errors.add("Год должен быть от 1888 до " + (currentYear + 1));
                }

                if (!errors.isEmpty()) {
                    sendError(ex, 422, "Ошибка валидации", errors);
                    return;
                }

                Movie movie = moviesStore.add(request.getTitle(), request.getYear());

                sendJson(ex, 201, gson.toJson(movie));
                return;
            }

            sendError(ex, 405, "Метод не поддерживается", List.of());
            return;
        }

        if (path.startsWith("/movies/")) {
            String idString = path.substring("/movies/".length());
            long id;

            try {
                id = Long.parseLong(idString);
            } catch (NumberFormatException e) {
                sendError(ex, 400, "Некорректный ID фильма", List.of());
                return;
            }

            if (method.equalsIgnoreCase("GET")) {
                Movie movie = moviesStore.getById(id);

                if (movie == null) {
                    sendError(ex, 404, "Фильм не найден", List.of());
                    return;
                }

                sendJson(ex, 200, gson.toJson(movie));
                return;
            }

            if (method.equalsIgnoreCase("DELETE")) {
                boolean deleted = moviesStore.delete(id);

                if (!deleted) {
                    sendError(ex, 404, "Фильм не найден", List.of());
                    return;
                }

                sendNoContent(ex);
                return;
            }

            sendError(ex, 405, "Метод не поддерживается", List.of());
            return;
        }

        sendError(ex, 404, "Ресурс не найден", List.of());
    }

    private void sendError(
            HttpExchange ex,
            int status,
            String error,
            List<String> details
    ) throws IOException {
        ErrorResponse response = new ErrorResponse(error, details);
        sendJson(ex, status, gson.toJson(response));
    }
}
