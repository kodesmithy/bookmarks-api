package io.github.kodesmithy.bookmarks.repository;

import io.github.kodesmithy.bookmarks.model.Bookmark;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookmarkRepository extends JpaRepository<Bookmark, Long> {}
