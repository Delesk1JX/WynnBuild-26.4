package com.gertoxq.wynnbuild.client;

import com.gertoxq.wynnbuild.WynnBuild;
import com.gertoxq.wynnbuild.build.Build;
import com.gertoxq.wynnbuild.config.ConfigScreen;
import com.gertoxq.wynnbuild.webquery.BuilderDataManager;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.wynntils.core.components.Services;
import com.wynntils.models.abilitytree.type.SavableAbilityTree;
import com.wynntils.models.character.type.ClassType;
import com.wynntils.services.loadout.type.Loadout;
import com.wynntils.services.loadout.type.LoadoutType;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import org.jetbrains.annotations.Nullable;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

import static com.gertoxq.wynnbuild.WynnBuild.getConfig;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.literal;

public class CommandRegistry {

    public static void init(Minecraft client) {

        registerSimpleCommand("withAtreeRefresh", () -> WynnBuild.buildWithArgs(true));
        registerCommand(loadoutCommand("loadout"));
        registerSimpleCommand("help", CommandRegistry::showHelpMessage);
        registerSimpleCommand("config", () -> openConfigScreen(client));
        registerSimpleCommand("encodehelditem", WynnBuild::buildMainHand);
        registerSimpleCommand("reloadcache", () -> BuilderDataManager.reloadBuilderData(true));
        registerSimpleCommand("debug", CommandRegistry::toggleDebugNotifyClient);
        registerSimpleCommand("issue", CommandRegistry::showIssueMsg);
        registerCommand(importAbilityTreeCommand("importtree"));
        registerCommand(exportAbilityTreeCommand("exporttree"));

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            var buildCommand = literal("build").executes(context -> {
                WynnBuild.build();
                return 1;
            });
            for (var arg : arguments) {
                buildCommand.then(arg);
            }
            dispatcher.register(buildCommand);
        });
    }

    private static final List<ArgumentBuilder<FabricClientCommandSource, ?>> arguments = new ArrayList<>();

    public static void registerCommand(ArgumentBuilder<FabricClientCommandSource, ?> argument) {
        arguments.add(argument);
    }

    public static void registerSimpleCommand(String name, Runnable action) {
        arguments.add(literal(name).executes(context -> {
            action.run();
            return 1;
        }));
    }

    public static ArgumentBuilder<FabricClientCommandSource, ?> loadoutCommand(String name) {
        return literal(name)
                .then(argument("loadout_name", StringArgumentType.greedyString())
                        .suggests((context, builder) -> {
                            Services.loadout.loadouts.get().values().stream().filter(loadout -> loadout.type() == LoadoutType.BUILD).map(Loadout::name).forEach(builder::suggest);
                            return builder.buildFuture();
                        })
                        .executes(commandContext
                                -> loadoutCommandCore(commandContext, null)));
    }

    private static int loadoutCommandCore(CommandContext<FabricClientCommandSource> context, @Nullable Boolean precise) {
        String loadoutName = context.getArgument("loadout_name", String.class);
        Loadout loadout = Services.loadout.loadouts.get().get(loadoutName);
        if (loadout == null) {
            WynnBuild.displayErr(Component.translatable("wynnbuild.error.loadout_not_found", loadoutName));
            return 0;
        }
        if (loadout.type() != LoadoutType.BUILD) {
            WynnBuild.displayErr(Component.translatable("wynnbuild.error.not_build_loadout", loadoutName, loadout.type()));
            return 0;
        }
        Build.fromLoadout(loadout, precise == null ? getConfig().getPrecision() == 1 : precise).display();

        return 1;
    }

    public static void showHelpMessage() {
        WynnBuild.message(Component.translatable("wynnbuild.message.help",
                        Component.translatable("wynnbuild.message.help.link").withStyle(style -> style.withUnderlined(true)
                                .withHoverEvent(new HoverEvent.ShowText(Component.translatable("wynnbuild.message.help.hover")))
                                .withClickEvent(new ClickEvent.OpenUrl(URI.create("https://modrinth.com/mod/wynnbuild")))))
                .withStyle(style -> style.withColor(ChatFormatting.GOLD)));
    }

    public static void openConfigScreen(Minecraft client) {
        client.execute(() -> client.gui.setScreen(new ConfigScreen(client.gui.screen())));
    }

    public static void toggleDebugNotifyClient() {
        WynnBuild.toggleDebug();
        boolean debug = WynnBuild.isDebug();
        WynnBuild.message(Component.translatable(debug ? "wynnbuild.message.debug_enabled" : "wynnbuild.message.debug_disabled")
                .withStyle(style -> style.withColor(debug ? ChatFormatting.GREEN : ChatFormatting.RED)));
    }

    public static void showIssueMsg() {
        WynnBuild.message(Component.translatable("wynnbuild.message.issue",
                        Component.translatable("wynnbuild.message.issue.reload_cache").withStyle(style -> style.withUnderlined(true).withClickEvent(
                                new ClickEvent.SuggestCommand("/build reloadcache"))),
                        Component.translatable("wynnbuild.message.issue.fetch_tree").withStyle(style -> style.withUnderlined(true).withClickEvent(
                                new ClickEvent.SuggestCommand("/build readtree"))),
                        Component.translatable("wynnbuild.message.issue.discord").withStyle(style -> style.withUnderlined(true).withClickEvent(
                                        new ClickEvent.OpenUrl(URI.create("https://discord.gg/5aPfDYGMKm")))
                                .withHoverEvent(
                                        new HoverEvent.ShowText(Component.literal("https://discord.gg/5aPfDYGMKm")))))
                .withStyle(style -> style.withColor(ChatFormatting.GRAY)));
    }

    public static ArgumentBuilder<FabricClientCommandSource, ?> importAbilityTreeCommand(String name) {
        return literal(name).then(argument("tree_code", StringArgumentType.word())
                .then(argument("classType", StringArgumentType.word()).suggests((context, builder) -> {
                    for (ClassType classType : List.of(ClassType.ARCHER, ClassType.WARRIOR, ClassType.MAGE, ClassType.ASSASSIN, ClassType.SHAMAN)) {
                        builder.suggest(classType.getName());
                    }
                    return builder.buildFuture();
                }).then(argument("loadout_name", StringArgumentType.greedyString())
                        .executes(context -> {
                            String treeCode = context.getArgument("tree_code", String.class);
                            String classTypeStr = context.getArgument("classType", String.class);
                            ClassType classType = ClassType.fromName(classTypeStr);
                            if (classType == ClassType.NONE) {
                                WynnBuild.displayErr(Component.translatable("wynnbuild.error.invalid_class", classTypeStr));
                                return 0;
                            }
                            String loadoutName = context.getArgument("loadout_name", String.class);
                            if (Services.loadout.hasLoadout(loadoutName)) {
                                WynnBuild.displayErr(Component.translatable("wynnbuild.error.loadout_exists", loadoutName));
                                return 0;
                            }
                            SavableAbilityTree abilityTree = Build.AbilityTree.decode(treeCode, classType);
                            Services.loadout.saveAbilityTreeLoadout(loadoutName, abilityTree);

                            Component importMessage = Component.translatable("wynnbuild.message.imported_tree",
                                            Component.literal(classType.getName()).withStyle(style -> style.withColor(ChatFormatting.AQUA)),
                                            Component.literal(loadoutName).withStyle(style -> style.withColor(ChatFormatting.WHITE)),
                                            Component.translatable("wynnbuild.message.imported_tree.link").withStyle(style -> style.withColor(ChatFormatting.GREEN)))
                                    .withStyle(style -> style.withColor(ChatFormatting.GRAY));
                            WynnBuild.message(importMessage);
                            return 1;
                        }))));
    }

    public static ArgumentBuilder<FabricClientCommandSource, ?> exportAbilityTreeCommand(String name) {
        return literal(name).then(argument("loadout_name", StringArgumentType.greedyString())
                .suggests((context, builder) -> {
                    Services.loadout.loadouts.get().values().stream()
                            .filter(loadout -> loadout.type() == LoadoutType.ABILITY_TREE || loadout.type() == LoadoutType.BUILD)
                            .map(Loadout::name).forEach(builder::suggest);
                    return builder.buildFuture();
                })
                .executes(
                        context -> {
                            String loadoutName = context.getArgument("loadout_name", String.class);
                            Loadout loadout = Services.loadout.loadouts.get().get(loadoutName);
                            if (loadout == null) {
                                WynnBuild.displayErr(Component.translatable("wynnbuild.error.loadout_not_found", loadoutName));
                                return 0;
                            }
                            if (loadout.type() != LoadoutType.BUILD && loadout.type() != LoadoutType.ABILITY_TREE) {
                                WynnBuild.displayErr(Component.translatable("wynnbuild.error.not_build_loadout", loadoutName, loadout.type()));
                                return 0;
                            }

                            String encoded = Build.AbilityTree.encode(loadout.abilityTree()).toB64();
                            showSuccessfulAtreeEncoding(encoded, loadoutName);
                            return 1;
                        }
                ));
    }

    private static void showSuccessfulAtreeEncoding(String encodedStr, String loadoutName) {
        Component copyHash = Component.translatable("wynnbuild.message.copy_hash")
                .withStyle(style -> style
                        .withColor(ChatFormatting.AQUA)
                        .withBold(true)
                        .withUnderlined(true)
                        .withHoverEvent(new HoverEvent.ShowText(
                                Component.translatable("wynnbuild.message.copy_hash.hover")
                                        .withStyle(s -> s.withColor(ChatFormatting.WHITE))
                        ))
                        .withClickEvent(new ClickEvent.CopyToClipboard(encodedStr)));

        Component message = Component.translatable("wynnbuild.message.exported_tree",
                        Component.literal(loadoutName).withStyle(style -> style.withColor(ChatFormatting.WHITE)),
                        Component.literal(encodedStr).withStyle(style -> style.withColor(ChatFormatting.YELLOW)),
                        copyHash,
                        Component.translatable("wynnbuild.message.paste_hash.link").withStyle(style -> style.withColor(ChatFormatting.WHITE)),
                        Component.literal("WynnBuilder").withStyle(style -> style.withColor(ChatFormatting.GREEN)))
                .withStyle(style -> style.withColor(ChatFormatting.GRAY));
        WynnBuild.message(message);
    }
}
