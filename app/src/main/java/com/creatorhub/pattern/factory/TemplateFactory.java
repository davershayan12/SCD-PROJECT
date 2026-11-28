package com.creatorhub.pattern.factory;

/**
 * Factory pattern: creates the right template from a type name. Adding a new
 * template type is a new case here plus a new class - no existing code needs
 * to change its behaviour (Open/Closed principle).
 */
public final class TemplateFactory {

    private TemplateFactory() {
    }

    public static ProjectTemplate create(String type) {
        if (type == null) {
            return new YouTubeTemplate();
        }
        switch (type.toLowerCase()) {
            case "reels":
                return new ReelsTemplate();
            case "short film":
            case "shortfilm":
                return new ShortFilmTemplate();
            case "youtube":
            default:
                return new YouTubeTemplate();
        }
    }
}
