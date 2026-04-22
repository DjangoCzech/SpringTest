package cz.example.springtestingdemo.todo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TodoServiceTest {

    // @Mock vytvori Mockito mock repository (neni to realna DB vrstva).
    @Mock
    private TodoRepository todoRepository;

    // @InjectMocks vytvori testovanou sluzbu a vlozi do ni mocky z tohoto testu.
    @InjectMocks
    private TodoService todoService;

    @Test
    void create_ShouldPersistNewTodoWithDoneFalse() {
        // Arrange: pripravime vstupni DTO, ktere by bezne prislo z controlleru.
        TodoRequest request = new TodoRequest();
        request.setTitle("Write unit tests");

        // Arrange: pripravime navratovou hodnotu repository.save(...),
        // kterou ma mock vratit misto realneho volani databaze.
        Todo saved = new Todo("Write unit tests", false);
        saved.setId(1L);

        // Arrange: definujeme chovani mocku.
        // any(Todo.class) znamena, ze nezalezi na konkretni instanci Todo,
        // ktera bude do save() predana.
        when(todoRepository.save(org.mockito.ArgumentMatchers.any(Todo.class))).thenReturn(saved);

        // Act: provedeme jednu akci, kterou chceme otestovat.
        Todo result = todoService.create(request);

        // Assert: overime vysledek business logiky.
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getTitle()).isEqualTo("Write unit tests");
        assertThat(result.isDone()).isFalse();
    }

    @Test
    void getById_ShouldThrowWhenTodoDoesNotExist() {
        // Arrange: mock repository vrati prazdny Optional, tedy "zaznam neexistuje".
        // Hodnota 99L je jen ukazkove ID, u ktereho simulujeme, ze v DB neni.
        // Mohla by to byt i jina hodnota (napr. 1L nebo 123L), dulezite je Optional.empty().
        when(todoRepository.findById(99L)).thenReturn(Optional.empty());

        // Act + Assert: volani metody ocekava vyjimku,
        // proto se akce i overeni pisi v jednom bloku assertThatThrownBy.
        assertThatThrownBy(() -> todoService.getById(99L))
                .isInstanceOf(TodoNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void markDone_ShouldUpdateTodoState() {
        // Arrange: pripravime existujici Todo, ktere ma byt oznaceno jako hotove.
        Todo todo = new Todo("Test service", false);
        todo.setId(2L);

        // Arrange: simulujeme, ze findById vrati nalezeny zaznam.
        when(todoRepository.findById(2L)).thenReturn(Optional.of(todo));

        // Arrange: mock save() vrati stejnou instanci po "ulozeni".
        when(todoRepository.save(todo)).thenReturn(todo);

        // Act: provedeme zmenu stavu pres service vrstvu.
        Todo result = todoService.markDone(2L);

        // Assert: stav je zmenen a save() bylo volano.
        assertThat(result.isDone()).isTrue();
        verify(todoRepository).save(todo);
    }
}
