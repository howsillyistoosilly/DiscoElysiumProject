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
import android.util.TypedValue;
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
          "Your mangled brain would like you to know that there is a boxer called Contact Mike.",
          "skills/Intellect/Encyclopedia.jpg", "#C4A35A" },
        { "RHETORIC",
          "Not at all. Complaining about other communists is one of the most important parts of being a communist.",
          "skills/Intellect/Rhetoric.jpg", "#C4A35A" },
        { "DRAMA",
          "She thinks you are an idiot, sire.",
          "skills/Intellect/Drama.jpg", "#C4A35A" },
        { "CONCEPTUALIZATION",
          "It\u2019s death, but for the Universe? Oh, we\u2019re contemplating the living shit out of this.",
          "skills/Intellect/Conceptualization.jpg", "#C4A35A" },
        { "VISUAL CALCULUS",
          "The man does not know the bullet has entered his brain. He never will. Death comes faster than the realization.",
          "skills/Intellect/Visual_Calculus.jpg", "#C4A35A" },

        // PSYCHE
        { "VOLITION",
          "No. This is somewhere to be. This is all you have, but it\u2019s still something. Streets and sodium lights. The sky, the world. You\u2019re still alive.",
          "skills/Psyche/Volition.jpg", "#8170B2" },
        { "INLAND EMPIRE",
          "This is a man with a lot of past, but little present. And almost no future.",
          "skills/Psyche/Inland_Empire.jpg", "#8170B2" },
        { "EMPATHY",
          "This is a very, very sad man who has just seen something that\u2019s made him forget his sadness.",
          "skills/Psyche/Empathy.jpg", "#8170B2" },
        { "AUTHORITY",
          "And you? Is it an honour to work with you? Don\u2019t ask him, ask yourself.",
          "skills/Psyche/Authority.jpg", "#8170B2" },
        { "SUGGESTION",
          "This was not about failure or success. This was always going to be horror. I should not have suggested it, and you should not have listened to me.",
          "skills/Psyche/Suggestion.jpg", "#8170B2" },
        { "ESPRIT DE CORPS",
          "If an assault were launched on this building right now, if the windows came crashing down and the whole world descended upon you, this man would hurl himself in death\u2019s way to save you.",
          "skills/Psyche/Espirit_De_Corps.jpg", "#8170B2" },

        // PHYSIQUE
        { "ENDURANCE",
          "Organisation hasn\u2019t exactly been your strong suit, historically speaking...",
          "skills/Physique/Endurance.jpg", "#A84F63" },
        { "PAIN THRESHOLD",
          "There\u2019s tenderness in the carabineer\u2019s look. Tenderness that\u2019s curdled into pain or something darker. Even worse, a love aborted and smothered, stamped beneath his brilliant boot heel.",
          "skills/Physique/Pain_Threshold.jpg", "#A84F63" },
        { "PHYSICAL INSTRUMENT",
          "Cold and heavy, like truth. You feel like you\u2019re reunited with truth once more.",
          "skills/Physique/Physical_Instrument.jpg", "#A84F63" },
        { "ELECTROCHEMISTRY",
          "The funk soul brother at the back of his head has gone dark. Forever.",
          "skills/Physique/Electrochemistry.jpg", "#A84F63" },
        { "SHIVERS",
          "I am a fragment of the world spirit, the genius loci of Revachol. My heart is the wind corridor. The bottom of my air is red. I have a hundred thousand luminous arms.",
          "skills/Physique/Shivers.jpg", "#A84F63" },
        { "HALF LIGHT",
          "Never forget: The whole world\u2019s a wooden house and you\u2019re a goddamn flamethrower.",
          "skills/Physique/Half_Light.jpg", "#A84F63" },

        // MOTORICS
        { "HAND/EYE COORDINATION",
          "You have it in the nerve endings in your hand. You just need to dig into your muscle memory.",
          "skills/Motorics/Hand_Eye_Coordination.jpg", "#6C9B9A" },
        { "PERCEPTION",
          "There is a radio in the distance. A radio of the world. Playing sounds: Good morning, Elysium. Soon you will return to the world.",
          "skills/Motorics/Perception.jpg", "#6C9B9A" },
        { "REACTION SPEED",
          "It\u2019s not easy. He has 0.6 seconds to do so. He won\u2019t make it. You\u2019re on your own.",
          "skills/Motorics/Reaction_Speed.jpg", "#6C9B9A" },
        { "SAVOIR FAIRE",
          "Let not failure ensnare you any further, beautiful pixie girl! Be an acrobat! A prancing faerie queen!",
          "skills/Motorics/Savoir_Faire.jpg", "#6C9B9A" },
        { "INTERFACING",
          "Your fingers waste no time closing around the handle. Clutch disengaged. Release the handle, clutch drops, right foot yearns for the familiar touch of the accelerator pedal. You have synced with the machine\u2019s mechanical circulation.",
          "skills/Motorics/Interfacing.jpg", "#6C9B9A" },
        { "COMPOSURE",
          "He\u2019s incapable of blushing, but if he weren\u2019t, he\u2019d blush.",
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
            finalQuote  = "All will collapse on itself. The world will disappear into a single grain of blackness. All sound will be muted. All life will scream.";
            finalAsset  = "skills/Physique/Half_Light.jpg";
            finalAccent = "#D71921";
        } else if (finalD1 == 6 && finalD2 == 6) {
            finalTitle  = "CRITICAL SUCCESS";
            finalQuote  = "In honour of your will, lieutenant-yefreitor. That you kept from falling apart, in the face of sheer terror. Day after day. Second by second.";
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
        String quote = "\u201CHold it together. Take a breath. The dice aren\u2019t going anywhere. Give it "
                + secLeft + " more second"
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
        int qLen = quote != null ? quote.length() : 0;
        float textSp = qLen > 210 ? 10.2f : qLen > 155 ? 11.2f : qLen > 105 ? 12.2f : 13.2f;
        int maxLines = qLen > 210 ? 11 : qLen > 155 ? 9 : 7;
        rv.setTextViewTextSize(R.id.widget_quote, TypedValue.COMPLEX_UNIT_SP, textSp);
        rv.setInt(R.id.widget_quote, "setMaxLines", maxLines);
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
