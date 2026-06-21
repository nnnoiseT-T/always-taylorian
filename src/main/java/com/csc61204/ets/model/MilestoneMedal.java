package com.csc61204.ets.model;

import java.time.LocalDateTime;

/** Milestone medal. */
public class MilestoneMedal {

    private final String category;
    private final MedalTier tier;
    private final String description;
    private final boolean earned;
    private final LocalDateTime earnedAt;

    public MilestoneMedal(
            String category,
            MedalTier tier,
            String description,
            boolean earned,
            LocalDateTime earnedAt
    ) {
        this.category = category;
        this.tier = tier;
        this.description = description;
        this.earned = earned;
        this.earnedAt = earnedAt;
    }

    public String getCategory() {
        return category;
    }

    public MedalTier getTier() {
        return tier;
    }

    public String getTitle() {
        return category + " " + tier.getLabel();
    }

    public String getDescription() {
        return description;
    }

    public boolean isEarned() {
        return earned;
    }

    public LocalDateTime getEarnedAt() {
        return earnedAt;
    }

    public String getDisplayIcon() {
        return earned ? tier.getIcon() : "🔒";
    }
}
