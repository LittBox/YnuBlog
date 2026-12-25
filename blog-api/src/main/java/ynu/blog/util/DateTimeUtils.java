package ynu.blog.util;

import java.sql.Timestamp;
import java.util.Date;

public final class DateTimeUtils {
	private DateTimeUtils() {
	}

	public static Date parseDateTime(String value) {
		return value == null || value.isBlank() ? null : Timestamp.valueOf(value);
	}
}
