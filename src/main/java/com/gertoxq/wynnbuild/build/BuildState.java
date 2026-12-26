package com.gertoxq.wynnbuild.build;

import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;

import java.net.URI;
import java.util.List;

public record BuildState(
        String url,
        int activeAbilities,
        boolean hasAbilityTree,
        List<Boolean> items) {

    private boolean hasItems() {
        return items.stream().allMatch(e -> e);
    }

    public boolean isComplete() {
        return hasAbilityTree && hasItems();
    }

    public Component finalText() {
        return Component.empty()
                .append(StatusLine.build(this))
                .append("\n")
                .append(ActionBar.build(url, this))
                .append("\n")
                .append(SummaryLine.build(this));
    }

    public static class StatusLine {
        private static final String[] GEAR_NAMES = {
                "Helmet",
                "Chestplate",
                "Leggings",
                "Boots",
                "Ring 1",
                "Ring 2",
                "Bracelet",
                "Necklace"
        };

        public static Component build(BuildState state) {
            if (state.isComplete()) {
                return Component.literal("[✔ Build Ready]")
                        .withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD);
            }

            StringBuilder missing = new StringBuilder();

            if (!state.hasAbilityTree()) missing.append("Ability Tree, ");

            for (int i = 0; i < GEAR_NAMES.length; i++) {
                if (!state.items.get(i)) {
                    missing.append(GEAR_NAMES[i]).append(", ");
                }
            }

            String msg = missing.substring(0, missing.length() - 2);

            return Component.literal("[⚠ Incomplete: " + msg + "]")
                    .withStyle(style -> style
                            .withColor(ChatFormatting.YELLOW)
                            .withBold(true)
                            .withHoverEvent(new HoverEvent.ShowText(
                                    Component.literal("Missing: " + msg)
                                            .withStyle(ChatFormatting.GRAY)
                            )));
        }
    }

    public static class ActionBar {
        public static Component build(String url, BuildState state) {
            return Component.empty()
                    .append(button("Options", ChatFormatting.DARK_AQUA,
                            "/build config", "Open config"))
                    .append(space())
                    .append(button("Help", ChatFormatting.RED,
                            "/build issue", "Click for help"))
                    .append(Component.literal("     "))
                    .append(copy(url))
                    .append(space())
                    .append(open(url));
        }

        private static Component button(String text, ChatFormatting color, String cmd, String hover) {
            return Component.literal("[" + text + "]")
                    .withStyle(style -> style
                            .withColor(color)
                            .withBold(true)
                            .withClickEvent(new ClickEvent.RunCommand(cmd))
                            .withHoverEvent(new HoverEvent.ShowText(
                                    Component.literal(hover).withStyle(ChatFormatting.GRAY)
                            )));
        }

        private static Component copy(String url) {
            return Component.literal("COPY")
                    .withStyle(style -> style
                            .withColor(ChatFormatting.GREEN)
                            .withUnderlined(true)
                            .withClickEvent(new ClickEvent.CopyToClipboard(url))
                            .withHoverEvent(new HoverEvent.ShowText(
                                    Component.literal(url).withStyle(ChatFormatting.GRAY)
                            )));
        }

        private static Component open(String url) {
            return Component.literal("OPEN")
                    .withStyle(style -> style
                            .withColor(ChatFormatting.RED)
                            .withUnderlined(true)
                            .withClickEvent(new ClickEvent.OpenUrl(URI.create(url))));
        }

        private static Component space() {
            return Component.literal(" ");
        }
    }

    public static class SummaryLine {
        public static Component build(BuildState state) {
            return Component.empty()
                    .append(indicator("Abilities Active",
                            String.valueOf(state.activeAbilities()),
                            state.hasAbilityTree()))
                    .append(Component.literal("   "))
                    .append(indicator("Items", null, state.hasItems()));
        }

        private static Component indicator(String label, String value, boolean ok) {
            ChatFormatting color = ok ? ChatFormatting.GREEN : ChatFormatting.RED;
            String symbol = ok ? "✔" : "✖";

            return Component.literal(label + ": ")
                    .withStyle(ChatFormatting.GRAY)
                    .append(Component.literal(
                            (value != null ? value + " " : "") + symbol
                    ).withStyle(color, ChatFormatting.BOLD));
        }
    }
}
