package io.github.kodesmithy.bookmarks.repository;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.kodesmithy.bookmarks.model.Bookmark;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.util.ReflectionTestUtils;

@DataJpaTest
class BookmarkRepositoryTest {

  @Autowired private BookmarkRepository repository;

  @Autowired private EntityManager entityManager;

  @Test
  void savesAndReadsBackABookmark() {
    Bookmark saved = repository.save(new Bookmark("https://example.com", "Example"));
    // Send the insert and forget the cached object, so the next read comes from the database.
    entityManager.flush();
    entityManager.clear();

    Bookmark found = repository.findById(saved.getId()).orElseThrow();

    assertThat(found).isNotSameAs(saved);
    assertThat(found.getUrl()).isEqualTo("https://example.com");
    assertThat(found.getTitle()).isEqualTo("Example");
    assertThat(found.getCreatedAt()).isEqualTo(saved.getCreatedAt());
  }

  @Test
  void listsNewestFirst() {
    // Saved out of time order, so the test cannot pass just because of the insert order.
    save("https://example.com/middle", "2026-02-01T00:00:00Z");
    save("https://example.com/newest", "2026-03-01T00:00:00Z");
    save("https://example.com/oldest", "2026-01-01T00:00:00Z");

    assertThat(repository.findAllByOrderByCreatedAtDescIdDesc())
        .extracting(Bookmark::getUrl)
        .containsExactly(
            "https://example.com/newest",
            "https://example.com/middle",
            "https://example.com/oldest");
  }

  private void save(String url, String createdAt) {
    Bookmark bookmark = new Bookmark(url, "Example");
    ReflectionTestUtils.setField(bookmark, "createdAt", Instant.parse(createdAt));
    repository.save(bookmark);
  }
}
