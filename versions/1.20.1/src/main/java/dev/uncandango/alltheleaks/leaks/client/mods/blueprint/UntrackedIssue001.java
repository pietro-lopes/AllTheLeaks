package dev.uncandango.alltheleaks.leaks.client.mods.blueprint;

import com.teamabnormals.blueprint.core.endimator.entity.EndimatorEntityModel;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.world.entity.Entity;

@Issue(modId = "blueprint", versionRange = "[7.0.0,)", mixins = "main.EndimatorEntityModelMixin", description = "Clears the last rendered entity of `EndimatorEntityModel#entity` on client level update")
public class UntrackedIssue001 {
    static {
        // runtime integrity check
        ReflectionHelper.getFieldFromClass(EndimatorEntityModel.class, "entity", Entity.class, false);
    }
}
