package com.creatorhub.data.model;

/** Library asset types, created by {@link com.creatorhub.pattern.factory.AssetFactory}. */
public enum AssetType {
    IMAGE,
    AUDIO,
    VIDEO,
    DOCUMENT;

    /** Maps a file extension to an asset type; unknown extensions become documents. */
    public static AssetType fromFileName(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            return DOCUMENT;
        }
        String ext = fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase();
        switch (ext) {
            case "jpg":
            case "jpeg":
            case "png":
            case "gif":
            case "webp":
                return IMAGE;
            case "mp3":
            case "wav":
            case "ogg":
            case "m4a":
            case "flac":
                return AUDIO;
            case "mp4":
            case "mov":
            case "mkv":
            case "webm":
            case "3gp":
                return VIDEO;
            default:
                return DOCUMENT;
        }
    }
}
