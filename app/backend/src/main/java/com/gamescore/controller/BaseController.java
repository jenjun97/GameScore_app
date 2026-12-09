package com.gamescore.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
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
@Controller
public class BaseController {
	
	@GetMapping("/")
	public void testIndex() {
		System.out.println("GameScoreController.testIndex()");
	}
}
