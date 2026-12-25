package ynu.blog.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import ynu.blog.config.properties.ProxyProperties;

import java.net.InetSocketAddress;
import java.net.Proxy;

/**
 * RestClient相关的Bean配置
 *
 * @date 2026-12-25
 */
@Configuration(proxyBeanMethods = false)
public class RestClientConfig {

    private final ProxyProperties proxyProperties;

    public RestClientConfig(ProxyProperties proxyProperties) {
        this.proxyProperties = proxyProperties;
    }

    /**
     * 默认的RestClient
     */
    @Bean
    @Primary
    public RestClient restClient(RestClient.Builder builder) {
        return builder.build();
    }

    /**
     * 配置了代理和连接超时时间的RestClient
     */
    @Bean
    public RestClient restClientByProxy(RestClient.Builder builder) {
        SimpleClientHttpRequestFactory requestFactory =
                new SimpleClientHttpRequestFactory();

        // 配置HTTP代理
        Proxy proxy = new Proxy(
                Proxy.Type.HTTP,
                new InetSocketAddress(
                        proxyProperties.getHost(),
                        proxyProperties.getPort()
                )
        );

        requestFactory.setProxy(proxy);

        // 配置连接超时时间
        requestFactory.setConnectTimeout(proxyProperties.getTimeout());

        return builder
                .requestFactory(requestFactory)
                .build();
    }
}