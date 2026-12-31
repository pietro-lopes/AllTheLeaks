package dev.uncandango.alltheleaks.mixin.core.main;

import com.PinkCats.bandwidthoptimizer.gate.IdleGateServerState;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.uncandango.alltheleaks.leaks.common.mods.bandwidthoptimizer.UntrackedIssue001;
import io.netty.channel.ChannelFuture;
import io.netty.util.concurrent.GenericFutureListener;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = IdleGateServerState.class, remap = false)
public class IdleGateServerStateMixin {
    @WrapOperation(method = "registerCloseCleanup", at = @At(value = "INVOKE", target = "Lio/netty/channel/ChannelFuture;addListener(Lio/netty/util/concurrent/GenericFutureListener;)Lio/netty/channel/ChannelFuture;"))
    private static ChannelFuture atl$addListenerWithoutPlayer(ChannelFuture instance, GenericFutureListener<?> listener,
            Operation<ChannelFuture> original, @Local(argsOnly = true) String channelId,
            @Local(argsOnly = true) ServerPlayer player) {
        GenericFutureListener<?> replacement = listener;
        try {
            replacement = UntrackedIssue001.createCloseListener(channelId, player);
        } catch (LinkageError ignored) {
            // The mod has changed, it keeps its own listener
        }
        return original.call(instance, replacement);
    }
}
