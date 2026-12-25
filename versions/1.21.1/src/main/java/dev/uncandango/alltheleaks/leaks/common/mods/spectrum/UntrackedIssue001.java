package dev.uncandango.alltheleaks.leaks.common.mods.spectrum;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "spectrum", versionRange = "[1.13.1-1.21.1-neo,)", mixins = "main.SpectrumExplosionMixin", description = "Clears `ExplosionWithStack#spectrum$explosion` after the explosion hit the block")
public class UntrackedIssue001 {
}
