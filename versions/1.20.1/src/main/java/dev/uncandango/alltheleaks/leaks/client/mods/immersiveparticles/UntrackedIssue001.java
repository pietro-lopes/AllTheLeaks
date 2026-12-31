package dev.uncandango.alltheleaks.leaks.client.mods.immersiveparticles;

import dev.uncandango.alltheleaks.AllTheLeaks;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraftforge.common.MinecraftForge;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodType;
import java.util.List;
import java.util.stream.Stream;

@Issue(modId = "immersiveparticles", versionRange = "[1.0.4+mc1.20.1,)", description = "Clears the particles and entities of all effects on client level update. The mod only does it without a level, not when the dimension changes", suspects = {
        "dev.moreparticles.fx.ArrowEffects#TRACKED",
        "dev.moreparticles.fx.BoatSplashEffects#PREV",
        "dev.moreparticles.fx.BoatSplashEffects#RIDERS",
        "dev.moreparticles.fx.BoatSplashEffects#RIPPLED",
        "dev.moreparticles.fx.ChestSparkleEffects#lastLevel",
        "dev.moreparticles.fx.CobwebSpiderEffects#HANGING",
        "dev.moreparticles.fx.CobwebSpiderEffects#RESIDENTS",
        "dev.moreparticles.fx.DouseSmokeEffects#ACTIVE",
        "dev.moreparticles.fx.DripstoneEffects#LINES",
        "dev.moreparticles.fx.ElytraStreakEffects#TRAILS",
        "dev.moreparticles.fx.EquipEffects#lastLevel",
        "dev.moreparticles.fx.EquipEffects#SWEEPS",
        "dev.moreparticles.fx.FallDustEffects#STATES",
        "dev.moreparticles.fx.FireEffects#LIVE",
        "dev.moreparticles.fx.FireworkEffects#SEEN",
        "dev.moreparticles.fx.LeafEffects#LIVE",
        "dev.moreparticles.fx.LeafEffects#FAR_LIVE",
        "dev.moreparticles.fx.LilyPadEffects#STATES",
        "dev.moreparticles.fx.MaceDustEffects#PEAK",
        "dev.moreparticles.fx.MagmaSpatterEffects#STATES",
        "dev.moreparticles.fx.PickupEffects#FLYERS",
        "dev.moreparticles.fx.PickupEffects#GLOWS",
        "dev.moreparticles.fx.PickupEffects#SPARKS",
        "dev.moreparticles.fx.TotemHeartEffects#EMITTERS",
        "dev.moreparticles.particle.LeafPile#ORDER",
        "dev.moreparticles.particle.LeafPile#CELLS" })
public class UntrackedIssue001 {
    // What the mod clears by itself when there is no level
    public static final List<MethodHandle> CLEAR;

    static {
        CLEAR = Stream.of(
                "dev.moreparticles.fx.ArrowEffects",
                "dev.moreparticles.fx.BoatSplashEffects",
                "dev.moreparticles.fx.ChestSparkleEffects",
                "dev.moreparticles.fx.CobwebSpiderEffects",
                "dev.moreparticles.fx.DeadBushEffects",
                "dev.moreparticles.fx.DouseSmokeEffects",
                "dev.moreparticles.fx.DripstoneEffects",
                "dev.moreparticles.fx.ElytraStreakEffects",
                "dev.moreparticles.fx.EnderPearlTrailEffects",
                "dev.moreparticles.fx.EquipEffects",
                "dev.moreparticles.fx.FallDustEffects",
                "dev.moreparticles.fx.FireEffects",
                "dev.moreparticles.fx.FireworkEffects",
                "dev.moreparticles.fx.LeafEffects",
                "dev.moreparticles.fx.LilyPadEffects",
                "dev.moreparticles.fx.MaceDustEffects",
                "dev.moreparticles.fx.MagmaSpatterEffects",
                "dev.moreparticles.fx.PickupEffects",
                "dev.moreparticles.fx.TotemHeartEffects",
                "dev.moreparticles.fx.WaterSplashEffects",
                "dev.moreparticles.fx.WetDripEffects",
                "dev.moreparticles.fx.Wind",
                "dev.moreparticles.particle.LeafPile")
                .map(name -> ReflectionHelper.getMethodFromClass(ReflectionHelper.getClass(name), "clear",
                        MethodType.methodType(void.class), true))
                .toList();
    }

    public UntrackedIssue001() {
        MinecraftForge.EVENT_BUS.addListener(this::clearEffects);
    }

    private void clearEffects(UpdateableLevel.RenderEnginesUpdated event) {
        for (var clear : CLEAR) {
            try {
                clear.invoke();
            } catch (Throwable e) {
                AllTheLeaks.LOGGER.error("Failed to clear an effect of Immersive Particles", e);
            }
        }
    }
}
