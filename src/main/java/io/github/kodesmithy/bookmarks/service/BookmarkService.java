package io.github.kodesmithy.bookmarks.service;

import io.github.kodesmithy.bookmarks.model.Bookmark;
import io.github.kodesmithy.bookmarks.repository.BookmarkRepository;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BookmarkService {

  private final BookmarkRepository repository;

  public Bookmark create(String url, String title) {
    return repository.save(new Bookmark(url, title));
  }

  public Optional<Bookmark> findById(Long id) {
    return repository.findById(id);
  }
}
