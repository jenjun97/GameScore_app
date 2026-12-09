package com.gamescore.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 跨域（CORS）設定。
 * 前端放在 GitHub Pages（https://jenjun97.github.io），後端在 Linode，網域不同，
 * 瀏覽器預設會擋下這種請求，所以要在後端明確允許前端的網域。
 * 允許的網域寫在 application.properties 的 gamescore.cors.allowed-origins。
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

	/** 允許呼叫 API 的前端網域，多個用逗號分隔 */
	@Value("${gamescore.cors.allowed-origins}")
	private String[] allowedOrigins;

	/**
	 * 只開放 /api/** 給指定網域，並限制可用的 HTTP 方法
	 */
	@Override
	public void addCorsMappings(CorsRegistry registry) {
		registry.addMapping("/api/**")
				.allowedOrigins(allowedOrigins)
				.allowedMethods("GET", "POST", "PUT", "DELETE")
				.allowedHeaders("Content-Type")
				.maxAge(3600);
	}
}
