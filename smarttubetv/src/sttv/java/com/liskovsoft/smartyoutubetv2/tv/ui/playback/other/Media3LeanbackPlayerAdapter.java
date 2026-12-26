package com.liskovsoft.smartyoutubetv2.tv.ui.playback.other;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import androidx.leanback.media.PlaybackGlueHost;
import androidx.leanback.media.PlayerAdapter;
import androidx.media3.common.PlaybackException;
import androidx.media3.common.Player;
import androidx.media3.common.Timeline;
import androidx.media3.common.VideoSize;

/**
 * NEWTUBE(tv-media3): media3 twin of ExoPlayer2's LeanbackPlayerAdapter (which has
 * no media3 equivalent), written against the stock leanback 1.0.0
 * {@link PlayerAdapter} API: play/pause are abstract, seek/position/duration are
 * concrete defaults to override, and state flows out through
 * {@link PlayerAdapter.Callback}. Mirrors the exo2 adapter's listener forwards
 * plus its periodic position tick while playing.
 */
public class Media3LeanbackPlayerAdapter extends PlayerAdapter implements Player.Listener {
    private final Player mPlayer;
    private final int mUpdateDelayMs;
    private final Handler mHandler = new Handler(Looper.getMainLooper());
    private final Runnable mPositionUpdater = new Runnable() {
        @Override
        public void run() {
            if (getCallback() != null) {
                getCallback().onCurrentPositionChanged(Media3LeanbackPlayerAdapter.this);
            }
            if (mPlayer.isPlaying()) {
                mHandler.postDelayed(this, mUpdateDelayMs);
            }
        }
    };

    public Media3LeanbackPlayerAdapter(Context context, Player player, int updateDelayMs) {
        mPlayer = player;
        mUpdateDelayMs = updateDelayMs;
    }

    @Override
    public void onAttachedToHost(PlaybackGlueHost host) {
        mPlayer.addListener(this);
    }

    @Override
    public void onDetachedFromHost() {
        mPlayer.removeListener(this);
        mHandler.removeCallbacks(mPositionUpdater);
    }

    @Override
    public void play() {
        mPlayer.play();
    }

    @Override
    public void pause() {
        mPlayer.pause();
    }

    @Override
    public void seekTo(long position) {
        mPlayer.seekTo(position);
    }

    @Override
    public boolean isPlaying() {
        return mPlayer.isPlaying();
    }

    @Override
    public long getDuration() {
        return mPlayer.getDuration();
    }

    @Override
    public long getCurrentPosition() {
        return mPlayer.getCurrentPosition();
    }

    @Override
    public long getBufferedPosition() {
        return mPlayer.getBufferedPosition();
    }

    @Override
    public boolean isPrepared() {
        return mPlayer.getPlaybackState() != Player.STATE_IDLE;
    }

    @Override
    public void onPlaybackStateChanged(int state) {
        Callback callback = getCallback();
        if (callback == null) {
            return;
        }
        if (state == Player.STATE_BUFFERING) {
            callback.onBufferingStateChanged(this, true);
        } else {
            callback.onBufferingStateChanged(this, false);
            if (state == Player.STATE_READY) {
                callback.onPreparedStateChanged(this);
            } else if (state == Player.STATE_ENDED) {
                callback.onPlayCompleted(this);
            }
        }
    }

    @Override
    public void onIsPlayingChanged(boolean isPlaying) {
        if (getCallback() != null) {
            getCallback().onPlayStateChanged(this);
        }
        mHandler.removeCallbacks(mPositionUpdater);
        if (isPlaying) {
            mHandler.postDelayed(mPositionUpdater, mUpdateDelayMs);
        }
    }

    @Override
    public void onTimelineChanged(Timeline timeline, int reason) {
        if (getCallback() != null) {
            getCallback().onDurationChanged(this);
            getCallback().onMetadataChanged(this);
        }
    }

    @Override
    public void onVideoSizeChanged(VideoSize videoSize) {
        if (getCallback() != null) {
            getCallback().onVideoSizeChanged(this, videoSize.width, videoSize.height);
        }
    }

    @Override
    public void onPlayerError(PlaybackException error) {
        if (getCallback() != null) {
            getCallback().onError(this, error.errorCode, String.valueOf(error.getMessage()));
        }
    }
}
