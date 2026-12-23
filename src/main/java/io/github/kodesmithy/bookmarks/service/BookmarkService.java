package io.github.kodesmithy.bookmarks.service;

import io.github.kodesmithy.bookmarks.model.Bookmark;
import io.github.kodesmithy.bookmarks.repository.BookmarkRepository;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BookmarkService {

  private final BookmarkRepository repository;

  public Bookmark create(String url, String title) {
    return repository.save(new Bookmark(url, title));
  }

  public List<Bookmark> findAll() {
    return repository.findAllByOrderByCreatedAtDescIdDesc();
  }

  /** Returns false if there is no bookmark with this id. */
  @Transactional
  public boolean delete(Long id) {
    Optional<Bookmark> bookmark = repository.findById(id);
    bookmark.ifPresent(repository::delete);
    return bookmark.isPresent();
  }

  public Optional<Bookmark> findById(Long id) {
    return repository.findById(id);
  }
}
