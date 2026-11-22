package com.fuchuang.backend.decks.dto;

import com.fuchuang.backend.common.model.studio.ChatMessage;
import com.fuchuang.backend.common.model.studio.RecentDeckItem;

public record SendMessageResponse(ChatMessage assistantMessage, DeckSnapshotResponse snapshot, RecentDeckItem recentDeckItem) {
}
