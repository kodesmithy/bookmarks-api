package io.github.kodesmithy.bookmarks.dto;

import io.github.kodesmithy.bookmarks.model.Bookmark;
import java.time.Instant;

/** The JSON the API returns, kept separate from the database entity. */
public record BookmarkResponse(Long id, String url, String title, Instant createdAt) {

  public static BookmarkResponse from(Bookmark bookmark) {
    return new BookmarkResponse(
        bookmark.getId(), bookmark.getUrl(), bookmark.getTitle(), bookmark.getCreatedAt());
  }
}
