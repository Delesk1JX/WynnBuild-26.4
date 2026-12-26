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
            WynnBuild.displayErr("No loadout found with name " + loadoutName);
            return 0;
        }
        if (loadout.type() != LoadoutType.BUILD) {
            WynnBuild.displayErr("Loadout " + loadoutName + " is a " + loadout.type() + " loadout, not a build loadout");
            return 0;
        }
        Build.fromLoadout(loadout, precise == null ? getConfig().getPrecision() == 1 : precise).display();

        return 1;
    }

    public static void showHelpMessage() {
        WynnBuild.message(Component.literal("\tWelcome to WynnBuild! Instructions ")
                .append(Component.literal("HERE").withStyle(style -> style.withUnderlined(true)
                        .withHoverEvent(new HoverEvent.ShowText(Component.literal("Click for Modrinth page")))
                        .withClickEvent(new ClickEvent.OpenUrl(URI.create("https://modrinth.com/mod/wynnbuild")))))
                .withStyle(style -> style.withColor(ChatFormatting.GOLD)));
    }

    public static void openConfigScreen(Minecraft client) {
        client.execute(() -> client.gui.setScreen(new ConfigScreen(client.gui.screen())));
    }

    public static void toggleDebugNotifyClient() {
        WynnBuild.toggleDebug();
        WynnBuild.message(Component.literal("Debug mode is now " + (WynnBuild.isDebug() ? "enabled" : "disabled")).withStyle(style -> style.withColor(WynnBuild.isDebug() ? ChatFormatting.GREEN : ChatFormatting.RED)));
    }

    public static void showIssueMsg() {
        WynnBuild.message(Component.literal("If your build did not generate correctly, try ")
                .append(Component.literal("reloading the cache").withStyle(style -> style.withUnderlined(true).withClickEvent(
                        new ClickEvent.SuggestCommand("/build reloadcache"))))
                .append(" or ")
                .append(Component.literal("fetching the ability tree").withStyle(style -> style.withUnderlined(true).withClickEvent(
                        new ClickEvent.SuggestCommand("/build readtree")
                )))
                .append(" and try again. If neither work or you have other issues, ")
                .append(Component.literal("join the discord").withStyle(style -> style.withUnderlined(true).withClickEvent(
                                new ClickEvent.OpenUrl(URI.create("https://discord.gg/5aPfDYGMKm")))
                        .withHoverEvent(
                                new HoverEvent.ShowText(Component.literal("https://discord.gg/5aPfDYGMKm"))))
                ).withStyle(style -> style.withColor(ChatFormatting.GRAY)));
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
                                WynnBuild.displayErr("Invalid class type: \"" + classTypeStr + "\"");
                                return 0;
                            }
                            String loadoutName = context.getArgument("loadout_name", String.class);
                            if (Services.loadout.hasLoadout(loadoutName)) {
                                WynnBuild.displayErr("Loadout with name \"" + loadoutName + "\" already exists.");
                                return 0;
                            }
                            SavableAbilityTree abilityTree = Build.AbilityTree.decode(treeCode, classType);
                            Services.loadout.saveAbilityTreeLoadout(loadoutName, abilityTree);

                            Component importMessage = Component.literal("\nImported ")
                                    .withStyle(style -> style.withColor(ChatFormatting.GRAY))
                                    .append(Component.literal(classType.getName())
                                            .withStyle(style -> style.withColor(ChatFormatting.AQUA)))
                                    .append(Component.literal(" tree under the name ")
                                            .withStyle(style -> style.withColor(ChatFormatting.GRAY)))
                                    .append(Component.literal(loadoutName)
                                            .withStyle(style -> style.withColor(ChatFormatting.WHITE)))
                                    .append(Component.literal(". Check it out inside the Wynntils ")
                                            .withStyle(style -> style.withColor(ChatFormatting.GRAY)))
                                    .append(Component.literal("Ability Tree Loadouts")
                                            .withStyle(style -> style.withColor(ChatFormatting.GREEN)))
                                    .append(Component.literal(".\n")
                                            .withStyle(style -> style.withColor(ChatFormatting.GRAY)));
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
                                WynnBuild.displayErr("No loadout found with name " + loadoutName);
                                return 0;
                            }
                            if (loadout.type() != LoadoutType.BUILD && loadout.type() != LoadoutType.ABILITY_TREE) {
                                WynnBuild.displayErr("Loadout " + loadoutName + " is a " + loadout.type() + " loadout, not a build loadout");
                                return 0;
                            }

                            String encoded = Build.AbilityTree.encode(loadout.abilityTree()).toB64();
                            showSuccessfulAtreeEncoding(encoded, loadoutName);
                            return 1;
                        }
                ));
    }

    private static void showSuccessfulAtreeEncoding(String encodedStr, String loadoutName) {
        Component message = Component.literal("\nExported loadout ")
                .withStyle(style -> style.withColor(ChatFormatting.GREEN))
                .append(Component.literal(loadoutName)
                        .withStyle(style -> style.withColor(ChatFormatting.WHITE)))
                .append(Component.literal("\n"))
                .append(Component.literal("Encoded Hash: ")
                        .withStyle(style -> style.withColor(ChatFormatting.GRAY)))
                .append(Component.literal(encodedStr)
                        .withStyle(style -> style.withColor(ChatFormatting.YELLOW)))
                .append(Component.literal("\n"))
                .append(Component.literal("[ Copy Hash ]")
                        .withStyle(style -> style
                                .withColor(ChatFormatting.AQUA)
                                .withBold(true)
                                .withUnderlined(true)
                                .withHoverEvent(new HoverEvent.ShowText(
                                        Component.literal("Click to copy to clipboard")
                                                .withStyle(s -> s.withColor(ChatFormatting.WHITE))
                                ))
                                .withClickEvent(new ClickEvent.CopyToClipboard(encodedStr))
                        )
                )
                .append(Component.literal("\n"))
                .append(Component.literal("Paste this hash into the ")
                        .withStyle(style -> style.withColor(ChatFormatting.GRAY)))
                .append(Component.literal("Ability Tree")
                        .withStyle(style -> style.withColor(ChatFormatting.WHITE)))
                .append(Component.literal(" section on the ")
                        .withStyle(style -> style.withColor(ChatFormatting.GRAY)))
                .append(Component.literal("WynnBuilder")
                        .withStyle(style -> style.withColor(ChatFormatting.GREEN)))
                .append(Component.literal(" website.\n")
                        .withStyle(style -> style.withColor(ChatFormatting.GRAY)));
        WynnBuild.message(message);
    }
}
