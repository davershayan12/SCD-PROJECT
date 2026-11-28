package com.creatorhub.pattern.strategy;

import com.creatorhub.data.model.Asset;
import com.creatorhub.data.model.Folder;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Composite pattern for the library: a {@link LibraryFolderNode} holds other
 * folders and asset leaves, so callers can treat single files and whole
 * folders the same way.
 */
public interface LibraryItem {

    String getName();

    boolean isFolder();

    /** Leaf: wraps one {@link Asset}. */
    class AssetLeaf implements LibraryItem {
        public final Asset asset;

        public AssetLeaf(Asset asset) {
            this.asset = asset;
        }

        @Override
        public String getName() {
            return asset.name;
        }

        @Override
        public boolean isFolder() {
            return false;
        }
    }

    /** Composite: holds children (folders inside folders). */
    class FolderNode implements LibraryItem {
        public final Folder folder;
        public final List<LibraryItem> children = new ArrayList<>();

        public FolderNode(Folder folder) {
            this.folder = folder;
        }

        @Override
        public String getName() {
            return folder.name;
        }

        @Override
        public boolean isFolder() {
            return true;
        }

        public void add(LibraryItem child) {
            children.add(child);
        }

        /** Counts every asset in this folder and all nested folders. */
        public int countAllAssets() {
            int count = 0;
            for (LibraryItem child : children) {
                if (child instanceof AssetLeaf) {
                    count++;
                } else if (child instanceof FolderNode) {
                    count += ((FolderNode) child).countAllAssets();
                }
            }
            return count;
        }
    }

    /**
     * Builds the tree from flat DAO results. {@code parentId} is the id of the
     * folder to expand, or null for the library root.
     */
    static FolderNode buildTree(List<Folder> folders, List<Asset> assets, Long parentId) {
        Map<Long, FolderNode> nodes = new HashMap<>();
        FolderNode root = new FolderNode(new Folder(0, parentId, "root"));
        for (Folder folder : folders) {
            nodes.put(folder.id, new FolderNode(folder));
        }
        for (Folder folder : folders) {
            FolderNode node = nodes.get(folder.id);
            FolderNode parent = folder.parentId == null ? root : nodes.get(folder.parentId);
            if (parent == null) {
                parent = root;
            }
            parent.add(node);
        }
        for (Asset asset : assets) {
            FolderNode parent = asset.folderId == null ? root : nodes.get(asset.folderId);
            if (parent == null) {
                parent = root;
            }
            parent.add(new AssetLeaf(asset));
        }
        return root;
    }
}
