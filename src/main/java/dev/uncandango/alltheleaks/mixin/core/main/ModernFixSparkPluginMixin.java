package dev.uncandango.alltheleaks.mixin.core.main;

import me.lucko.spark.common.SparkPlugin;
import me.lucko.spark.common.sampler.source.ClassSourceLookup;
//? if <=1.20.1 {
/*import me.lucko.spark.forge.ForgeClassSourceLookup;
*///?} else {
import me.lucko.spark.neoforge.NeoForgeClassSourceLookup;
//?}
import org.spongepowered.asm.mixin.Mixin;

@Mixin(targets = "org.embeddedt.modernfix.spark.SparkLaunchProfiler$ModernFixSparkPlugin")
public abstract class ModernFixSparkPluginMixin implements SparkPlugin {
	@Override
	public ClassSourceLookup createClassSourceLookup() {
		//? if <=1.20.1 {
		/*return new ForgeClassSourceLookup();
		*///?} else {
		return new NeoForgeClassSourceLookup();
		//?}
	}
}
