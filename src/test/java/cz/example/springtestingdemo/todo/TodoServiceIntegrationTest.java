package cz.example.springtestingdemo.todo;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class TodoServiceIntegrationTest {

    @Autowired
    private TodoService todoService;

    @Autowired
    private TodoRepository todoRepository;

    @Test
    void createAndMarkDone_ShouldWorkThroughServiceAndDatabase() {
        TodoRequest request = new TodoRequest();
        request.setTitle("Integration test item");

        Todo created = todoService.create(request);
        Todo done = todoService.markDone(created.getId());

        assertThat(done.isDone()).isTrue();
        assertThat(todoRepository.findById(created.getId())).isPresent();
        assertThat(todoRepository.findById(created.getId()).orElseThrow().isDone()).isTrue();
    }
}
