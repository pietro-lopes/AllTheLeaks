package dev.uncandango.alltheleaks.leaks.client.mods.dotf;

import dev.uncandango.alltheleaks.AllTheLeaks;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.common.MinecraftForge;

import java.lang.reflect.Modifier;

@Issue(modId = "dotf", versionRange = "[0.5.2-R-1.20.1,)", description = "Clears the last rendered entity of the renderers on client level update, such as `EvokerFormRenderer#golem`", suspects = {
        "net.teamabyssalofficial.client.renderer.BruteFormRenderer#golem",
        "net.teamabyssalofficial.client.renderer.DeadBruteFormRenderer#golem",
        "net.teamabyssalofficial.client.renderer.DeadDrownedFormRenderer#golem",
        "net.teamabyssalofficial.client.renderer.DeadEvokerFormRenderer#golem",
        "net.teamabyssalofficial.client.renderer.DeadMarineFormRenderer#golem",
        "net.teamabyssalofficial.client.renderer.DeadPillagerFormRenderer#golem",
        "net.teamabyssalofficial.client.renderer.DeadPlayerFormRenderer#golem",
        "net.teamabyssalofficial.client.renderer.DeadSangheiliFormRenderer#golem",
        "net.teamabyssalofficial.client.renderer.DeadVindicatorFormRenderer#golem",
        "net.teamabyssalofficial.client.renderer.DrownedFormRenderer#golem",
        "net.teamabyssalofficial.client.renderer.EvokerFormRenderer#golem",
        "net.teamabyssalofficial.client.renderer.GrenadierFormRenderer#golem",
        "net.teamabyssalofficial.client.renderer.MarineFormRenderer#golem",
        "net.teamabyssalofficial.client.renderer.PillagerFormRenderer#golem",
        "net.teamabyssalofficial.client.renderer.PlayerFormRenderer#golem",
        "net.teamabyssalofficial.client.renderer.SangheiliFormRenderer#golem",
        "net.teamabyssalofficial.client.renderer.VindicatorFormRenderer#golem",
        "net.teamabyssalofficial.client.renderer.WitchFormRenderer#golem",
        "net.teamabyssalofficial.client.renderer.DeadJackalFormRenderer#sprite",
        "net.teamabyssalofficial.client.renderer.JackalFormRenderer#sprite" })
public class UntrackedIssue001 {
    private static final String RENDERERS = "net.teamabyssalofficial.client.renderer.";

    public UntrackedIssue001() {
        MinecraftForge.EVENT_BUS.addListener(this::clearLastRendered);
    }

    // About 20 renderers have such a field, which ones depends on the version. So the fields are looked up here
    private void clearLastRendered(UpdateableLevel.RenderEnginesUpdated event) {
        for (var renderer : Minecraft.getInstance().getEntityRenderDispatcher().renderers.values()) {
            if (!renderer.getClass().getName().startsWith(RENDERERS))
                continue;
            for (var field : renderer.getClass().getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || Modifier.isFinal(field.getModifiers())
                        || !Entity.class.isAssignableFrom(field.getType()))
                    continue;
                try {
                    field.setAccessible(true);
                    field.set(renderer, null);
                } catch (ReflectiveOperationException | RuntimeException e) {
                    AllTheLeaks.LOGGER.error("Failed to clear {}", field, e);
                }
            }
        }
    }
}
