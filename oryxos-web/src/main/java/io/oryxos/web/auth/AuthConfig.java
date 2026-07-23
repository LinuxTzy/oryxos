package io.oryxos.web.auth;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/** 认证配置注册：{@link AuthProperties} 绑定 oryxos.auth.*（jwt-secret / token-ttl-seconds）。 */
@Configuration
@EnableConfigurationProperties(AuthProperties.class)
public class AuthConfig {}
