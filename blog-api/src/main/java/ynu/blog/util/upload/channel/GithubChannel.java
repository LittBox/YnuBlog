package ynu.blog.util.upload.channel;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;
import ynu.blog.config.properties.GithubProperties;
import ynu.blog.util.upload.UploadUtils;

import java.net.URI;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;

/**
 * GitHub图片上传渠道
 *
 * @date 2026-12-25
 */
@Lazy
@Component
public class GithubChannel implements FileUploadChannel {

    /**
     * GitHub上传文件API
     */
    private static final String GITHUB_API =
            "https://api.github.com/repos";

    /**
     * jsDelivr CDN地址
     */
    private static final String GITHUB_CDN_URL =
            "https://fastly.jsdelivr.net/gh";

    /**
     * GitHub API响应类型
     */
    private static final MediaType GITHUB_MEDIA_TYPE =
            MediaType.parseMediaType("application/vnd.github+json");

    /**
     * GitHub提交信息
     */
    private static final String COMMIT_MESSAGE = "Add files via NBlog";

    private final GithubProperties githubProperties;

    private final RestClient restClient;

    public GithubChannel(
            GithubProperties githubProperties,
            @Qualifier("restClient") RestClient restClient) {
        this.githubProperties = githubProperties;
        this.restClient = restClient;
    }

    /**
     * 将图片上传至GitHub仓库，并返回CDN链接
     *
     * @param image 需要上传的图片
     * @return 图片访问地址
     */
    @Override
    public String upload(UploadUtils.ImageResource image) {
        String fileName = UUID.randomUUID() + "." + image.getType();

        String username = githubProperties.getUsername();
        String repos = githubProperties.getRepos();
        String reposPath = normalizePath(githubProperties.getReposPath());

        // 构建GitHub上传地址
        URI uploadUri = UriComponentsBuilder.fromUriString(GITHUB_API)
                .pathSegment(username, repos, "contents")
                .path(reposPath)
                .pathSegment(fileName)
                .build()
                .encode()
                .toUri();

        // 图片转换为Base64
        String imgBase64 = Base64.getEncoder()
                .encodeToString(image.getData());

        // 构建GitHub上传请求体
        Map<String, String> body = Map.of(
                "message", COMMIT_MESSAGE,
                "content", imgBase64
        );

        // 上传图片
        restClient.put()
                .uri(uploadUri)
                .headers(headers ->
                        headers.setBearerAuth(githubProperties.getToken()))
                .accept(GITHUB_MEDIA_TYPE)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .toBodilessEntity();

        // 返回jsDelivr CDN访问地址
        return UriComponentsBuilder.fromUriString(GITHUB_CDN_URL)
                .pathSegment(username, repos)
                .path(reposPath)
                .pathSegment(fileName)
                .build()
                .encode()
                .toUriString();
    }

    /**
     * 规范化GitHub仓库目录
     *
     * @param path 仓库目录
     * @return 规范化后的目录
     */
    private static String normalizePath(String path) {
        if (path == null || path.isBlank()) {
            return "";
        }

        String normalized = path.strip()
                .replaceAll("^/+|/+$", "");

        return normalized.isEmpty() ? "" : "/" + normalized;
    }
}