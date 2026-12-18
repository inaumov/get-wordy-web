package get.wordy.rest;

import get.wordy.core.api.IWordExplanationService;
import get.wordy.core.api.bean.Word;
import get.wordy.model.Explanation;
import get.wordy.model.WordEditRequest;
import get.wordy.model.WordRequest;
import get.wordy.model.WordResponse;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.security.Principal;

@Slf4j
@RestController
@RequestMapping("/explanations")
@PreAuthorize("hasAuthority('P_MANAGE_LEMMA')")
public class ExplanationsController {

    private final IWordExplanationService explanationsService;

    public ExplanationsController(IWordExplanationService explanationsService) {
        this.explanationsService = explanationsService;
    }

    @GetMapping("/{wordId}")
    public ResponseEntity<WordResponse> getExplanation(Principal user,
                                                       @PathVariable int wordId) {
        log.info("Getting word explanation with ID = {} for user = {}", wordId, user.getName());

        return ResponseEntity.ok(toWordResponse(explanationsService.getWordExplanation(wordId)));
    }

    @PostMapping
    public ResponseEntity<WordResponse> addExplanation(Principal user,
                                                       @Valid @RequestBody WordRequest request, UriComponentsBuilder builder) {
        log.info("Adding word explanation globally for lemma = {} by user = {}", request.getLemma(), user.getName());

        Word added = explanationsService.addWordExplanation(toEntity(request));
        HttpHeaders headers = new HttpHeaders();
        headers.setLocation(builder.path("/explanations/{wordId}").buildAndExpand(added.getId()).toUri());
        return new ResponseEntity<>(toWordResponse(added), headers, HttpStatus.CREATED);
    }

    @PutMapping("/{wordId}")
    public ResponseEntity<WordResponse> updateExplanation(Principal user,
                                                          @PathVariable int wordId, @Valid @RequestBody WordEditRequest request) {
        log.info("Updating word explanation globally with ID = {} by user = {}", wordId, user.getName());

        Word updated = explanationsService.updateWordExplanation(toEntity(wordId, request));
        return ResponseEntity.ok(toWordResponse(updated));
    }

    @DeleteMapping("/{wordId}")
    public ResponseEntity<Void> deleteExplanationPermanently(Principal user,
                                                             @PathVariable int wordId) {
        log.info("Deleting word explanation globally with ID = {} for user = {}", wordId, user.getName());

        try {
            // todo clarify how full word deletion process in core lib
            if (!explanationsService.deleteWordExplanationPermanently(wordId)) {
                log.warn("Could not delete word explanation with ID = {}", wordId);
                return ResponseEntity.status(HttpStatus.CONFLICT).build();
            }
            return ResponseEntity.noContent().build();
        } catch (RuntimeException exception) {
            log.error("Failed to delete word explanation with ID = {}", wordId, exception);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    private Word toEntity(WordRequest wordRequest) {
        Word word = new Word(
                wordRequest.getLemma(),
                wordRequest.getExplanation().getPartOfSpeech(),
                wordRequest.getTranscription(),
                wordRequest.getExplanation().getMeaning(),
                wordRequest.getExplanation().getLevel()
        );
        word.setStrSentences(wordRequest.getExplanation().getInContext());
        word.setCollocations(wordRequest.getExplanation().getCollocations());
        return word;
    }

    private Word toEntity(int wordId, WordEditRequest editRequest) {
        Word word = new Word(
                wordId,
                editRequest.getLemma(),
                editRequest.getExplanation().getPartOfSpeech(),
                editRequest.getTranscription(),
                editRequest.getExplanation().getMeaning(),
                editRequest.getExplanation().getLevel()
        );
        word.setStrSentences(editRequest.getExplanation().getInContext());
        word.setCollocations(editRequest.getExplanation().getCollocations());
        return word;
    }

    private WordResponse toWordResponse(Word word) {
        return new WordResponse(
                word.getId(),
                word.getLemma(),
                word.getTranscription(),
                Explanation.builder()
                        .wordId(word.getId())
                        .partOfSpeech(word.getPartOfSpeech())
                        .meaning(word.getMeaning())
                        .collocations(word.getCollocations())
                        .inContext(word.getStrSentences())
                        .build()
        );
    }

}
