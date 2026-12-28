package dev.uncandango.alltheleaks.leaks.client.mods.minecraft;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import net.minecraft.client.Minecraft;
//? if <=1.20.1 {
/*import net.minecraftforge.common.MinecraftForge;
*///?} else {
import net.neoforged.neoforge.common.NeoForge;
//?}

//? if <=1.21.1 {
/*@Issue(modId = "minecraft", versionRange = "[1.20.1,)", mixins = { "main.MinecraftMixin",
        "main.ATLItemStackMixin" }, description = "Clears entities on crosshair/hitresult and from `ItemStack#entityRepresentation` on level update. On 1.20.1 it also prevents putting entities on the constant `ItemStack.EMPTY`")
*///?} else {
@Issue(modId = "minecraft", versionRange = "26.1.2", mixins = { "main.MinecraftMixin" }, description = "Clears entities on crosshair/hitresult on level update")
//?}
public class UntrackedIssue001 {
    public UntrackedIssue001() {
        //? if <=1.20.1 {
        /*var gameBus = MinecraftForge.EVENT_BUS;
        *///?} else {
        var gameBus = NeoForge.EVENT_BUS;
        //?}
        gameBus.addListener(this::clearEntities);
    }

    private void clearEntities(UpdateableLevel.RenderEnginesUpdated event) {
        Minecraft.getInstance().crosshairPickEntity = null;
        Minecraft.getInstance().hitResult = null;
    }
}
