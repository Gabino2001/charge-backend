package com.charge.backend.controller;

import com.charge.backend.dto.RpeDtos.RpeResponse;
import com.charge.backend.dto.RpeDtos.RpeStatus;
import com.charge.backend.dto.RpeDtos.SubmitRpeRequest;
import com.charge.backend.security.CurrentUser;
import com.charge.backend.service.PlayerService;
import com.charge.backend.service.RpeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class RpeController {

    private final RpeService rpeService;
    private final PlayerService playerService;

    /** Le joueur note son ressenti à l'effort après la séance (une fois par jour). */
    @PostMapping("/api/rpe")
    @PreAuthorize("hasRole('PLAYER')")
    public ResponseEntity<RpeResponse> submit(@Valid @RequestBody SubmitRpeRequest request) {
        RpeResponse response = rpeService.submitToday(CurrentUser.id(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /** Le joueur vérifie s'il a déjà noté son ressenti aujourd'hui. */
    @GetMapping("/api/rpe/today")
    @PreAuthorize("hasRole('PLAYER')")
    public RpeStatus todayStatus() {
        return rpeService.getTodayStatus(CurrentUser.id());
    }

    /** Le joueur corrige son ressenti du jour (erreur de saisie). */
    @PutMapping("/api/rpe")
    @PreAuthorize("hasRole('PLAYER')")
    public RpeResponse update(@Valid @RequestBody SubmitRpeRequest request) {
        return rpeService.updateToday(CurrentUser.id(), request);
    }

    /** Le préparateur consulte l'historique de RPE d'un joueur de son effectif. */
    @GetMapping("/api/players/{playerId}/rpe")
    @PreAuthorize("hasRole('COACH')")
    public List<RpeResponse> historyForPlayer(@PathVariable Long playerId) {
        playerService.getPlayerOwnedByCoach(CurrentUser.id(), playerId);
        return rpeService.history(playerId);
    }
}
