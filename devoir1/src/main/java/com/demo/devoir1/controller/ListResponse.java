package com.demo.devoir1.controller;

import java.util.List;
import org.springframework.data.domain.*;

public record ListResponse<T>(List<T> data, long total, int page, int limit) {
    public ListResponse(Page<T> result) {
        this(result.getContent(), result.getTotalElements(), result.getNumber(), result.getSize());
    }

    public static PageRequest pagination(int page, int limit, String date) {
        if (page < 0 || limit < 1 || (long) page * limit > Integer.MAX_VALUE)
            throw ApiException.badParams();
        if (date == null) return PageRequest.of(page, limit);
        return PageRequest.of(page, limit, Sort.by(Sort.Direction.DESC, date, "id"));
    }
}
