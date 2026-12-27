package eu.hmlabs.mods.betterpingdisplayreforged.mixin;

import eu.hmlabs.mods.betterpingdisplayreforged.hud.CustomPlayerListHud;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.client.multiplayer.PlayerInfo;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(PlayerTabOverlay.class)
public abstract class PlayerListHudMixin {
	@Unique
	@Final
	private static final int PLAYER_SLOT_EXTRA_WIDTH = 45;

	@Shadow
	@Final
	private Minecraft minecraft;

	/**
	 * Increases the slot-width constant in {@link PlayerTabOverlay#extractContents} to fit the ping text.
	 */
	@ModifyConstant(method = "extractContents", constant = @Constant(intValue = 13))
	private int modifySlotWidthConstant(int original) {
		return original + PLAYER_SLOT_EXTRA_WIDTH;
	}

	/**
	 * Replaces the ping icon in {@link PlayerTabOverlay#extractContents} with the text display.
	 */
	@Redirect(method = "extractContents",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/PlayerTabOverlay;extractPingIcon(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIILnet/minecraft/client/multiplayer/PlayerInfo;)V"))
	private void redirectRenderLatencyIconCall(
			PlayerTabOverlay instance, GuiGraphicsExtractor context, int width, int x, int y, @NotNull PlayerInfo entry) {
		CustomPlayerListHud.renderPingDisplay(minecraft, instance, context, width, x, y, entry);
	}
}
