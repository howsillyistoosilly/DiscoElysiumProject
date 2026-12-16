package com.discocheck.widget;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.util.Log;
import android.view.View;
import android.widget.RemoteViews;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Home-screen widget for Disco Elysium checks.
 *
 * Visual States & Flow:
 *   1. STANDBY: Clean "Click to spin" over Waved Volition card.
 *   2. MONTAGE: Premade 8-frame AnimationDrawable played natively in-launcher (single IPC).
 *   3. RESULT: Resolved skill card with portrait, dice, title and legible quote.
 *   4. VOLITION: Rapid-tap cooldown (10s) reminder with live countdown.
 *   5. REFRESH: Screen unlock (USER_PRESENT) resets widget face to standby while keeping last roll for the app.
 */
public final class DiscoWidgetProvider extends AppWidgetProvider {

    private static final String TAG          = "DiscoWidget";
    public static final String ACTION_ROLL   = "com.discocheck.widget.ROLL";
    public static final String ACTION_RESET  = "com.discocheck.widget.RESET";

    public static final String PREFS              = "disco_widget_prefs";
    public static final String KEY_HAS_ROLLED     = "has_rolled";
    public static final String KEY_LAST_ROLL_MS   = "last_roll_ms";
    public static final String KEY_LAST_D1        = "last_d1";
    public static final String KEY_LAST_D2        = "last_d2";
    public static final String KEY_LAST_TITLE     = "last_title";
    public static final String KEY_LAST_QUOTE     = "last_quote";
    public static final String KEY_LAST_ASSET     = "last_asset";
    public static final String KEY_LAST_ACCENT    = "last_accent";
    public static final String KEY_CUSTOM_QUOTES  = "custom_quotes_json";

    private static final long COOLDOWN_MS = 10_000L;
    private static final long MONTAGE_DURATION_MS = 630L;
    private static final long DICE_HOLD_MS = 420L;
    private static final long FADE_STEP_MS = 65L;

    private static final AtomicBoolean isRolling = new AtomicBoolean(false);

    private static final int[] DIE_DRAWABLES = {
        R.drawable.die1,
        R.drawable.die2,
        R.drawable.die3,
        R.drawable.die4,
        R.drawable.die5,
        R.drawable.die6
    };

