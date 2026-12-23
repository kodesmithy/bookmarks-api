package io.github.kodesmithy.bookmarks.controller;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import io.github.kodesmithy.bookmarks.model.Bookmark;
import io.github.kodesmithy.bookmarks.service.BookmarkService;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(BookmarkController.class)
class BookmarkControllerTest {

  @Autowired private MockMvc mockMvc;

  @MockitoBean private BookmarkService service;

  @Test
  void createReturns201WithLocationAndBody() throws Exception {
    when(service.create("https://example.com", "Example")).thenReturn(bookmark(42L));

    mockMvc
        .perform(
            post("/bookmarks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {"url": "https://example.com", "title": "Example"}
                    """))
        .andExpect(status().isCreated())
        .andExpect(header().string("Location", "http://localhost/bookmarks/42"))
        .andExpect(jsonPath("$.id").value(42))
        .andExpect(jsonPath("$.title").value("Example"));
  }

  @Test
  void getReturnsTheBookmark() throws Exception {
    Bookmark bookmark = bookmark(42L);
    when(service.findById(42L)).thenReturn(Optional.of(bookmark));

    mockMvc
        .perform(get("/bookmarks/42"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.url").value("https://example.com"))
        .andExpect(jsonPath("$.createdAt").value(bookmark.getCreatedAt().toString()));
  }

  @Test
  void getReturns404ForAnUnknownId() throws Exception {
    when(service.findById(99L)).thenReturn(Optional.empty());

    mockMvc
        .perform(get("/bookmarks/99"))
        .andExpect(status().isNotFound())
        .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
        .andExpect(jsonPath("$.detail").value("No bookmark with id 99"));
  }

  @Test
  void listReturnsTheBookmarksInTheOrderGiven() throws Exception {
    List<Bookmark> bookmarks = List.of(bookmark(2L), bookmark(1L));
    when(service.findAll()).thenReturn(bookmarks);

    mockMvc
        .perform(get("/bookmarks"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(2))
        .andExpect(jsonPath("$[0].id").value(2))
        .andExpect(jsonPath("$[1].id").value(1));
  }

  @Test
  void deleteReturns204() throws Exception {
    when(service.delete(42L)).thenReturn(true);

    mockMvc.perform(delete("/bookmarks/42")).andExpect(status().isNoContent());
  }

  @Test
  void deleteReturns404ForAnUnknownId() throws Exception {
    when(service.delete(99L)).thenReturn(false);

    mockMvc
        .perform(delete("/bookmarks/99"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.detail").value("No bookmark with id 99"));
  }

  @ParameterizedTest
  @ValueSource(
      strings = {"example.com", "ftp://example.com", "http://", "https://exa mple.com", "  "})
  void createRejectsABadUrl(String url) throws Exception {
    expectInvalidField("url", "{\"url\": \"%s\", \"title\": \"Example\"}".formatted(url));
  }

  @Test
  void createRejectsMissingAndTooLongValues() throws Exception {
    expectInvalidField("url", "{\"title\": \"Example\"}");
    expectInvalidField("title", "{\"url\": \"https://example.com\"}");
    expectInvalidField(
        "title",
        "{\"url\": \"https://example.com\", \"title\": \"%s\"}".formatted("a".repeat(256)));
  }

  private void expectInvalidField(String field, String json) throws Exception {
    mockMvc
        .perform(post("/bookmarks").contentType(MediaType.APPLICATION_JSON).content(json))
        .andExpect(status().isBadRequest())
        .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
        .andExpect(jsonPath("$.errors." + field).exists());
    verifyNoInteractions(service);
  }

  /** The database normally assigns the id, so the test has to set it itself. */
  private static Bookmark bookmark(Long id) {
    Bookmark bookmark = new Bookmark("https://example.com", "Example");
    ReflectionTestUtils.setField(bookmark, "id", id);
    return bookmark;
  }
}
