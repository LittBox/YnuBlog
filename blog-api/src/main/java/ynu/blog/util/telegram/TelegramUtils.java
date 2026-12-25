package ynu.blog.util.telegram;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Lazy;
import org.springframework.core.retry.RetryException;
import org.springframework.core.retry.RetryPolicy;
import org.springframework.core.retry.RetryTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import ynu.blog.config.properties.BlogProperties;
import ynu.blog.config.properties.TelegramProperties;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * Telegram消息工具类
 *
 * @date 2026-12-25
 */
@Slf4j
@Lazy
@Component
public class TelegramUtils {

    private final RestClient restClient;
    private final RestClient restClientByProxy;
    private final TelegramProperties telegramProperties;
    private final BlogProperties blogProperties;

    public static final String SET_WEBHOOK = "/setWebhook";
    public static final String SEND_MESSAGE = "/sendMessage";

    private static final String PARSE_MODE = "HTML";

    /**
     * Telegram请求重试策略
     * 首次请求失败后最多重试4次
     * 初始间隔5秒，指数递增
     */
    private final RetryTemplate retryTemplate = new RetryTemplate(
            RetryPolicy.builder()
                    .includes(RestClientException.class)
                    .maxRetries(4)
                    .delay(Duration.ofSeconds(5))
                    .multiplier(2.0)
                    .maxDelay(Duration.ofSeconds(30))
                    .build()
    );

    public TelegramUtils(
            @Qualifier("restClient") RestClient restClient,
            @Qualifier("restClientByProxy") RestClient restClientByProxy,
            TelegramProperties telegramProperties,
            BlogProperties blogProperties) {
        this.restClient = restClient;
        this.restClientByProxy = restClientByProxy;
        this.telegramProperties = telegramProperties;
        this.blogProperties = blogProperties;
    }

    /**
     * 设置Webhook监听地址
     */
    @Async
    public void setWebhook() {
        log.info("开始设置Telegram Webhook");

        String url = telegramProperties.getApi()
                + telegramProperties.getToken()
                + SET_WEBHOOK;

        // 与TelegramBotController#getUpdate请求地址一致
        String webhook = blogProperties.getApi()
                + "/tg/"
                + telegramProperties.getToken();

        Map<String, Object> data = new HashMap<>(2);
        data.put("url", webhook);

        executeWithRetry(url, data);
    }

    /**
     * 构建POST消息的请求体
     *
     * @param content 消息内容
     * @return 消息请求体
     */
    public Map<String, Object> getMessageBody(String content) {
        Map<String, Object> body = new HashMap<>(4);
        body.put("chat_id", telegramProperties.getChatId());
        body.put("parse_mode", PARSE_MODE);
        body.put("text", content);
        return body;
    }

    /**
     * 根据配置检查是否通过反向代理发送请求
     *
     * @param url  Telegram API地址
     * @param data POST请求体
     */
    @Async
    public void sendByAutoCheckReverseProxy(
            String url, Map<String, Object> data) {
        executeWithRetry(url, data);
    }

    /**
     * 执行请求并在发生异常时重试
     *
     * @param url  Telegram API地址
     * @param data POST请求体
     */
    private void executeWithRetry(String url, Map<String, Object> data) {
        try {
            retryTemplate.execute(() -> {
                if (Boolean.TRUE.equals(
                        telegramProperties.getUseReverseProxy())) {
                    send2ReverseProxy(url, data);
                } else {
                    send2TelegramApi(url, data);
                }
                return null;
            });
        } catch (RetryException | RuntimeException ex) {
            // 避免异常信息中包含Telegram Bot Token
            Throwable cause = ex.getCause() != null
                    ? ex.getCause() : ex;

            log.error("Telegram请求失败，异常类型为 {}",
                    cause.getClass().getSimpleName());
        }
    }

    /**
     * 使用Telegram API发送消息
     *
     * @param url  Telegram API地址
     * @param data POST请求体
     */
    private void send2TelegramApi(
            String url, Map<String, Object> data) {

        getRestClient()
                .post()
                .uri(url)
                .contentType(MediaType.APPLICATION_JSON)
                .body(data)
                .retrieve()
                .toBodilessEntity();

        log.info("Telegram API请求成功");
    }

    /**
     * 通过Cloudflare Worker反向代理发送消息
     *
     * @param url  Telegram API地址
     * @param data POST请求体
     */
    private void send2ReverseProxy(
            String url, Map<String, Object> data) {

        Map<String, Object> body = new HashMap<>(4);
        body.put("to", url);
        body.put("data", data);

        getRestClient()
                .post()
                .uri(telegramProperties.getReverseProxyUrl())
                .contentType(MediaType.APPLICATION_JSON)
                .header(HttpHeaders.USER_AGENT, "")
                .body(body)
                .retrieve()
                .toBodilessEntity();

        log.info("Telegram反向代理请求成功");
    }

    /**
     * 根据配置选择是否使用HTTP代理
     *
     * @return RestClient客户端
     */
    private RestClient getRestClient() {
        if (Boolean.TRUE.equals(telegramProperties.getUseProxy())) {
            log.debug("Telegram请求使用HTTP代理");
            return restClientByProxy;
        }

        log.debug("Telegram请求不使用HTTP代理");
        return restClient;
    }
}