    // ── 24-skill dataset (aligned with backend & MainActivity) ────────────────
    private static final String[][] SKILLS = {
        // INTELLECT
        { "LOGIC",
          "Do it for the picture puzzle. Put it all together. Solve the world. One conversation at a time.",
          "skills/Intellect/Logic.jpg", "#C4A35A" },
        { "ENCYCLOPEDIA",
          "Your mangled brain would like you to know there is a boxer called Contact Mike.",
          "skills/Intellect/Encyclopedia.jpg", "#C4A35A" },
        { "RHETORIC",
          "Abject failure on all fronts \u2014 until you came along! You are The Last Communist. Now get to work, comrade.",
          "skills/Intellect/Rhetoric.jpg", "#C4A35A" },
        { "DRAMA",
          "Everyone knows you can\u2019t trust artists. They\u2019re nearly as bad as clowns.",
          "skills/Intellect/Drama.jpg", "#C4A35A" },
        { "CONCEPTUALIZATION",
          "The world\u2019s most precious material, reserved for those she lets close enough to feel it. You are stealing a touch.",
          "skills/Intellect/Conceptualization.jpg", "#C4A35A" },
        { "VISUAL CALCULUS",
          "The man does not know the bullet has entered his brain. He never will. Death comes faster than the realization.",
          "skills/Intellect/Visual_Calculus.jpg", "#C4A35A" },

        // PSYCHE
        { "VOLITION",
          "No. This is somewhere to be. Streets and sodium lights. The sky, the world. You\u2019re still alive.",
          "skills/Psyche/Volition.jpg", "#8170B2" },
        { "INLAND EMPIRE",
          "A tremendous loneliness comes over you. Everybody in the world is doing something without you.",
          "skills/Psyche/Inland_Empire.jpg", "#8170B2" },
        { "EMPATHY",
          "This is a very, very sad man who has just seen something that\u2019s made him forget his sadness.",
          "skills/Psyche/Empathy.jpg", "#8170B2" },
        { "AUTHORITY",
          "And you? Is it an honour to work with you? Don\u2019t ask him, ask yourself.",
          "skills/Psyche/Authority.jpg", "#8170B2" },
        { "SUGGESTION",
          "This was not about failure or success. This was always going to be horror. I should not have suggested it.",
          "skills/Psyche/Suggestion.jpg", "#8170B2" },
        { "ESPRIT DE CORPS",
          "If an assault were launched right now \u2014 this man would hurl himself in death\u2019s way to save you.",
          "skills/Psyche/Espirit_De_Corps.jpg", "#8170B2" },

        // PHYSIQUE
        { "ENDURANCE",
          "Think about the seagull\u2019s story. Endurance and adaptation. No time for sentimental bullshit. Just like you.",
          "skills/Physique/Endurance.jpg", "#A84F63" },
        { "PAIN THRESHOLD",
          "Tenderness curdled into pain or something darker. A love aborted and smothered beneath a boot heel.",
          "skills/Physique/Pain_Threshold.jpg", "#A84F63" },
        { "PHYSICAL INSTRUMENT",
          "Cold and heavy \u2014 like truth.",
          "skills/Physique/Physical_Instrument.jpg", "#A84F63" },
        { "ELECTROCHEMISTRY",
          "The funk soul brother at the back of his head has gone dark. Forever.",
          "skills/Physique/Electrochemistry.jpg", "#A84F63" },
        { "SHIVERS",
          "I am a fragment of the world spirit, the genius loci of Revachol. I\u2019ve seen you with her \u2014 and without her.",
          "skills/Physique/Shivers.jpg", "#A84F63" },
        { "HALF LIGHT",
          "He whispers with such predatory hunger it borders on longing.",
          "skills/Physique/Half_Light.jpg", "#A84F63" },

        // MOTORICS
        { "HAND/EYE COORDINATION",
          "A gun is a tool for putting holes into things far away. Sometimes those things are human heads. Keep your fingers steady.",
          "skills/Motorics/Hand_Eye_Coordination.jpg", "#6C9B9A" },
        { "PERCEPTION",
          "Listen closely. The silence here is not empty; it is crowded with things people decided not to say.",
          "skills/Motorics/Perception.jpg", "#6C9B9A" },
        { "REACTION SPEED",
          "The second ticks by like a falling guillotine blade. Move, or be severed.",
          "skills/Motorics/Reaction_Speed.jpg", "#6C9B9A" },
        { "SAVOIR FAIRE",
          "Style is not an accident. It is a calculated declaration of war against the mundane.",
          "skills/Motorics/Savoir_Faire.jpg", "#6C9B9A" },
        { "INTERFACING",
          "The needle drops into the groove. You understand machines because they are the only things that tell the simple truth.",
          "skills/Motorics/Interfacing.jpg", "#6C9B9A" },
        { "COMPOSURE",
          "Straighten your collar. Swallow the bile. No one can know that your heart is coming apart at the seams.",
          "skills/Motorics/Composure.jpg", "#6C9B9A" },
    };

    // ── AppWidgetProvider lifecycle ───────────────────────────────────────────

    @Override
    public void onUpdate(Context ctx, AppWidgetManager mgr, int[] ids) {
        for (int id : ids) {
            showIdle(ctx, mgr, id);
        }
    }

    @Override
    public void onReceive(Context ctx, Intent intent) {
        super.onReceive(ctx, intent);
        String action = intent.getAction();

        if (Intent.ACTION_USER_PRESENT.equals(action) || ACTION_RESET.equals(action)) {
            handleReset(ctx, intent);
            return;
        }

        if (ACTION_ROLL.equals(action)) {
            AppWidgetManager mgr = AppWidgetManager.getInstance(ctx);
            int targetId = intent.getIntExtra(
                    AppWidgetManager.EXTRA_APPWIDGET_ID,
                    AppWidgetManager.INVALID_APPWIDGET_ID);

            if (targetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                handleRoll(ctx, mgr, targetId);
            } else {
                ComponentName cn = new ComponentName(ctx, DiscoWidgetProvider.class);
                int[] ids = mgr.getAppWidgetIds(cn);
                if (ids != null) {
                    for (int id : ids) {
                        handleRoll(ctx, mgr, id);
                    }
                }
            }
        }
    }

    private void handleReset(Context ctx, Intent intent) {
        SharedPreferences prefs = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        prefs.edit()
             .putBoolean(KEY_HAS_ROLLED, false)
             .remove(KEY_LAST_ROLL_MS)
             .apply();

        AppWidgetManager mgr = AppWidgetManager.getInstance(ctx);
        int targetId = intent != null
                ? intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
                : AppWidgetManager.INVALID_APPWIDGET_ID;

        if (targetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
            showIdle(ctx, mgr, targetId);
        } else {
            ComponentName cn = new ComponentName(ctx, DiscoWidgetProvider.class);
            int[] ids = mgr.getAppWidgetIds(cn);
            if (ids != null) {
                for (int id : ids) {
                    showIdle(ctx, mgr, id);
                }
            }
        }
    }

