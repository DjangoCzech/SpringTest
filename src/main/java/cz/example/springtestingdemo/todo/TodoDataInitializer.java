package cz.example.springtestingdemo.todo;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true", matchIfMissing = true)
public class TodoDataInitializer implements CommandLineRunner {

    private final TodoRepository todoRepository;

    public TodoDataInitializer(TodoRepository todoRepository) {
        this.todoRepository = todoRepository;
    }

    @Override
    public void run(String... args) {
        if (todoRepository.count() > 0) {
            return;
        }

        todoRepository.save(new Todo("Prepare Spring Boot lecture", true));
        todoRepository.save(new Todo("Explain unit tests", false));
        todoRepository.save(new Todo("Show MockMvc example", false));
        todoRepository.save(new Todo("Run API integration tests", false));
    }
}
