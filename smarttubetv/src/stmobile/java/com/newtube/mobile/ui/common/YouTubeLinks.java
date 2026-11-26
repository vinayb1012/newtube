package com.newtube.mobile.ui.common;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;

import com.liskovsoft.smartyoutubetv2.tv.ui.main.IntentRouterActivity;

import java.util.Locale;

/**
 * NEWTUBE(links): YouTube URL handling shared by the search bar and the settings shortcut.
 * Detection is deliberately narrow (YouTube hosts only): the search bar must not turn arbitrary
 * strings into VIEW intents.
 */
public final class YouTubeLinks {

    private YouTubeLinks() {
    }

    /** A pasted "youtu.be/x" gets its scheme; schemes beside http(s)/youtube stay untouched. */
    public static String normalize(String raw) {
        String text = raw != null ? raw.trim() : "";
        if (text.isEmpty() || text.contains("://")
                || text.startsWith("vnd.youtube:") || text.startsWith("youtube:")) {
            return text;
        }
        return "https://" + text;
    }

    public static boolean isYouTube(String text) {
        if (text == null || text.isEmpty()) {
            return false;
        }
        Uri uri = Uri.parse(text);
        String scheme = uri.getScheme();
        if (scheme == null) {
            return false;
        }
        if (scheme.equalsIgnoreCase("vnd.youtube") || scheme.equalsIgnoreCase("youtube")) {
            return true;
        }
        if (!scheme.equalsIgnoreCase("http") && !scheme.equalsIgnoreCase("https")) {
            return false;
        }
        String host = uri.getHost();
        if (host == null) {
            return false;
        }
        host = host.toLowerCase(Locale.US);
        return host.equals("youtu.be") || host.equals("youtube.com") || host.endsWith(".youtube.com");
    }

    /**
     * Opens the link through {@link IntentRouterActivity}: the same trampoline an external VIEW
     * intent uses, so task/back-stack handling matches a link tapped in another app.
     *
     * @return true when the router was started
     */
    public static boolean open(Context context, String url) {
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
        intent.setClass(context, IntentRouterActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            context.startActivity(intent);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
