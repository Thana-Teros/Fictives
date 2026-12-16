package ch.local.fictives;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.Activity;
import android.content.Intent;
import android.service.notification.StatusBarNotification;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.RadioButton;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 36)
public class FictivesTest {
    private SourceActivity source;
    private NotificationManager manager;

    @Before public void start() {
        source = Robolectric.buildActivity(SourceActivity.class).setup().get();
        manager = source.getSystemService(NotificationManager.class);
        Shadows.shadowOf(manager).setNotificationsEnabled(true);
    }

    private Button button(View view, String prefix) {
        if (view instanceof Button && ((Button) view).getText().toString().startsWith(prefix)) return (Button) view;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                Button found = button(group.getChildAt(i), prefix);
                if (found != null) return found;
            }
        }
        return null;
    }

    private ImageButton imageButton(View view, String description) {
        if (view instanceof ImageButton && description.equals(view.getContentDescription())) return (ImageButton) view;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                ImageButton found = imageButton(group.getChildAt(i), description);
                if (found != null) return found;
            }
        }
        return null;
    }

    private View taggedView(View view, String tag) {
        if (tag.equals(view.getTag())) return view;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                View found = taggedView(group.getChildAt(i), tag);
                if (found != null) return found;
            }
        }
        return null;
    }

    @Test public void notificationOpensTheOriginalDetail() throws Exception {
        button(source.getWindow().getDecorView(), "Colis").performClick();
        StatusBarNotification[] active = manager.getActiveNotifications();
        assertEquals(1, active.length);
        Notification n = active[0].getNotification();
        assertEquals("normal", n.getChannelId());
        n.contentIntent.send();
        Intent intent = Shadows.shadowOf(source.getApplication()).getNextStartedActivity();
        assertEquals(DestinationActivity.class.getName(), intent.getComponent().getClassName());
        DestinationActivity detail = Robolectric.buildActivity(DestinationActivity.class, intent).setup().get();
        TextView text = (TextView) ((ViewGroup) detail.findViewById(android.R.id.content)).getChildAt(0);
        assertTrue(text.getText().toString().contains("Fiche 42"));
    }

    @Test public void sameIdReplacesTheFixtureAndSilentChannelHasNoSound() {
        Button book = button(source.getWindow().getDecorView(), "Livre");
        book.performClick();
        book.performClick();
        StatusBarNotification[] active = manager.getActiveNotifications();
        assertEquals(1, active.length);
        assertEquals(17, active[0].getId());
        assertNull(manager.getNotificationChannel(active[0].getNotification().getChannelId()).getSound());
    }

    @Test public void mixedGroupIncludesOneAlarmAndOneSummary() {
        button(source.getWindow().getDecorView(), "Groupe · une fiche").performClick();
        StatusBarNotification[] active = manager.getActiveNotifications();
        assertEquals(3, active.length);
        int alarms = 0;
        int summaries = 0;
        for (StatusBarNotification entry : active) {
            Notification n = entry.getNotification();
            assertEquals("groupe-60", n.getGroup());
            if (Notification.CATEGORY_ALARM.equals(n.category)) alarms++;
            if ((n.flags & Notification.FLAG_GROUP_SUMMARY) != 0) summaries++;
        }
        assertEquals(1, alarms);
        assertEquals(1, summaries);
    }

    @Test public void iconNavigationSwitchesPagesAndCanMoveToEitherSide() {
        View root = source.findViewById(android.R.id.content);
        ImageButton notifications = imageButton(root, "Notifications");
        ImageButton notes = imageButton(root, "Notes");
        ImageButton move = imageButton(root, "Placer le menu à droite");
        assertNotNull(notifications);
        assertNotNull(notes);
        assertNotNull(move);
        LinearLayout rail = (LinearLayout) taggedView(root, "navigation_rail");
        FrameLayout pages = (FrameLayout) taggedView(root, "tab_pages");
        assertSame(rail, ((ViewGroup) rail.getParent()).getChildAt(0));
        assertEquals(View.GONE, pages.getChildAt(1).getVisibility());
        notes.performClick();
        assertEquals(View.VISIBLE, pages.getChildAt(1).getVisibility());
        move.performClick();
        assertTrue(source.getPreferences(Activity.MODE_PRIVATE).getBoolean("navigationOnRight", false));
        ViewGroup rootLayout = (ViewGroup) rail.getParent();
        assertSame(rail, rootLayout.getChildAt(1));
        assertEquals("Placer le menu à gauche", move.getContentDescription());
        move.performClick();
        assertFalse(source.getPreferences(Activity.MODE_PRIVATE).getBoolean("navigationOnRight", true));
    }

    @Test public void noteShareUsesAndroidChooserAndPreservesTextAndLink() throws Exception {
        imageButton(source.getWindow().getDecorView(), "Notes").performClick();
        button(source.getWindow().getDecorView(), "Partager").performClick();
        Intent chooser = Shadows.shadowOf(source.getApplication()).getNextStartedActivity();
        assertEquals(Intent.ACTION_CHOOSER, chooser.getAction());
        Intent send = chooser.getParcelableExtra(Intent.EXTRA_INTENT);
        assertEquals(Intent.ACTION_SEND, send.getAction());
        assertEquals("text/plain", send.getType());
        assertEquals("Bonjour !\nCafé, déjà prêt.\nÀ bientôt 👋", send.getStringExtra(Intent.EXTRA_TEXT));

        for (int i = 0; i < 3; i++) {
            RadioButton option = source.findViewById(100 + i);
            option.performClick();
            button(source.getWindow().getDecorView(), "Partager").performClick();
            chooser = Shadows.shadowOf(source.getApplication()).getNextStartedActivity();
            send = chooser.getParcelableExtra(Intent.EXTRA_INTENT);
            String expected = i == 0 ? "Bonjour !\nCafé, déjà prêt.\nÀ bientôt 👋"
                    : i == 1 ? "https://example.com/demo/note-42"
                    : "Petit rappel :\nRendez-vous à 18 h 😊\nhttps://example.com/demo/lieu";
            assertEquals(expected, send.getStringExtra(Intent.EXTRA_TEXT));
        }
    }
}
