package io.github.kodesmithy.bookmarks;

/** The JSON a client sends to create a bookmark. */
public record CreateBookmarkRequest(String url, String title) {}
