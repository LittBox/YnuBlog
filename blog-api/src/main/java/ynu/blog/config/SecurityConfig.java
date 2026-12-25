package ynu.blog.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import tools.jackson.databind.json.JsonMapper;

import ynu.blog.service.LoginLogService;
import ynu.blog.service.impl.UserServiceImpl;

import java.util.List;

/**
 * Spring Security 配置类
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final UserServiceImpl userService;
    private final LoginLogService loginLogService;
    private final MyAuthenticationEntryPoint myAuthenticationEntryPoint;
    private final JsonMapper jsonMapper;

    public SecurityConfig(
            UserServiceImpl userService,
            LoginLogService loginLogService,
            MyAuthenticationEntryPoint myAuthenticationEntryPoint,
            JsonMapper jsonMapper) {

        this.userService = userService;
        this.loginLogService = loginLogService;
        this.myAuthenticationEntryPoint = myAuthenticationEntryPoint;
        this.jsonMapper = jsonMapper;
    }

    /**
     * BCrypt 密码加密器
     */
    @Bean
    public BCryptPasswordEncoder bCryptPasswordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("*"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "HEAD", "OPTIONS"));
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    /**
     * 用户身份认证提供者
     */
    @Bean
    public DaoAuthenticationProvider authenticationProvider(
            BCryptPasswordEncoder passwordEncoder) {

        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider(userService);

        provider.setPasswordEncoder(passwordEncoder);

        return provider;
    }

    /**
     * 身份认证管理器
     */
    @Bean
    public AuthenticationManager authenticationManager(
            DaoAuthenticationProvider authenticationProvider) {

        return new ProviderManager(authenticationProvider);
    }

    /**
     * Spring Security 安全过滤器链
     */
    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            AuthenticationManager authenticationManager) throws Exception {

        http
                // 禁用 CSRF 防御（适用于请求头 Bearer Token 认证）
                .csrf(csrf -> csrf.disable())

                // 在安全过滤器提前处理 CORS，确保过滤器直接返回的响应包含 CORS 头
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))

                // 基于 JWT Token，不创建 HTTP 会话
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // 设置身份认证管理器
                .authenticationManager(authenticationManager)

                // 配置接口访问权限
                .authorizeHttpRequests(auth -> auth

                        // 放行登录接口
                        .requestMatchers(HttpMethod.POST, "/admin/login")
                        .permitAll()

                        // 放行获取网页标题后缀的请求
                        .requestMatchers("/admin/webTitleSuffix")
                        .permitAll()

                        // 管理员和访客均可访问后台 GET 接口
                        .requestMatchers(HttpMethod.GET, "/admin/**")
                        .hasAnyRole("admin", "visitor")

                        // 其他后台接口仅允许管理员访问
                        .requestMatchers("/admin/**")
                        .hasRole("admin")

                        // 其他路径全部放行
                        .anyRequest()
                        .permitAll()
                )

                // 禁用默认表单登录
                .formLogin(form -> form.disable())

                // 禁用 HTTP Basic 认证
                .httpBasic(basic -> basic.disable())

                // 自定义 JWT 登录过滤器
                .addFilterBefore(
                        new JwtLoginFilter(
                                "/admin/login",
                                authenticationManager,
                                loginLogService,
                                jsonMapper
                        ),
                        UsernamePasswordAuthenticationFilter.class
                )

                // 自定义 JWT Token 验证过滤器
                .addFilterBefore(
                        new JwtFilter(jsonMapper),
                        JwtLoginFilter.class
                )

                // 未登录时返回 JSON，由前端执行重定向
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(myAuthenticationEntryPoint));

        return http.build();
    }
}