package com.quizcraft.android;

import android.app.AlertDialog;
import android.graphics.Color;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

/** Native application shell for HENU Kit. Business pages remain remote modules. */
public class MainActivity extends AppCompatActivity {
    private static final long UPDATE_CHECK_INTERVAL_MS = 20 * 60 * 1000L;
    private FrameLayout contentHost;
    private LinearLayout bottomNav;
    private KitMotionView motionTrack;
    private KitGlobalFeedbackView globalFeedback;
    private boolean globalTouchCandidate;
    private float globalDownX, globalDownY;
    private int globalTouchSlop;
    private BottomNavigation navigation;
    private WebModuleController web;
    private UpdateManager updates;
    private final android.os.Handler updateHandler = new android.os.Handler(android.os.Looper.getMainLooper());
    private final Runnable periodicUpdateCheck = new Runnable() {
        @Override public void run() {
            if (!isFinishing() && updates != null) updates.check(false, MainActivity.this::showUpdateDialog);
            updateHandler.postDelayed(this, UPDATE_CHECK_INTERVAL_MS);
        }
    };
    private Module selected = Module.HOME;
    private String nativeSubpage;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        contentHost = findViewById(R.id.contentHost);
        bottomNav = findViewById(R.id.bottomNav);
        motionTrack = findViewById(R.id.motionTrack);
        globalTouchSlop = ViewConfiguration.get(this).getScaledTouchSlop();
        globalFeedback = new KitGlobalFeedbackView(this);
        ((ViewGroup) getWindow().getDecorView()).getOverlay().add(globalFeedback);
        updates = new UpdateManager(this);
        applySystemBars();
        navigation = new BottomNavigation(this, bottomNav, this::select);
        registerBackHandler();
        showHome();
    }

    @Override public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        // The manifest keeps the WebView session alive across rotation. Native
        // surfaces must still be rebuilt so the tablet rail and card canvas use
        // the new orientation's measurements.
        if (web != null) {
            updateBottomNavigationVisibility(true);
            return;
        }
        if ("settings".equals(nativeSubpage)) showSettings();
        else if ("about".equals(nativeSubpage)) showAbout();
        else showNativeSelected();
    }

    @Override public boolean dispatchTouchEvent(MotionEvent event) {
        trackGlobalTouch(event);
        return super.dispatchTouchEvent(event);
    }

    private void trackGlobalTouch(MotionEvent event) {
        if (globalFeedback == null || event.getPointerCount() != 1) return;
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            globalTouchCandidate = !isMotionTrackTouch(event);
            globalDownX = event.getRawX();
            globalDownY = event.getRawY();
        } else if (action == MotionEvent.ACTION_MOVE && globalTouchCandidate) {
            float dx = event.getRawX() - globalDownX;
            float dy = event.getRawY() - globalDownY;
            if (dx * dx + dy * dy > globalTouchSlop * globalTouchSlop) globalTouchCandidate = false;
        } else if (action == MotionEvent.ACTION_UP) {
            if (globalTouchCandidate) showGlobalTapFeedback(event.getRawX(), event.getRawY());
            globalTouchCandidate = false;
        } else if (action == MotionEvent.ACTION_CANCEL) {
            globalTouchCandidate = false;
        }
    }

    private boolean isMotionTrackTouch(MotionEvent event) {
        if (motionTrack == null || motionTrack.getVisibility() != View.VISIBLE) return false;
        int[] location = new int[2];
        motionTrack.getLocationOnScreen(location);
        float x = event.getRawX() - location[0];
        float y = event.getRawY() - location[1];
        return x >= 0 && y >= 0 && x < motionTrack.getWidth() && y < motionTrack.getHeight();
    }

    private void showGlobalTapFeedback(float rawX, float rawY) {
        View decor = getWindow().getDecorView();
        int[] location = new int[2];
        decor.getLocationOnScreen(location);
        globalFeedback.layout(0, 0, decor.getWidth(), decor.getHeight());
        float density = getResources().getDisplayMetrics().density;
        globalFeedback.showAt(rawX - location[0], rawY - location[1], 28 * density);
    }

    private void registerBackHandler() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override public void handleOnBackPressed() {
                if (nativeSubpage != null) {
                    nativeSubpage = null;
                    showNativeSelected();
                    return;
                }
                if (web != null && web.canGoBack()) {
                    web.goBack();
                } else if (web != null) {
                    showNativeSelected();
                } else if (selected != Module.HOME) {
                    select(Module.HOME);
                } else {
                    showExitDialog();
                }
            }
        });
    }

    private void select(Module module) {
        // When a web module is open, the bottom-bar Home action should return
        // to the site's main interface. The native workbench remains the Home
        // destination while the user is already on a native surface.
        if (module == Module.HOME && web != null) {
            showNativeHome();
            return;
        }
        selected = module;
        navigation.setSelected(module);
        showNativeSelected();
    }

    private void showNativeHome() {
        selected = Module.HOME;
        navigation.setSelected(Module.HOME);
        nativeSubpage = null;
        showNativeSelected();
    }

    private void showNativeSelected() {
        if (web != null) {
            web.destroy();
            web = null;
        }
        contentHost.removeAllViews();
        if (selected == Module.HOME) {
            showHome();
        } else if (selected == Module.LEARNING || selected == Module.CAMPUS) {
            showHub(selected);
        } else {
            showAccount();
        }
    }

    private void showHome() {
        selected = Module.HOME;
        if (navigation != null) navigation.setSelected(Module.HOME);
        updateBottomNavigationVisibility(false);
        setMotionVisible(true);
        contentHost.removeAllViews();
        View home = HomeScreen.create(this, this::openRoute);
        contentHost.addView(home, new FrameLayout.LayoutParams(-1, -1));
        home.post(() -> UiKit.reveal(home, 0));
    }

    private void showHub(Module module) {
        selected = module;
        updateBottomNavigationVisibility(true);
        setMotionVisible(true);
        contentHost.removeAllViews();
        View hub = ModuleHubScreen.create(this, module, this::openRoute);
        contentHost.addView(hub, new FrameLayout.LayoutParams(-1, -1));
        hub.post(() -> UiKit.reveal(hub, 0));
    }

    private void showAccount() {
        selected = Module.ACCOUNT;
        updateBottomNavigationVisibility(true);
        nativeSubpage = null;
        setMotionVisible(false);
        contentHost.removeAllViews();
        View account = AccountScreen.create(this, new AccountScreen.Listener() {
            @Override public void login() { openLoginWeb(); }
            @Override public void open(String path) { openRoute(path); }
            @Override public void checkUpdates() { updates.check(true, MainActivity.this::showUpdateDialog); }
        });
        contentHost.addView(account, new FrameLayout.LayoutParams(-1, -1));
        account.post(() -> UiKit.reveal(account, 0));
    }

    private void openRoute(String path) {
        if (path == null || path.isEmpty()) path = "/";
        if ("/account".equals(path)) {
            nativeSubpage = null;
            selected = Module.ACCOUNT;
            navigation.setSelected(selected);
            showNativeSelected();
            return;
        }
        if ("/".equals(path) || "/home".equals(path)) {
            selected = Module.HOME;
            navigation.setSelected(Module.HOME);
            nativeSubpage = null;
            showNativeSelected();
            return;
        }
        if ("/settings".equals(path)) {
            selected = Module.ACCOUNT;
            navigation.setSelected(selected);
            nativeSubpage = "settings";
            showSettings();
            return;
        }
        if ("/about".equals(path)) {
            selected = Module.ACCOUNT;
            navigation.setSelected(selected);
            nativeSubpage = "about";
            showAbout();
            return;
        }
        if (path.startsWith("/api/v1/auth/login")) {
            openLoginWeb();
            return;
        }
        if (isRememberableModule(path)) {
            getSharedPreferences("henu_kit", MODE_PRIVATE)
                    .edit().putString("last_module", path).apply();
        }
        selected = groupFor(path);
        navigation.setSelected(selected);
        openWeb(path);
    }

    /** The account page uses the site's real login form so CSRF and HttpOnly
     * cookies stay owned by the same WebView session as the modules. */
    private void openLoginWeb() {
        nativeSubpage = null;
        selected = Module.ACCOUNT;
        navigation.setSelected(Module.ACCOUNT);
        openWeb("/api/v1/auth/login?return_to=/account");
    }

    private boolean isRememberableModule(String path) {
        return path.startsWith("/library") || path.startsWith("/practice")
                || path.startsWith("/food") || path.startsWith("/campus")
                || path.startsWith("/career");
    }

    private void openWeb(String path) {
        updateBottomNavigationVisibility(true);
        setMotionVisible(false);
        if (web != null) web.destroy();
        contentHost.removeAllViews();
        LinearLayout wrapper = new LinearLayout(this);
        wrapper.setOrientation(LinearLayout.VERTICAL);
        wrapper.setBackgroundColor(UiKit.PAPER);

        LinearLayout top = UiKit.row(this);
        top.setPadding(UiKit.dp(this, 12), UiKit.dp(this, 6), UiKit.dp(this, 12), UiKit.dp(this, 6));
        top.setBackgroundColor(UiKit.PAPER);
        TextView back = UiKit.button(this, "‹", false);
        back.setTextSize(24);
        back.setPadding(0, 0, 0, 0);
        top.addView(back, new LinearLayout.LayoutParams(UiKit.dp(this, 44), UiKit.dp(this, 44)));
        back.setOnClickListener(v -> showNativeHome());
        TextView title = UiKit.text(this, titleFor(path), 16, UiKit.INK, true);
        UiKit.margin(title, this, 12, 0, 0, 0);
        top.addView(title, new LinearLayout.LayoutParams(0, -2, 1f));
        TextView route = UiKit.mono(this, "HENU KIT", 10, UiKit.ACCENT_TEXT);
        route.setOnClickListener(v -> showNativeHome());
        UiKit.pressable(route);
        top.addView(route);
        wrapper.addView(top, new LinearLayout.LayoutParams(-1, UiKit.dp(this, 56)));

        FrameLayout webHost = new FrameLayout(this);
        wrapper.addView(webHost, new LinearLayout.LayoutParams(-1, 0, 1f));
        contentHost.addView(wrapper, new FrameLayout.LayoutParams(-1, -1));
        web = new WebModuleController(this, webHost, new WebModuleController.Listener() {
            @Override public void onLoading(boolean loading) { }
            @Override public void onPageError() { Toast.makeText(MainActivity.this, "页面暂时无法打开", Toast.LENGTH_SHORT).show(); }
            @Override public void onRenderProcessGone() { Toast.makeText(MainActivity.this, "页面已恢复，请稍候", Toast.LENGTH_SHORT).show(); }
            @Override public void onHomeRequested() {
                showNativeHome();
            }
            @Override public void onServiceUnavailable(int statusCode) {
                if ("/practice".equals(path) || path.startsWith("/practice/")) {
                    Toast.makeText(MainActivity.this, "题库服务暂时不可用（HTTP " + statusCode + "），请稍后重试", Toast.LENGTH_LONG).show();
                }
            }
        });
        web.open(path);
    }

    private void showSettings() {
        setMotionVisible(false);
        if (web != null) { web.destroy(); web = null; }
        contentHost.removeAllViews();
        View settings = SettingsScreen.create(this, () -> {
            nativeSubpage = null;
            showNativeSelected();
        });
        contentHost.addView(settings, new FrameLayout.LayoutParams(-1, -1));
        settings.post(() -> UiKit.reveal(settings, 0));
    }

    private void showAbout() {
        setMotionVisible(false);
        if (web != null) { web.destroy(); web = null; }
        contentHost.removeAllViews();
        View about = AboutScreen.create(this, () -> {
            nativeSubpage = null;
            showNativeSelected();
        });
        contentHost.addView(about, new FrameLayout.LayoutParams(-1, -1));
        about.post(() -> UiKit.reveal(about, 0));
    }

    private void setMotionVisible(boolean visible) {
        motionTrack.setVisibility(visible ? View.VISIBLE : View.GONE);
        motionTrack.setPadding(0, UiKit.dp(this, selected == Module.LEARNING ? 20 : 8), 0, 0);
    }

    private void updateBottomNavigationVisibility(boolean showForCurrentSurface) {
        if (bottomNav == null) return;
        boolean tabletLandscape = getResources().getConfiguration().smallestScreenWidthDp >= 600
                && getResources().getConfiguration().orientation
                == android.content.res.Configuration.ORIENTATION_LANDSCAPE;
        // The landscape home screen has its own left rail. Keep the standard
        // bar for web modules and secondary native pages so navigation never
        // disappears when the rail is not present.
        bottomNav.setVisibility(tabletLandscape && !showForCurrentSurface ? View.GONE : View.VISIBLE);
    }

    private Module groupFor(String path) {
        if (path.startsWith("/library") || path.startsWith("/practice")) return Module.LEARNING;
        if (path.startsWith("/food") || path.startsWith("/campus") || path.startsWith("/career")) return Module.CAMPUS;
        if (path.startsWith("/account")) return Module.ACCOUNT;
        return Module.HOME;
    }

    private String titleFor(String path) {
        if (path.startsWith("/library")) return "资料库";
        if (path.startsWith("/practice")) return "智能刷题";
        if (path.startsWith("/food")) return "美食榜";
        if (path.startsWith("/campus")) return "校园互助";
        if (path.startsWith("/career")) return "求职雷达";
        if (path.startsWith("/account")) return "账户中心";
        return AppConfig.APP_NAME;
    }

    private void applySystemBars() {
        Window window = getWindow();
        window.setStatusBarColor(UiKit.PAPER);
        window.setNavigationBarColor(UiKit.PAPER);
        int flags = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        window.getDecorView().setSystemUiVisibility(flags);
    }

    private void showExitDialog() {
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.dialog_title))
                .setMessage(getString(R.string.dialog_message))
                .setNegativeButton(getString(R.string.dialog_stay), null)
                .setPositiveButton(getString(R.string.dialog_exit), (dialog, which) -> finishAffinity())
                .show();
    }

    private void showUpdateDialog(String version, String url, String notes) {
        String message = notes == null || notes.trim().isEmpty() ? "有新的 HENU Kit 版本可用。" : notes;
        if (message.length() > 2400) message = message.substring(0, 2397) + "…";
        TextView releaseNotes = UiKit.text(this, "", 14, UiKit.INK, false);
        releaseNotes.setText(MarkdownRenderer.render(message));
        releaseNotes.setTextIsSelectable(true);
        releaseNotes.setLineSpacing(UiKit.dp(this, 2), 1.0f);
        releaseNotes.setPadding(UiKit.dp(this, 18), UiKit.dp(this, 4), UiKit.dp(this, 18), UiKit.dp(this, 4));
        ScrollView notesContainer = new ScrollView(this);
        notesContainer.setFillViewport(true);
        notesContainer.addView(releaseNotes, new ScrollView.LayoutParams(-1, -2));
        new AlertDialog.Builder(this)
                .setTitle("发现 HENU Kit 新版本 v" + version)
                .setView(notesContainer)
                .setNegativeButton("稍后", null)
                .setPositiveButton("下载并安装", (dialog, which) -> startUpdateDownload(version, url))
                .show();
    }

    private void startUpdateDownload(String version, String url) {
        LinearLayout body = UiKit.column(this, 18);
        ProgressBar progress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progress.setMax(100);
        body.addView(progress, new LinearLayout.LayoutParams(-1, UiKit.dp(this, 8)));
        TextView status = UiKit.text(this, "准备下载…", 13, UiKit.MUTED, false);
        UiKit.margin(status, this, 0, 12, 0, 0);
        body.addView(status);
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("正在下载 HENU Kit v" + version)
                .setView(body)
                .setNegativeButton("取消", null)
                .create();
        final UpdateManager.DownloadTask[] task = new UpdateManager.DownloadTask[1];
        dialog.setOnDismissListener(d -> {
            if (task[0] != null) task[0].cancel();
        });
        dialog.show();
        task[0] = updates.download(url, new UpdateManager.DownloadListener() {
            @Override public void onProgress(long downloaded, long total) {
                if (total > 0) {
                    progress.setProgress((int) Math.min(100, downloaded * 100L / total));
                    status.setText(formatDownloadSize(downloaded) + " / " + formatDownloadSize(total));
                } else {
                    status.setText(formatDownloadSize(downloaded));
                }
            }

            @Override public void onComplete(java.io.File apk) {
                dialog.dismiss();
                updates.install(apk);
            }

            @Override public void onError(String message) {
                dialog.dismiss();
                new AlertDialog.Builder(MainActivity.this)
                        .setTitle("下载失败")
                        .setMessage(message)
                        .setPositiveButton("确定", null)
                        .show();
            }
        });
    }

    private String formatDownloadSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return (bytes / 1024) + " KB";
        return String.format(java.util.Locale.ROOT, "%.1f MB", bytes / 1024.0 / 1024.0);
    }

    @Override protected void onResume() {
        super.onResume();
        if (web != null) web.onResume();
        if (updates != null) {
            updates.check(false, this::showUpdateDialog);
            updateHandler.removeCallbacks(periodicUpdateCheck);
            updateHandler.postDelayed(periodicUpdateCheck, UPDATE_CHECK_INTERVAL_MS);
        }
    }

    @Override protected void onPause() {
        if (web != null) web.onPause();
        updateHandler.removeCallbacks(periodicUpdateCheck);
        super.onPause();
    }

    @Override protected void onDestroy() {
        updateHandler.removeCallbacks(periodicUpdateCheck);
        if (globalFeedback != null) {
            ((ViewGroup) getWindow().getDecorView()).getOverlay().remove(globalFeedback);
            globalFeedback.dispose();
            globalFeedback = null;
        }
        if (web != null) web.destroy();
        KitFeedback.release();
        super.onDestroy();
    }
}
