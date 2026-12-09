package com.gamescore;

import java.util.TimeZone;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 遊戲記分表 後端啟動類別
 */
@SpringBootApplication
public class GameScoreApplication {

	public static void main(String[] args) {
		// 統一使用台灣時區，寫入 DB 的 DATETIME 都是台灣時間
		TimeZone.setDefault(TimeZone.getTimeZone("Asia/Taipei"));
		SpringApplication.run(GameScoreApplication.class, args);
	}

}
