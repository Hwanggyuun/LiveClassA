package com.liveclassassignment.common.dto;

import java.util.List;

public record CursorPageResponse<T>(
        List<T> items,
        Long nextCursorId,
        boolean hasNext
) {
}
