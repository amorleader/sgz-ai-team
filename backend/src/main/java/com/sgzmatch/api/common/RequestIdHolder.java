package com.sgzmatch.api.common;

public final class RequestIdHolder {

    private static final ThreadLocal<String> HOLDER = new ThreadLocal<>();

    private RequestIdHolder() {
    }

    public static void set(String requestId) {
        HOLDER.set(requestId);
    }

    public static String get() {
        String id = HOLDER.get();
        return id == null ? "N/A" : id;
    }

    public static void clear() {
        HOLDER.remove();
    }
}
