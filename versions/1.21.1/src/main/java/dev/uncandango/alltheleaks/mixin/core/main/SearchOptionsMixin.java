package dev.uncandango.alltheleaks.mixin.core.main;

import me.desht.pneumaticcraft.client.gui.pneumatic_armor.options.SearchOptions;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = SearchOptions.class, remap = false)
public class SearchOptionsMixin {
//	@Mutable
//	@Shadow
//	@Final
//	private Player player;
//
//	@Inject(method = "<init>", at = @At("RETURN"))
//	private void atl$clearPlayer(IGuiScreen screen, SearchClientHandler upgradeHandler, CallbackInfo ci) {
//		player = null;
//	}
//
//	@WrapOperation(method = "populateGui", at = @At(value = "FIELD", target = "Lme/desht/pneumaticcraft/client/gui/pneumatic_armor/options/SearchOptions;player:Lnet/minecraft/world/entity/player/Player;"))
//	private Player atl$redirectPlayer(SearchOptions instance, Operation<Player> original) {
//		return Minecraft.getInstance().player;
//	}
//
//	@WrapOperation(method = "openSearchGui", at = @At(value = "FIELD", target = "Lme/desht/pneumaticcraft/client/gui/pneumatic_armor/options/SearchOptions;player:Lnet/minecraft/world/entity/player/Player;"))
//	private Player atl$redirectPlayer2(SearchOptions instance, Operation<Player> original) {
//		return Minecraft.getInstance().player;
//	}
}
