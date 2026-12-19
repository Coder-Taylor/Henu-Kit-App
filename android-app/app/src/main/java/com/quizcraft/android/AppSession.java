package com.quizcraft.android;

/**
 * Small state holder for the account surface. Authentication itself is owned by
 * the HENU Kit WebView so the site's CSRF and HttpOnly cookie flow is preserved.
 */
public final class AppSession {
    public enum State { ANONYMOUS, AUTHENTICATED, UNAVAILABLE }

    private State state = State.UNAVAILABLE;

    public State getState() { return state; }
    public boolean isAuthenticated() { return state == State.AUTHENTICATED; }

    public void logout() {
        state = State.ANONYMOUS;
    }
}
