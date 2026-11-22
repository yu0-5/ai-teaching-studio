package com.fuchuang.backend.decks.controller;

import com.fuchuang.backend.common.model.studio.RecentDeckItem;
import com.fuchuang.backend.decks.dto.CreateDeckRequest;
import com.fuchuang.backend.decks.dto.DeckSnapshotResponse;
import com.fuchuang.backend.decks.dto.DeleteDecksRequest;
import com.fuchuang.backend.decks.dto.ExportDeckRequest;
import com.fuchuang.backend.decks.dto.SendMessageRequest;
import com.fuchuang.backend.decks.dto.SendMessageResponse;
import com.fuchuang.backend.decks.service.DeckService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/decks")
@RequiredArgsConstructor
public class DeckController {

    private final DeckService deckService;

    @GetMapping("/recent")
    public List<RecentDeckItem> recent() {
        return deckService.recentDecks();
    }

    @PostMapping
    public DeckSnapshotResponse create(@RequestBody(required = false) CreateDeckRequest request) {
        return deckService.createDeck(request == null ? new CreateDeckRequest(null, null, null) : request);
    }

    @PostMapping("/batch-delete")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void batchDelete(@RequestBody DeleteDecksRequest request) {
        deckService.deleteDecks(request == null ? List.of() : request.deckIds());
    }

    @GetMapping("/{deckId}")
    public DeckSnapshotResponse detail(@PathVariable Long deckId) {
        return deckService.getDeck(deckId);
    }

    @PostMapping("/{deckId}/messages")
    public SendMessageResponse sendMessage(@PathVariable Long deckId, @Valid @RequestBody SendMessageRequest request) {
        return deckService.sendMessage(deckId, request);
    }

    @PostMapping("/{deckId}/exports")
    public RecentDeckItem export(@PathVariable Long deckId, @RequestBody ExportDeckRequest request) {
        return deckService.recordExport(deckId, request == null ? new ExportDeckRequest("pptx", null) : request);
    }

    @DeleteMapping("/{deckId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long deckId) {
        deckService.deleteDeck(deckId);
    }
}
