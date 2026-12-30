package dev.uncandango.alltheleaks.leaks.client.mods.ldlib;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "ldlib", versionRange = "[1.0.26.b,)", mixins = "main.RendererBakedModelMixin", description = "Removes `RendererBakedModel#CURRENT_MODEL_DATA` and `RendererBakedModel#CURRENT_RENDER_TYPE` also after rebaking the quads")
public class UntrackedIssue002 {
}
