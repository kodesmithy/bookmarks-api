package io.github.kodesmithy.bookmarks.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.ErrorResponseException;

/** Becomes a 404 problem details response. */
public class BookmarkNotFoundException extends ErrorResponseException {

  public BookmarkNotFoundException(Long id) {
    super(
        HttpStatus.NOT_FOUND,
        ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "No bookmark with id " + id),
        null);
  }
}
