package ch.local.fictives;

import android.Manifest;
import android.app.*;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

public class SourceActivity extends Activity {
    private NotificationManager manager;
    private LinearLayout column;
    private TextView status;
    private LinearLayout root;
    private LinearLayout navigationRail;
    private FrameLayout pages;
    private ImageButton notificationsTab;
    private ImageButton notesTab;
    private ImageButton sideButton;
    private View notificationPage;
    private View notePage;
    private boolean navigationOnRight;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        manager = getSystemService(NotificationManager.class);
        manager.createNotificationChannel(new NotificationChannel("normal", "Son par défaut",
                NotificationManager.IMPORTANCE_DEFAULT));
        NotificationChannel silent = new NotificationChannel("silent", "Sans son", NotificationManager.IMPORTANCE_LOW);
        silent.setSound(null, null);
        manager.createNotificationChannel(silent);

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.HORIZONTAL);
        root.setFitsSystemWindows(true);
        navigationOnRight = getPreferences(MODE_PRIVATE).getBoolean("navigationOnRight", false);
        navigationRail = new LinearLayout(this);
        navigationRail.setTag("navigation_rail");
        navigationRail.setOrientation(LinearLayout.VERTICAL);
        navigationRail.setGravity(Gravity.CENTER_HORIZONTAL);
        navigationRail.setPadding(dp(4), dp(8), dp(4), dp(8));
        navigationRail.setBackgroundColor(0xFFF2F2F2);
        notificationsTab = navigationButton(R.drawable.ic_notifications, "Notifications");
        notesTab = navigationButton(R.drawable.ic_notes, "Notes");
        sideButton = navigationButton(R.drawable.ic_swap_sides, "");
        navigationRail.addView(notificationsTab, new LinearLayout.LayoutParams(-1, dp(56)));
        navigationRail.addView(notesTab, new LinearLayout.LayoutParams(-1, dp(56)));
        View spacer = new View(this);
        navigationRail.addView(spacer, new LinearLayout.LayoutParams(-1, 0, 1));
        navigationRail.addView(sideButton, new LinearLayout.LayoutParams(-1, dp(56)));
        pages = new FrameLayout(this);
        pages.setTag("tab_pages");
        notificationPage = buildNotificationsPage();
        notePage = buildNotesPage();
        pages.addView(notificationPage);
        pages.addView(notePage);
        notePage.setVisibility(View.GONE);
        notificationsTab.setOnClickListener(v -> selectPage(false));
        notesTab.setOnClickListener(v -> selectPage(true));
        sideButton.setOnClickListener(v -> {
            navigationOnRight = !navigationOnRight;
            getPreferences(MODE_PRIVATE).edit().putBoolean("navigationOnRight", navigationOnRight).apply();
            updateSideDescription();
            arrangeNavigation();
        });
        updateSideDescription();
        arrangeNavigation();
        setContentView(root);
        if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
        }
    }

    private ImageButton navigationButton(int icon, String description) {
        ImageButton button = new ImageButton(this);
        button.setImageResource(icon);
        button.setContentDescription(description);
        button.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        button.setPadding(dp(16), dp(16), dp(16), dp(16));
        button.setBackgroundColor(Color.TRANSPARENT);
        return button;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private void selectPage(boolean notes) {
        notificationPage.setVisibility(notes ? View.GONE : View.VISIBLE);
        notePage.setVisibility(notes ? View.VISIBLE : View.GONE);
        int active = 0xFF0D47A1;
        int inactive = 0xFF505050;
        notificationsTab.setImageTintList(ColorStateList.valueOf(notes ? inactive : active));
        notesTab.setImageTintList(ColorStateList.valueOf(notes ? active : inactive));
        notificationsTab.setBackgroundColor(notes ? Color.TRANSPARENT : 0xFFDCEBFA);
        notesTab.setBackgroundColor(notes ? 0xFFDCEBFA : Color.TRANSPARENT);
    }

    private void updateSideDescription() {
        sideButton.setContentDescription(navigationOnRight ? "Placer le menu à gauche" : "Placer le menu à droite");
    }

    private void arrangeNavigation() {
        root.removeAllViews();
        int railWidth = dp(64);
        if (navigationOnRight) {
            root.addView(pages, new LinearLayout.LayoutParams(0, -1, 1));
            root.addView(navigationRail, new LinearLayout.LayoutParams(railWidth, -1));
        } else {
            root.addView(navigationRail, new LinearLayout.LayoutParams(railWidth, -1));
            root.addView(pages, new LinearLayout.LayoutParams(0, -1, 1));
        }
        selectPage(notePage.getVisibility() == View.VISIBLE);
    }

    private ScrollView page() {
        ScrollView page = new ScrollView(this);
        page.setFitsSystemWindows(true);
        column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setPadding(36, 28, 36, 40);
        page.addView(column);
        return page;
    }

    private android.view.View buildNotificationsPage() {
        ScrollView page = page();
        status = new TextView(this);
        status.setTextSize(19);
        status.setText(manager.areNotificationsEnabled() ? "Choisir une notification fictive"
                : "Autorisez les notifications de Fictives pour le test.");
        column.addView(status);
        button("Colis 42 · son normal", 42, null);
        button("Livre 17 · silencieuse", 17, null);
        button("Appel fictif", 31, Notification.CATEGORY_CALL);
        button("Alarme fictive", 32, Notification.CATEGORY_ALARM);
        button("En cours · persistante", 33, null);
        Button group = new Button(this);
        group.setText("Groupe · deux fiches");
        group.setOnClickListener(v -> sendGroup(false));
        column.addView(group);
        Button secondGroup = new Button(this);
        secondGroup.setText("Autre groupe · deux fiches");
        secondGroup.setOnClickListener(v -> sendGroup(false, 80));
        column.addView(secondGroup);
        Button mixed = new Button(this);
        mixed.setText("Groupe · une fiche et une alarme fictive");
        mixed.setOnClickListener(v -> sendGroup(true));
        column.addView(mixed);
        Button finishTest = new Button(this);
        finishTest.setText("Terminer la tâche persistante");
        finishTest.setOnClickListener(v -> manager.cancel(33));
        column.addView(finishTest);
        return page;
    }

    private android.view.View buildNotesPage() {
        ScrollView page = page();
        TextView intro = new TextView(this);
        intro.setText("Choisissez un exemple, puis partagez le texte préparé.");
        intro.setTextSize(17);
        column.addView(intro);
        String[] examples = {
                "Bonjour !\nCafé, déjà prêt.\nÀ bientôt 👋",
                "https://example.com/demo/note-42",
                "Petit rappel :\nRendez-vous à 18 h 😊\nhttps://example.com/demo/lieu"
        };
        RadioGroup choices = new RadioGroup(this);
        choices.setOrientation(RadioGroup.VERTICAL);
        String[] labels = {"Texte", "Lien de démonstration", "Texte et lien"};
        for (int i = 0; i < labels.length; i++) {
            RadioButton choice = new RadioButton(this);
            choice.setText(labels[i]);
            choice.setId(100 + i);
            choices.addView(choice);
        }
        choices.check(100);
        column.addView(choices);
        TextView preview = new TextView(this);
        preview.setTextSize(18);
        preview.setPadding(20, 24, 20, 24);
        preview.setGravity(Gravity.CENTER_VERTICAL);
        preview.setText(examples[0]);
        column.addView(preview);
        choices.setOnCheckedChangeListener((group, checkedId) -> {
            int index = Math.max(0, checkedId - 100);
            preview.setText(examples[Math.min(index, examples.length - 1)]);
        });
        Button share = new Button(this);
        share.setText("Partager");
        share.setOnClickListener(v -> {
            int index = Math.max(0, choices.getCheckedRadioButtonId() - 100);
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType("text/plain");
            send.putExtra(Intent.EXTRA_TEXT, examples[Math.min(index, examples.length - 1)]);
            startActivity(Intent.createChooser(send, "Partager"));
        });
        column.addView(share);
        return page;
    }

    @Override protected void onResume() {
        super.onResume();
        if (status != null) {
            status.setText(manager.areNotificationsEnabled() ? "Choisir une notification fictive"
                    : "Autorisez les notifications de Fictives pour le test.");
        }
    }

    private void sendGroup(boolean mixed) {
        sendGroup(mixed, mixed ? 60 : 50);
    }

    private void sendGroup(boolean mixed, int base) {
        if (!manager.areNotificationsEnabled()) return;
        String label = mixed ? "Groupe mixte" : "Groupe lecture";
        for (int part : new int[]{1, 2, 0}) {
            int id = base + part;
            PendingIntent open = PendingIntent.getActivity(this, id,
                    new Intent(this, DestinationActivity.class).putExtra("id", id), PendingIntent.FLAG_IMMUTABLE);
            boolean alarm = mixed && part == 2;
            Notification n = new Notification.Builder(this, "silent")
                    .setSmallIcon(R.drawable.ic_test).setContentIntent(open).setAutoCancel(true)
                    .setGroup("groupe-" + base).setGroupSummary(part == 0)
                    .setCategory(alarm ? Notification.CATEGORY_ALARM : Notification.CATEGORY_MESSAGE)
                    .setContentTitle(part == 0 ? label : (alarm ? "Alarme fictive" : "Fiche " + id))
                    .setContentText(part == 0 ? "Deux éléments fictifs" : label)
                    .setVisibility(Notification.VISIBILITY_PUBLIC).build();
            manager.notify(id, n);
        }
        status.setText("Envoi demandé · " + label);
    }

    private void button(String label, int id, String category) {
        Button button = new Button(this);
        button.setText(label);
        button.setOnClickListener(v -> {
            if (!manager.areNotificationsEnabled()) return;
            Intent intent = new Intent(this, DestinationActivity.class).putExtra("id", id);
            PendingIntent open = PendingIntent.getActivity(this, id, intent, PendingIntent.FLAG_IMMUTABLE);
            Notification n = new Notification.Builder(this, id == 42 ? "normal" : "silent")
                    .setSmallIcon(R.drawable.ic_test).setCategory(category)
                    .setContentTitle(label).setContentText("Test local · toucher pour ouvrir la fiche " + id)
                    .setContentIntent(open).setAutoCancel(id != 33).setOngoing(id == 33)
                    .setVisibility(Notification.VISIBILITY_PUBLIC).build();
            manager.notify(id, n);
            status.setText("Envoi demandé · fiche " + id);
        });
        column.addView(button);
    }
}
