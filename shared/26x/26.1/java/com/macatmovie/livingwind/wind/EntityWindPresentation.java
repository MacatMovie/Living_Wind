package com.macatmovie.livingwind.wind;

/** Presentation-only grouping; config paths and network fields remain stable. */
public final class EntityWindPresentation {
    private EntityWindPresentation() {}
    public static String group(String key) {
        return switch (key) {
            case "players", "playerGroundedMultiplier", "playerMultiplier", "playerGroundWindThreshold", "playerAirWindThreshold", "playerGroundedWindMode", "playerDirectionalMultiplier" -> "entityPlayers";
            case "mobs", "mobGroundedMultiplier", "mobMultiplier", "mobGroundedWindMode", "mobDirectionalMultiplier" -> "entityMobs";
            case "projectiles", "projectileMultiplier", "boats", "boatMultiplier", "droppedItems", "droppedItemMultiplier" -> "entityOther";
            case "clearWeatherMultiplier", "rainMultiplier", "thunderMultiplier" -> "entityWeather";
            case "entityBlacklist", "entityMultipliers", "projectileBlacklist", "entityBlacklistExceptions", "projectileBlacklistExceptions", "serverShelterBlockOverrides" -> "entityFilters";
            case "enabled", "checkShelter", "playerDirectionalWind" -> "entityGeneral";
            default -> "entityGeneral";
        };
    }
    public static boolean weatherBlock(String key) {
        return "windVanePointsDownwind".equals(key) || "windmillPointsDownwind".equals(key);
    }
    public static String directionLabel(boolean downwind) { return downwind ? "With Wind" : "Into Wind"; }
}
