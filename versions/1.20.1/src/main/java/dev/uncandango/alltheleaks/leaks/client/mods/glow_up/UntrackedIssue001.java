package dev.uncandango.alltheleaks.leaks.client.mods.glow_up;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import java.lang.invoke.VarHandle;
import net.minecraft.client.renderer.blockentity.BannerRenderer;
import net.minecraft.client.renderer.blockentity.DecoratedPotRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.SheepFurLayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.level.block.entity.BannerBlockEntity;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;

@Issue(modId = "glow_up", versionRange = "[2.3.2,)", mixins = { "main.BannerRendererMixin",
        "main.DecoratedPotRendererMixin",
        "main.HumanoidArmorLayerMixin",
        "main.SheepFurLayerMixin" }, description = "Clears the last rendered banner, decorated pot, armor wearer and sheep that Glow Up adds to the renderers on level update")
public class UntrackedIssue001 {
    private static final VarHandle BANNER = ReflectionHelper.getFieldFromClass(BannerRenderer.class,
            "glowUp$currentBanner", BannerBlockEntity.class, false);
    private static final VarHandle POT = ReflectionHelper.getFieldFromClass(DecoratedPotRenderer.class,
            "glowUp$currentPot", DecoratedPotBlockEntity.class, false);
    private static final VarHandle ARMOR_WEARER = ReflectionHelper.getFieldFromClass(HumanoidArmorLayer.class,
            "glowUp$currentEntity", LivingEntity.class, false);
    private static final VarHandle SHEEP = ReflectionHelper.getFieldFromClass(SheepFurLayer.class,
            "glowUp$currentSheep", Sheep.class, false);

    public static void clearBanner(BannerRenderer renderer) {
        BANNER.set(renderer, (BannerBlockEntity) null);
    }

    public static void clearPot(DecoratedPotRenderer renderer) {
        POT.set(renderer, (DecoratedPotBlockEntity) null);
    }

    public static void clearArmorWearer(HumanoidArmorLayer<?, ?, ?> layer) {
        ARMOR_WEARER.set(layer, (LivingEntity) null);
    }

    public static void clearSheep(SheepFurLayer layer) {
        SHEEP.set(layer, (Sheep) null);
    }
}
