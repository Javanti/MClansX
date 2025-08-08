package com.github.javanti.mClansX.utils;

import org.bukkit.ChatColor;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ColorUtilities {
    private ColorUtilities(){}
    
    public static String toColorText(String from) {
        if(from == null) return null;
        Pattern pattern = Pattern.compile("&#[a-fA-F\0-9]{6}");
        Matcher matcher = pattern.matcher(from);
        while (matcher.find()) {
            String hexCode = from.substring(matcher.start(), matcher.end());
            String replaceSharp = hexCode.replace("&#", "x");
            char[] ch = replaceSharp.toCharArray();
            StringBuilder builder = new StringBuilder();
            for (char c : ch)
                builder.append("&").append(c);
            from = from.replace(hexCode, builder.toString());
            matcher = pattern.matcher(from);
        }
        return ChatColor.translateAlternateColorCodes('&', from);
    }

    public static String stripColor(String from) {
        if(from == null) return null;
        from = ChatColor.stripColor(from);
        return from.replaceAll("(?i)§[0-9A-FK-ORX]", "").replaceAll("&#[a-fA-F0-9]{6}", "");
    }
}
