package com.louaraya.comunicaciones.model;

import java.util.Arrays;
import java.util.List;

public record CampanaDto(
    String id,
    String title,
    String description,
    String category,
    String startDate,
    String endDate,
    String status,
    List<String> associatedProductIds,
    String promoPushMessage,
    int pushSentCount
) {
    public static CampanaDto from(Campana c) {
        List<String> ids = (c.getAssociatedProductIdsCsv() == null || c.getAssociatedProductIdsCsv().isBlank())
            ? List.of()
            : Arrays.stream(c.getAssociatedProductIdsCsv().split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
        return new CampanaDto(
            c.getId(),
            c.getTitle(),
            c.getDescription(),
            c.getCategory(),
            c.getStartDate(),
            c.getEndDate(),
            c.getStatus(),
            ids,
            c.getPromoPushMessage(),
            c.getPushSentCount()
        );
    }

    public Campana toEntity() {
        String csv = associatedProductIds == null ? "" : String.join(",", associatedProductIds);
        return new Campana(
            id,
            title != null ? title : "",
            description != null ? description : "",
            category != null ? category : "INTERIORES",
            startDate != null ? startDate : "",
            endDate != null ? endDate : "",
            status != null ? status : "PUBLICADA",
            csv,
            promoPushMessage != null ? promoPushMessage : "",
            pushSentCount
        );
    }
}
