package com.quizcraft.android;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

/**
 * Login seam for the first HENU Kit Android release.
 *
 * The web account protocol is not aligned with this APK yet. Keeping this class
 * independent means the real OAuth or cookie flow can replace the placeholder
 * without changing navigation or the module screens.
 */
public final class AppSession {
    public enum State { ANONYMOUS, AUTHENTICATED, UNAVAILABLE }

    private State state = State.UNAVAILABLE;

    public State getState() { return state; }
    public boolean isAuthenticated() { return state == State.AUTHENTICATED; }

    public void openLoginPlaceholder(Context context) {
        Toast.makeText(context, "登录接口已预留，等待 HENU Kit 后端对齐", Toast.LENGTH_LONG).show();
    }

    public void openAccount(Context context) {
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(AppConfig.route("/account")));
        context.startActivity(intent);
    }

    public void logout() {
        state = State.ANONYMOUS;
    }
}
