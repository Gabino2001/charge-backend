package com.charge.backend.service;

import com.charge.backend.domain.RpeEntry;
import com.charge.backend.domain.User;
import com.charge.backend.dto.RpeDtos.RpeResponse;
import com.charge.backend.dto.RpeDtos.RpeStatus;
import com.charge.backend.dto.RpeDtos.SubmitRpeRequest;
import com.charge.backend.exception.ResourceNotFoundException;
import com.charge.backend.repository.RpeEntryRepository;
import com.charge.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RpeService {

    private final RpeEntryRepository rpeEntryRepository;
    private final UserRepository userRepository;

    @Transactional
    public RpeResponse submitToday(Long playerId, SubmitRpeRequest request) {
        LocalDate today = LocalDate.now();
        if (rpeEntryRepository.existsByPlayerIdAndEntryDate(playerId, today)) {
            throw new IllegalArgumentException("Le ressenti à l'effort a déjà été rempli aujourd'hui.");
        }
        User player = userRepository.findById(playerId)
                .orElseThrow(() -> new ResourceNotFoundException("Joueur introuvable : " + playerId));

        RpeEntry entry = RpeEntry.builder()
                .player(player)
                .entryDate(today)
                .rpe(request.rpe())
                .durationMinutes(request.durationMinutes())
                .comment(request.comment())
                .build();
        rpeEntryRepository.save(entry);
        return toResponse(entry);
    }

    public RpeStatus getTodayStatus(Long playerId) {
        LocalDate today = LocalDate.now();
        return rpeEntryRepository.findByPlayerIdAndEntryDate(playerId, today)
                .map(entry -> new RpeStatus(true, toResponse(entry)))
                .orElse(new RpeStatus(false, null));
    }

    /** Permet au joueur de corriger son ressenti du jour en cas d'erreur de saisie. */
    @Transactional
    public RpeResponse updateToday(Long playerId, SubmitRpeRequest request) {
        LocalDate today = LocalDate.now();
        RpeEntry entry = rpeEntryRepository.findByPlayerIdAndEntryDate(playerId, today)
                .orElseThrow(() -> new ResourceNotFoundException("Aucun RPE enregistré aujourd'hui à corriger."));
        entry.setRpe(request.rpe());
        entry.setDurationMinutes(request.durationMinutes());
        entry.setComment(request.comment());
        rpeEntryRepository.save(entry);
        return toResponse(entry);
    }

    public List<RpeResponse> history(Long playerId) {
        return rpeEntryRepository.findByPlayerIdOrderByEntryDateDesc(playerId).stream()
                .map(this::toResponse)
                .toList();
    }

    public boolean hasSubmittedToday(Long playerId) {
        return rpeEntryRepository.existsByPlayerIdAndEntryDate(playerId, LocalDate.now());
    }

    private RpeResponse toResponse(RpeEntry e) {
        Integer load = (e.getRpe() != null && e.getDurationMinutes() != null)
                ? e.getRpe() * e.getDurationMinutes()
                : null;
        return new RpeResponse(e.getId(), e.getEntryDate(), e.getRpe(), e.getDurationMinutes(), load, e.getComment());
    }
}
