package com.dkk.multipleimagepicker;

import android.os.Bundle;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.dkk.multipleimagepicker.Data.UriEntity;
import com.dkk.multipleimagepicker.Data.UriViewModel;

import java.io.File;
import java.util.ArrayList;

public class FullScreenImageActivity extends AppCompatActivity {

    private ImageView imgFull, btnPrev, btnNext, btnDelete, btnClose;

    private int pos = 0;
    private final ArrayList<UriEntity> images = new ArrayList<>();
    private UriViewModel vm;

    // ✅ swipe detector
    private GestureDetector gestureDetector;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_full_screen_image);

        imgFull = findViewById(R.id.imgFull);
        btnPrev = findViewById(R.id.btnPrev);
        btnNext = findViewById(R.id.btnNext);
        btnDelete = findViewById(R.id.btnDelete);
        btnClose = findViewById(R.id.btnClose);

        pos = getIntent().getIntExtra("CurrentIndex", 0);

        vm = new ViewModelProvider(this).get(UriViewModel.class);

        // ✅ init swipe detector
        gestureDetector = new GestureDetector(this, new GestureDetector.SimpleOnGestureListener() {
            private static final int SWIPE_THRESHOLD = 100;
            private static final int SWIPE_VELOCITY_THRESHOLD = 100;

            @Override
            public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
                if (e1 == null || e2 == null) return false;

                float diffX = e2.getX() - e1.getX();
                float diffY = e2.getY() - e1.getY();

                // only horizontal swipe
                if (Math.abs(diffX) > Math.abs(diffY)
                        && Math.abs(diffX) > SWIPE_THRESHOLD
                        && Math.abs(velocityX) > SWIPE_VELOCITY_THRESHOLD) {

                    if (diffX > 0) {
                        // ✅ swipe RIGHT -> previous
                        goPrev();
                    } else {
                        // ✅ swipe LEFT -> next
                        goNext();
                    }
                    return true;
                }
                return false;
            }

            @Override
            public boolean onDown(MotionEvent e) {
                return true;
            }
        });

        // ✅ attach touch to image (or root layout)
        imgFull.setOnTouchListener((v, event) -> gestureDetector.onTouchEvent(event));

        // ✅ Observe images from Room
        vm.getAllUris().observe(this, list -> {
            images.clear();
            images.addAll(list);

            if (images.isEmpty()) {
                finish();
                return;
            }

            if (pos < 0) pos = 0;
            if (pos >= images.size()) pos = images.size() - 1;

            showImage();
        });

        btnPrev.setOnClickListener(v -> goPrev());
        btnNext.setOnClickListener(v -> goNext());

        btnDelete.setOnClickListener(v -> {
            if (images == null || images.isEmpty()) return;
            if (pos < 0 || pos >= images.size()) return;

            UriEntity entity = images.get(pos);

            // 1) delete the file first
            deleteLocalFile(entity.getUri()); // entity.getUri() contains local file path

            // 2) delete from Room
            vm.delete(entity);

            // 3) adjust pos
            int newSize = images.size() - 1; // after deletion expected size
            if (pos >= newSize) pos = newSize - 1;
            if (pos < 0) pos = 0;
        });


        btnClose.setOnClickListener(v -> finish());
    }
    private void deleteLocalFile(String path) {
        try {
            if (path == null || path.trim().isEmpty()) return;

            File file = new File(path);
            if (file.exists()) {
                boolean deleted = file.delete();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void goPrev() {
        if (pos > 0) {
            pos--;
            showImage();
        }
    }

    private void goNext() {
        if (pos < images.size() - 1) {
            pos++;
            showImage();
        }
    }

    private void showImage() {
        if (images.isEmpty()) {
            btnPrev.setVisibility(View.GONE);
            btnNext.setVisibility(View.GONE);
            return;
        }

        UriEntity entity = images.get(pos);

//        Glide.with(this)
//                .load(entity.getUri())
//                .into(imgFull);
//

        Glide.with(this)
                .load(new File(entity.getUri())) // entity.getUri() = local file path
                .placeholder(R.drawable.ic_launcher_background)
                .error(R.drawable.ic_launcher_foreground)
                .into(imgFull);

        btnPrev.setAlpha(pos == 0 ? 0.3f : 1f);
        btnNext.setAlpha(pos == images.size() - 1 ? 0.3f : 1f);
    }
}
