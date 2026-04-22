package cz.example.springtestingdemo.todo;

import java.util.List;

public interface TodoServicePort {

    Todo create(TodoRequest request);

    List<Todo> getAll();

    Todo getById(Long id);

    Todo markDone(Long id);

    void delete(Long id);
}
