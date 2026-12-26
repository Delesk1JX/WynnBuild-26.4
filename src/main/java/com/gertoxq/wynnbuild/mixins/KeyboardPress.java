package com.gertoxq.wynnbuild.mixins;

import com.gertoxq.wynnbuild.WynnBuild;
import com.gertoxq.wynnbuild.client.WynnBuildClient;
import com.gertoxq.wynnbuild.util.DebugContainer;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractContainerScreen.class)
public class KeyboardPress {

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void onKeyPressed(KeyEvent input, CallbackInfoReturnable<Boolean> cir) {
        if (WynnBuild.isDebug() && WynnBuildClient.SAVE_ITEM_JSON_KEYBIND.matches(input)) {
            DebugContainer.snapshotItem();
            cir.setReturnValue(true);
        }
    }
}
