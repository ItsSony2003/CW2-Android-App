package com.example.androidcw2;

public class Observation {
    int id;
    int hikeId;
    String date;
    String comment;

    public Observation(int id, int hikeId, String date, String comment) {
        this.id = id;
        this.hikeId = hikeId;
        this.date = date;
        this.comment = comment;
    }
}