    // ── State & Roll handling ─────────────────────────────────────────────────

    private void showIdle(Context ctx, AppWidgetManager mgr, int id) {
        RemoteViews rv = buildBase(ctx, id);
        rv.setViewVisibility(R.id.widget_idle_layout, View.VISIBLE);
        rv.setViewVisibility(R.id.widget_montage_layout, View.GONE);
        rv.setViewVisibility(R.id.widget_dice_layout, View.GONE);
        rv.setViewVisibility(R.id.widget_result_layout, View.GONE);
        push(mgr, id, rv);
    }

    private void handleRoll(Context ctx, AppWidgetManager mgr, int id) {
        SharedPreferences prefs = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        long lastMs    = prefs.getLong(KEY_LAST_ROLL_MS, 0);
        boolean rolled = prefs.getBoolean(KEY_HAS_ROLLED, false);
        long elapsed   = System.currentTimeMillis() - lastMs;

        if (rolled && elapsed < COOLDOWN_MS) {
            showVolitionCooldown(ctx, mgr, id, prefs, elapsed);
            return;
        }

        if (!isRolling.compareAndSet(false, true)) {
            return;
        }

        final PendingResult pendingResult = goAsync();

        new Thread(() -> {
            try {
                runRollAnimation(ctx, mgr, id, prefs);
            } catch (Throwable t) {
                Log.e(TAG, "Error in roll animation", t);
            } finally {
                isRolling.set(false);
                pendingResult.finish();
            }
        }).start();
    }

    private void runRollAnimation(Context ctx, AppWidgetManager mgr, int id, SharedPreferences prefs) {
        Random rng = new Random();
        int finalD1 = rng.nextInt(6) + 1;
        int finalD2 = rng.nextInt(6) + 1;

        String finalTitle, finalQuote, finalAsset, finalAccent;

        if (finalD1 == 1 && finalD2 == 1) {
            finalTitle  = "CRITICAL FAILURE";
            finalQuote  = "Two ones stare back at you like empty eye sockets. The universe simply refuses to cooperate.";
            finalAsset  = "skills/Physique/Half_Light.jpg";
            finalAccent = "#D71921";
        } else if (finalD1 == 6 && finalD2 == 6) {
            finalTitle  = "CRITICAL SUCCESS";
            finalQuote  = "Double sixes. Pure, unadulterated transcendence. You could split an atom with your bare grin.";
            finalAsset  = "skills/Psyche/Volition.jpg";
            finalAccent = "#7D6BB3";
        } else {
            List<String[]> pool = buildSkillPool(prefs);
            String[] sk = pool.get(rng.nextInt(pool.size()));
            finalTitle  = sk[0];
            finalQuote  = sk[1];
            finalAsset  = sk[2];
            finalAccent = sk[3];
        }

        prefs.edit()
             .putBoolean(KEY_HAS_ROLLED, true)
             .putLong(KEY_LAST_ROLL_MS, System.currentTimeMillis())
             .putInt(KEY_LAST_D1, finalD1)
             .putInt(KEY_LAST_D2, finalD2)
             .putString(KEY_LAST_TITLE, finalTitle)
             .putString(KEY_LAST_QUOTE, finalQuote)
             .putString(KEY_LAST_ASSET, finalAsset)
             .putString(KEY_LAST_ACCENT, finalAccent)
             .apply();

        // ── Phase 1: Premade montage that darkens smoothly to #090A0E ────────
        RemoteViews montageRv = buildBase(ctx, id);
        montageRv.setViewVisibility(R.id.widget_idle_layout, View.GONE);
        montageRv.setViewVisibility(R.id.widget_montage_layout, View.VISIBLE);
        montageRv.setViewVisibility(R.id.widget_dice_layout, View.GONE);
        montageRv.setViewVisibility(R.id.widget_result_layout, View.GONE);
        push(mgr, id, montageRv);

        try {
            Thread.sleep(MONTAGE_DURATION_MS);
        } catch (InterruptedException ignored) {}

        // ── Phase 2: Darkened background + rolled 2d6 dice shown first ───────
        RemoteViews diceRv = buildBase(ctx, id);
        diceRv.setViewVisibility(R.id.widget_idle_layout, View.GONE);
        diceRv.setViewVisibility(R.id.widget_montage_layout, View.GONE);
        diceRv.setViewVisibility(R.id.widget_dice_layout, View.VISIBLE);
        diceRv.setViewVisibility(R.id.widget_result_layout, View.GONE);
        diceRv.setImageViewResource(R.id.widget_reveal_die_one, DIE_DRAWABLES[finalD1 - 1]);
        diceRv.setImageViewResource(R.id.widget_reveal_die_two, DIE_DRAWABLES[finalD2 - 1]);
        diceRv.setTextViewText(R.id.widget_reveal_total, "ROLLED " + (finalD1 + finalD2));
        push(mgr, id, diceRv);

        // Pre-decode final portrait while user views the rolled dice
        Bitmap finalPortrait = decodePortrait(ctx, finalAsset);
        String formattedQuote = formatQuote(finalQuote);

        try {
            Thread.sleep(DICE_HOLD_MS);
        } catch (InterruptedException ignored) {}

        // ── Phase 3: Fade out darkness into the actual rolled image ──────────
        int[] veilSteps = { R.drawable.disco_reveal_veil_1, R.drawable.disco_reveal_veil_2 };
        for (int veilRes : veilSteps) {
            renderResultWithBitmap(ctx, mgr, id, finalTitle, formattedQuote,
                    finalPortrait, finalAccent, finalD1, finalD2, veilRes);
            try {
                Thread.sleep(FADE_STEP_MS);
            } catch (InterruptedException ignored) {}
        }

        renderResultWithBitmap(ctx, mgr, id, finalTitle, formattedQuote,
                finalPortrait, finalAccent, finalD1, finalD2, 0);
    }

