
package com.example.widget;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.view.View;
import android.widget.RemoteViews;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Shader;
import android.graphics.LinearGradient;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;

import java.util.Calendar;
import java.util.Locale;

public class WaterWidgetProvider extends AppWidgetProvider {

    private static final String PREFS = "WaterTrackerPrefs";

    private static final String ACTION_ADD =
            "com.example.widget.WATER_ADD";

    private static final String ACTION_REFRESH =
            "com.example.widget.WATER_REFRESH";

private static final String ACTION_RESET = "com.example.widget.WATER_RESET";

    private static final int GLASS_ML = 250;
    private static final int DAILY_GOAL = 2000;

    private static final long ONE_HOUR =
            60 * 60 * 1000L;

    private static final long COOLDOWN =
            30 * 60 * 1000L;

    private static final int DAY_START = 6;
    private static final int DAY_END = 19;

    @Override
    public void onReceive(Context context, Intent intent) {

        super.onReceive(context, intent);

        if (intent == null || intent.getAction() == null) {
            return;
        }

        String action = intent.getAction();

        SharedPreferences prefs =
                context.getSharedPreferences(
                        PREFS, Context.MODE_PRIVATE);

        long now = System.currentTimeMillis();

        if (ACTION_ADD.equals(action)) {

            resetDailyDataIfRequired(prefs, now);

            if (!isDaytime()) {
                updateAllWidgets(context);
                scheduleNextRefresh(context);
                return;
            }

            long nextAllowed =
                    prefs.getLong("nextAllowedDrinkTime", 0);

            // Prevent repeated clicks during cooldown.
            if (now < nextAllowed) {
                updateAllWidgets(context);
                scheduleNextRefresh(context);
                return;
            }

            int amount = prefs.getInt("amount", 0);

            amount = Math.min(
                    amount + GLASS_ML,
                    DAILY_GOAL
            );

            prefs.edit()
                    .putInt("amount", amount)
                    .putLong("lastDrinkTime", now)
                    .putLong("nextAllowedDrinkTime", now + COOLDOWN)
                    .putLong("activityStartTime", now)
                    .apply();

            updateAllWidgets(context);
            scheduleNextRefresh(context);

        } else if (ACTION_REFRESH.equals(action)) {

            resetDailyDataIfRequired(prefs, now);

            updateAllWidgets(context);
            scheduleNextRefresh(context);
        }else if (ACTION_RESET.equals(action)) {
    long t = System.currentTimeMillis();

    prefs.edit()
        .putInt("amount", 0)
        .putLong("lastDrinkTime", t)
        .putLong("nextAllowedDrinkTime", 0)
        .putLong("activityStartTime", 0)
        .apply();

    updateAllWidgets(context);
    scheduleNextRefresh(context);
}
    }

    @Override
    public void onUpdate(
            Context context,
            AppWidgetManager manager,
            int[] appWidgetIds) {

        SharedPreferences prefs =
                context.getSharedPreferences(
                        PREFS, Context.MODE_PRIVATE);

        resetDailyDataIfRequired(
                prefs,
                System.currentTimeMillis()
        );

        updateAllWidgets(context);
        scheduleNextRefresh(context);
    }

    // --------------------------------
    // DAY / NIGHT
    // --------------------------------

    private boolean isDaytime() {

        Calendar calendar = Calendar.getInstance();

        int hour = calendar.get(Calendar.HOUR_OF_DAY);

        return hour >= DAY_START && hour < DAY_END;
    }

    private long getTodayStart() {

        Calendar calendar = Calendar.getInstance();

        // Before 6 AM, the current tracking day
        // belongs to the previous calendar day.
        if (calendar.get(Calendar.HOUR_OF_DAY) < DAY_START) {
            calendar.add(Calendar.DAY_OF_YEAR, -1);
        }

        calendar.set(Calendar.HOUR_OF_DAY, DAY_START);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);

