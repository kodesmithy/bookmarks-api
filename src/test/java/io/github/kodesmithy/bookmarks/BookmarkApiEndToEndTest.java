package io.github.kodesmithy.bookmarks;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.kodesmithy.bookmarks.dto.BookmarkResponse;
import io.github.kodesmithy.bookmarks.dto.CreateBookmarkRequest;
import java.net.URI;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.web.servlet.client.RestTestClient;

/** Starts the whole application and talks to it over real HTTP, with nothing mocked. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class BookmarkApiEndToEndTest {

  @LocalServerPort private int port;

  @Test
  void createsReadsListsAndDeletesABookmark() {
    RestTestClient client =
        RestTestClient.bindToServer().baseUrl("http://localhost:" + port).build();

    var created =
        client
            .post()
            .uri("/bookmarks")
            .body(new CreateBookmarkRequest("https://example.com", "Example"))
            .exchange()
            .expectStatus()
            .isCreated()
            .expectBody(BookmarkResponse.class)
            .returnResult();
    BookmarkResponse bookmark = created.getResponseBody();
    URI location = created.getResponseHeaders().getLocation();

    assertThat(location).hasPath("/bookmarks/" + bookmark.id());

    client
        .get()
        .uri(location)
        .exchange()
        .expectStatus()
        .isOk()
        .expectBody(BookmarkResponse.class)
        .isEqualTo(bookmark);

    client
        .get()
        .uri("/bookmarks")
        .exchange()
        .expectStatus()
        .isOk()
        .expectBody(BookmarkResponse[].class)
        .value(all -> assertThat(all).containsExactly(bookmark));

    client.delete().uri(location).exchange().expectStatus().isNoContent();

    client.get().uri(location).exchange().expectStatus().isNotFound();
  }
}
