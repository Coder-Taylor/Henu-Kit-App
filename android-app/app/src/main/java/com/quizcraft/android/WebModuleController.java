package com.quizcraft.android;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.net.http.SslError;
import android.os.Build;
import android.view.ViewGroup;
import android.webkit.CookieManager;
import android.webkit.DownloadListener;
import android.webkit.RenderProcessGoneDetail;
import android.webkit.SslErrorHandler;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.JavascriptInterface;
import android.widget.FrameLayout;
import android.widget.Toast;

import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

/** Web module host. It only loads approved HENU Kit routes and owns WebView lifecycle. */
public final class WebModuleController {
    public interface Listener {
        void onLoading(boolean loading);
        void onPageError();
        void onRenderProcessGone();
        default void onHomeRequested() { }
        default void onServiceUnavailable(int statusCode) { }
    }

    private final Activity activity;
    private final FrameLayout host;
    private final Listener listener;
    private SwipeRefreshLayout refresh;
    private WebView webView;
    private String currentPath = "/";

    public WebModuleController(Activity activity, FrameLayout host, Listener listener) {
        this.activity = activity;
        this.host = host;
        this.listener = listener;
        createWebView();
    }

    public String getCurrentPath() { return currentPath; }
    public boolean canGoBack() { return webView != null && webView.canGoBack(); }
    public void goBack() { if (webView != null && webView.canGoBack()) webView.goBack(); }

    public void open(String path) {
        currentPath = path == null || path.trim().isEmpty() ? "/" : path;
        if (!AppConfig.isAllowedHost(Uri.parse(AppConfig.route(currentPath)))) {
            listener.onPageError();
            return;
        }
        if (webView == null || refresh == null || refresh.getParent() == null) createWebView();
        if (isNetworkAvailable()) {
            webView.loadUrl(AppConfig.route(currentPath) + (currentPath.contains("?") ? "&" : "?") + "client=android");
        } else {
            showOfflinePage();
        }
    }

    public void reload() {
        if (webView == null) return;
        if (isNetworkAvailable()) webView.reload(); else showOfflinePage();
    }

    public void onPause() { if (webView != null) webView.onPause(); }
    public void onResume() { if (webView != null) webView.onResume(); }

    public void destroy() {
        if (webView != null) {
            host.removeView(refresh);
            webView.stopLoading();
            webView.loadUrl("about:blank");
            webView.removeAllViews();
            webView.destroy();
            webView = null;
        }
    }

    private void createWebView() {
        refresh = new SwipeRefreshLayout(activity);
        refresh.setColorSchemeColors(UiKit.ACCENT, UiKit.INK);
        refresh.setOnRefreshListener(this::reload);
        webView = new WebView(activity);
        configureWebView(webView);
        refresh.addView(webView, new ViewGroup.LayoutParams(-1, -1));
        host.removeAllViews();
        host.addView(refresh, new FrameLayout.LayoutParams(-1, -1));
    }

