package com.creatorhub.ui.assets;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.creatorhub.R;
import com.creatorhub.data.model.Asset;
import com.creatorhub.data.model.AssetType;
import com.creatorhub.data.model.Folder;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter pattern: one adapter, two layouts. The same entries render as a
 * grid or as a list depending on the view mode.
 */
public class AssetAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    public static final int VIEW_GRID = 0;
    public static final int VIEW_LIST = 1;

    /** Folders and assets are both entries; click events name their type. */
    public interface Listener {
        void onFolderClicked(Folder folder);

        void onFolderLongClicked(Folder folder);

        void onAssetClicked(Asset asset);

        void onAssetLongClicked(Asset asset);
    }

    private static final int TYPE_FOLDER = 2;

    private final List<Object> entries = new ArrayList<>();
    private final Listener listener;
    private int viewMode = VIEW_LIST;

    public AssetAdapter(Listener listener) {
        this.listener = listener;
    }

    /** Submits the current page of the library: folders first, then assets. */
    public void submit(List<Folder> folders, List<Asset> assets) {
        entries.clear();
        if (folders != null) {
            entries.addAll(folders);
        }
        if (assets != null) {
            entries.addAll(assets);
        }
        notifyDataSetChanged();
    }

    public void setViewMode(int mode) {
        viewMode = mode;
        notifyDataSetChanged();
    }

    public int getViewMode() {
        return viewMode;
    }

    @Override
    public int getItemViewType(int position) {
        if (viewMode == VIEW_GRID) {
            return entries.get(position) instanceof Folder ? TYPE_FOLDER : VIEW_GRID;
        }
        return entries.get(position) instanceof Folder ? TYPE_FOLDER : VIEW_LIST;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        int layout = viewType == VIEW_GRID ? R.layout.item_asset_grid : R.layout.item_asset_list;
        View view = LayoutInflater.from(parent.getContext()).inflate(layout, parent, false);
        if (viewType == VIEW_GRID) {
            return new Holder(view, false);
        }
        return new Holder(view, viewType == VIEW_LIST);
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder genericHolder, int position) {
        Holder holder = (Holder) genericHolder;
        Object entry = entries.get(position);

        String name;
        String meta;
        int icon;
        boolean isFolder = entry instanceof Folder;
        if (isFolder) {
            Folder folder = (Folder) entry;
            name = folder.name;
            meta = "Folder";
            icon = R.drawable.ic_folder;
        } else {
            Asset asset = (Asset) entry;
            name = asset.name;
            meta = (asset.type == null ? "" : asset.type.name().toLowerCase()) + " · "
                    + (asset.size > 0 ? asset.size / 1024 + " KB" : "?");
            icon = iconFor(asset.type);
        }
        holder.name.setText(name);
        holder.meta.setText(meta);
        holder.icon.setImageResource(icon);

        holder.itemView.setOnClickListener(v -> {
            if (isFolder) {
                listener.onFolderClicked((Folder) entry);
            } else {
                listener.onAssetClicked((Asset) entry);
            }
        });
        holder.itemView.setOnLongClickListener(v -> {
            if (isFolder) {
                listener.onFolderLongClicked((Folder) entry);
            } else {
                listener.onAssetLongClicked((Asset) entry);
            }
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return entries.size();
    }

    private static int iconFor(AssetType type) {
        if (type == null) {
            return R.drawable.ic_file;
        }
        switch (type) {
            case IMAGE:
                return R.drawable.ic_image;
            case AUDIO:
                return R.drawable.ic_audio;
            case VIDEO:
                return R.drawable.ic_video;
            default:
                return R.drawable.ic_file;
        }
    }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView name;
        final TextView meta;
        final ImageView icon;

        Holder(@NonNull View itemView, boolean listStyle) {
            super(itemView);
            name = itemView.findViewById(R.id.assetName);
            meta = itemView.findViewById(R.id.assetMeta);
            icon = itemView.findViewById(R.id.assetIcon);
        }
    }
}
