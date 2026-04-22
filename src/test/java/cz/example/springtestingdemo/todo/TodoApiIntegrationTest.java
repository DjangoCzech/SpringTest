package cz.example.springtestingdemo.todo;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class TodoApiIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void createThenGetById_ShouldReturnPersistedTodo() {
        String baseUrl = "http://localhost:" + port + "/api/todos";

        TodoRequest request = new TodoRequest();
        request.setTitle("API integration item");

        ResponseEntity<Todo> createResponse = restTemplate.postForEntity(baseUrl, request, Todo.class);

        assertThat(createResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(createResponse.getBody()).isNotNull();

        Long createdId = createResponse.getBody().getId();
        ResponseEntity<Todo> getResponse = restTemplate.getForEntity(baseUrl + "/" + createdId, Todo.class);

        assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(getResponse.getBody()).isNotNull();
        assertThat(getResponse.getBody().getTitle()).isEqualTo("API integration item");
        assertThat(getResponse.getBody().isDone()).isFalse();
    }

    @Test
    void markDoneEndpoint_ShouldChangeState() {
        String baseUrl = "http://localhost:" + port + "/api/todos";

        TodoRequest request = new TodoRequest();
        request.setTitle("Change state item");

        ResponseEntity<Todo> createResponse = restTemplate.postForEntity(baseUrl, request, Todo.class);
        Long id = createResponse.getBody().getId();

        ResponseEntity<Todo> markDoneResponse = restTemplate.exchange(
                baseUrl + "/" + id + "/done",
                HttpMethod.PUT,
                HttpEntity.EMPTY,
                Todo.class
        );

        assertThat(markDoneResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(markDoneResponse.getBody()).isNotNull();
        assertThat(markDoneResponse.getBody().isDone()).isTrue();
    }
}
