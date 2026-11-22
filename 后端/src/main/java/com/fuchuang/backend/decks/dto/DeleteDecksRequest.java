package com.fuchuang.backend.decks.dto;

import java.util.List;

public record DeleteDecksRequest(List<Long> deckIds) {
}
