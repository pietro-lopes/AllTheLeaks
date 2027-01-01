package dev.uncandango.alltheleaks.leaks.client.mods.customnpcs;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import java.lang.invoke.VarHandle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.common.MinecraftForge;

@Issue(modId = "customnpcs", versionRange = "[1.20.1.20260711,)", mixins = { "main.RenderCustomNpcMixin",
        "main.ModelNpcDragonMixin",
        "main.LayerInterfaceMixin" }, suspects = { "noppes.npcs.client.renderer.RenderCustomNpc#npc",
                "noppes.npcs.client.layer.LayerInterface#npc", "noppes.npcs.client.layer.LayerInterface#playerdata",
                "noppes.npcs.client.model.ModelNpcDragon#entitydragon" }, description = "Clears the last rendered NPC of `RenderCustomNpc`, `LayerInterface`, `ModelNpcDragon` and `ClientProxy#data`, and updates `OverlayController#player`, on level update")
public class UntrackedIssue001 {
    private static final VarHandle RENDERER_NPC = ReflectionHelper.getFieldFromClass(
            ReflectionHelper.getClass("noppes.npcs.client.renderer.RenderCustomNpc"), "npc",
            ReflectionHelper.getClass("noppes.npcs.entity.EntityNPCInterface"), false);
    private static final VarHandle RENDERER_ENTITY = ReflectionHelper.getFieldFromClass(
            ReflectionHelper.getClass("noppes.npcs.client.renderer.RenderCustomNpc"), "entity", LivingEntity.class,
            false);
    private static final VarHandle MODEL_DRAGON = ReflectionHelper.getFieldFromClass(
            ReflectionHelper.getClass("noppes.npcs.client.model.ModelNpcDragon"), "entitydragon",
            ReflectionHelper.getClass("noppes.npcs.entity.EntityNpcDragon"), false);
    private static final VarHandle LAYER_NPC = ReflectionHelper.getFieldFromClass(
            ReflectionHelper.getClass("noppes.npcs.client.layer.LayerInterface"), "npc",
            ReflectionHelper.getClass("noppes.npcs.entity.EntityCustomNpc"), false);
    private static final VarHandle LAYER_DATA = ReflectionHelper.getFieldFromClass(
            ReflectionHelper.getClass("noppes.npcs.client.layer.LayerInterface"), "playerdata",
            ReflectionHelper.getClass("noppes.npcs.ModelData"), false);
    private static final VarHandle PROXY_DATA = ReflectionHelper.getFieldFromClass(
            ReflectionHelper.getClass("noppes.npcs.client.ClientProxy"), "data",
            ReflectionHelper.getClass("noppes.npcs.ModelData"), true);
    private static final VarHandle OVERLAY_INSTANCE = ReflectionHelper.getFieldFromClass(
            ReflectionHelper.getClass("noppes.npcs.client.controllers.OverlayController"), "instance",
            ReflectionHelper.getClass("noppes.npcs.client.controllers.OverlayController"), true);
    private static final VarHandle OVERLAY_PLAYER = ReflectionHelper.getFieldFromClass(
            ReflectionHelper.getClass("noppes.npcs.shared.client.gui.components.GuiBasic"), "player", LocalPlayer.class,
            false);

    public UntrackedIssue001() {
        MinecraftForge.EVENT_BUS.addListener(this::onLevelUpdate);
        MinecraftForge.EVENT_BUS.addListener(this::onPlayerClone);
    }

    private void onLevelUpdate(UpdateableLevel.RenderEnginesUpdated event) {
        PROXY_DATA.set((Object) null);
        updatePlayer(event.getLevel() == null ? null : Minecraft.getInstance().player);
    }

    private void onPlayerClone(ClientPlayerNetworkEvent.Clone event) {
        updatePlayer(event.getNewPlayer());
    }

    private static void updatePlayer(LocalPlayer player) {
        OVERLAY_PLAYER.set((Object) OVERLAY_INSTANCE.get(), player);
    }

    public static void clearRenderer(Object renderer) {
        RENDERER_NPC.set(renderer, (Object) null);
        RENDERER_ENTITY.set(renderer, (LivingEntity) null);
    }

    public static void clearLayer(Object layer) {
        LAYER_NPC.set(layer, (Object) null);
        LAYER_DATA.set(layer, (Object) null);
    }

    public static void clearDragon(Object model) {
        MODEL_DRAGON.set(model, (Object) null);
    }
}
