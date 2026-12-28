//? if >1.20.1 {
package dev.uncandango.alltheleaks.mixin.core.debug;

//? if <=1.21.1 {
/*import net.minecraft.resources.ResourceLocation;
*///?} else {
import net.minecraft.resources.Identifier;
//?}
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(targets = "net.neoforged.neoforge.common.world.chunk.ForcedChunkManager$TicketOwner")
public class TicketOwnerMixin<T extends Comparable<? super T>> {
    @Shadow
    @Final
    private T owner;

    @Shadow
    @Final
    //? if <=1.21.1 {
    /*private ResourceLocation id;
    *///?} else {
    private Identifier id;
    //?}

    @Override
    public String toString() {
        return "TicketOwner[id=" + this.id + ", owner=" + this.owner + "]";
    }
}
//?}
