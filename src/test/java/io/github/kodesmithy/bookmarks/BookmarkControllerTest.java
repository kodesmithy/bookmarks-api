package io.github.kodesmithy.bookmarks;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Optional;
import org.junit.jupiter.api.Test;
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

    mockMvc.perform(get("/bookmarks/99")).andExpect(status().isNotFound());
  }

  /** The database normally assigns the id, so the test has to set it itself. */
  private static Bookmark bookmark(Long id) {
    Bookmark bookmark = new Bookmark("https://example.com", "Example");
    ReflectionTestUtils.setField(bookmark, "id", id);
    return bookmark;
  }
}
