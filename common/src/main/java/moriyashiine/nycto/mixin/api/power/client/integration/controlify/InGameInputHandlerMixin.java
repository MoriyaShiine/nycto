package moriyashiine.nycto.mixin.api.power.client.integration.controlify;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import dev.isxander.controlify.impl.ingame.InGameInputHandler;
import moriyashiine.nycto.client.event.PowerClientEvent;
import moriyashiine.nycto.common.component.entity.TransformationComponent;
import moriyashiine.nycto.common.init.NyctoEntityComponents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(InGameInputHandler.class)
public class InGameInputHandlerMixin {
	@WrapWithCondition(method = "handleKeybinds", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Inventory;setSelectedSlot(I)V", ordinal = 0))
	private boolean nycto$powerNext(Inventory instance, int selected) {
		return scroll(instance.player, 1);
	}

	@WrapWithCondition(method = "handleKeybinds", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Inventory;setSelectedSlot(I)V", ordinal = 1))
	private boolean nycto$powerPrev(Inventory instance, int selected) {
		return scroll(instance.player, -1);
	}

	@Unique
	private static boolean scroll(Player player, int wheel) {
		TransformationComponent transformation = NyctoEntityComponents.TRANSFORMATION.get(player);
		return !(PowerClientEvent.isActive(player, transformation) && PowerClientEvent.scrollPowerIndex(player, wheel));
	}
}
