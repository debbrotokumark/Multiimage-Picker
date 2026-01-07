package com.dkk.multipleimagepicker;

import static com.sangcomz.fishbun.FishBun.INTENT_PATH;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.dkk.multipleimagepicker.Data.UriEntity;
import com.dkk.multipleimagepicker.Data.UriViewModel;
import com.sangcomz.fishbun.FishBun;
import com.sangcomz.fishbun.adapter.image.impl.GlideAdapter;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private static final int PICK_IMAGES_REQUEST = 6066;
    private static final int FULLSCREEN_REQUEST = 9090;

    private RecyclerView recyclerViewPickImage;
    private PickedImageAdapter adapter;
    private UriViewModel vm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        vm = new ViewModelProvider(this).get(UriViewModel.class);

        recyclerViewPickImage = findViewById(R.id.recyclerViewPickImage);
        recyclerViewPickImage.setLayoutManager(
                new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        );
        recyclerViewPickImage.setHasFixedSize(true);

        adapter = new PickedImageAdapter(
                this,
                () -> FishBun.with(MainActivity.this)
                        .setImageAdapter(new GlideAdapter())
                        .startAlbumWithOnActivityResult(PICK_IMAGES_REQUEST),
                (clickedIndex) -> {
                    Intent i = new Intent(MainActivity.this, FullScreenImageActivity.class);
                        i.putExtra("CurrentIndex",clickedIndex);
                    startActivityForResult(i, FULLSCREEN_REQUEST);
                },
                (clickedIndex) -> {
                    vm.deleteById(clickedIndex);
                }
        );

        recyclerViewPickImage.setAdapter(adapter);

        vm.getAllUris().observe(this, list -> {
            // remove deleted-from-gallery items from Room
//            for (UriEntity e : list) {
//                Uri u = Uri.parse(e.getUri());
//                if (!uriExists(u)) {
//                    vm.delete(e); // delete from Room
//                }
//            }

            adapter.submitList(list); // update UI
        });

    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGES_REQUEST && resultCode == RESULT_OK && data != null) {
            ArrayList<Uri> picked = data.getParcelableArrayListExtra(INTENT_PATH);
            if (picked != null) {
                for (Uri u : picked) {
                    //========================================================================
                    //                vm.insert(u.toString()); method -one
                    //========================================================================

                    //method two

                    String localPath = copyToPrivateStorage(u);

                    if (localPath != null) {
                        Log.d("imagepathLink",localPath);
                        vm.insert(localPath);
                    }

                }
            }
        }

        if (requestCode == FULLSCREEN_REQUEST && resultCode == RESULT_OK && data != null) {
            // handle your fullscreen update if needed
        }
    }
    private boolean uriExists(Uri uri) {
        try {
            return getContentResolver().openInputStream(uri) != null;
        } catch (Exception e) {
            return false;
        }
    }
    private String copyToPrivateStorage(Uri uri) {
        try (InputStream in = getContentResolver().openInputStream(uri)) {
            if (in == null) return null;

            File dir = new File(getFilesDir(), "pending_uploads"); // private internal folder
            if (!dir.exists()) dir.mkdirs();

            String fileName = "img_" + System.currentTimeMillis() + ".jpg";
            File outFile = new File(dir, fileName);

            try (OutputStream out = new FileOutputStream(outFile)) {
                byte[] buf = new byte[8192];
                int len;
                while ((len = in.read(buf)) != -1) out.write(buf, 0, len);
                out.flush();
            }

            return outFile.getAbsolutePath(); // store this in Room
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        vm.refresh();
    }
}
