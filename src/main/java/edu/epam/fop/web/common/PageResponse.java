package edu.epam.fop.web.common;

import java.util.List;

public record PageResponse<T>(List<T> content, int size, int page) {
}
