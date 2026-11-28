package com.creatorhub.pattern.factory;

import com.creatorhub.data.model.Asset;
import com.creatorhub.data.model.AssetTag;
import com.creatorhub.data.model.AssetType;

/**
 * Factory pattern: builds library assets from a file name, deciding the type
 * from the extension and defaulting the tag.
 */
public final class AssetFactory {

    private AssetFactory() {
    }

    /**
     * @param path absolute path of the file copied into app storage.
     * @param size file size in bytes, or 0 when unknown.
     */
    public static Asset create(long projectId, Long folderId, String name, String path, long size) {
        Asset asset = new Asset();
        asset.projectId = projectId;
        asset.folderId = folderId;
        asset.name = name;
        asset.path = path;
        asset.size = size;
        asset.type = AssetType.fromFileName(name);
        asset.tag = defaultTag(asset.type);
        return asset;
    }

    /** Sensible default tag for each type; the user can change it later. */
    public static AssetTag defaultTag(AssetType type) {
        switch (type) {
            case VIDEO:
                return AssetTag.FOOTAGE;
            case AUDIO:
                return AssetTag.MUSIC;
            default:
                return AssetTag.GRAPHICS;
        }
    }
}
