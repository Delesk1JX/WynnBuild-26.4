package com.gertoxq.wynnbuild.config;

import com.gertoxq.wynnbuild.build.Build;
import net.minecraft.ChatFormatting;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import static com.gertoxq.wynnbuild.WynnBuild.getConfigManager;

public class ConfigScreen extends Screen {
    private static final OptionInstance.TooltipSupplier<Integer> helpFactory = value -> Tooltip.create(
            Component.translatable(Build.PRECISION_OPTION_KEYS.get(value)).withStyle(ChatFormatting.DARK_AQUA).withStyle(style -> style.withBold(true))
                    .append(Component.literal(" - ").withStyle(ChatFormatting.DARK_GRAY))
                    .append(Component.translatable(Build.PRECISION_TOOLTIP_KEYS.get(value)).withStyle(ChatFormatting.GOLD)));
    private final Screen parent;

    public ConfigScreen(Screen parent) {
        super(Component.translatable("wynnbuild.config.title"));
        this.parent = parent;
        getConfigManager().loadConfig();
    }

    @Override
    public void init() {
        super.init();

        addRenderableWidget(new StringWidget(this.width / 2 - 140, this.height / 4 + 48, 140, 20, Component.translatable("wynnbuild.config.powder_level"), font));

        addRenderableWidget(CycleButton.<Integer>builder(val -> Component.literal(String.valueOf(val)),
                        getConfigManager().getConfig().getDefaultPowderLevel())
                .withValues(1, 2, 3, 4, 5, 6)
                .displayOnlyValue()
                .create(this.width / 2, this.height / 4 + 48, 30, 20, Component.empty(),
                        (button, value) -> {
                            getConfigManager().getConfig().setDefaultPowderLevel(value);
                            getConfigManager().saveConfig();
                        }));

        var help = Button.builder(
                        Component.translatable("wynnbuild.config.help"),
                        button -> {
                        })
                .pos(this.width / 2 + 80, this.height / 4 + 72)
                .tooltip(helpFactory.apply(getConfigManager().getConfig().getPrecision()))
                .size(20, 20).build();

        addRenderableWidget(CycleButton.onOffBuilder(getConfigManager().getConfig().getPrecision() == 1)
                .withValues(false, true)
                .create(this.width / 2 - 100, this.height / 4 + 72, 179, 20, Component.translatable("wynnbuild.config.precision"),
                        (button, value) -> {
                            help.setTooltip(helpFactory.apply(value ? 1 : 0));
                            getConfigManager().getConfig().setPrecision(value ? 1 : 0);
                            getConfigManager().saveConfig();
                        }));

        addRenderableWidget(help);

        Component on = Component.translatable("wynnbuild.config.on").withStyle(ChatFormatting.GREEN);
        Component off = Component.translatable("wynnbuild.config.off").withStyle(ChatFormatting.RED);

        addRenderableWidget(CycleButton.booleanBuilder(
                        on,
                        off,
                        getConfigManager().getConfig().isIncludeTomes())
                .create(this.width / 2 - 100, this.height / 4 + 96, 200, 20, Component.translatable("wynnbuild.config.include_tomes"),
                        (button, value) -> {
                            getConfigManager().getConfig().setIncludeTomes(value);
                            getConfigManager().saveConfig();
                        }));

        addRenderableWidget(CycleButton.booleanBuilder(
                        on,
                        off,
                        getConfigManager().getConfig().isIncludeAspects())
                .create(this.width / 2 - 100, this.height / 4 + 120, 200, 20, Component.translatable("wynnbuild.config.include_aspects"),
                        (button, value) -> {
                            getConfigManager().getConfig().setIncludeAspects(value);
                            getConfigManager().saveConfig();
                        }));

        addRenderableWidget(Button.builder(
                        Component.translatable("wynnbuild.config.close"),
                        button -> minecraft.gui.setScreen(parent))
                .bounds(this.width / 2 - 50, this.height / 4 + 144, 100, 20)
                .build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor) {
        super.extractRenderState(extractor);
        extractor.centeredText(font, title, width / 2, height / 4 - 30, 0xFFFFFF);
    }
}