        return calendar.getTimeInMillis();
    }

    private long getTodaySixPm() {

        Calendar calendar = Calendar.getInstance();

        calendar.set(Calendar.HOUR_OF_DAY, DAY_END);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);

        return calendar.getTimeInMillis();
    }

    private long getNextSixAm() {

        Calendar calendar = Calendar.getInstance();

        calendar.set(Calendar.HOUR_OF_DAY, DAY_START);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);

        if (calendar.getTimeInMillis()
                <= System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_YEAR, 1);
        }

        return calendar.getTimeInMillis();
    }

    // --------------------------------
    // DAILY RESET
    // --------------------------------

    private void resetDailyDataIfRequired(
            SharedPreferences prefs,
            long now) {

        long todayStart = getTodayStart();

        long savedDayStart =
                prefs.getLong("dayStart", 0);

        if (savedDayStart != todayStart) {

            prefs.edit()
                    .putInt("amount", 0)
                    .putLong("lastDrinkTime", todayStart)
                    .putLong("nextAllowedDrinkTime", 0)
                    .putLong("activityStartTime", 0)
                    .putLong("dayStart", todayStart)
                    .apply();
        }
    }

    // --------------------------------
    // UPDATE WIDGETS
    // --------------------------------

    private void updateAllWidgets(Context context) {

        AppWidgetManager manager =
                AppWidgetManager.getInstance(context);

        ComponentName component =
                new ComponentName(
                        context,
                        WaterWidgetProvider.class
                );

        int[] ids = manager.getAppWidgetIds(component);

        for (int id : ids) {
            updateWidget(context, manager, id);
        }
    }

    private void updateWidget(
            Context context,
            AppWidgetManager manager,
            int widgetId) {

        SharedPreferences prefs =
                context.getSharedPreferences(
                        PREFS, Context.MODE_PRIVATE);

        long now = System.currentTimeMillis();

        int amount = prefs.getInt("amount", 0);

        long lastDrinkTime =
                prefs.getLong("lastDrinkTime", 0);

        long activityStart =
                prefs.getLong("activityStartTime", 0);

        long nextAllowed =
                prefs.getLong("nextAllowedDrinkTime", 0);

        boolean daytime = isDaytime();

        // --------------------------------
        // VISIBLE STOPWATCH
        // --------------------------------

        long elapsed = activityStart == 0
                ? 0
                : Math.max(0, now - activityStart);

        long totalSeconds = elapsed / 1000;

        long minutes = totalSeconds / 60;
        long seconds = totalSeconds % 60;

        String activityTime = String.format(
                Locale.US,
                "%02d:%02d",
                minutes,
                seconds
        );

        // --------------------------------
        // AVATAR STAGES
        // --------------------------------

        int imageResource;
        String mood;

        if (!daytime) {

            imageResource = R.drawable.stage3;
            mood = "Good night";

        } else {

            long drinkElapsed =
                    Math.max(0, now - lastDrinkTime);

            if (drinkElapsed < ONE_HOUR) {

                imageResource = R.drawable.stage3;
                mood = "Looking fresh!";

            } else if (drinkElapsed < 2 * ONE_HOUR) {

                imageResource = R.drawable.stage2;
                mood = "Time to drink water!";

            } else {

                imageResource = R.drawable.stage1;
                mood = "Don't forget your water!";
            }
        }

        // --------------------------------
        // CREATE REMOTE VIEWS
        // --------------------------------

        RemoteViews views = new RemoteViews(
                context.getPackageName(),
                R.layout.water_widget_layout
        );

       Bitmap fadedAvatar = getFadedAvatar(context, imageResource);

if (fadedAvatar != null) {
    views.setImageViewBitmap(R.id.water_avatar, fadedAvatar);
}

        views.setTextViewText(
                R.id.water_mood,
                mood
        );

        views.setTextViewText(
                R.id.water_amount,
                String.format(
                        Locale.US,
                        "%.2f L",
                        amount / 1000.0
                )
        );

        views.setTextViewText(
                R.id.water_count,
                amount + " / " + DAILY_GOAL + " ml"
        );

        views.setProgressBar(
                R.id.water_progress,
                DAILY_GOAL,
                amount,
                false
        );

        // Visible timer
        views.setTextViewText(
                R.id.water_activity_timer,
                activityTime
        );

        // --------------------------------
        // BUTTON COOLDOWN
        // --------------------------------

        boolean cooldownActive = now < nextAllowed;

        boolean canDrink = daytime && !cooldownActive;

        views.setViewVisibility(
                R.id.water_add,
                daytime ? View.VISIBLE : View.GONE
        );

        views.setBoolean(
                R.id.water_add,
                "setEnabled",
                canDrink
        );

        views.setInt(
    R.id.water_add,
    "setBackgroundResource",
    canDrink
        ? R.drawable.water_button_enabled
        : R.drawable.water_button_disabled
);

views.setTextColor(
    R.id.water_add,
    canDrink ? 0xFFFFFFFF : 0xFFB0BEC5
);

        setAddButtonAction(context, views);
        setResetButtonAction(context, views);

        manager.updateAppWidget(widgetId, views);
    }

    // --------------------------------
    // BUTTON ACTION
    // --------------------------------

    private void setAddButtonAction(
            Context context,
            RemoteViews views) {

        Intent intent = new Intent(
                context,
                WaterWidgetProvider.class
        );

        intent.setAction(ACTION_ADD);

        PendingIntent pendingIntent =
                PendingIntent.getBroadcast(
                        context,
                        1,
                        intent,
                        PendingIntent.FLAG_UPDATE_CURRENT |
                                PendingIntent.FLAG_IMMUTABLE
                );

        views.setOnClickPendingIntent(
                R.id.water_add,
                pendingIntent
        );
    }

    // --------------------------------
    // AUTOMATIC REFRESH SCHEDULER
    // --------------------------------

    private void scheduleNextRefresh(Context context) {

        long now = System.currentTimeMillis();

        SharedPreferences prefs =
                context.getSharedPreferences(
                        PREFS, Context.MODE_PRIVATE);

        long nextTrigger;

        if (!isDaytime()) {

            nextTrigger = getNextSixAm();

        } else {

            long lastDrinkTime =
                    prefs.getLong(
                            "lastDrinkTime",
                            getTodayStart()
                    );

            long nextAllowed =
                    prefs.getLong(
                            "nextAllowedDrinkTime",
                            0
                    );

            long activityStart =
                    prefs.getLong(
                            "activityStartTime",
                            0
                    );

            // First upcoming event: 6 PM.
            nextTrigger = getTodaySixPm();

            // Stage 2 transition.
            long stage2Time =
                    lastDrinkTime + ONE_HOUR;

            if (stage2Time > now) {
                nextTrigger = Math.min(
                        nextTrigger,
                        stage2Time
                );
            }

            // Stage 1 transition.
            long stage1Time =
                    lastDrinkTime + 2 * ONE_HOUR;

            if (stage1Time > now) {
                nextTrigger = Math.min(
                        nextTrigger,
                        stage1Time
                );
            }

            // Cooldown expiry.
            if (nextAllowed > now) {
                nextTrigger = Math.min(
                        nextTrigger,
                        nextAllowed
                );
            }

            // Visible stopwatch: refresh once per minute.
            if (activityStart > 0) {

                long nextMinute =
                        ((now / 60000) + 1) * 60000;

                nextTrigger = Math.min(
                        nextTrigger,
                        nextMinute
                );
            }
        }

        Intent intent = new Intent(
                context,
                WaterWidgetProvider.class
        );

        intent.setAction(ACTION_REFRESH);

        PendingIntent pendingIntent =
                PendingIntent.getBroadcast(
                        context,
                        2,
                        intent,
                        PendingIntent.FLAG_UPDATE_CURRENT |
                                PendingIntent.FLAG_IMMUTABLE
                );

        AlarmManager alarmManager =
                (AlarmManager) context.getSystemService(
                        Context.ALARM_SERVICE
                );

        if (alarmManager != null) {

            alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    nextTrigger,
                    pendingIntent
            );
        }
    }

    private void setResetButtonAction(Context context, RemoteViews views) {
    Intent intent = new Intent(context, WaterWidgetProvider.class);
    intent.setAction(ACTION_RESET);

    PendingIntent pendingIntent = PendingIntent.getBroadcast(
        context,
        3,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
    );

    views.setOnClickPendingIntent(R.id.water_reset, pendingIntent);
}
private Bitmap getFadedAvatar(Context context, int imageResource) {

    Bitmap original = BitmapFactory.decodeResource(
        context.getResources(), imageResource
    );

    if (original == null) {
        return null;
    }

    int width = original.getWidth();
    int height = original.getHeight();

    Bitmap result = Bitmap.createBitmap(
        width, height, Bitmap.Config.ARGB_8888
    );

    Canvas canvas = new Canvas(result);

    // Draw original avatar
    canvas.drawBitmap(original, 0, 0, null);

    // Start fading at 75% of image height
    float fadeStart = height * 0.75f;

    Paint maskPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    maskPaint.setShader(new LinearGradient(
        0,
        fadeStart,
        0,
        height,
        0xFFFFFFFF,
        0x00FFFFFF,
        Shader.TileMode.CLAMP
    ));

    // Apply alpha mask directly to the image
    maskPaint.setXfermode(
        new PorterDuffXfermode(PorterDuff.Mode.DST_IN)
    );

    canvas.drawRect(
        0, 0, width, height, maskPaint
    );

    maskPaint.setXfermode(null);

    original.recycle();

    return result;
}
}
