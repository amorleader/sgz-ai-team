package com.sgzmatch.api.script;

import com.sgzmatch.api.common.ApiResponse;
import com.sgzmatch.models.repo.GameScriptRepository;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/scripts")
public class ScriptController {

    private final GameScriptRepository gameScriptRepository;

    public ScriptController(GameScriptRepository gameScriptRepository) {
        this.gameScriptRepository = gameScriptRepository;
    }

    @GetMapping
    public ApiResponse<Map<String, Object>> list() {
        return ApiResponse.ok(Map.of("items", gameScriptRepository.findAll()));
    }
}
