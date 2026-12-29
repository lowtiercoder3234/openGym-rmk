package ch.duartesantos.opengym.media;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.pm.PackageManager;
import android.content.res.AssetFileDescriptor;
import android.database.Cursor;
import android.net.Uri;
import android.os.Binder;
import android.os.Process;

import java.io.FileNotFoundException;
import java.io.IOException;

/** Read-only: content://ch.duartesantos.opengym.media/0001.mp4 */
public class MediaProvider extends ContentProvider {
    @Override
    public AssetFileDescriptor openAssetFile(Uri uri, String mode) throws FileNotFoundException {
        int caller = Binder.getCallingUid();
        if (getContext().getPackageManager().checkSignatures(caller, Process.myUid()) != PackageManager.SIGNATURE_MATCH) {
            throw new SecurityException("not Opengym");
        }
        String name = uri.getLastPathSegment();
        if (!"r".equals(mode) || name == null || !name.matches("\\d{4,5}\\.mp4")) {
            throw new FileNotFoundException(String.valueOf(uri));
        }
        try {
            // mp4 assets are stored uncompressed, so they can be handed out as they are.
            return getContext().getAssets().openFd("clip/" + name);
        } catch (IOException e) {
            throw new FileNotFoundException(name);
        }
    }

    @Override public boolean onCreate() { return true; }
    @Override public String getType(Uri uri) { return "video/mp4"; }
    @Override public Cursor query(Uri u, String[] p, String s, String[] a, String o) { return null; }
    @Override public Uri insert(Uri u, ContentValues v) { return null; }
    @Override public int delete(Uri u, String s, String[] a) { return 0; }
    @Override public int update(Uri u, ContentValues v, String s, String[] a) { return 0; }
}
