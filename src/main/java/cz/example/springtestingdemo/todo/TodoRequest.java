package cz.example.springtestingdemo.todo;

import jakarta.validation.constraints.NotBlank;

public class TodoRequest {

    @NotBlank(message = "Title must not be blank")
    private String title;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }
}
