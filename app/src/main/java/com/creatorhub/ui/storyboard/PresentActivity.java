package com.creatorhub.ui.storyboard;

import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import com.creatorhub.R;
import com.creatorhub.data.model.Shot;
import com.creatorhub.pattern.iterator.FrameIterator;
import com.creatorhub.repository.AppRepositories;
import com.creatorhub.repository.Repositories;

import java.io.File;
import java.util.List;

/**
 * Present mode (Phase 7): full-screen swipe through the frames with
 * ViewPager2, stepping with {@link FrameIterator} (Iterator pattern).
 */
public class PresentActivity extends AppCompatActivity {

    public static final String EXTRA_PROJECT_ID = "extra_project_id";

    private TextView positionView;
    private List<Shot> frames;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_present);

        positionView = findViewById(R.id.presentPosition);
        long projectId = getIntent().getLongExtra(EXTRA_PROJECT_ID, -1);

        Repositories.runAsync(() -> {
            List<Shot> loaded = AppRepositories.get(getApplicationContext())
                    .shots().getForProject(projectId);
            runOnUiThread(() -> {
                if (loaded == null || loaded.isEmpty()) {
                    Toast.makeText(this, "No frames to present", Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }
                frames = loaded;
                setUpPager();
            });
        });
    }

    private void setUpPager() {
        // Iterator pattern: the position label walks the frames in order.
        FrameIterator iterator = new FrameIterator(frames);
        ViewPager2 pager = findViewById(R.id.presentPager);
        pager.setAdapter(new FramePagerAdapter(this));
        pager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                showPosition(position);
            }
        });
        positionView.setText("1 / " + iterator.size());
    }

    /** Advances a fresh iterator to the current page and prints "n / total". */
    private void showPosition(int page) {
        FrameIterator fresh = new FrameIterator(frames);
        while (fresh.position() < page && fresh.hasNext()) {
            fresh.next();
        }
        positionView.setText((fresh.position() + 1) + " / " + fresh.size());
    }

    private class FramePagerAdapter extends FragmentStateAdapter {

        FramePagerAdapter(@NonNull FragmentActivity activity) {
            super(activity);
        }

        @NonNull
        @Override
        public Fragment createFragment(int position) {
            return FramePageFragment.newInstance(frames.get(position), position + 1, frames.size());
        }

        @Override
        public int getItemCount() {
            return frames.size();
        }
    }

    /** One full-screen frame page. */
    public static class FramePageFragment extends Fragment {

        private static final String ARG_IMAGE = "arg_image";
        private static final String ARG_CAPTION = "arg_caption";
        private static final String ARG_DURATION = "arg_duration";

        static FramePageFragment newInstance(Shot shot, int number, int total) {
            FramePageFragment fragment = new FramePageFragment();
            Bundle args = new Bundle();
            args.putString(ARG_IMAGE, shot.imagePath);
            args.putString(ARG_CAPTION, (shot.caption == null || shot.caption.isEmpty()
                    ? shot.description : shot.caption) + "  (frame " + number + ")");
            args.putInt(ARG_DURATION, shot.durationSec);
            fragment.setArguments(args);
            return fragment;
        }

        @Override
        public View onCreateView(@NonNull LayoutInflater inflater,
                                 ViewGroup container,
                                 Bundle savedInstanceState) {
            return inflater.inflate(R.layout.fragment_present_frame, container, false);
        }

        @Override
        public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
            ImageView image = view.findViewById(R.id.presentImage);
            TextView caption = view.findViewById(R.id.presentCaption);
            TextView duration = view.findViewById(R.id.presentDuration);

            Bundle args = getArguments();
            if (args != null) {
                caption.setText(args.getString(ARG_CAPTION));
                duration.setText(args.getInt(ARG_DURATION) + "s");
                String path = args.getString(ARG_IMAGE);
                if (path != null && new File(path).exists()) {
                    image.setImageBitmap(BitmapFactory.decodeFile(path));
                } else {
                    image.setImageResource(R.drawable.ic_launcher_foreground);
                }
            }
        }
    }
}
