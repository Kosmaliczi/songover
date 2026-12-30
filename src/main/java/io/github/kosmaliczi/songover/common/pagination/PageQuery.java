package io.github.kosmaliczi.songover.common.pagination;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

public record PageQuery(
        @Min(value = 0, message = "Page must not be negative")
        @Max(value = MAX_PAGE, message = "Page must not be greater than " + MAX_PAGE)
        Integer page,

        @Min(value = 1, message = "Size must be greater than 0")
        @Max(value = MAX_SIZE, message = "Size must not be greater than " + MAX_SIZE)
        Integer size
) {

    private static final int MAX_PAGE = 100_000;
    private static final int MAX_SIZE = 100;
    private static final int DEFAULT_SIZE = 20;

    public PageQuery {
        page = page == null ? 0 : page;
        size = size == null ? DEFAULT_SIZE : size;
    }

    public Pageable sortedBy(Sort sort) {
        return PageRequest.of(page, size, sort);
    }
}
