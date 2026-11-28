package com.creatorhub.ui.assets;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.creatorhub.R;
import com.creatorhub.data.model.Asset;
import com.creatorhub.data.model.AssetTag;
import com.creatorhub.data.model.AssetType;
import com.creatorhub.data.model.Folder;
import com.creatorhub.pattern.strategy.FilterStrategy;
import com.creatorhub.pattern.strategy.SortStrategy;
import com.creatorhub.util.FileUtils;
import com.creatorhub.viewmodel.AssetViewModel;
import com.google.android.material.textfield.TextInputEditText;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Drive-style library tab (Phase 5): folders (Composite), import from
 * camera / gallery / files, grid and list toggle, filter and sort
 * strategies, search, and previews.
 */
public class AssetLibraryFragment extends Fragment implements AssetAdapter.Listener {

    private static final String ARG_PROJECT_ID = "arg_project_id";

    private AssetViewModel viewModel;
    private AssetAdapter adapter;
    private TextView emptyView;
    private TextView breadcrumb;
    private TextInputEditText searchInput;

    private List<Folder> currentFolders = new ArrayList<>();
    private File pendingCameraFile;

    private final ActivityResultLauncher<Intent> pickContent =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getData() != null && result.getData().getData() != null) {
                    viewModel.importFromUri(requireContext(), result.getData().getData());
                }
            });

    private final ActivityResultLauncher<Uri> takePicture =
            registerForActivityResult(new ActivityResultContracts.TakePicture(), success -> {
                if (success && pendingCameraFile != null) {
                    viewModel.importCapturedFile(pendingCameraFile);
                    pendingCameraFile = null;
                }
            });

    private final ActivityResultLauncher<String> requestCameraPermission =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (granted) {
                    launchCamera();
                } else {
                    Toast.makeText(requireContext(), "Camera permission denied", Toast.LENGTH_SHORT).show();
                }
            });

    public static AssetLibraryFragment newInstance(long projectId) {
        AssetLibraryFragment fragment = new AssetLibraryFragment();
        Bundle args = new Bundle();
        args.putLong(ARG_PROJECT_ID, projectId);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_assets, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(AssetViewModel.class);
        adapter = new AssetAdapter(this);
        emptyView = view.findViewById(R.id.emptyAssets);
        breadcrumb = view.findViewById(R.id.assetBreadcrumb);
        searchInput = view.findViewById(R.id.assetSearch);

        RecyclerView list = view.findViewById(R.id.assetList);
        list.setAdapter(adapter);
        setListMode(true);

        // Grid / list toggle: same adapter, two layouts (remembered setting).
        ImageView toggle = view.findViewById(R.id.buttonViewToggle);
        boolean startAsGrid = com.creatorhub.util.SettingsUtil
                .defaultLibraryView(requireContext()) == 1;
        applyViewMode(startAsGrid ? AssetAdapter.VIEW_GRID : AssetAdapter.VIEW_LIST, toggle);
        toggle.setOnClickListener(v -> {
            int next = adapter.getViewMode() == AssetAdapter.VIEW_LIST
                    ? AssetAdapter.VIEW_GRID : AssetAdapter.VIEW_LIST;
            applyViewMode(next, toggle);
            com.creatorhub.util.SettingsUtil.setDefaultLibraryView(requireContext(),
                    next == AssetAdapter.VIEW_GRID ? 1 : 0);
        });
    }

    private void applyViewMode(int mode, ImageView toggle) {
        adapter.setViewMode(mode);
        setListMode(mode == AssetAdapter.VIEW_LIST);
        toggle.setImageResource(mode == AssetAdapter.VIEW_LIST
                ? R.drawable.ic_grid : R.drawable.ic_list);

        view.findViewById(R.id.buttonFilter).setOnClickListener(this::showFilterMenu);
        view.findViewById(R.id.buttonSort).setOnClickListener(this::showSortMenu);
        view.findViewById(R.id.buttonNewFolder).setOnClickListener(v -> showFolderDialog());

        view.findViewById(R.id.buttonImportCamera).setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA)
                    == PackageManager.PERMISSION_GRANTED) {
                launchCamera();
            } else {
                requestCameraPermission.launch(Manifest.permission.CAMERA);
            }
        });
        view.findViewById(R.id.buttonImportGallery).setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("image/*");
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            pickContent.launch(Intent.createChooser(intent, getString(R.string.import_gallery)));
        });
        view.findViewById(R.id.buttonImportFiles).setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("*/*");
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            pickContent.launch(Intent.createChooser(intent, getString(R.string.import_files)));
        });

        // Search as you type through the name filter strategy.
        searchInput.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
                viewModel.setFilter(new FilterStrategy.ByName(s.toString()));
            }
        });

        if (getArguments() != null) {
            viewModel.loadForProject(getArguments().getLong(ARG_PROJECT_ID));
        }

        viewModel.visibleAssets().observe(getViewLifecycleOwner(), assets -> {
            emptyView.setVisibility(
                    assets == null || assets.isEmpty() ? View.VISIBLE : View.GONE);
            submitAll(assets);
        });
        viewModel.folders().observe(getViewLifecycleOwner(), folders -> {
            currentFolders = folders == null ? new ArrayList<>() : folders;
            submitAll(viewModel.visibleAssets().getValue());
        });
        viewModel.currentFolderId().observe(getViewLifecycleOwner(), folderId ->
                breadcrumb.setText(folderId == null
                        ? getString(R.string.tab_assets) + " · root"
                        : getString(R.string.tab_assets) + " · inside folder"));
    }

    private void submitAll(List<Asset> assets) {
        Long folderId = viewModel.currentFolderId().getValue();
        List<Folder> visibleFolders = new ArrayList<>();
        for (Folder folder : currentFolders) {
            boolean match = folderId == null
                    ? folder.parentId == null
                    : folderId.equals(folder.parentId);
            if (match) {
                visibleFolders.add(folder);
            }
        }
        adapter.submit(visibleFolders, assets);
    }

    private void setListMode(boolean vertical) {
        RecyclerView list = requireView().findViewById(R.id.assetList);
        if (vertical) {
            list.setLayoutManager(new LinearLayoutManager(requireContext()));
        } else {
            list.setLayoutManager(new GridLayoutManager(requireContext(), 3));
        }
    }

    private void launchCamera() {
        pendingCameraFile = FileUtils.newImageFile(requireContext(), "assets");
        Uri photoUri = androidx.core.content.FileProvider.getUriForFile(requireContext(),
                requireContext().getPackageName() + ".fileprovider", pendingCameraFile);
        takePicture.launch(photoUri);
    }

    private void showFilterMenu(View anchor) {
        androidx.appcompat.widget.PopupMenu menu =
                new androidx.appcompat.widget.PopupMenu(requireContext(), anchor);
        menu.getMenu().add("All");
        for (AssetType type : AssetType.values()) {
            menu.getMenu().add("Type: " + type.name());
        }
        for (AssetTag tag : AssetTag.values()) {
            menu.getMenu().add("Tag: " + tag.name());
        }
        menu.setOnMenuItemClickListener(item -> {
            String choice = item.getTitle().toString();
            if (choice.equals("All")) {
                viewModel.setFilter(new FilterStrategy.NoFilter());
            } else if (choice.startsWith("Type: ")) {
                viewModel.setFilter(new FilterStrategy.ByType(
                        AssetType.valueOf(choice.substring(6))));
            } else if (choice.startsWith("Tag: ")) {
                viewModel.setFilter(new FilterStrategy.ByTag(
                        AssetTag.valueOf(choice.substring(5))));
            }
            return true;
        });
        menu.show();
    }

    private void showSortMenu(View anchor) {
        androidx.appcompat.widget.PopupMenu menu =
                new androidx.appcompat.widget.PopupMenu(requireContext(), anchor);
        menu.getMenu().add("Name");
        menu.getMenu().add("Date");
        menu.getMenu().add("Size");
        menu.getMenu().add("Type");
        menu.setOnMenuItemClickListener(item -> {
            switch (item.getTitle().toString()) {
                case "Name":
                    viewModel.setSort(new SortStrategy.ByName());
                    break;
                case "Date":
                    viewModel.setSort(new SortStrategy.ByDate());
                    break;
                case "Size":
                    viewModel.setSort(new SortStrategy.BySize());
                    break;
                case "Type":
                    viewModel.setSort(new SortStrategy.ByType());
                    break;
            }
            return true;
        });
        menu.show();
    }

    /** Creates a folder inside the current folder (Composite). */
    private void showFolderDialog() {
        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_add_folder, null, false);
        TextInputEditText input = dialogView.findViewById(R.id.inputFolderName);
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.add_folder)
                .setView(dialogView)
                .setPositiveButton(android.R.string.ok, (d, w) -> {
                    String name = input.getText() == null ? "" : input.getText().toString();
                    if (!name.trim().isEmpty()) {
                        viewModel.createFolder(name.trim());
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    // ---- AssetAdapter.Listener ----

    @Override
    public void onFolderClicked(Folder folder) {
        viewModel.openFolder(folder.id);
    }

    @Override
    public void onFolderLongClicked(Folder folder) {
        new AlertDialog.Builder(requireContext())
                .setTitle(folder.name)
                .setItems(new CharSequence[]{"Share folder files", "Delete folder"}, (d, w) -> {
                    if (w == 0) {
                        shareFolder(folder);
                    } else {
                        viewModel.deleteFolder(folder);
                    }
                })
                .show();
    }

    /** Shares every direct asset file of the folder (ACTION_SEND_MULTIPLE). */
    private void shareFolder(Folder folder) {
        com.creatorhub.repository.Repositories.runAsync(() -> {
            List<File> files = new ArrayList<>();
            for (Asset asset : viewModel.assetsForFolder(folder.id)) {
                File file = asset.path == null ? null : new File(asset.path);
                if (file != null && file.exists()) {
                    files.add(file);
                }
            }
            requireActivity().runOnUiThread(() -> com.creatorhub.util.ShareHelper
                    .shareMultiple(requireContext(), files, folder.name));
        });
    }

    @Override
    public void onAssetClicked(Asset asset) {
        Intent intent = new Intent(requireContext(), AssetPreviewActivity.class);
        intent.putExtra(AssetPreviewActivity.EXTRA_ASSET_ID, asset.id);
        startActivity(intent);
    }

    @Override
    public void onAssetLongClicked(Asset asset) {
        new AlertDialog.Builder(requireContext())
                .setTitle(asset.name)
                .setItems(new CharSequence[]{"Share", "Delete", "Change tag", "Move to root", "Attach to a shot"},
                        (dialog, which) -> {
                            switch (which) {
                                case 0:
                                    if (asset.path != null) {
                                        com.creatorhub.util.ShareHelper.shareSingle(requireContext(),
                                                new File(asset.path), asset.name);
                                    }
                                    break;
                                case 1:
                                    viewModel.delete(asset);
                                    break;
                                case 2:
                                    showTagPicker(asset);
                                    break;
                                case 3:
                                    viewModel.moveToFolder(asset, null);
                                    break;
                                case 4:
                                    showShotPicker(asset);
                                    break;
                            }
                        })
                .show();
    }

    /** Attaches the asset to one of the project's shots (one-shot fetch). */
    private void showShotPicker(Asset asset) {
        long projectId = getArguments() != null ? getArguments().getLong(ARG_PROJECT_ID) : -1;
        com.creatorhub.repository.Repositories.runAsync(() -> {
            List<com.creatorhub.data.model.Shot> shots = com.creatorhub.repository.AppRepositories
                    .get(requireContext().getApplicationContext()).shots().getForProject(projectId);
            requireActivity().runOnUiThread(() -> {
                if (shots.isEmpty()) {
                    Toast.makeText(requireContext(), "Add shots first", Toast.LENGTH_SHORT).show();
                    return;
                }
                String[] labels = new String[shots.size()];
                for (int i = 0; i < shots.size(); i++) {
                    labels[i] = (i + 1) + ". " + shots.get(i).description;
                }
                new AlertDialog.Builder(requireContext())
                        .setTitle("Attach to shot")
                        .setItems(labels, (d, w) ->
                                viewModel.attachToShot(asset, shots.get(w).id))
                        .show();
            });
        });
    }

    private void showTagPicker(Asset asset) {
        AssetTag[] tags = AssetTag.values();
        String[] names = new String[tags.length];
        for (int i = 0; i < tags.length; i++) {
            names[i] = tags[i].name();
        }
        new AlertDialog.Builder(requireContext())
                .setTitle("Tag")
                .setItems(names, (d, w) -> viewModel.setTag(asset, tags[w]))
                .show();
    }
}
