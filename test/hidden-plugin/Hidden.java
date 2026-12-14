package com.example.plugin;

public class Hidden extends Thread {
    public String name = "hidden";
    private String key = "k3y";
    private static int instances = 0;

    private native String decode(String s);
    private static native boolean isDebugged();

    public Hidden() {
        instances++;
    }

    public String secret() {
        return "secret";
    }

    private static int check(int x) {
        return x * 2;
    }
}
