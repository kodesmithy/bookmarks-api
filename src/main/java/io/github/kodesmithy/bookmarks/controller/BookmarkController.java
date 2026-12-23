package io.github.kodesmithy.bookmarks.controller;

import io.github.kodesmithy.bookmarks.dto.BookmarkResponse;
import io.github.kodesmithy.bookmarks.dto.CreateBookmarkRequest;
import io.github.kodesmithy.bookmarks.exception.BookmarkNotFoundException;
import io.github.kodesmithy.bookmarks.model.Bookmark;
import io.github.kodesmithy.bookmarks.service.BookmarkService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/bookmarks")
@RequiredArgsConstructor
public class BookmarkController {

  private final BookmarkService service;

  @PostMapping
  public ResponseEntity<BookmarkResponse> create(
      @Valid @RequestBody CreateBookmarkRequest request) {
    Bookmark bookmark = service.create(request.url(), request.title());
    URI location =
        ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").build(bookmark.getId());
    return ResponseEntity.created(location).body(BookmarkResponse.from(bookmark));
  }

  @GetMapping
  public List<BookmarkResponse> list() {
    return service.findAll().stream().map(BookmarkResponse::from).toList();
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable Long id) {
    if (!service.delete(id)) {
      throw new BookmarkNotFoundException(id);
    }
  }

  @GetMapping("/{id}")
  public BookmarkResponse get(@PathVariable Long id) {
    return service
        .findById(id)
        .map(BookmarkResponse::from)
        .orElseThrow(() -> new BookmarkNotFoundException(id));
  }
}
