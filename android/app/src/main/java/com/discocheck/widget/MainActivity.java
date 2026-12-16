package com.discocheck.widget;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Build;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public final class MainActivity extends Activity {

    private final Random rng = new Random();
    private WebView webView;
    private boolean pageLoaded = false;

    // ── Full skill table (aligned with engine/quotes.go & DiscoWidgetProvider) ──
    private static final String[][] SKILLS = {
        { "LOGIC",
          "Do it for the picture puzzle. Put it all together. Solve the world. One conversation at a time.",
          "Intellect/Logic.jpg", "#C4A35A" },
        { "ENCYCLOPEDIA",
          "Your mangled brain would like you to know that there is a boxer called Contact Mike.",
          "Intellect/Encyclopedia.jpg", "#C4A35A" },
        { "RHETORIC",
          "Not at all. Complaining about other communists is one of the most important parts of being a communist.",
          "Intellect/Rhetoric.jpg", "#C4A35A" },
        { "DRAMA",
          "She thinks you are an idiot, sire.",
          "Intellect/Drama.jpg", "#C4A35A" },
        { "CONCEPTUALIZATION",
          "It\u2019s death, but for the Universe? Oh, we\u2019re contemplating the living shit out of this.",
          "Intellect/Conceptualization.jpg", "#C4A35A" },
        { "VISUAL CALCULUS",
          "The man does not know the bullet has entered his brain. He never will. Death comes faster than the realization.",
          "Intellect/Visual_Calculus.jpg", "#C4A35A" },
        { "VOLITION",
          "No. This is somewhere to be. This is all you have, but it\u2019s still something. Streets and sodium lights. The sky, the world. You\u2019re still alive.",
          "Psyche/Volition.jpg", "#8170B2" },
        { "INLAND EMPIRE",
          "This is a man with a lot of past, but little present. And almost no future.",
          "Psyche/Inland_Empire.jpg", "#8170B2" },
        { "EMPATHY",
          "This is a very, very sad man who has just seen something that\u2019s made him forget his sadness.",
          "Psyche/Empathy.jpg", "#8170B2" },
        { "AUTHORITY",
          "And you? Is it an honour to work with you? Don\u2019t ask him, ask yourself.",
          "Psyche/Authority.jpg", "#8170B2" },
        { "SUGGESTION",
          "This was not about failure or success. This was always going to be horror. I should not have suggested it, and you should not have listened to me.",
          "Psyche/Suggestion.jpg", "#8170B2" },
        { "ESPRIT DE CORPS",
          "If an assault were launched on this building right now, if the windows came crashing down and the whole world descended upon you, this man would hurl himself in death\u2019s way to save you.",
          "Psyche/Espirit_De_Corps.jpg", "#8170B2" },
        { "ENDURANCE",
          "Organisation hasn\u2019t exactly been your strong suit, historically speaking...",
          "Physique/Endurance.jpg", "#A84F63" },
        { "PAIN THRESHOLD",
          "There\u2019s tenderness in the carabineer\u2019s look. Tenderness that\u2019s curdled into pain or something darker. Even worse, a love aborted and smothered, stamped beneath his brilliant boot heel.",
          "Physique/Pain_Threshold.jpg", "#A84F63" },
        { "PHYSICAL INSTRUMENT",
          "Cold and heavy, like truth. You feel like you\u2019re reunited with truth once more.",
          "Physique/Physical_Instrument.jpg", "#A84F63" },
        { "ELECTROCHEMISTRY",
          "The funk soul brother at the back of his head has gone dark. Forever.",
          "Physique/Electrochemistry.jpg", "#A84F63" },
        { "SHIVERS",
          "I am a fragment of the world spirit, the genius loci of Revachol. My heart is the wind corridor. The bottom of my air is red. I have a hundred thousand luminous arms.",
          "Physique/Shivers.jpg", "#A84F63" },
        { "HALF LIGHT",
          "Never forget: The whole world\u2019s a wooden house and you\u2019re a goddamn flamethrower.",
          "Physique/Half_Light.jpg", "#A84F63" },
        { "HAND/EYE COORDINATION",
          "You have it in the nerve endings in your hand. You just need to dig into your muscle memory.",
          "Motorics/Hand_Eye_Coordination.jpg", "#6C9B9A" },
        { "PERCEPTION",
          "There is a radio in the distance. A radio of the world. Playing sounds: Good morning, Elysium. Soon you will return to the world.",
          "Motorics/Perception.jpg", "#6C9B9A" },
        { "REACTION SPEED",
          "It\u2019s not easy. He has 0.6 seconds to do so. He won\u2019t make it. You\u2019re on your own.",
          "Motorics/Reaction_Speed.jpg", "#6C9B9A" },
        { "SAVOIR FAIRE",
          "Let not failure ensnare you any further, beautiful pixie girl! Be an acrobat! A prancing faerie queen!",
          "Motorics/Savoir_Faire.jpg", "#6C9B9A" },
        { "INTERFACING",
          "Your fingers waste no time closing around the handle. Clutch disengaged. Release the handle, clutch drops, right foot yearns for the familiar touch of the accelerator pedal. You have synced with the machine\u2019s mechanical circulation.",
          "Motorics/Interfacing.jpg", "#6C9B9A" },
        { "COMPOSURE",
          "He\u2019s incapable of blushing, but if he weren\u2019t, he\u2019d blush.",
          "Motorics/Composure.jpg", "#6C9B9A" },
    };

    // ─────────────────────────────────────────────────────────────────────────

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        webView = new WebView(this);
        webView.setBackgroundColor(0xFF0B0C10);
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                pageLoaded = true;
            }
        });
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        webView.addJavascriptInterface(new RollBridge(), "Android");
        webView.loadUrl("file:///android_asset/dashboard.html");
        setContentView(webView);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (webView != null && pageLoaded) {
            webView.evaluateJavascript("if (window.syncLastRoll) window.syncLastRoll();", null);
        }
    }

    private SharedPreferences widgetPrefs() {
        return getSharedPreferences(DiscoWidgetProvider.PREFS, Context.MODE_PRIVATE);
    }

    // ── JS bridge ─────────────────────────────────────────────────────────────

    private final class RollBridge {
        private static final long COOLDOWN_MS = 10_000L;
        private long lastRollTime = 0;
        private int lastD1 = 1;
        private int lastD2 = 6;

        @JavascriptInterface
        public String roll() {
            long now = System.currentTimeMillis();
            long elapsed = now - lastRollTime;
            SharedPreferences prefs = widgetPrefs();

            int d1;
            int d2;
            boolean isCritical = false;
            boolean isCustom = false;
            String header, quote, assetPath, accent;

            if (lastRollTime > 0 && elapsed < COOLDOWN_MS) {
                long remainingSec = Math.max(1, (long) Math.ceil((COOLDOWN_MS - elapsed) / 1000.0));
                d1 = lastD1;
                d2 = lastD2;
                header = "VOLITION";
                quote = "Hold it together. Be patient. The dice aren\u2019t going anywhere. Give it "
                        + remainingSec + "s before you throw again.";
                assetPath = "Psyche/Volition.jpg";
                accent = "#8170B2";
            } else {
                lastRollTime = now;
                d1 = rng.nextInt(6) + 1;
                d2 = rng.nextInt(6) + 1;
                lastD1 = d1;
                lastD2 = d2;
                isCritical = (d1 == d2) && (d1 == 1 || d1 == 6);

                if (d1 == 1 && d2 == 1) {
                    header    = "CRITICAL FAILURE";
                    quote     = "All will collapse on itself. The world will disappear into a single grain of blackness. All sound will be muted. All life will scream.";
                    assetPath = "Physique/Half_Light.jpg";
                    accent    = "#D71921";
                } else if (d1 == 6 && d2 == 6) {
                    header    = "CRITICAL SUCCESS";
                    quote     = "In honour of your will, lieutenant-yefreitor. That you kept from falling apart, in the face of sheer terror. Day after day. Second by second.";
                    assetPath = "Psyche/Volition.jpg";
                    accent    = "#7D6BB3";
                } else {
                    List<String[]> pool = buildPool(prefs);
                    String[] skill = pool.get(rng.nextInt(pool.size()));
                    header    = skill[0];
                    quote     = skill[1];
                    assetPath = skill[2];
                    accent    = skill[3];
                    isCustom  = "1".equals(skill[4]);
                }

                prefs.edit()
                     .putBoolean(DiscoWidgetProvider.KEY_HAS_ROLLED, true)
                     .putLong(DiscoWidgetProvider.KEY_LAST_ROLL_MS, now)
                     .putInt(DiscoWidgetProvider.KEY_LAST_D1, d1)
                     .putInt(DiscoWidgetProvider.KEY_LAST_D2, d2)
                     .putString(DiscoWidgetProvider.KEY_LAST_TITLE, header)
                     .putString(DiscoWidgetProvider.KEY_LAST_QUOTE, quote)
                     .putString(DiscoWidgetProvider.KEY_LAST_ASSET, "skills/" + assetPath)
                     .putString(DiscoWidgetProvider.KEY_LAST_ACCENT, accent)
                     .apply();
            }

            JSONObject result = new JSONObject();
            try {
                result.put("die1",         d1);
                result.put("die2",         d2);
                result.put("total",        d1 + d2);
                result.put("header",       header);
                result.put("quote",        quote);
                result.put("asset_path",   assetPath);
                result.put("is_critical",  isCritical);
                result.put("is_custom",    isCustom);
                result.put("die1_asset",   "dice/die" + d1 + ".png");
                result.put("die2_asset",   "dice/die" + d2 + ".png");
                result.put("accent_color", accent);
            } catch (Exception ignored) {
                return "{}";
            }
            return result.toString();
        }

        private List<String[]> buildPool(SharedPreferences prefs) {
            List<String[]> pool = new ArrayList<>(SKILLS.length + 8);
            for (String[] s : SKILLS) {
                pool.add(new String[] { s[0], s[1], s[2], s[3], "0" });
            }
            String raw = prefs.getString(DiscoWidgetProvider.KEY_CUSTOM_QUOTES, "[]");
            try {
                JSONArray arr = new JSONArray(raw);
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject obj = arr.optJSONObject(i);
                    if (obj == null) continue;
                    String quote = obj.optString("quote", "").trim();
                    String asset = obj.optString("asset_path", "").trim();
                    if (asset.startsWith("skills/")) asset = asset.substring(7);
                    String skill = obj.optString("skill", "CUSTOM NOTE").trim();
                    String accent = obj.optString("accent_color", "#C4A35A").trim();
                    if (!quote.isEmpty() && !asset.isEmpty()) {
                        pool.add(new String[] { skill, quote, asset, accent, "1" });
                    }
                }
            } catch (Exception ignored) {}
            return pool;
        }

        @JavascriptInterface
        public String getLastRoll() {
            SharedPreferences prefs = widgetPrefs();
            String title = prefs.getString(DiscoWidgetProvider.KEY_LAST_TITLE, "");
            String asset = prefs.getString(DiscoWidgetProvider.KEY_LAST_ASSET, "");
            if (title.isEmpty() || asset.isEmpty()) {
                return "{}";
            }
            if (asset.startsWith("skills/")) {
                asset = asset.substring(7);
            }
            int d1 = prefs.getInt(DiscoWidgetProvider.KEY_LAST_D1, 0);
            int d2 = prefs.getInt(DiscoWidgetProvider.KEY_LAST_D2, 0);
            String quote = prefs.getString(DiscoWidgetProvider.KEY_LAST_QUOTE, "");
            String accent = prefs.getString(DiscoWidgetProvider.KEY_LAST_ACCENT, "#A995E2");
            boolean isCritical = (d1 == 1 && d2 == 1 && "CRITICAL FAILURE".equals(title))
                    || (d1 == 6 && d2 == 6 && "CRITICAL SUCCESS".equals(title));

            JSONObject obj = new JSONObject();
            try {
                obj.put("die1", d1);
                obj.put("die2", d2);
                obj.put("total", d1 + d2);
                obj.put("header", title);
                obj.put("quote", quote);
                obj.put("asset_path", asset);
                obj.put("accent_color", accent);
                obj.put("is_critical", isCritical);
            } catch (Exception ignored) {
                return "{}";
            }
            return obj.toString();
        }

        @JavascriptInterface
        public String getCustomQuotes() {
            return widgetPrefs().getString(DiscoWidgetProvider.KEY_CUSTOM_QUOTES, "[]");
        }

        @JavascriptInterface
        public void saveCustomQuotes(String json) {
            try {
                JSONArray validated = new JSONArray(json == null ? "[]" : json);
                widgetPrefs().edit()
                        .putString(DiscoWidgetProvider.KEY_CUSTOM_QUOTES, validated.toString())
                        .apply();
            } catch (Exception ignored) {}
        }

        @JavascriptInterface
        public String widgetColors() {
            boolean dark = (getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
            JSONObject colors = new JSONObject();
            try {
                colors.put("surface", colorHex(paletteColor(
                        android.R.color.system_neutral1_50, android.R.color.system_neutral1_900,
                        dark ? 0xFF121212 : 0xFFF3F0F0, dark)));
                colors.put("raised", colorHex(paletteColor(
                        android.R.color.system_neutral1_100, android.R.color.system_neutral1_800,
                        dark ? 0xFF262424 : 0xFFEAE7E7, dark)));
                colors.put("text", colorHex(paletteColor(
                        android.R.color.system_neutral1_900, android.R.color.system_neutral1_50,
                        dark ? 0xFFF3F0F0 : 0xFF211F1F, dark)));
                colors.put("muted", colorHex(paletteColor(
                        android.R.color.system_neutral1_600, android.R.color.system_neutral1_200,
                        dark ? 0xFFC7C3C2 : 0xFF686565, dark)));
                colors.put("border", colorHex(paletteColor(
                        android.R.color.system_neutral1_200, android.R.color.system_neutral1_800,
                        dark ? 0xFF383636 : 0xFFD8D4D4, dark)));
                colors.put("accent", colorHex(paletteColor(
                        android.R.color.system_accent1_600, android.R.color.system_accent1_100,
                        dark ? 0xFFDDD2FA : 0xFF8170B2, dark)));
                colors.put("secondary", colorHex(paletteColor(
                        android.R.color.system_accent2_100, android.R.color.system_accent2_100,
                        dark ? 0xFFD9D0E9 : 0xFF75698D, dark)));
            } catch (Exception ignored) {
                return "{}";
            }
            return colors.toString();
        }

        private int paletteColor(int lightResource, int darkResource, int fallback, boolean dark) {
            return Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                    ? MainActivity.this.getColor(dark ? darkResource : lightResource)
                    : fallback;
        }

        private String colorHex(int color) {
            return String.format(Locale.US, "#%06X", color & 0xFFFFFF);
        }
    }
}
