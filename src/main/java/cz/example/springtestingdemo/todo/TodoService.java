package cz.example.springtestingdemo.todo;

import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class TodoService implements TodoServicePort {

    private final TodoRepository todoRepository;

    public TodoService(TodoRepository todoRepository) {
        this.todoRepository = todoRepository;
    }

    @Override
    public Todo create(TodoRequest request) {
        Todo todo = new Todo(request.getTitle(), false);
        return todoRepository.save(todo);
    }

    @Override
    public List<Todo> getAll() {
        return todoRepository.findAll();
    }

    @Override
    public Todo getById(Long id) {
        return todoRepository.findById(id)
                .orElseThrow(() -> new TodoNotFoundException(id));
    }

    @Override
    public Todo markDone(Long id) {
        Todo todo = getById(id);
        todo.setDone(true);
        return todoRepository.save(todo);
    }

    @Override
    public void delete(Long id) {
        Todo todo = getById(id);
        todoRepository.delete(todo);
    }
}
