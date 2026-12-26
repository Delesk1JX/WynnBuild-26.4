package com.gertoxq.wynnbuild.client;

import com.gertoxq.wynnbuild.WynnBuild;
import com.gertoxq.wynnbuild.config.Manager;
import com.gertoxq.wynnbuild.event.ScreenClosed;
import com.gertoxq.wynnbuild.event.WorldChangeTreeRefresh;
import com.gertoxq.wynnbuild.screens.Clickable;
import com.gertoxq.wynnbuild.util.DebugContainer;
import com.gertoxq.wynnbuild.util.WynnData;
import com.gertoxq.wynnbuild.webquery.BuilderDataManager;
import com.wynntils.core.WynntilsMod;
import com.wynntils.utils.mc.McUtils;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.KeyMapping;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class WynnBuildClient implements ClientModInitializer {
    public static Clickable BUTTON;
    public static KeyMapping SAVE_ITEM_JSON_KEYBIND;
    private static final KeyMapping.Category DEBUG = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(WynnBuild.MOD_ID, "debug"));

    @Override
    public void onInitializeClient() {
        WynnData.loadAll();

        WynnBuild.configManager = new Manager();
        WynnBuild.getConfigManager().loadConfig();

        BuilderDataManager.initBuilderData();

        BUTTON = new Clickable(() -> true);

        SAVE_ITEM_JSON_KEYBIND = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.wynnbuild.save_item_json",
                InputConstants.Type.KEYBOARD,
                InputConstants.UNKNOWN.getValue(),
                DEBUG
        ));

        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (screen instanceof ContainerScreen screen1)
                BUTTON.addTo(screen1, Clickable.AXISPOS.START, Clickable.AXISPOS.END, 100, 20, Component.translatable("wynnbuild.button.read"), button -> {
                    DebugContainer.snapshotContainer(screen1);
                });
        });

        CommandRegistry.init(McUtils.mc());

        ClientLifecycleEvents.CLIENT_STARTED.register(client -> {
            WynntilsMod.registerEventListener(new WorldChangeTreeRefresh());
            WynntilsMod.registerEventListener(new ScreenClosed());
            //WynntilsMod.registerEventListener(new DebugMenuOpen());

            checkNewVersion();
        });
    }

    private void checkNewVersion() {
        String currentVersion = FabricLoader.getInstance().getModContainer(WynnBuild.MOD_ID).get().getMetadata().getVersion().getFriendlyString();
        if (!WynnBuild.getConfigManager().getConfig().getLatestVersion().equals(currentVersion)) {

            WynnBuild.info("New wynnbuilder version detected, reloading data and cache just in case.");
            BuilderDataManager.reloadBuilderData(true);

            WynnBuild.getConfigManager().getConfig().setLatestVersion(currentVersion);
            WynnBuild.getConfigManager().saveConfig();
        }
    }
}
