package dev.uncandango.alltheleaks.leaks.client.mods.palladium;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.threetag.palladium.client.dynamictexture.transformer.TransformedTexture;
import net.threetag.palladium.util.context.DataContext;

import java.util.function.Function;

@Issue(modId = "palladium", versionRange = "[4.5.11,)", mixins = { "main.TransformedTextureMixin",
        "main.accessor.TextureManagerAccessor" }, description = "Clears `TransformedTexture#context` and `TransformedTexture#stringConverter` once the texture is loaded, they keep the entity it was made for")
public class UntrackedIssue001 {
    static {
        // runtime integrity check
        ReflectionHelper.getFieldFromClass(TransformedTexture.class, "context", DataContext.class, false);
        ReflectionHelper.getFieldFromClass(TransformedTexture.class, "stringConverter", Function.class, false);
    }
}
