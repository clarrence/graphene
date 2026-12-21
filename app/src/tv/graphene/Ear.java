package tv.graphene;

import android.service.notification.NotificationListenerService;

/**
 * The ear. Android lets only a "notification listener" read what other apps are playing, so gra-phene
 * has one. It reads no notifications: every callback is left as Android's empty default, and the moment
 * it is connected it asks to be let go again, so nothing wakes it while the telly sits idle. The
 * permission it needs is a line the Mac writes once (specs/011-music.md); the read works without it bound.
 */
public final class Ear extends NotificationListenerService {
    @Override
    public void onListenerConnected() {
        Music.seen = Music.count(this);   // read from the Mac with "dumpsys activity tv.graphene"
        requestUnbind();
    }
}
