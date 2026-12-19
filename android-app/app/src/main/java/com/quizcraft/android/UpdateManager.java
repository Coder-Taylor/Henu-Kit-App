package com.quizcraft.android;

import android.app.Activity;
import android.content.Intent;
import android.content.ClipData;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/** HTTPS-only update checker and user-confirmed installer. */
public final class UpdateManager {
    public interface Listener { void onUpdateAvailable(String version, String url, String notes); }

    public interface DownloadListener {
        void onProgress(long downloaded, long total);
        void onComplete(File apk);
        void onError(String message);
    }

    public static final class DownloadTask {
        private volatile boolean cancelled;
        public void cancel() { cancelled = true; }
        private boolean isCancelled() { return cancelled; }
    }

    private final Activity activity;
    private final Handler main = new Handler(Looper.getMainLooper());

    public UpdateManager(Activity activity) { this.activity = activity; }

    public void check(boolean showUpToDate, Listener listener) {
        new Thread(() -> {
            try {
                HttpURLConnection connection = (HttpURLConnection) new URL(AppConfig.UPDATE_MANIFEST_URL).openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(8000);
                connection.setReadTimeout(8000);
                connection.setUseCaches(false);
                connection.setRequestProperty("Accept", "application/json");
                connection.setRequestProperty("User-Agent", AppConfig.APP_NAME + "/" + BuildConfig.VERSION_NAME);
                int status = connection.getResponseCode();
                if (status != 200) throw new IllegalStateException("HTTP " + status);
                StringBuilder body = new StringBuilder();
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = reader.readLine()) != null) body.append(line);
                } finally {
                    connection.disconnect();
                }
                JSONObject json = new JSONObject(body.toString());
                int remoteCode = json.optInt("latestVersionCode", 0);
                String remoteName = json.optString("latestVersionName", "");
                String url = json.optString("apkUrl", AppConfig.GITEE_REPOSITORY_URL + "/releases");
                String notes = json.optString("updateMessage", "有新的 HENU Kit 版本");
                if (remoteCode > BuildConfig.VERSION_CODE && !remoteName.trim().isEmpty()) {
                    main.post(() -> listener.onUpdateAvailable(remoteName, url, notes));
                } else if (showUpToDate) {
                    main.post(() -> Toast.makeText(activity, "当前已是最新版本", Toast.LENGTH_SHORT).show());
                }
            } catch (Exception error) {
                if (showUpToDate) main.post(() -> Toast.makeText(activity, "检查更新失败，请稍后再试", Toast.LENGTH_SHORT).show());
            }
        }, "kit-update-check").start();
    }

    /** Downloads only from Gitee over HTTPS, then returns a package for system installation. */
    public DownloadTask download(String apkUrl, DownloadListener listener) {
        DownloadTask task = new DownloadTask();
        new Thread(() -> {
            File temporary = null;
            try {
                if (!isTrustedDownloadUrl(apkUrl)) throw new SecurityException("更新地址不是受信任的 HTTPS 地址");
                HttpURLConnection connection = (HttpURLConnection) new URL(apkUrl).openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(15000);
                connection.setReadTimeout(60000);
                connection.setInstanceFollowRedirects(true);
                connection.setUseCaches(false);
                connection.setRequestProperty("Accept", "application/vnd.android.package-archive");
                connection.setRequestProperty("User-Agent", AppConfig.APP_NAME + "/" + BuildConfig.VERSION_NAME);
                int status = connection.getResponseCode();
                if (status != HttpURLConnection.HTTP_OK) throw new IllegalStateException("下载失败 HTTP " + status);
                if (!isTrustedDownloadUrl(connection.getURL().toString())) {
                    throw new SecurityException("更新下载被重定向到不受信任的地址");
                }

                File dir = activity.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
                if (dir == null) throw new IllegalStateException("无法访问应用下载目录");
                if (!dir.exists() && !dir.mkdirs()) throw new IllegalStateException("无法创建下载目录");
                temporary = new File(dir, "HENU-Kit-update.apk.part");
                File apk = new File(dir, "HENU-Kit-update.apk");
                if (temporary.exists()) temporary.delete();
                if (apk.exists()) apk.delete();

                long total = connection.getContentLengthLong();
                long downloaded = 0;
                try (BufferedInputStream input = new BufferedInputStream(connection.getInputStream());
                     FileOutputStream output = new FileOutputStream(temporary)) {
                    byte[] buffer = new byte[8192];
                    int count;
                    while ((count = input.read(buffer)) != -1) {
                        if (task.isCancelled()) {
                            temporary.delete();
                            return;
                        }
                        output.write(buffer, 0, count);
                        downloaded += count;
                        long progress = downloaded;
                        main.post(() -> listener.onProgress(progress, total));
                    }
                } finally {
                    connection.disconnect();
                }

                if (temporary.length() < 1024 || !looksLikeApk(temporary)) {
                    throw new IllegalStateException("下载文件不是有效 APK");
                }
                PackageInfo info = activity.getPackageManager().getPackageArchiveInfo(temporary.getAbsolutePath(),
                        PackageManager.GET_META_DATA);
                if (info == null || !activity.getPackageName().equals(info.packageName)) {
                    throw new SecurityException("APK 包名与 HENU Kit 不一致");
                }
                if (!temporary.renameTo(apk)) throw new IllegalStateException("无法保存更新文件");
                File completed = apk;
                main.post(() -> listener.onComplete(completed));
            } catch (Exception error) {
                if (temporary != null) temporary.delete();
                if (task.isCancelled()) return;
                String message = error.getMessage() == null ? "下载失败，请稍后再试" : error.getMessage();
                main.post(() -> listener.onError(message));
            }
        }, "kit-update-download").start();
        return task;
    }

    public void install(File apk) {
        if (apk == null || !apk.exists()) {
            Toast.makeText(activity, "更新文件不存在", Toast.LENGTH_SHORT).show();
            return;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                && !activity.getPackageManager().canRequestPackageInstalls()) {
            Toast.makeText(activity, "请允许 HENU Kit 安装未知来源应用后重试", Toast.LENGTH_LONG).show();
            Intent settings = new Intent(android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:" + activity.getPackageName()));
            activity.startActivity(settings);
            return;
        }
        try {
            Uri uri = FileProvider.getUriForFile(activity, activity.getPackageName() + ".fileprovider", apk);
            // ACTION_VIEW lets unrelated file handlers such as Music or WPS
            // compete with the package installer on some vendor ROMs. The
            // install-specific action keeps this handoff in the APK installer.
            Intent intent = new Intent(Intent.ACTION_INSTALL_PACKAGE);
            intent.setDataAndType(uri, "application/vnd.android.package-archive");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
            intent.setClipData(ClipData.newRawUri("HENU Kit update", uri));
            intent.putExtra(Intent.EXTRA_NOT_UNKNOWN_SOURCE, true);
            if (intent.resolveActivity(activity.getPackageManager()) == null) {
                // A few Android 7 vendor builds only expose ACTION_VIEW. Keep
                // the APK MIME type so generic apps are not preferred.
                intent = new Intent(Intent.ACTION_VIEW);
                intent.setDataAndType(uri, "application/vnd.android.package-archive");
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
                intent.setClipData(ClipData.newRawUri("HENU Kit update", uri));
            }
            if (intent.resolveActivity(activity.getPackageManager()) == null) {
                throw new IllegalStateException("系统没有可用的 APK 安装器");
            }
            activity.startActivity(intent);
        } catch (Exception error) {
            String detail = error.getMessage();
            Toast.makeText(activity, detail == null ? "无法打开系统安装器，请手动打开下载的 APK" : detail,
                    Toast.LENGTH_LONG).show();
        }
    }

    public void openUpdatePage(String url) {
        try { activity.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))); }
        catch (Exception ignored) { Toast.makeText(activity, "无法打开更新页面", Toast.LENGTH_SHORT).show(); }
    }

    private boolean isTrustedDownloadUrl(String raw) {
        try {
            Uri uri = Uri.parse(raw);
            String host = uri.getHost();
            return "https".equalsIgnoreCase(uri.getScheme())
                    && host != null
                    && (host.equalsIgnoreCase("gitee.com") || host.toLowerCase().endsWith(".gitee.com"));
        } catch (Exception ignored) {
            return false;
        }
    }

    private boolean looksLikeApk(File file) {
        try (FileInputStream input = new FileInputStream(file)) {
            return input.read() == 'P' && input.read() == 'K';
        } catch (Exception ignored) {
            return false;
        }
    }
}
