package com.justmaxiz.figmaproject;

public class Question {
    private String imageUrl;
    private String correctAnswer;


    public Question() {}

    public Question(String imageUrl, String correctAnswer) {
        this.imageUrl = imageUrl;
        this.correctAnswer = correctAnswer;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getCorrectAnswer() {
        return correctAnswer;
    }

    public void setCorrectAnswer(String correctAnswer) {
        this.correctAnswer = correctAnswer;
    }
}
