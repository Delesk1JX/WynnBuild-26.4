package com.gertoxq.wynnbuild.util;

import com.wynntils.models.gear.type.GearTier;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;

import java.net.URI;
import java.util.*;
import java.util.stream.Collectors;

public class Utils {

    public static String withSign(int number) {
        return (number >= 0 ? "+" : "") + number;
    }

    public static int mod(int v, int m) {
        return ((v % m) + m) % m;
    }

    public static <T> Set<T> difference(Set<T> a, Set<T> b) {
        Set<T> copy = new HashSet<>(a);
        copy.removeAll(b);
        return copy;
    }

    public static <A, B> List<Map.Entry<A, B>> zip2(List<A> a, List<B> b) {
        List<Map.Entry<A, B>> result = new ArrayList<>();
        int size = Math.min(a.size(), b.size());
        for (int i = 0; i < size; i++) {
            result.add(new AbstractMap.SimpleEntry<>(a.get(i), b.get(i)));
        }
        return result;
    }

    public static boolean between(int num1, int num2, int target) {
        return num1 <= target && target <= num2;
    }

    public static double log2(double n) {
        return Math.log(n) / Math.log(2);
    }

    public static String capitalizeFirst(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }

    public static String capitalizeAllFirst(String string) {
        return Arrays.stream(string.split(" ")).map(Utils::capitalizeFirst).collect(Collectors.joining(" "));
    }

    public static String escapeToUnicode(String input) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);

            if (c < 128 || c == '§') {
                sb.append(c);
            } else {
                sb.append(String.format("\\u%04X", (int) c));
            }
        }
        return sb.toString();
    }

    public static Component getItemPrintTemplate(String name, GearTier tier, String fullHash, String url) {
        return Component.translatable("wynnbuild.item.generated").withStyle(style -> style.withColor(ChatFormatting.DARK_AQUA))
                .append(Component.literal(name).withStyle(style -> style.withColor(tier.getTextColor())))
                .append(Component.literal("\n\n - ").withStyle(style -> style.withColor(ChatFormatting.GRAY)))
                .append(Component.translatable("wynnbuild.button.copy").withStyle(style -> style.withColor(ChatFormatting.GREEN)
                        .withHoverEvent(new HoverEvent.ShowText(Component.literal(url)))
                        .withClickEvent(new ClickEvent.CopyToClipboard(url))
                        .withUnderlined(true)))
                .append(Component.literal("\n\n - ").withStyle(style -> style.withColor(ChatFormatting.GRAY)))
                .append(Component.translatable("wynnbuild.button.open").withStyle(style -> style.withClickEvent(new ClickEvent.OpenUrl(URI.create(url)))
                        .withUnderlined(true)
                        .withColor(ChatFormatting.RED)))
                .append(Component.literal("\n\n - ").withStyle(style -> style.withColor(ChatFormatting.GRAY)))
                .append(Component.translatable("wynnbuild.button.copy_hash").withStyle(style -> style.withColor(ChatFormatting.YELLOW)
                        .withHoverEvent(new HoverEvent.ShowText(Component.literal(fullHash)))
                        .withClickEvent(new ClickEvent.CopyToClipboard(fullHash))
                        .withUnderlined(true)))
                .append("\n").withStyle(style -> style.withBold(true));
    }

}
