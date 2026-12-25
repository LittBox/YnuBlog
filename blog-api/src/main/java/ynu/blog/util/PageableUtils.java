package ynu.blog.util;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

public final class PageableUtils {
	private PageableUtils() {
	}

	public static Pageable fromPageNumber(Integer pageNumber, Integer pageSize, Sort sort) {
		return PageRequest.of(pageNumber - 1, pageSize, sort);
	}
}
