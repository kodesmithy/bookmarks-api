package io.github.kodesmithy.bookmarks.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "bookmarks")
@Getter
// JPA needs a no-argument constructor to rebuild objects from database rows.
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Bookmark {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, length = 2048)
  private String url;

  @Column(nullable = false)
  private String title;

  @Column(nullable = false, updatable = false)
  private Instant createdAt;

  public Bookmark(String url, String title) {
    this.url = url;
    this.title = title;
    // The database keeps microseconds, so drop anything finer to read back the same value.
    this.createdAt = Instant.now().truncatedTo(ChronoUnit.MICROS);
  }
}
