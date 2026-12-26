package com.gertoxq.wynnbuild;

import com.gertoxq.wynnbuild.base.custom.CustomCoder;
import com.gertoxq.wynnbuild.config.ConfigType;
import com.gertoxq.wynnbuild.config.Manager;
import com.gertoxq.wynnbuild.screens.QueryStack;
import com.gertoxq.wynnbuild.util.Utils;
import com.wynntils.core.components.Models;
import com.wynntils.models.gear.type.GearTier;
import com.wynntils.models.items.items.game.CraftedGearItem;
import com.wynntils.models.items.items.game.GearItem;
import com.wynntils.utils.mc.McUtils;
import net.fabricmc.api.ModInitializer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.world.InteractionHand;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

public class WynnBuild implements ModInitializer {
    public static final String REPO = "wynnbuilder";
    public static final String DOMAIN = "https://" + REPO + ".github.io/";
    public static final String BUILDER_DOMAIN = DOMAIN + "builder/#";
    public static final String WYNNCUSTOM_DOMAIN = DOMAIN + "custom/#";
    public static final String MOD_ID = "wynnbuild";
    private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static Manager configManager;
    private static boolean debug = false;

    public static Manager getConfigManager() {
        return configManager;
    }

    public static ConfigType getConfig() {
        return getConfigManager().getConfig();
    }

    public static void buildMainHand() {
        buildItemStackCustom(McUtils.player().getItemInHand(InteractionHand.MAIN_HAND));
    }

    public static void buildItemStackCustom(ItemStack itemStack) {

        String customHash;
        GearTier tier;
        String name;
        Optional<GearItem> gearItemOpt = Models.Item.asWynnItem(itemStack, GearItem.class);
        if (gearItemOpt.isPresent()) {
            customHash = CustomCoder.encode(gearItemOpt.get(), null).toB64();
            tier = gearItemOpt.get().getGearTier();
            name = gearItemOpt.get().getName();
        } else {
            Optional<CraftedGearItem> craftedGearItemOpt = Models.Item.asWynnItem(itemStack, CraftedGearItem.class);
            if (craftedGearItemOpt.isEmpty()) return;
            customHash = CustomCoder.encode(craftedGearItemOpt.get(), null).toB64();
            tier = craftedGearItemOpt.get().getGearTier();
            name = craftedGearItemOpt.get().getName();
        }

        String url = WYNNCUSTOM_DOMAIN + customHash;
        String fullHash = "CI-" + customHash;

        WynnBuild.message(Utils.getItemPrintTemplate(name, tier, fullHash, url));

    }

    public static void buildWithArgs(boolean forceRefetchAtree) {

        QueryStack.Builder query = QueryStack.builder().next(QueryStack.ContainerType.SKILLPOINTS);

        if (Models.AbilityTree.getUnlockedAbilities().isEmpty() || forceRefetchAtree) {
            if (Models.AbilityTree.getUnlockedAbilities().isEmpty()) {
                WynnBuild.message(Component.translatable("wynnbuild.message.querying_ability_tree").withStyle(style -> style.withColor(ChatFormatting.GRAY)));
            }
            query.next(QueryStack.ContainerType.ATREE);
        }
        query.next(QueryStack.ContainerType.BUILD).runQuery();
    }

    public static void build() {
        buildWithArgs(false);
    }

    public static void displayErr(Component errorMessage) {
        WynnBuild.message(errorMessage.copy().withStyle(style -> style.withColor(ChatFormatting.RED)));
        McUtils.playSoundAmbient(SoundEvents.ANVIL_LAND);
    }

    public static void warn(String format, Object... args) {
        LOGGER.warn(format, args);
    }

    public static void info(String format, Object... args) {
        LOGGER.info(format, args);
    }

    public static void error(String format, Object... args) {
        LOGGER.error(format, args);
    }

    public static void debug(String format, Object... args) {
        if (debug) {
            info(format, args);
        }
    }

    public static void debugClient(String message) {
        if (debug) {
            message(Component.literal("[DEBUG] ").withStyle(style -> style.withBold(true).withColor(ChatFormatting.GOLD)).append(Component.literal(message).withStyle(style -> style.withBold(false).withColor(ChatFormatting.WHITE))));
        }
    }

    public static void toggleDebug() {
        debug = !debug;
    }

    public static boolean isDebug() {
        return debug;
    }

    public static void message(Component text) {
        assert McUtils.player() != null : "Cannot send message, there is no player";
        McUtils.sendMessageToClient(text);
    }

    @Override
    public void onInitialize() {

    }
}
