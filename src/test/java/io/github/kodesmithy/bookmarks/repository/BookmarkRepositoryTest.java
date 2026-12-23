package io.github.kodesmithy.bookmarks.repository;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.kodesmithy.bookmarks.model.Bookmark;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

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
}
