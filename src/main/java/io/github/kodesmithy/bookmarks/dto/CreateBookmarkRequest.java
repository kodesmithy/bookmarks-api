package io.github.kodesmithy.bookmarks.dto;

import io.github.kodesmithy.bookmarks.validation.HttpUrl;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** The JSON a client sends to create a bookmark. The size limits match the database columns. */
public record CreateBookmarkRequest(
    @NotBlank @Size(max = 2048) @HttpUrl String url, @NotBlank @Size(max = 255) String title) {}
