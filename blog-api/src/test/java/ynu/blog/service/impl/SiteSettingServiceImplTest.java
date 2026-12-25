package ynu.blog.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ynu.blog.config.properties.BlogProperties;
import ynu.blog.constant.RedisKeyConstants;
import ynu.blog.dao.SiteSettingDao;
import ynu.blog.service.RedisService;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SiteSettingServiceImplTest {
	private final SiteSettingDao siteSettingDao = mock(SiteSettingDao.class);
	private final RedisService redisService = mock(RedisService.class);
	private final SiteSettingServiceImpl siteSettingService = new SiteSettingServiceImpl();

	@BeforeEach
	void setUp() {
		BlogProperties blogProperties = new BlogProperties();
		blogProperties.setName("Ynu's Blog");
		siteSettingService.siteSettingMapper = siteSettingDao;
		siteSettingService.redisService = redisService;
		siteSettingService.blogProperties = blogProperties;
	}

	@Test
	void rebuildsCachedSiteInfoWhenBlogNameIsMissing() {
		Map<String, Object> staleCache = Map.of("siteInfo", Map.of());
		when(redisService.getMapByValue(RedisKeyConstants.SITE_INFO_MAP, Object.class))
				.thenReturn(staleCache);
		when(siteSettingDao.getList()).thenReturn(List.of());

		Map<String, Object> result = siteSettingService.getSiteInfo();

		Map<?, ?> siteInfo = (Map<?, ?>) result.get("siteInfo");
		assertEquals("Ynu's Blog", siteInfo.get("blogName"));
		verify(redisService).saveMapToValue(eq(RedisKeyConstants.SITE_INFO_MAP), anyMap());
	}
}
