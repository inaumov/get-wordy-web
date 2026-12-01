package get.wordy.core;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.json.JsonMapper;
import get.wordy.ai.model.WordDto;
import get.wordy.core.api.IWordExplanationService;
import get.wordy.core.api.bean.*;
import get.wordy.core.api.id.OwnerId;
import get.wordy.core.events.ThemeDraftConfirmedEvent;
import get.wordy.core.events.ThemePopulationRequestedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static get.wordy.core.api.bean.ThemeStatus.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class ThemeServiceWrapper {

    private final ThemeService themeService;
    private final IWordExplanationService wordExplanationService;
    private final ThemeDraftCacheService draftCacheService;
    private final JsonMapper jsonMapper;
    private final ApplicationEventPublisher publisher;

    @Transactional(noRollbackFor = ThemeStartException.class)
    public void generateDraft(OwnerId ownerId, int themeId, Integer requestedCandidatesLimit) {
        Theme theme = themeService.getTheme(ownerId, themeId);
        int candidatesLimit;

        if (theme.status() == NEW) {
            candidatesLimit = Objects.requireNonNullElse(requestedCandidatesLimit, 5);
            if (candidatesLimit <= 0) {
                throw new IllegalArgumentException("Candidate limit must be positive");
            }
        } else if (theme.status() == DRAFT_FAILED) {
            candidatesLimit = Objects.requireNonNullElse(requestedCandidatesLimit, getCandidatesLimit(ownerId, themeId)); // newly requested as priority
        } else {
            throw new IllegalStateException("Theme is not ready for candidate generation");
        }

        try {
            themeService.updateThemeStatus(ownerId, themeId, GENERATING);
            themeService.saveCandidatesLimit(ownerId, themeId, candidatesLimit);
            publisher.publishEvent(new ThemePopulationRequestedEvent(ownerId, themeId, candidatesLimit));
        } catch (RuntimeException ex) {
            markFailureStatus(ownerId, themeId, DRAFT_FAILED, ex);
            throw new ThemeStartException("Failed to start candidate generation for theme=" + themeId, ex);
        }
    }

    @Transactional(noRollbackFor = ThemeStartException.class)
    public void confirmTheme(OwnerId ownerId, int themeId) {
        Theme theme = themeService.getTheme(ownerId, themeId);
        if (theme.status() != DRAFT && theme.status() != POPULATION_FAILED) {
            throw new IllegalStateException("Theme is not ready for population");
        }
        if (getCandidateWords(ownerId, themeId).isEmpty()) {
            throw new IllegalStateException("Theme has no saved candidate words to populate");
        }

        try {
            themeService.updateThemeStatus(ownerId, themeId, CONFIRMED);
            publisher.publishEvent(new ThemeDraftConfirmedEvent(ownerId, themeId));
        } catch (RuntimeException ex) {
            markFailureStatus(ownerId, themeId, POPULATION_FAILED, ex);
            throw new ThemeStartException("Failed to start population for theme=" + themeId, ex);
        }
    }

    private int getCandidatesLimit(OwnerId ownerId, int themeId) {
        int candidatesLimit;
        Optional<Integer> candidatesLimitOpt = themeService.getCandidatesLimit(ownerId, themeId);
        if (candidatesLimitOpt.isEmpty()) {
            throw new IllegalStateException("No saved candidate limit is available for retry");
        }
        candidatesLimit = candidatesLimitOpt.get();
        return candidatesLimit;
    }

    private void markFailureStatus(OwnerId ownerId, int themeId, ThemeStatus failureStatus, RuntimeException originalError) {
        log.error("Failed to start theme stage for theme={}, status={}", themeId, failureStatus, originalError);
        try {
            themeService.updateThemeStatus(ownerId, themeId, failureStatus);
        } catch (RuntimeException statusUpdateException) {
            originalError.addSuppressed(statusUpdateException);
            log.error("Failed to save failure status={} for theme={}", failureStatus, themeId, statusUpdateException);
        }
    }

    private static class ThemeStartException extends RuntimeException {
        private ThemeStartException(String message, RuntimeException cause) {
            super(message, cause);
        }
    }

    public List<WordDto> getCandidateWords(OwnerId ownerId, int themeId) {
        if (draftCacheService.containsDraft(themeId)) {
            List<WordDto> cached = draftCacheService.getDraft(themeId);
            if (!cached.isEmpty()) {
                return cached;
            }
        }
        try {
            String candidateWordsJson = themeService.getCandidateWordsJson(ownerId, themeId);
            return jsonMapper.readValue(
                    candidateWordsJson,
                    new TypeReference<>() {
                    }
            );
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    @Transactional
    public Word addWordToTheme(OwnerId userOwnerId, int themeId, int wordId) {
        themeService.addWordsToTheme(userOwnerId, themeId, List.of(wordId));
        return wordExplanationService.getWordExplanation(wordId);
    }

    @Transactional
    public void addMissingWordsToTheme(OwnerId ownerId, int themeId, List<Integer> wordIds) {
        Set<Integer> existingIds = themeService.getWords(ownerId, themeId).stream()
                .map(Word::getId)
                .collect(Collectors.toSet());
        List<Integer> missingIds = wordIds.stream()
                .filter(wordId -> !existingIds.contains(wordId))
                .toList();
        if (!missingIds.isEmpty()) {
            themeService.addWordsToTheme(ownerId, themeId, missingIds);
        }
    }

    @Transactional
    public void removeWordFromTheme(OwnerId userOwnerId, int themeId, int wordId) {
        themeService.removeWordsFromTheme(userOwnerId, themeId, List.of(wordId));
    }

    @Transactional
    public void removeCandidateWordsFromTheme(OwnerId userOwnerId, int themeId, WordKey wordKey) {
        themeService.removeCandidateWordsFromTheme(userOwnerId, themeId, wordKey.lemma(), wordKey.partOfSpeech());
        if (draftCacheService.containsDraft(themeId)) {
            List<WordDto> draft = draftCacheService.getDraft(themeId);
            draft.removeIf(item -> item.getKey().equals(wordKey));
        }
    }

    @Transactional
    public boolean deleteTheme(OwnerId ownerId, int themeId) {
        boolean removed = themeService.deleteTheme(ownerId, themeId);
        if (removed) {
            draftCacheService.removeDraft(themeId);
        }
        return removed;
    }

}
