package com.jammock.simulator;

import android.app.Activity;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.webkit.DownloadListener;
import android.webkit.JavascriptInterface;
import android.webkit.MimeTypeMap;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.Toast;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class MainActivity extends Activity {
    private static final String APP_HOST = "appassets.androidplatform.net";
    private static final String START_URL = "https://" + APP_HOST + "/index.html";
    private static final int REQ_FILE_CHOOSER = 1001;
    private static final int REQ_SAVE_FILE = 1002;

    private FrameLayout root;
    private WebView webView;
    private ValueCallback<Uri[]> fileCallback;
    private byte[] pendingSaveBytes;
    private String pendingSaveMime;
    private long lastBackAt = 0L;
    private boolean examFullscreen = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            requestWindowFeature(Window.FEATURE_NO_TITLE);
        } catch (Throwable ignored) {}

        root = new FrameLayout(this);
        root.setBackgroundColor(0xFF1B5E99);
        webView = new WebView(this);
        root.addView(webView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        setContentView(root);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            root.setOnApplyWindowInsetsListener((v, insets) -> {
                if (examFullscreen) {
                    v.setPadding(0, 0, 0, 0);
                } else {
                    android.graphics.Insets bars = insets.getInsets(
                            WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                    v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
                }
                return insets;
            });
        } else {
            root.setFitsSystemWindows(true);
        }

        configureWebView();

        if (savedInstanceState != null) {
            webView.restoreState(savedInstanceState);
        } else {
            webView.loadUrl(START_URL);
        }

        try {
            Window w = getWindow();
            if (w != null) {
                // Screenshots allowed before and after exam; FLAG_SECURE is turned on only when exam starts.
                w.clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
                w.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.VANILLA_ICE_CREAM) {
                    w.setStatusBarColor(0xFF1B5E99);
                }
            }
        } catch (Throwable ignored) {}

        root.post(this::disableImmersiveMode);
    }

    private void enableImmersiveMode() {
        examFullscreen = true;
        try {
            Window window = getWindow();
            if (window == null) return;
            View decor = window.peekDecorView();
            if (decor == null) return;

            window.addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
            window.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && Build.VERSION.SDK_INT < 35) {
                WindowManager.LayoutParams lp = window.getAttributes();
                lp.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
                window.setAttributes(lp);
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                if (root != null) {
                    root.setPadding(0, 0, 0, 0);
                    root.requestApplyInsets();
                }
                WindowInsetsController controller = decor.getWindowInsetsController();
                if (controller != null) {
                    controller.hide(WindowInsets.Type.statusBars() | WindowInsets.Type.navigationBars());
                    controller.setSystemBarsBehavior(
                            WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
                }
            } else {
                decor.setSystemUiVisibility(
                        View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
            }
        } catch (Throwable ignored) {}
    }

    private void disableImmersiveMode() {
        examFullscreen = false;
        try {
            Window window = getWindow();
            if (window == null) return;
            View decor = window.peekDecorView();
            if (decor == null) return;

            window.clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
            window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && Build.VERSION.SDK_INT < 35) {
                WindowManager.LayoutParams lp = window.getAttributes();
                lp.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_DEFAULT;
                window.setAttributes(lp);
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                WindowInsetsController controller = decor.getWindowInsetsController();
                if (controller != null) {
                    controller.show(WindowInsets.Type.statusBars() | WindowInsets.Type.navigationBars());
                    controller.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_DEFAULT);
                    controller.setSystemBarsAppearance(0, WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS);
                }
                if (root != null) root.requestApplyInsets();
            } else {
                decor.setSystemUiVisibility(View.SYSTEM_UI_FLAG_VISIBLE);
            }
        } catch (Throwable ignored) {}
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus && webView != null) {
            webView.post(examFullscreen ? this::enableImmersiveMode : this::disableImmersiveMode);
        }
    }

    private void configureWebView() {
        WebSettings s = webView.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(true);
        s.setUseWideViewPort(true);
        s.setLoadWithOverviewMode(true);
        s.setSupportZoom(false);
        s.setBuiltInZoomControls(false);
        s.setDisplayZoomControls(false);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        s.setCacheMode(WebSettings.LOAD_DEFAULT);

        webView.addJavascriptInterface(new DownloadBridge(), "AndroidBridge");

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                if (uri == null) return null;
                String host = uri.getHost();
                String path = uri.getPath() == null ? "" : uri.getPath();

                if (APP_HOST.equalsIgnoreCase(host)) {
                    String assetPath = path.startsWith("/") ? path.substring(1) : path;
                    if (assetPath.isEmpty()) assetPath = "index.html";
                    return serveAsset("www/" + assetPath);
                }

                // Serve bundled PDF.js and jsPDF offline on first launch
                if ("cdnjs.cloudflare.com".equalsIgnoreCase(host)) {
                    if (path.endsWith("/pdf.min.js")) {
                        return serveAsset("www/vendor/pdf.min.js");
                    } else if (path.endsWith("/pdf.worker.min.js")) {
                        return serveAsset("www/vendor/pdf.worker.min.js");
                    } else if (path.endsWith("/jspdf.umd.min.js")) {
                        return serveAsset("www/vendor/jspdf.umd.min.js");
                    } else if (path.endsWith("/jspdf.plugin.autotable.min.js")) {
                        return serveAsset("www/vendor/jspdf.plugin.autotable.min.js");
                    } else if (path.endsWith("/pdf-lib.min.js")) {
                        return serveAsset("www/vendor/pdf-lib.min.js");
                    }
                }
                return super.shouldInterceptRequest(view, request);
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                if (uri != null && APP_HOST.equalsIgnoreCase(uri.getHost())) {
                    return false;
                }
                if (uri != null && ("http".equals(uri.getScheme()) || "https".equals(uri.getScheme()))) {
                    try {
                        startActivity(new Intent(Intent.ACTION_VIEW, uri));
                    } catch (Exception ignored) {}
                    return true;
                }
                return false;
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                injectAndroidHelpers();
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback, FileChooserParams params) {
                if (fileCallback != null) {
                    fileCallback.onReceiveValue(null);
                }
                fileCallback = callback;
                try {
                    Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
                    intent.addCategory(Intent.CATEGORY_OPENABLE);
                    intent.setType("*/*");
                    String[] accepts = params.getAcceptTypes();
                    boolean wantsPdf = false;
                    boolean wantsJson = false;
                    if (accepts != null) {
                        for (String a : accepts) {
                            if (a == null) continue;
                            String low = a.toLowerCase(Locale.ROOT);
                            if (low.contains("pdf")) wantsPdf = true;
                            if (low.contains("json") || low.contains("text")) wantsJson = true;
                        }
                    }
                    if (wantsPdf && !wantsJson) {
                        intent.setType("application/pdf");
                    } else if (wantsPdf || wantsJson) {
                        intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{
                                "application/pdf", "application/json", "text/plain", "application/octet-stream"
                        });
                    }
                    startActivityForResult(Intent.createChooser(intent, "Choose file"), REQ_FILE_CHOOSER);
                } catch (Exception e) {
                    fileCallback = null;
                    Toast.makeText(MainActivity.this, "Could not open file picker", Toast.LENGTH_SHORT).show();
                    return false;
                }
                return true;
            }
        });

        webView.setDownloadListener(new DownloadListener() {
            @Override
            public void onDownloadStart(String url, String userAgent, String contentDisposition, String mimeType, long contentLength) {
                if (url != null && url.startsWith("data:")) {
                    saveDataUrl(url, mimeType);
                } else if (url != null && url.startsWith("blob:")) {
                    String safeMime = mimeType == null ? "application/octet-stream" : mimeType.replace("'", "");
                    String js = "(async()=>{try{const r=await fetch('" + url.replace("'", "") + "');const b=await r.blob();const fr=new FileReader();fr.onloadend=()=>{const d=String(fr.result||'');const i=d.indexOf(',');window.AndroidBridge.saveFile(i>=0?d.slice(i+1):'','jam-export','"+safeMime+"');};fr.readAsDataURL(b);}catch(e){}})();";
                    webView.evaluateJavascript(js, null);
                }
            }
        });
    }

    private void injectAndroidHelpers() {
        String js = "(function(){"
                + "if(window.__jamAndroidInit)return;window.__jamAndroidInit=true;"
                + "const ib=document.getElementById('bInstall');if(ib)ib.classList.add('hide');"
                + "const origClick=HTMLAnchorElement.prototype.click;"
                + "HTMLAnchorElement.prototype.click=function(){"
                + "  if(this.download && this.href && this.href.startsWith('blob:')){"
                + "    const fn=this.download||'download';const href=this.href;"
                + "    fetch(href).then(r=>r.blob()).then(b=>{"
                + "      const fr=new FileReader();"
                + "      fr.onloadend=()=>{const s=String(fr.result||'');const i=s.indexOf(',');window.AndroidBridge.saveFile(i>=0?s.slice(i+1):'',fn,b.type||'application/octet-stream');};"
                + "      fr.readAsDataURL(b);"
                + "    }).catch(()=>{});"
                + "    return;"
                + "  }"
                + "  return origClick.apply(this,arguments);"
                + "};"
                + "const origSave=(window.jspdf&&window.jspdf.jsPDF)?null:undefined;"
                + "const hookPDF=setInterval(()=>{"
                + "  if(window.jspdf&&window.jspdf.jsPDF&&!window.jspdf.jsPDF.prototype.__jamHooked){"
                + "    window.jspdf.jsPDF.prototype.__jamHooked=true;"
                + "    const os=window.jspdf.jsPDF.prototype.save;"
                + "    window.jspdf.jsPDF.prototype.save=function(name){"
                + "      try{const d=this.output('datauristring');const i=d.indexOf(',');window.AndroidBridge.saveFile(i>=0?d.slice(i+1):'',name||'result.pdf','application/pdf');return this;}"
                + "      catch(e){return os.apply(this,arguments);}"
                + "    };"
                + "  }"
                + "},800);"
                + "})();";
        webView.evaluateJavascript(js, null);
    }

    private WebResourceResponse serveAsset(String path) {
        try {
            InputStream is = getAssets().open(path);
            String mime = guessMime(path);
            String enc = (mime.startsWith("text/") || mime.contains("javascript") || mime.contains("json") || mime.contains("manifest")) ? "UTF-8" : null;
            Map<String, String> headers = new HashMap<>();
            headers.put("Access-Control-Allow-Origin", "*");
            headers.put("Cache-Control", "public, max-age=86400");
            return new WebResourceResponse(mime, enc, 200, "OK", headers, is);
        } catch (IOException e) {
            return new WebResourceResponse("text/plain", "UTF-8", 404, "Not Found", null,
                    new ByteArrayInputStream("Not found".getBytes(StandardCharsets.UTF_8)));
        }
    }

    private String guessMime(String path) {
        String low = path.toLowerCase(Locale.ROOT);
        if (low.endsWith(".html")) return "text/html";
        if (low.endsWith(".js")) return "application/javascript";
        if (low.endsWith(".css")) return "text/css";
        if (low.endsWith(".json") || low.endsWith(".webmanifest")) return "application/manifest+json";
        if (low.endsWith(".png")) return "image/png";
        if (low.endsWith(".jpg") || low.endsWith(".jpeg")) return "image/jpeg";
        if (low.endsWith(".svg")) return "image/svg+xml";
        if (low.endsWith(".pdf")) return "application/pdf";
        String ext = MimeTypeMap.getFileExtensionFromUrl(low);
        String m = ext == null ? null : MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext);
        return m != null ? m : "application/octet-stream";
    }

    private void saveDataUrl(String dataUrl, String fallbackMime) {
        try {
            int comma = dataUrl.indexOf(',');
            if (comma < 0) return;
            String header = dataUrl.substring(5, comma);
            String mime = header.split(";")[0];
            if (mime.isEmpty()) mime = fallbackMime != null ? fallbackMime : "application/octet-stream";
            String b64 = dataUrl.substring(comma + 1);
            byte[] bytes = Base64.decode(b64, Base64.DEFAULT);
            saveBytesToDownloads(bytes, "jam-mock-export", mime);
        } catch (Exception e) {
            Toast.makeText(this, "Save failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void saveBytesToDownloads(byte[] data, String filename, String mime) {
        if (filename == null || filename.trim().isEmpty()) filename = "jam-mock-file";
        if (mime == null || mime.trim().isEmpty()) mime = "application/octet-stream";

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            try {
                ContentResolver cr = getContentResolver();
                ContentValues cv = new ContentValues();
                cv.put(MediaStore.Downloads.DISPLAY_NAME, filename);
                cv.put(MediaStore.Downloads.MIME_TYPE, mime);
                cv.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/JAM Mock");
                Uri uri = cr.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv);
                if (uri != null) {
                    try (OutputStream os = cr.openOutputStream(uri)) {
                        if (os != null) os.write(data);
                    }
                    Toast.makeText(this, "Saved to Downloads/JAM Mock/" + filename, Toast.LENGTH_LONG).show();
                    return;
                }
            } catch (Exception ignored) {}
        }

        pendingSaveBytes = data;
        pendingSaveMime = mime;
        try {
            Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType(mime);
            intent.putExtra(Intent.EXTRA_TITLE, filename);
            startActivityForResult(intent, REQ_SAVE_FILE);
        } catch (Exception e) {
            Toast.makeText(this, "Could not save file", Toast.LENGTH_SHORT).show();
        }
    }

    public class DownloadBridge {
        @JavascriptInterface
        public void enterFullscreen() {
            runOnUiThread(MainActivity.this::enableImmersiveMode);
        }

        @JavascriptInterface
        public void exitFullscreen() {
            runOnUiThread(MainActivity.this::disableImmersiveMode);
        }

        @JavascriptInterface
        public String getAppVersion() {
            try {
                return getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
            } catch (Exception e) {
                return "";
            }
        }

        @JavascriptInterface
        public void openExternalUrl(String url) {
            if (url == null) return;
            final String trimmed = url.trim();
            if (!trimmed.startsWith("https://")) return;
            runOnUiThread(() -> {
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(trimmed)));
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, "Could not open link", Toast.LENGTH_SHORT).show();
                }
            });
        }

        @JavascriptInterface
        public void saveFile(String base64Data, String filename, String mime) {
            if (base64Data == null || base64Data.isEmpty()) return;
            final byte[] bytes;
            try {
                bytes = Base64.decode(base64Data, Base64.DEFAULT);
            } catch (Exception e) {
                return;
            }
            runOnUiThread(() -> saveBytesToDownloads(bytes, filename, mime));
        }

        @JavascriptInterface
        public void shareFile(String base64Data, String filename, String mime, String text) {
            if (base64Data == null || base64Data.isEmpty()) return;
            final byte[] bytes;
            try {
                bytes = Base64.decode(base64Data, Base64.DEFAULT);
            } catch (Exception e) {
                return;
            }
            runOnUiThread(() -> {
                try {
                    java.io.File dir = new java.io.File(getCacheDir(), "shared");
                    if (!dir.exists()) dir.mkdirs();
                    String safe = new java.io.File(filename == null ? "result.pdf" : filename)
                            .getName().replaceAll("[^A-Za-z0-9._()\\- ]", "_");
                    if (safe.isEmpty()) safe = "result.pdf";
                    // Clean old cached share files
                    java.io.File[] old = dir.listFiles();
                    if (old != null) {
                        for (java.io.File f : old) {
                            if (System.currentTimeMillis() - f.lastModified() > 86400_000L) f.delete();
                        }
                    }
                    java.io.File out = new java.io.File(dir, safe);
                    try (java.io.FileOutputStream fos = new java.io.FileOutputStream(out)) {
                        fos.write(bytes);
                    }
                    Uri uri = new Uri.Builder()
                            .scheme("content")
                            .authority(PdfShareProvider.AUTHORITY)
                            .appendPath(safe)
                            .build();
                    Intent intent = new Intent(Intent.ACTION_SEND);
                    intent.setType((mime != null && !mime.isEmpty()) ? mime : "application/pdf");
                    intent.putExtra(Intent.EXTRA_STREAM, uri);
                    if (text != null && !text.isEmpty()) {
                        intent.putExtra(Intent.EXTRA_TEXT, text);
                        intent.putExtra(Intent.EXTRA_SUBJECT, safe.replaceFirst("(?i)\\.pdf$", ""));
                    }
                    intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    startActivity(Intent.createChooser(intent, "Share result & PDF"));
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, "Could not open share sheet", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == REQ_FILE_CHOOSER) {
            if (fileCallback == null) return;
            Uri[] result = null;
            if (resultCode == RESULT_OK && data != null && data.getData() != null) {
                result = new Uri[]{data.getData()};
            }
            fileCallback.onReceiveValue(result);
            fileCallback = null;
            return;
        }
        if (requestCode == REQ_SAVE_FILE && resultCode == RESULT_OK && data != null && data.getData() != null && pendingSaveBytes != null) {
            try (OutputStream os = getContentResolver().openOutputStream(data.getData())) {
                if (os != null) os.write(pendingSaveBytes);
                Toast.makeText(this, "File saved", Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
                Toast.makeText(this, "Save failed", Toast.LENGTH_SHORT).show();
            }
            pendingSaveBytes = null;
            pendingSaveMime = null;
            return;
        }
        super.onActivityResult(requestCode, resultCode, data);
    }

    @Override
    public void onBackPressed() {
        // Trigger JS history back check if inside exam; otherwise double-back to exit
        webView.evaluateJavascript(
                "(function(){const ex=document.getElementById('exam');return ex&&!ex.classList.contains('hide');})()",
                val -> {
                    if ("true".equals(val)) {
                        webView.evaluateJavascript("if(typeof violation==='function'){violation('back');}", null);
                    } else if (webView.canGoBack()) {
                        webView.goBack();
                    } else {
                        long now = System.currentTimeMillis();
                        if (now - lastBackAt < 2000) {
                            finish();
                        } else {
                            lastBackAt = now;
                            Toast.makeText(MainActivity.this, "Press back again to exit", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
        );
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        webView.saveState(outState);
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (webView != null) webView.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (webView != null) {
            webView.onResume();
            webView.post(examFullscreen ? this::enableImmersiveMode : this::disableImmersiveMode);
        }
    }

    @Override
    protected void onDestroy() {
        if (webView != null) {
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }
}
