package com.github.javanti.mClansX.config;

import com.github.javanti.mClansX.MClansX;
import com.github.javanti.mClansX.utils.ColorUtilities;

import java.io.*;
import java.util.PropertyResourceBundle;

public class Lang {
   private static PropertyResourceBundle messages;

   public static void init() {
      MClansX.plugin.saveResource("messages.properties", false);
      File file = new File(MClansX.plugin.getDataFolder(), "messages.properties");
       Reader reader;
       try {
           reader = new InputStreamReader(new FileInputStream(file));
       } catch (FileNotFoundException e) {
           throw new RuntimeException(e);
       }
       try {
           messages = new PropertyResourceBundle(reader);
       } catch (IOException e) {
           throw new RuntimeException(e);
       }

   }

   public static String getString(String key) {
      return !messages.containsKey(key) ? "отсутствует секция <"+key+"> в messages.properties" : ColorUtilities.toColorText(messages.getString(key));
   }
}