package com.sgzmatch.api.admin;

import com.sgzmatch.api.common.ApiResponse;
import com.sgzmatch.models.entity.GameScript;
import com.sgzmatch.models.repo.GameScriptRepository;
import java.util.Map;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/scripts")
public class AdminScriptController {

    private final GameScriptRepository gameScriptRepository;

    public AdminScriptController(GameScriptRepository gameScriptRepository) {
        this.gameScriptRepository = gameScriptRepository;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<GameScript> create(@RequestBody Map<String, String> body) {
        GameScript script = new GameScript();
        script.setScriptCode(body.get("scriptCode"));
        script.setScriptName(body.get("scriptName"));
        script.setStrengthNotes(body.getOrDefault("strengthNotes", ""));
        script.setStatus("ACTIVE");
        return ApiResponse.ok(gameScriptRepository.save(script));
    }
}
