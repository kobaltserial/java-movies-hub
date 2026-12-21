package ru.practicum.moviehub.api;

public class NewMovieRequest {

    private String title;
    private int year;

    public NewMovieRequest() {
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }
}