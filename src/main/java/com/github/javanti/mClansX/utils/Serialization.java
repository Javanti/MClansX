package com.github.javanti.mClansX.utils;

import lombok.NonNull;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.io.BukkitObjectInputStream;
import org.bukkit.util.io.BukkitObjectOutputStream;

import java.io.*;

import static java.util.Base64.getDecoder;
import static java.util.Base64.getEncoder;

public final class Serialization {
    private Serialization(){}

    public static byte[] itemStackToByte(final @NonNull ItemStack itemStack) {
        try (final ByteArrayOutputStream outputStream = new ByteArrayOutputStream(); final ObjectOutput objectOutputStream = new BukkitObjectOutputStream(outputStream)) {
            objectOutputStream.writeObject(itemStack);
            return outputStream.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException("Unable to serialize item stack", e);
        }
    }

    public static ItemStack byteToItemStack(final byte @NonNull [] inputItem) {
        try (final ByteArrayInputStream inputStream = new ByteArrayInputStream(inputItem); final BukkitObjectInputStream objectInputStream = new BukkitObjectInputStream(inputStream)) {
            return (ItemStack) objectInputStream.readObject();
        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException("Unable to deserialize item stack", e);
        }
    }

    public static String itemStackToString(final @NonNull ItemStack itemStack) {
        return getEncoder().encodeToString(itemStackToByte(itemStack));
    }

    public static ItemStack stringToItemStack(final @NonNull String inputItem) {
        return byteToItemStack(getDecoder().decode(inputItem));
    }
}
