package moriyashiine.nycto.mixin.api.power.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import moriyashiine.nycto.client.event.PowerClientEvent;
import moriyashiine.nycto.common.component.entity.TransformationComponent;
import moriyashiine.nycto.common.init.NyctoEntityComponents;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.Hud;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
public abstract class HudMixin {
	@Shadow
	protected abstract Player getCameraPlayer();

	@ModifyExpressionValue(method = "extractItemHotbar", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;getOffhandItem()Lnet/minecraft/world/item/ItemStack;"))
	private ItemStack nycto$powerHotbar(ItemStack original) {
		if (PowerClientEvent.isActive(getCameraPlayer(), NyctoEntityComponents.TRANSFORMATION.get(getCameraPlayer()))) {
			return ItemStack.EMPTY;
		}
		return original;
	}

	@WrapOperation(method = "extractItemHotbar", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIII)V", ordinal = 0))
	private void nycto$powerHotbarTexture(GuiGraphicsExtractor instance, GuiPipeline guiPipeline, Identifier location, int x, int y, int width, int height, Operation<Void> original) {
		TransformationComponent transformation = NyctoEntityComponents.TRANSFORMATION.get(getCameraPlayer());
		if (PowerClientEvent.isActive(getCameraPlayer(), transformation)) {
			Identifier hotbarTexture = transformation.getTransformation().getPowerHotbarTextureSet().powerHotbarTexture();
			if (hotbarTexture != null) {
				location = hotbarTexture;
			}
		}
		original.call(instance, guiPipeline, location, x, y, width, height);
	}

	@WrapOperation(method = "extractItemHotbar", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIII)V", ordinal = 1))
	private void nycto$powerHotbarSelectionTexture(GuiGraphicsExtractor instance, GuiPipeline guiPipeline, Identifier location, int x, int y, int width, int height, Operation<Void> original) {
		TransformationComponent transformation = NyctoEntityComponents.TRANSFORMATION.get(getCameraPlayer());
		if (PowerClientEvent.isActive(getCameraPlayer(), transformation)) {
			Identifier hotbarSelectionTexture = transformation.getTransformation().getPowerHotbarTextureSet().powerHotbarSelectionTexture();
			if (hotbarSelectionTexture != null) {
				location = hotbarSelectionTexture;
			}
		}
		original.call(instance, guiPipeline, location, x, y, width, height);
	}

	@ModifyArg(method = "extractItemHotbar", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIII)V", ordinal = 1), index = 2)
	private int nycto$powerHotbar(int x) {
		TransformationComponent transformation = NyctoEntityComponents.TRANSFORMATION.get(getCameraPlayer());
		if (PowerClientEvent.isActive(getCameraPlayer(), transformation)) {
			return x - getCameraPlayer().getInventory().getSelectedSlot() * 20 + PowerClientEvent.getActivePowersIndex(transformation) * 20;
		}
		return x;
	}

	@Inject(method = "extractSlot", at = @At("HEAD"), cancellable = true)
	private void nycto$powerHotbar(GuiGraphicsExtractor graphics, int x, int y, Player player, ItemStack itemStack, int seed, CallbackInfo ci) {
		if (PowerClientEvent.isActive(player, NyctoEntityComponents.TRANSFORMATION.get(player))) {
			ci.cancel();
		}
	}
}
