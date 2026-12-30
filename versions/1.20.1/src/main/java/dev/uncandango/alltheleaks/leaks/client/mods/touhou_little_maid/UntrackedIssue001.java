package dev.uncandango.alltheleaks.leaks.client.mods.touhou_little_maid;

import com.github.tartaricacid.touhoulittlemaid.util.EntityCacheUtil;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import net.minecraftforge.common.MinecraftForge;

@Issue(modId = "touhou_little_maid", versionRange = "[1.5.3-forge,)", description = "Clears `EntityCacheUtil#ENTITY_CACHE`, `EntityCacheUtil#STATUE_CACHE` and `EntityCacheUtil#GARAGE_KIT_CACHE` on client level update")
public class UntrackedIssue001 {
    public UntrackedIssue001() {
        var gameBus = MinecraftForge.EVENT_BUS;
        gameBus.addListener(this::onRenderEngineUpdate);
    }

    static {
        var dummy = EntityCacheUtil.ENTITY_CACHE;
        var dummy2 = EntityCacheUtil.STATUE_CACHE;
        var dummy3 = EntityCacheUtil.GARAGE_KIT_CACHE;
    }

    // What expired stays in a cache until it is used again
    private void onRenderEngineUpdate(UpdateableLevel.RenderEnginesUpdated event) {
        EntityCacheUtil.ENTITY_CACHE.invalidateAll();
        EntityCacheUtil.STATUE_CACHE.invalidateAll();
        EntityCacheUtil.GARAGE_KIT_CACHE.invalidateAll();
    }
}
