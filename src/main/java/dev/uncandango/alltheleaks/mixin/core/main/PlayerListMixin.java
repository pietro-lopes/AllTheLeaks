package dev.uncandango.alltheleaks.mixin.core.main;

import com.llamalad7.mixinextras.injector.ModifyReceiver;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
//? if <=1.20.1 {
/*import net.minecraftforge.common.util.FakePlayer;
*///?} else {
import net.neoforged.neoforge.common.util.FakePlayer;
//?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Map;
import java.util.UUID;

//? if <=1.20.1 {
/*import static dev.uncandango.alltheleaks.leaks.common.mods.forge.UntrackedIssue001.atl$fakeAdvancements;
*///?} else {
import static dev.uncandango.alltheleaks.leaks.common.mods.neoforge.Issue1487.atl$fakeAdvancements;
//?}

@Mixin(PlayerList.class)
public class PlayerListMixin {

    @ModifyReceiver(method = "getPlayerAdvancements", at = @At(value = "INVOKE", target = "Ljava/util/Map;put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"))
    private Map<UUID, PlayerAdvancements> atl$replaceWithFakeMapForPut(Map<UUID, PlayerAdvancements> instance, Object k,
            Object v, @Local(argsOnly = true) ServerPlayer player) {
        if (player instanceof FakePlayer) {
            return atl$fakeAdvancements;
        } else
            return instance;
    }

    @ModifyReceiver(method = "getPlayerAdvancements", at = @At(value = "INVOKE", target = "Ljava/util/Map;get(Ljava/lang/Object;)Ljava/lang/Object;"))
    private Map<UUID, PlayerAdvancements> atl$replaceWithFakeMapForGet(Map<UUID, PlayerAdvancements> instance, Object o,
            @Local(argsOnly = true) ServerPlayer player) {
        if (player instanceof FakePlayer) {
            return atl$fakeAdvancements;
        } else
            return instance;
    }
}
