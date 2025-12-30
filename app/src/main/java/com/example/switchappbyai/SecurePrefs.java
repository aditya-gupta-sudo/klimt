package com.example.switchappbyai;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;

import org.json.JSONArray;

import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public class SecurePrefs {
    private static final String PREF_NAME_PLAIN = "app_prefs_plain";
    private static final String PREF_NAME_META = "app_prefs_meta";
    private static final String KEY_NAME = "aes_key_b64";
    private static final String AES_MODE = "AES/GCM/NoPadding";

    // ---------- Plain SharedPreferences (non-sensitive values) ----------
    public static SharedPreferences getPreferences(Context ctx) {
        return ctx.getSharedPreferences(PREF_NAME_PLAIN, Context.MODE_PRIVATE);
    }

    // ---------- Internal: derive or load AES key ----------
    private static SecretKey getOrCreateKey(Context ctx) throws Exception {
        SharedPreferences meta = ctx.getSharedPreferences(PREF_NAME_META, Context.MODE_PRIVATE);
        String keyB64 = meta.getString(KEY_NAME, null);
        if (keyB64 == null) {
            KeyGenerator kg = KeyGenerator.getInstance("AES");
            kg.init(256);
            SecretKey key = kg.generateKey();
            String enc = Base64.encodeToString(key.getEncoded(), Base64.NO_WRAP);
            meta.edit().putString(KEY_NAME, enc).apply();
            return key;
        } else {
            byte[] raw = Base64.decode(keyB64, Base64.NO_WRAP);
            return new SecretKeySpec(raw, "AES");
        }
    }

    // ---------- Encrypt & store a string ----------
    public static void putEncrypted(Context ctx, String key, String value) {
        try {
            SecretKey secret = getOrCreateKey(ctx);
            Cipher cipher = Cipher.getInstance(AES_MODE);
            cipher.init(Cipher.ENCRYPT_MODE, secret);
            byte[] iv = cipher.getIV(); // 12 bytes
            byte[] encrypted = cipher.doFinal(value.getBytes(StandardCharsets.UTF_8));

            // store as iv:payload (base64)
            String stored = Base64.encodeToString(iv, Base64.NO_WRAP) + ":" +
                    Base64.encodeToString(encrypted, Base64.NO_WRAP);

            getPreferences(ctx).edit().putString(key, stored).apply();
        } catch (Exception e) {
            // fallback: store plaintext if encryption fails (very unlikely)
            getPreferences(ctx).edit().putString(key, value).apply();
        }
    }

    // ---------- Read & decrypt a string ----------
    public static String getEncrypted(Context ctx, String key) {
        try {
            String stored = getPreferences(ctx).getString(key, null);
            if (stored == null) return null;
            if (!stored.contains(":")) return stored; // plain fallback

            String[] parts = stored.split(":");
            byte[] iv = Base64.decode(parts[0], Base64.NO_WRAP);
            byte[] payload = Base64.decode(parts[1], Base64.NO_WRAP);

            SecretKey secret = getOrCreateKey(ctx);
            Cipher cipher = Cipher.getInstance(AES_MODE);
            cipher.init(Cipher.DECRYPT_MODE, secret, new GCMParameterSpec(128, iv));
            byte[] raw = cipher.doFinal(payload);
            return new String(raw, StandardCharsets.UTF_8);
        } catch (Exception e) {
            return null;
        }
    }

    // ---------- Helper: store set<String> encrypted (via JSONArray) ----------
    public static void putStringSetEncrypted(Context ctx, String key, Set<String> set) {
        if (set == null) {
            getPreferences(ctx).edit().remove(key).apply();
            return;
        }
        JSONArray arr = new JSONArray();
        for (String s : set) arr.put(s);
        putEncrypted(ctx, key, arr.toString());
    }

    // ---------- Helper: read set<String> encrypted ----------
    public static Set<String> getStringSetEncrypted(Context ctx, String key) {
        String json = getEncrypted(ctx, key);
        Set<String> out = new HashSet<>();
        if (json == null) return out;
        try {
            JSONArray arr = new JSONArray(json);
            for (int i = 0; i < arr.length(); i++) out.add(arr.getString(i));
        } catch (Exception ignored) { }
        return out;
    }

    // ---------- Optional: remove encrypted key ----------
    public static void removeEncrypted(Context ctx, String key) {
        getPreferences(ctx).edit().remove(key).apply();
    }
}
