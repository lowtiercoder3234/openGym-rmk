package ch.duartesantos.opengym;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.net.Uri;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebView;

import com.getcapacitor.Bridge;
import com.getcapacitor.BridgeWebViewClient;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * Exercise clips are not in this APK: they come from the Opengym Media app. Without it the
 * request goes on as usual, fails, and the page shows the still picture.
 */
class MediaPackWebViewClient extends BridgeWebViewClient {
    private static final String PREFIX = "/exercise-media/clip/";
    private final Context context;

    MediaPackWebViewClient(Bridge bridge, Context context) {
        super(bridge);
        this.context = context.getApplicationContext();
    }

    @Override
    public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
        String path = request.getUrl().getPath();
        if (path != null && "localhost".equals(request.getUrl().getHost()) && path.startsWith(PREFIX)) {
            WebResourceResponse clip = fromPack(request, path.substring(PREFIX.length()));
            if (clip != null) return clip;
        }
        return super.shouldInterceptRequest(view, request);
    }

    private WebResourceResponse fromPack(WebResourceRequest request, String name) {
        if (!name.matches("\\d{4,5}\\.mp4")) return null;
        try {
            AssetFileDescriptor fd = context.getContentResolver().openAssetFileDescriptor(
                    Uri.parse("content://ch.duartesantos.opengym.media/" + name), "r");
            if (fd == null) return null;
            long total = fd.getLength();
            InputStream in = fd.createInputStream();
            Map<String, String> headers = new HashMap<>();
            headers.put("Accept-Ranges", "bytes");
            headers.put("Cache-Control", "no-cache");
            String range = request.getRequestHeaders().get("Range");
            if (range == null) range = request.getRequestHeaders().get("range");
            if (range == null || !range.startsWith("bytes=")) {
                return new WebResourceResponse("video/mp4", null, 200, "OK", headers, in);
            }
            // As Capacitor's own server does it: the whole stream, the WebView skips to the range.
            String[] parts = range.substring(6).split("-");
            long from = Long.parseLong(parts[0]);
            long to = parts.length > 1 ? Long.parseLong(parts[1]) : total - 1;
            headers.put("Content-Range", "bytes " + from + "-" + to + "/" + total);
            return new WebResourceResponse("video/mp4", null, 206, "Partial Content", headers, in);
        } catch (Exception e) {
            return null; // not installed, other key, or no such clip
        }
    }
}
