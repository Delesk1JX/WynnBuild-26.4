package com.gertoxq.wynnbuild.screens;

import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Button.OnPress;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.BooleanSupplier;

public record Clickable(BooleanSupplier condition) {

    public void addTo(Screen screen, AXISPOS xAxis, AXISPOS yAxis, int width, int height, int xOffset, int yOffset, Component message, OnPress action) {
        if (condition.getAsBoolean()) {
            Screens.getWidgets(screen).add(Button.builder(message, action)
                    .bounds(
                            (xAxis == AXISPOS.START ? 0 : xAxis == AXISPOS.CENTER ? screen.width / 2 - width / 2 : screen.width - width) + xOffset,
                            (yAxis == AXISPOS.START ? 0 : yAxis == AXISPOS.CENTER ? screen.height / 2 - height / 2 : screen.height - height) + yOffset,
                            width, height)
                    .build());
        }
    }

    public void addTo(Screen screen, AXISPOS xAxis, AXISPOS yAxis, int width, int height, Component message, OnPress action) {
        addTo(screen, xAxis, yAxis, width, height, 0, 0, message, action);
    }

    public enum AXISPOS {
        START, CENTER, END
    }
}
