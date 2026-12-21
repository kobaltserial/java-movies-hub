
package ru.practicum.moviehub.store;

import ru.practicum.moviehub.model.Movie;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class MoviesStore {

    private final HashMap<Long, Movie> movies = new HashMap<>();
    private long id = 1;

    public Movie add(String title, int year) {
        Movie movie = new Movie(id, title, year);
        movies.put(id, movie);
        id++;
        return movie;
    }

    public List<Movie> getAll() {
        return new ArrayList<>(movies.values());
    }

    public Movie getById(long id) {
        return movies.get(id);
    }

    public boolean delete(long id) {
        return movies.remove(id) != null;
    }

    public List<Movie> getByYear(int year) {
        List<Movie> result = new ArrayList<>();

        for (Movie movie : movies.values()) {
            if (movie.getYear() == year) {
                result.add(movie);
            }
        }

        return result;
    }

    public void clear() {
        movies.clear();
        id = 1;
    }
}
