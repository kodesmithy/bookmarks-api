package io.github.kodesmithy.bookmarks.repository;

import io.github.kodesmithy.bookmarks.model.Bookmark;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookmarkRepository extends JpaRepository<Bookmark, Long> {

  // Spring Data builds the query from the method name. The id breaks ties between equal times.
  List<Bookmark> findAllByOrderByCreatedAtDescIdDesc();
}
