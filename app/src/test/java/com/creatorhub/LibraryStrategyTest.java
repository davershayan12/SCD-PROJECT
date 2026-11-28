package com.creatorhub;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.creatorhub.data.model.Asset;
import com.creatorhub.data.model.AssetTag;
import com.creatorhub.data.model.AssetType;
import com.creatorhub.data.model.Folder;
import com.creatorhub.pattern.factory.AssetFactory;
import com.creatorhub.pattern.strategy.FilterStrategy;
import com.creatorhub.pattern.strategy.LibraryItem;
import com.creatorhub.pattern.strategy.SortStrategy;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

/** Strategy, Factory and Composite tests for the asset library (Phase 5). */
public class LibraryStrategyTest {

    private Asset asset(String name, AssetType type, AssetTag tag, long createdAt, long size) {
        Asset asset = AssetFactory.create(1L, null, name, "/tmp/" + name, size);
        asset.type = type;
        asset.tag = tag;
        asset.createdAt = createdAt;
        return asset;
    }

    private List<Asset> sample() {
        List<Asset> assets = new ArrayList<>();
        assets.add(asset("b-roll.mp4", AssetType.VIDEO, AssetTag.FOOTAGE, 100, 4000));
        assets.add(asset("song.mp3", AssetType.AUDIO, AssetTag.MUSIC, 300, 2000));
        assets.add(asset("thumb.png", AssetType.IMAGE, AssetTag.GRAPHICS, 200, 1000));
        assets.add(asset("brief.pdf", AssetType.DOCUMENT, AssetTag.REFERENCES, 400, 300));
        return assets;
    }

    @Test
    public void factoryDetectsTypeFromExtension() {
        assertEquals(AssetType.IMAGE, AssetType.fromFileName("clip.PNG"));
        assertEquals(AssetType.AUDIO, AssetType.fromFileName("track.m4a"));
        assertEquals(AssetType.VIDEO, AssetType.fromFileName("take.mov"));
        assertEquals(AssetType.DOCUMENT, AssetType.fromFileName("notes.txt"));
        assertEquals(AssetType.DOCUMENT, AssetType.fromFileName(null));
    }

    @Test
    public void filterByTypeKeepsOnlyMatching() {
        List<Asset> result = new FilterStrategy.ByType(AssetType.VIDEO).filter(sample());
        assertEquals(1, result.size());
        assertEquals("b-roll.mp4", result.get(0).name);
    }

    @Test
    public void filterByTagKeepsOnlyMatching() {
        List<Asset> result = new FilterStrategy.ByTag(AssetTag.MUSIC).filter(sample());
        assertEquals(1, result.size());
        assertEquals("song.mp3", result.get(0).name);
    }

    @Test
    public void filterByNameIsCaseInsensitive() {
        List<Asset> result = new FilterStrategy.ByName("SONG").filter(sample());
        assertEquals(1, result.size());
        assertEquals("song.mp3", result.get(0).name);
    }

    @Test
    public void composedFiltersUseAndSemantics() {
        FilterStrategy combined = new FilterStrategy.All(
                new FilterStrategy.ByType(AssetType.IMAGE),
                new FilterStrategy.ByName("thumb"));
        List<Asset> result = combined.filter(sample());
        assertEquals(1, result.size());
    }

    @Test
    public void sortStrategiesOrderCorrectly() {
        List<Asset> byName = new SortStrategy.ByName().sort(sample());
        assertEquals("b-roll.mp4", byName.get(0).name);

        List<Asset> byDate = new SortStrategy.ByDate().sort(sample());
        assertEquals("brief.pdf", byDate.get(0).name);

        List<Asset> bySize = new SortStrategy.BySize().sort(sample());
        assertEquals("b-roll.mp4", bySize.get(0).name);

        List<Asset> byType = new SortStrategy.ByType().sort(sample());
        assertEquals(AssetType.IMAGE, byType.get(0).type);
    }

    @Test
    public void compositeFolderHoldsNestedFoldersAndAssets() {
        Folder parent = new Folder(1L, null, "Footage");
        parent.id = 10;
        Folder child = new Folder(1L, 10L, "Day 1");
        child.id = 11;

        Asset inner = asset("take1.mp4", AssetType.VIDEO, AssetTag.FOOTAGE, 1, 100);
        inner.folderId = 11L;
        Asset outer = asset("logo.png", AssetType.IMAGE, AssetTag.GRAPHICS, 1, 100);
        outer.folderId = 10L;

        LibraryItem.FolderNode root = LibraryItem.buildTree(
                new ArrayList<>(java.util.Arrays.asList(parent, child)),
                new ArrayList<>(java.util.Arrays.asList(inner, outer)), null);

        assertTrue(root.isFolder());
        assertEquals(1, root.children.size()); // only the parent folder at root level

        LibraryItem.FolderNode parentNode = (LibraryItem.FolderNode) root.children.get(0);
        assertEquals(2, parentNode.children.size()); // child folder + logo.png
        assertEquals(2, parentNode.countAllAssets()); // logo.png + take1.mp4 nested
    }
}
