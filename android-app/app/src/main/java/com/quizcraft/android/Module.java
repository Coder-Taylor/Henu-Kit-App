package com.quizcraft.android;

/** The modules exposed by the native shell. */
public enum Module {
    HOME("首页", "工作台"),
    LEARNING("学习", "资料与刷题"),
    CAMPUS("校园", "校园生活"),
    ACCOUNT("我的", "账户与设置");

    public final String label;
    public final String subtitle;

    Module(String label, String subtitle) {
        this.label = label;
        this.subtitle = subtitle;
    }
}
