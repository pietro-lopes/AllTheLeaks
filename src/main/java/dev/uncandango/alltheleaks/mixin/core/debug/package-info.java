//? if <=1.21.1 {
/*@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@FieldsAreNonnullByDefault
*///?} else {
@NullMarked
//?}
package dev.uncandango.alltheleaks.mixin.core.debug;

//? if <=1.21.1 {
/*import javax.annotation.ParametersAreNonnullByDefault;
import net.minecraft.FieldsAreNonnullByDefault;
import net.minecraft.MethodsReturnNonnullByDefault;
*///?} else {
import org.jspecify.annotations.NullMarked;
//?}
