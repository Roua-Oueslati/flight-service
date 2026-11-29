package enit.flight.api.dto;

import java.util.List;

/** Reponse paginee : content, page, size, totalElements, totalPages. */
public record PageResponse<T>(List<T> content, int page, int size, long totalElements, int totalPages) {
}