    private List<String[]> buildSkillPool(SharedPreferences prefs) {
        List<String[]> pool = new ArrayList<>(SKILLS.length + 8);
        for (String[] s : SKILLS) {
            pool.add(s);
        }
        String customJson = prefs.getString(KEY_CUSTOM_QUOTES, "[]");
        try {
            JSONArray arr = new JSONArray(customJson);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.optJSONObject(i);
                if (obj == null) continue;
                String quote = obj.optString("quote", "").trim();
                String assetPath = obj.optString("asset_path", "").trim();
                String title = obj.optString("skill", obj.optString("header", "CUSTOM NOTE")).trim();
                String accent = obj.optString("accent_color", "#C4A35A").trim();
                if (!quote.isEmpty() && !assetPath.isEmpty()) {
                    if (!assetPath.startsWith("skills/")) {
                        assetPath = "skills/" + assetPath;
                    }
                    pool.add(new String[] { title, quote, assetPath, accent });
                }
            }
        } catch (Exception e) {
            Log.w(TAG, "Failed parsing custom quotes", e);
        }
        return pool;
    }

    private static String formatQuote(String raw) {
        String clean = raw == null ? "" : raw.trim();
        if (clean.startsWith("\u201C") && clean.endsWith("\u201D")) {
            return clean;
        }
        return "\u201C" + clean + "\u201D";
    }

    private void showVolitionCooldown(Context ctx, AppWidgetManager mgr, int id,
                                      SharedPreferences prefs, long elapsed) {
        long secLeft = Math.max(1, (long) Math.ceil((COOLDOWN_MS - elapsed) / 1000.0));
        int d1 = prefs.getInt(KEY_LAST_D1, 3);
        int d2 = prefs.getInt(KEY_LAST_D2, 4);

        String title = "VOLITION";
        String quote = "\u201CHold it together. Take a breath. The dice aren\u2019t going anywhere"
                + " \u2014 give it " + secLeft + " more second"
                + (secLeft == 1 ? "" : "s") + " before you throw again.\u201D";
        String asset = "skills/Psyche/Volition.jpg";
        String accent = "#8170B2";

        renderResultState(ctx, mgr, id, title, quote, asset, accent, d1, d2);
    }

    private void renderResultState(Context ctx, AppWidgetManager mgr, int id,
                                   String title, String quote, String asset,
                                   String accent, int d1, int d2) {
        renderResultWithBitmap(ctx, mgr, id, title, quote, decodePortrait(ctx, asset),
                accent, d1, d2, 0);
    }

    private void renderResultWithBitmap(Context ctx, AppWidgetManager mgr, int id,
                                        String title, String quote, Bitmap portraitBmp,
                                        String accent, int d1, int d2, int veilDrawableRes) {
        RemoteViews rv = buildBase(ctx, id);
        rv.setViewVisibility(R.id.widget_idle_layout, View.GONE);
        rv.setViewVisibility(R.id.widget_montage_layout, View.GONE);
        rv.setViewVisibility(R.id.widget_dice_layout, View.GONE);
        rv.setViewVisibility(R.id.widget_result_layout, View.VISIBLE);

        if (veilDrawableRes != 0) {
            rv.setViewVisibility(R.id.widget_reveal_veil, View.VISIBLE);
            rv.setImageViewResource(R.id.widget_reveal_veil, veilDrawableRes);
        } else {
            rv.setViewVisibility(R.id.widget_reveal_veil, View.GONE);
        }

        rv.setTextViewText(R.id.widget_title, title);
        rv.setTextColor(R.id.widget_title, parseColor(accent));
        rv.setTextViewText(R.id.widget_quote, quote);
        rv.setContentDescription(R.id.widget_root,
                "Roll again. " + title + ". " + quote + " Dice: " + d1 + " and " + d2 + ".");

        int d1Res = DIE_DRAWABLES[Math.max(0, Math.min(5, d1 - 1))];
        int d2Res = DIE_DRAWABLES[Math.max(0, Math.min(5, d2 - 1))];
        rv.setImageViewResource(R.id.widget_die_one, d1Res);
        rv.setImageViewResource(R.id.widget_die_two, d2Res);
        rv.setContentDescription(R.id.widget_die_one, "First die: " + d1);
        rv.setContentDescription(R.id.widget_die_two, "Second die: " + d2);

        if (portraitBmp != null) {
            rv.setImageViewBitmap(R.id.widget_portrait, portraitBmp);
        }

        push(mgr, id, rv);
    }

    // ── Base RemoteViews & Click Intent ───────────────────────────────────────

    private RemoteViews buildBase(Context ctx, int id) {
        RemoteViews rv = new RemoteViews(ctx.getPackageName(), R.layout.disco_widget);
        rv.setContentDescription(R.id.widget_root, "Roll Disco Check. Tap to start.");

        Intent rollIntent = new Intent(ctx, DiscoWidgetProvider.class);
        rollIntent.setAction(ACTION_ROLL);
        rollIntent.setPackage(ctx.getPackageName());
        rollIntent.setComponent(new ComponentName(ctx, DiscoWidgetProvider.class));
        rollIntent.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id);

        PendingIntent rollPi = PendingIntent.getBroadcast(
                ctx, id, rollIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        rv.setOnClickPendingIntent(R.id.widget_root, rollPi);
        rv.setOnClickPendingIntent(R.id.widget_idle_layout, rollPi);
        rv.setOnClickPendingIntent(R.id.widget_idle_bg, rollPi);
        rv.setOnClickPendingIntent(R.id.widget_idle_title, rollPi);
        rv.setOnClickPendingIntent(R.id.widget_montage_layout, rollPi);
        rv.setOnClickPendingIntent(R.id.widget_dice_layout, rollPi);
        rv.setOnClickPendingIntent(R.id.widget_result_layout, rollPi);
        rv.setOnClickPendingIntent(R.id.widget_content, rollPi);
        rv.setOnClickPendingIntent(R.id.widget_portrait, rollPi);
        rv.setOnClickPendingIntent(R.id.widget_scrim, rollPi);

        return rv;
    }

    private void push(AppWidgetManager mgr, int id, RemoteViews rv) {
        try {
            mgr.updateAppWidget(id, rv);
        } catch (Throwable e) {
            Log.e(TAG, "updateAppWidget failed for id=" + id, e);
        }
    }

    private static int parseColor(String hex) {
        try {
            return Color.parseColor(hex);
        } catch (Exception e) {
            return 0xFFC8B8F0;
        }
    }

    // ── Asset loading ─────────────────────────────────────────────────────────

    private static Bitmap decodePortrait(Context ctx, String path) {
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            try (InputStream s = openAsset(ctx, path)) {
                BitmapFactory.decodeStream(s, null, bounds);
            }

            int maxDim = 260;
            int sample = 1;
            while ((bounds.outWidth / sample) > maxDim || (bounds.outHeight / sample) > maxDim) {
                sample *= 2;
            }

            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = Math.max(1, sample);
            opts.inPreferredConfig = Bitmap.Config.RGB_565;

            try (InputStream s = openAsset(ctx, path)) {
                return BitmapFactory.decodeStream(s, null, opts);
            }
        } catch (Throwable e) {
            Log.w(TAG, "Could not load portrait asset: " + path + " (" + e.getMessage() + ")");
            return null;
        }
    }

    private static InputStream openAsset(Context ctx, String path) throws IOException {
        String clean = path.startsWith("/") ? path.substring(1) : path;
        String[] candidates = {
            clean,
            "assets/" + clean,
            clean.startsWith("assets/") ? clean.substring(7) : clean,
            "assets/assets/" + clean
        };

        IOException last = null;
        for (String c : candidates) {
            try {
                return ctx.getAssets().open(c);
            } catch (IOException e) {
                last = e;
            }
        }
        throw (last != null) ? last : new IOException("Asset not found: " + path);
    }
}
