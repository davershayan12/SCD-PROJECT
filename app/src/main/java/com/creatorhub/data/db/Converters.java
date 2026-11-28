package com.creatorhub.data.db;

import androidx.room.TypeConverter;

import com.creatorhub.data.model.AssetTag;
import com.creatorhub.data.model.AssetType;
import com.creatorhub.data.model.ChecklistCategory;
import com.creatorhub.data.model.Status;

/** Room converters that store enums as ordinals. */
public class Converters {

    @TypeConverter
    public static int statusToInt(Status status) {
        return status == null ? 0 : status.ordinal();
    }

    @TypeConverter
    public static Status intToStatus(int value) {
        Status[] all = Status.values();
        return all[Math.max(0, Math.min(value, all.length - 1))];
    }

    @TypeConverter
    public static int assetTypeToInt(AssetType type) {
        return type == null ? 0 : type.ordinal();
    }

    @TypeConverter
    public static AssetType intToAssetType(int value) {
        AssetType[] all = AssetType.values();
        return all[Math.max(0, Math.min(value, all.length - 1))];
    }

    @TypeConverter
    public static int assetTagToInt(AssetTag tag) {
        return tag == null ? -1 : tag.ordinal();
    }

    @TypeConverter
    public static AssetTag intToAssetTag(int value) {
        if (value < 0) {
            return null;
        }
        AssetTag[] all = AssetTag.values();
        return value < all.length ? all[value] : null;
    }

    @TypeConverter
    public static int categoryToInt(ChecklistCategory category) {
        return category == null ? 0 : category.ordinal();
    }

    @TypeConverter
    public static ChecklistCategory intToCategory(int value) {
        ChecklistCategory[] all = ChecklistCategory.values();
        return all[Math.max(0, Math.min(value, all.length - 1))];
    }
}
