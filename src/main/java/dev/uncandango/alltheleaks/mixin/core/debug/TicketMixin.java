package dev.uncandango.alltheleaks.mixin.core.debug;

import dev.uncandango.alltheleaks.mixin.TicketExtension;
import net.minecraft.server.level.Ticket;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Ticket.class)
public abstract class TicketMixin implements TicketExtension {
}
