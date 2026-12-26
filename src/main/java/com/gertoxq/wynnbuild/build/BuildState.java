package com.gertoxq.wynnbuild.build;

import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;

import java.net.URI;
import java.util.ArrayList;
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
        private static final String[] GEAR_KEYS = {
                "wynnbuild.gear.helmet",
                "wynnbuild.gear.chestplate",
                "wynnbuild.gear.leggings",
                "wynnbuild.gear.boots",
                "wynnbuild.gear.ring_1",
                "wynnbuild.gear.ring_2",
                "wynnbuild.gear.bracelet",
                "wynnbuild.gear.necklace"
        };

        public static Component build(BuildState state) {
            if (state.isComplete()) {
                return Component.translatable("wynnbuild.build.ready")
                        .withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD);
            }

            List<String> missing = new ArrayList<>();

            if (!state.hasAbilityTree()) {
                missing.add(Component.translatable("wynnbuild.build.ability_tree").getString());
            }

            for (int i = 0; i < GEAR_KEYS.length; i++) {
                if (!state.items.get(i)) {
                    missing.add(Component.translatable(GEAR_KEYS[i]).getString());
                }
            }

            String msg = String.join(", ", missing);

            return Component.translatable("wynnbuild.build.incomplete", msg)
                    .withStyle(style -> style
                            .withColor(ChatFormatting.YELLOW)
                            .withBold(true)
                            .withHoverEvent(new HoverEvent.ShowText(
                                    Component.translatable("wynnbuild.build.missing", msg)
                                            .withStyle(ChatFormatting.GRAY)
                            )));
        }
    }

    public static class ActionBar {
        public static Component build(String url, BuildState state) {
            return Component.empty()
                    .append(button("wynnbuild.button.options", ChatFormatting.DARK_AQUA,
                            "/build config", "wynnbuild.button.options.hover"))
                    .append(space())
                    .append(button("wynnbuild.button.help", ChatFormatting.RED,
                            "/build issue", "wynnbuild.button.help.hover"))
                    .append(Component.literal("     "))
                    .append(copy(url))
                    .append(space())
                    .append(open(url));
        }

        private static Component button(String labelKey, ChatFormatting color, String cmd, String hoverKey) {
            return Component.translatable("wynnbuild.button.bracketed", Component.translatable(labelKey))
                    .withStyle(style -> style
                            .withColor(color)
                            .withBold(true)
                            .withClickEvent(new ClickEvent.RunCommand(cmd))
                            .withHoverEvent(new HoverEvent.ShowText(
                                    Component.translatable(hoverKey).withStyle(ChatFormatting.GRAY)
                            )));
        }

        private static Component copy(String url) {
            return Component.translatable("wynnbuild.button.copy")
                    .withStyle(style -> style
                            .withColor(ChatFormatting.GREEN)
                            .withUnderlined(true)
                            .withClickEvent(new ClickEvent.CopyToClipboard(url))
                            .withHoverEvent(new HoverEvent.ShowText(
                                    Component.literal(url).withStyle(ChatFormatting.GRAY)
                            )));
        }

        private static Component open(String url) {
            return Component.translatable("wynnbuild.button.open")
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
                    .append(indicator("wynnbuild.summary.abilities_active",
                            String.valueOf(state.activeAbilities()),
                            state.hasAbilityTree()))
                    .append(Component.literal("   "))
                    .append(indicator("wynnbuild.summary.items", null, state.hasItems()));
        }

        private static Component indicator(String labelKey, String value, boolean ok) {
            ChatFormatting color = ok ? ChatFormatting.GREEN : ChatFormatting.RED;
            String symbol = ok ? "✔" : "✖";

            return Component.translatable(labelKey).withStyle(ChatFormatting.GRAY)
                    .append(Component.literal(": ").withStyle(ChatFormatting.GRAY))
                    .append(Component.literal(
                            (value != null ? value + " " : "") + symbol
                    ).withStyle(color, ChatFormatting.BOLD));
        }
    }
}
