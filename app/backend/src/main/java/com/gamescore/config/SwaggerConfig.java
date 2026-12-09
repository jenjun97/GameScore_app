package com.gamescore.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

/**
 * Swagger（OpenAPI）文件設定。
 * 開關在 application-dev.properties / application-prod.properties 的 springdoc.* 設定。
 */
@Configuration
public class SwaggerConfig {

	/**
	 * Swagger UI 頁面上方顯示的標題與說明
	 */
	@Bean
	public OpenAPI gameScoreOpenApi() {
		return new OpenAPI().info(new Info()
				.title("遊戲記分表 API")
				.version("v1")
				.description("大老二記分：建立場次、記錄每局輸分、修改分數、刪除場次"));
	}
}