    @SuppressLint("SetJavaScriptEnabled")
    private void configureWebView(WebView view) {
        WebSettings settings = view.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setSupportZoom(false);
        settings.setBuiltInZoomControls(false);
        settings.setDisplayZoomControls(false);
        settings.setCacheMode(WebSettings.LOAD_DEFAULT);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN) {
            settings.setAllowFileAccessFromFileURLs(false);
            settings.setAllowUniversalAccessFromFileURLs(false);
        }
        String userAgent = settings.getUserAgentString();
        if (userAgent != null && !userAgent.contains("HENU-Kit-Android")) {
            settings.setUserAgentString(userAgent + AppConfig.USER_AGENT_SUFFIX);
        }
        CookieManager cookies = CookieManager.getInstance();
        cookies.setAcceptCookie(true);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) cookies.setAcceptThirdPartyCookies(view, true);
        view.setWebViewClient(new KitWebViewClient());
        view.addJavascriptInterface(new HomeBridge(), "HenuKitAndroid");
        view.setWebChromeClient(new WebChromeClient());
        view.setBackgroundColor(UiKit.PAPER);
        view.setOverScrollMode(WebView.OVER_SCROLL_NEVER);
        view.setDownloadListener((url, userAgent1, contentDisposition, mimetype, contentLength) -> {
            try { activity.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))); }
            catch (Exception ignored) { Toast.makeText(activity, "无法打开下载链接", Toast.LENGTH_SHORT).show(); }
        });
    }

    private boolean isNetworkAvailable() {
        android.net.ConnectivityManager cm = (android.net.ConnectivityManager) activity.getSystemService(Activity.CONNECTIVITY_SERVICE);
        if (cm == null) return false;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            android.net.NetworkCapabilities cap = cm.getNetworkCapabilities(cm.getActiveNetwork());
            return cap != null && (cap.hasTransport(android.net.NetworkCapabilities.TRANSPORT_WIFI)
                    || cap.hasTransport(android.net.NetworkCapabilities.TRANSPORT_CELLULAR)
                    || cap.hasTransport(android.net.NetworkCapabilities.TRANSPORT_ETHERNET));
        }
        return true;
    }

    private final class HomeBridge {
        @JavascriptInterface
        public void requestHome() {
            activity.runOnUiThread(() -> listener.onHomeRequested());
        }
    }

    private void showOfflinePage() {
        if (webView == null) return;
        listener.onLoading(false);
        String html = "<!doctype html><html lang='zh-CN'><meta name='viewport' content='width=device-width,initial-scale=1'>"
                + "<style>body{margin:0;background:#f2f0ea;color:#161513;font-family:sans-serif;display:flex;min-height:100vh;align-items:center;justify-content:center;text-align:center}"
                + "main{padding:32px}h1{font-size:24px;margin:0 0 12px}p{color:#6e6964;line-height:1.7}button{min-height:44px;padding:0 20px;background:#161513;color:#fff;border:0;border-radius:0;font-size:15px}</style>"
                + "<main><div style='color:#bb3800;font:12px monospace;letter-spacing:.2em'>NETWORK</div><h1>暂时无法连接</h1><p>检查网络后再试，页面会在连接恢复后继续。</p><button onclick='location.reload()'>重新加载</button></main></html>";
        webView.loadDataWithBaseURL(AppConfig.BASE_URL, html, "text/html", "UTF-8", null);
    }

    private final class KitWebViewClient extends WebViewClient {
        @Override public void onPageStarted(WebView view, String url, Bitmap favicon) {
            Uri uri = Uri.parse(url);
            if (AppConfig.isAllowedHost(uri)
                    && ("/".equals(uri.getPath()) || "/home".equals(uri.getPath()))
                    && !"/".equals(currentPath)) {
                listener.onHomeRequested();
                return;
            }
            listener.onLoading(true);
            refresh.setRefreshing(true);
        }

        @Override public void onPageFinished(WebView view, String url) {
            listener.onLoading(false);
            refresh.setRefreshing(false);
            if (currentPath.startsWith("/api/v1/auth") || "/account".equals(Uri.parse(url).getPath())) {
                // Make the WebView session durable before the user returns to
                // the native workbench or rotates the device.
                CookieManager.getInstance().flush();
            }
            // The native shell owns the top-level navigation. This is a temporary
            // compatibility layer until the website's client=android layout lands.
            view.evaluateJavascript("(function(){"
                    + "if(window.__henuKitHomeHook)return;window.__henuKitHomeHook=true;"
                    + "var home=function(){if(window.HenuKitAndroid)window.HenuKitAndroid.requestHome();};"
                    + "var isHome=function(el){if(!el)return false;var a=el.closest&&el.closest('a');"
                    + "if(a&&a.href){try{var u=new URL(a.href,location.href);if(u.origin===location.origin&&(u.pathname==='/'||u.pathname==='/home'))return true;}catch(e){}}"
                    + "var t=(el.innerText||el.textContent||'').replace(/\\s+/g,' ').trim().toUpperCase();"
                    + "return t==='HENUKIT'||t==='HENU KIT'||(t.indexOf('HENUKIT')>=0&&t.length<40);};"
                    + "document.addEventListener('click',function(e){if(isHome(e.target)){e.preventDefault();e.stopPropagation();home();}},true);"
                    + "var check=function(){if(location.pathname==='/'||location.pathname==='/home')home();};"
                    + "var push=history.pushState,replace=history.replaceState;"
                    + "history.pushState=function(){var r=push.apply(this,arguments);setTimeout(check,0);return r;};"
                    + "history.replaceState=function(){var r=replace.apply(this,arguments);setTimeout(check,0);return r;};"
                    + "window.addEventListener('popstate',check);"
                    + "var s=document.createElement('style');s.innerHTML='body>header,body>footer{display:none!important}';document.head.appendChild(s);"
                    + "})();", null);
        }

        @Override public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
            if (request != null && request.isForMainFrame()) {
                refresh.setRefreshing(false);
                listener.onPageError();
                showOfflinePage();
            }
        }

        @Override public void onReceivedHttpError(WebView view, WebResourceRequest request, WebResourceResponse errorResponse) {
            if (request != null && request.isForMainFrame() && errorResponse != null && errorResponse.getStatusCode() >= 500) {
                listener.onPageError();
            }
            if (request != null && errorResponse != null && errorResponse.getStatusCode() >= 500
                    && request.getUrl() != null
                    && "/api/v1/practice/catalog".equals(request.getUrl().getPath())) {
                listener.onServiceUnavailable(errorResponse.getStatusCode());
            }
        }

        @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
            Uri uri = request == null ? null : request.getUrl();
            if (uri == null) return true;
            if (AppConfig.isAllowedHost(uri) && "https".equalsIgnoreCase(uri.getScheme())) {
                if ("/".equals(uri.getPath()) || "/home".equals(uri.getPath())) {
                    listener.onHomeRequested();
                    return true;
                }
                return false;
            }
            try { activity.startActivity(new Intent(Intent.ACTION_VIEW, uri)); }
            catch (Exception ignored) { Toast.makeText(activity, "无法打开链接", Toast.LENGTH_SHORT).show(); }
            return true;
        }

        @Override public void onReceivedSslError(WebView view, SslErrorHandler handler, SslError error) {
            handler.cancel();
            listener.onPageError();
            Toast.makeText(activity, "安全连接失败，请稍后重试", Toast.LENGTH_LONG).show();
        }

        @Override public boolean onRenderProcessGone(WebView view, RenderProcessGoneDetail detail) {
            listener.onRenderProcessGone();
            if (refresh != null) host.removeView(refresh);
            if (view != null) {
                view.removeAllViews();
                view.destroy();
            }
            webView = null;
            createWebView();
            open(currentPath);
            return true;
        }
    }
}
