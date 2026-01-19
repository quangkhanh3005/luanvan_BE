package com.example.luanvan.dto.request;

public class CreateReviewRequestDTO {
    private String comment;
    private Integer rating;

    public CreateReviewRequestDTO() {
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

}
