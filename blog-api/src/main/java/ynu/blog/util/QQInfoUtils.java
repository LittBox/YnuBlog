package ynu.blog.util;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.json.JsonMapper;
import ynu.blog.model.vo.QqResultVO;
import ynu.blog.model.vo.QqVO;
import ynu.blog.util.upload.UploadUtils;

import java.util.regex.Pattern;

/**
 * 获取QQ昵称头像信息
 *
 * @date 2026-12-25
 */
@Component
public class QQInfoUtils {

	private final RestClient restClient;
	private final JsonMapper jsonMapper;
	private final UploadUtils uploadUtils;
	private static final String QQ_NICKNAME_URL = "https://api.toubiec.cn/api/qqinfo_v4.php?qq={qq}";

	private static final String QQ_AVATAR_URL = "https://q.qlogo.cn/g?b=qq&nk=%s&s=100";

	private static final String DEFAULT_NICKNAME = "nickname";

	private static final Pattern QQ_NUMBER_PATTERN = Pattern.compile("^[1-9][0-9]{4,10}$");

	public QQInfoUtils(
			@Qualifier("restClient") RestClient restClient,
			JsonMapper jsonMapper, UploadUtils uploadUtils) {
		this.restClient = restClient;
		this.jsonMapper = jsonMapper;
		this.uploadUtils = uploadUtils;
	}

	/**
	 * 获取QQ昵称
	 *
	 * @param qq QQ号
	 * @return QQ昵称
	 */
	public String getQQNickname(String qq) {
		QqResultVO qqResultVO = restClient.get()
				.uri(QQ_NICKNAME_URL, qq)
				.retrieve()
				.body(QqResultVO.class);

		if (qqResultVO == null || qqResultVO.getData() == null) {
			return DEFAULT_NICKNAME;
		}

		QqVO qqVO = jsonMapper.convertValue(
				qqResultVO.getData(), QqVO.class);

		if (qqVO == null || qqVO.getName() == null
				|| qqVO.getName().isBlank()) {
			return DEFAULT_NICKNAME;
		}

		return qqVO.getName();
	}

	/**
	 * 从网络获取QQ头像数据
	 *
	 * @param qq QQ号
	 * @return 图片资源
	 */
	private UploadUtils.ImageResource getImageResourceByQQ(String qq) {
		return uploadUtils.getImageByRequest(
				QQ_AVATAR_URL.formatted(qq));
	}

	/**
	 * 获取QQ头像URL
	 *
	 * @param qq QQ号
	 * @return 上传后的头像URL
	 * @throws Exception 图片上传异常
	 */
	public String getQQAvatarUrl(String qq) throws Exception {
		return uploadUtils.upload(getImageResourceByQQ(qq));
	}

	/**
	 * 判断是否为QQ号
	 *
	 * @param number 待校验的字符串
	 * @return 是否为QQ号
	 */
	public static boolean isQQNumber(String number) {
		return number != null
				&& QQ_NUMBER_PATTERN.matcher(number).matches();
	}
}