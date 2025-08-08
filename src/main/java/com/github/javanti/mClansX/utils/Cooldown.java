package com.github.javanti.mClansX.utils;

import lombok.NonNull;

import java.util.HashMap;
import java.util.Locale;

import static java.lang.System.currentTimeMillis;

public final class Cooldown {
    private final HashMap<String, Long> cooldownMap;

    public Cooldown(){
         cooldownMap = new HashMap<>();
    }


    public void setCooldown(@NonNull String key, long second) {
        cooldownMap.put(key.toLowerCase(Locale.ENGLISH), currentTimeMillis() + second * 1000L);
    }

    public boolean isHasCooldown(@NonNull String key) {
        return cooldownMap.getOrDefault(key.toLowerCase(Locale.ENGLISH), 0L) > currentTimeMillis();
    }

    public long getCooldown(@NonNull String key) {
        return (cooldownMap.get(key.toLowerCase(Locale.ENGLISH)) - currentTimeMillis());
    }

}
