package com.example.intel.cancerx;

public class Results {
    String results_id;
    String results;
    String date;

    public Results(){

    }

    public Results(String results_id, String results, String date) {
        this.results_id = results_id;
        this.results = results;
        this.date = date;
    }

    public String getResults_id() {
        return results_id;
    }

    public String getResults() {
        return results;
    }

    public String getDate() {
        return date;
    }
}
