package dev.uncandango.alltheleaks.leaks.client.mods.bosses_of_mass_destruction;

import com.cerbon.bosses_of_mass_destruction.entity.custom.gauntlet.GauntletEnergyRenderer;
import com.cerbon.bosses_of_mass_destruction.entity.custom.gauntlet.GauntletOverlay;
import com.cerbon.bosses_of_mass_destruction.entity.custom.obsidilith.ObsidilithArmorRenderer;
import com.cerbon.bosses_of_mass_destruction.entity.custom.obsidilith.ObsidilithBoneLight;
import com.cerbon.bosses_of_mass_destruction.entity.custom.void_blossom.NoRedOnDeathOverlay;
import com.cerbon.bosses_of_mass_destruction.entity.custom.void_blossom.SporeBallOverlay;
import com.cerbon.bosses_of_mass_destruction.entity.custom.void_blossom.VoidBlossomBoneLight;
import com.cerbon.bosses_of_mass_destruction.entity.util.SimpleLivingGeoRenderer;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.neoforged.neoforge.common.NeoForge;

import java.lang.invoke.VarHandle;
import java.util.List;
import java.util.Map;

@Issue(modId = "bosses_of_mass_destruction", versionRange = "[1.3.3,)", description = "Clears the last rendered entity of the parts of `SimpleLivingGeoRenderer` when the client level changes")
public class UntrackedIssue001 {
    public static final VarHandle RENDERERS;
    // The fields of the renderer with its parts
    private static final List<VarHandle> PARTS;
    // The fields of each part that hold an entity. The geoModelProvider has a final one, but it is created again
    private static final Map<Class<?>, List<VarHandle>> ENTITIES;

    static {
        RENDERERS = ReflectionHelper.getFieldFromClass(EntityRenderDispatcher.class, "renderers", Map.class, false);
        PARTS = List.of(field(SimpleLivingGeoRenderer.class, "iBoneLight"),
                field(SimpleLivingGeoRenderer.class, "renderWithModel"),
                field(SimpleLivingGeoRenderer.class, "overlayOverride"));
        ENTITIES = Map.<Class<?>, List<VarHandle>>of(ObsidilithBoneLight.class,
                List.of(field(ObsidilithBoneLight.class, "entity")),
                ObsidilithArmorRenderer.class,
                List.of(field(ObsidilithArmorRenderer.class, "obsidilithEntity"),
                        field(ObsidilithArmorRenderer.class, "geoModelProvider")),
                VoidBlossomBoneLight.class, List.of(field(VoidBlossomBoneLight.class, "entity")),
                NoRedOnDeathOverlay.class, List.of(field(NoRedOnDeathOverlay.class, "entity")), GauntletOverlay.class,
                List.of(field(GauntletOverlay.class, "entity")), SporeBallOverlay.class,
                List.of(field(SporeBallOverlay.class, "entity")), GauntletEnergyRenderer.class,
                List.of(field(GauntletEnergyRenderer.class, "gauntletEntity"),
                        field(GauntletEnergyRenderer.class, "geoModelProvider")));
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearEntities);
    }

    private static VarHandle field(Class<?> clazz, String name) {
        try {
            return ReflectionHelper.getFieldFromClass(clazz, name, clazz.getDeclaredField(name).getType(), false);
        } catch (NoSuchFieldException e) {
            throw new RuntimeException(e);
        }
    }

    private void clearEntities(UpdateableLevel.RenderEnginesUpdated event) {
        var renderers = (Map<?, ?>) RENDERERS.get(Minecraft.getInstance().getEntityRenderDispatcher());
        for (var renderer : renderers.values()) {
            if (!(renderer instanceof SimpleLivingGeoRenderer<?>))
                continue;
            for (var partField : PARTS) {
                var part = (Object) partField.get(renderer);
                if (part != null)
                    ENTITIES.getOrDefault(part.getClass(), List.of())
                            .forEach(entity -> entity.set(part, (Object) null));
            }
        }
    }
}
