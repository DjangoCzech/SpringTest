package cz.example.springtestingdemo.todo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

@DataJpaTest
@ActiveProfiles("test")
class TodoRepositoryIntegrationTest {

    // @Autowired znamena, ze Spring do tohoto pole vlozi realnou instanci beanu.
    // Zde tedy nedostavate mock, ale skutecny TodoRepository napojeny na test databazi.
    // V integracnim testu je to zadouci, protoze overujete chovani JPA/repository vrstvy.
    @Autowired
    private TodoRepository todoRepository;

    @Test
    void findByDone_ShouldReturnOnlyMatchingRows() {
        // Arrange: pripravime testovaci data a ulozime je do test DB.
        todoRepository.save(new Todo("Todo A", false));
        todoRepository.save(new Todo("Todo B", true));
        todoRepository.save(new Todo("Todo C", true));

        // Act: zavolame metodu repository, kterou chceme otestovat.
        List<Todo> doneTodos = todoRepository.findByDone(true);

        // Assert: overime, ze vracene zaznamy odpovidaji filtru done=true.
        assertThat(doneTodos).hasSize(2);
        assertThat(doneTodos).allMatch(Todo::isDone);
    }

    @Test
    void findByDone_WithMockRepository_ShouldReturnPreparedListWithoutDatabaseWrite() {
        // Arrange: vytvorime Mockito mock repository (nejde o realny bean ze Spring kontextu).
        TodoRepository mockedRepository = mock(TodoRepository.class);

        Todo doneA = new Todo("Mock Todo A", true);
        doneA.setId(101L);
        Todo doneB = new Todo("Mock Todo B", true);
        doneB.setId(102L);

        // Arrange: predem definujeme, co ma mock vratit pri volani findByDone(true).
        when(mockedRepository.findByDone(true)).thenReturn(List.of(doneA, doneB));

        // Act: volame mock metodu. Nic se do DB neuklada, pouze se vrati predem pripravena data.
        List<Todo> doneTodos = mockedRepository.findByDone(true);

        // Assert: overime vysledek.
        assertThat(doneTodos).hasSize(2);
        assertThat(doneTodos).allMatch(Todo::isDone);
        assertThat(doneTodos).extracting(Todo::getId).containsExactly(101L, 102L);
    }
}
