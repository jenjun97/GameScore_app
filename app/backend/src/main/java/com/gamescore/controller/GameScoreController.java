package com.gamescore.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gamescore.dto.AddRoundResponse;
import com.gamescore.dto.ApiResponse;
import com.gamescore.dto.CreateSessionRequest;
import com.gamescore.dto.CreateSessionResponse;
import com.gamescore.dto.RoundRequest;
import com.gamescore.dto.RoundResponse;
import com.gamescore.dto.ScoreboardResponse;
import com.gamescore.dto.SessionItemResponse;
import com.gamescore.exception.GlobalExceptionHandler;
import com.gamescore.service.AddRoundService;
import com.gamescore.service.CreateSessionService;
import com.gamescore.service.DeleteSessionService;
import com.gamescore.service.GetRoundService;
import com.gamescore.service.GetScoreboardService;
import com.gamescore.service.ListSessionService;
import com.gamescore.service.UpdateRoundService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/**
 * 遊戲記分表的所有 API。
 * Controller 只負責接收參數、呼叫 Service、包裝回傳，不寫業務邏輯。
 */
@RestController
@RequestMapping("/api")
@Tag(name = "遊戲記分表", description = "場次與每局分數")
public class GameScoreController {

//    private final GlobalExceptionHandler globalExceptionHandler;

	@Autowired
	private ListSessionService listSessionService;

	@Autowired
	private CreateSessionService createSessionService;

	@Autowired
	private DeleteSessionService deleteSessionService;

	@Autowired
	private GetScoreboardService getScoreboardService;

	@Autowired
	private AddRoundService addRoundService;

	@Autowired
	private GetRoundService getRoundService;

	@Autowired
	private UpdateRoundService updateRoundService;

//    GameScoreController(GlobalExceptionHandler globalExceptionHandler) {
//        this.globalExceptionHandler = globalExceptionHandler;
//    }

	/**
	 * 1. 查詢場次列表
	 */
	@Operation(summary = "查詢場次列表", description = "列出所有未刪除的場次，新的在前")
	@GetMapping("/sessions")
	public ApiResponse<List<SessionItemResponse>> listSessions() {
		return ApiResponse.success(listSessionService.execute());
	}

	/**
	 * 2. 建立場次和玩家
	 */
	@Operation(summary = "建立場次", description = "建立場次和 2～8 位玩家，玩家依傳入順序決定座位")
	@PostMapping("/sessions")
	public ApiResponse<CreateSessionResponse> createSession(@Valid @RequestBody CreateSessionRequest request) {
		return ApiResponse.success(createSessionService.execute(request));
	}

	/**
	 * 3. 刪除場次（軟刪除）
	 */
	@Operation(summary = "刪除場次", description = "軟刪除，資料保留在 DB，但不再顯示")
	@DeleteMapping("/sessions/{id}")
	public ApiResponse<Void> deleteSession(@Parameter(description = "場次 id") @PathVariable("id") Long id) {
		deleteSessionService.execute(id);
		return ApiResponse.success();
	}

	/**
	 * 4. 查詢記分表
	 */
	@Operation(summary = "查詢記分表", description = "玩家總分和每一局的分數")
	@GetMapping("/sessions/{id}")
	public ApiResponse<ScoreboardResponse> getScoreboard(@Parameter(description = "場次 id") @PathVariable("id") Long id) {
		return ApiResponse.success(getScoreboardService.execute(id));
	}

	/**
	 * 5. 新增一局
	 */
	@Operation(summary = "新增一局", description = "傳入每位玩家的輸分，贏家的 loss 給 null；後端計算贏家得分")
	@PostMapping("/sessions/{id}/rounds")
	public ApiResponse<AddRoundResponse> addRound(@Parameter(description = "場次 id") @PathVariable("id") Long id,
			@Valid @RequestBody RoundRequest request) {
		return ApiResponse.success(addRoundService.execute(id, request));
	}

	/**
	 * 6. 查詢某一局
	 */
	@Operation(summary = "查詢某一局", description = "修改分數頁用來顯示原本的分數")
	@GetMapping("/sessions/{id}/rounds/{roundNo}")
	public ApiResponse<RoundResponse> getRound(@Parameter(description = "場次 id") @PathVariable("id") Long id,
			@Parameter(description = "局數") @PathVariable("roundNo") Integer roundNo) {
		return ApiResponse.success(getRoundService.execute(id, roundNo));
	}

	/**
	 * 7. 修改某一局
	 */
	@Operation(summary = "修改某一局", description = "格式和新增一局相同，重新計算並覆蓋該局分數")
	@PutMapping("/sessions/{id}/rounds/{roundNo}")
	public ApiResponse<Void> updateRound(@Parameter(description = "場次 id") @PathVariable("id") Long id,
			@Parameter(description = "局數") @PathVariable("roundNo") Integer roundNo,
			@Valid @RequestBody RoundRequest request) {
		updateRoundService.execute(id, roundNo, request);
		return ApiResponse.success();
	}
}
