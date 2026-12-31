package dev.uncandango.alltheleaks.leaks.client.mods.questlog;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.common.MinecraftForge;
import org.infernalstudios.questlog.QuestlogClient;
import org.infernalstudios.questlog.core.QuestManager;

import java.lang.invoke.VarHandle;

@Issue(modId = "questlog", versionRange = "[2.0.0,)", description = "Updates `QuestManager#player` of `QuestlogClient#QUEST_MANAGER_INSTANCE` on client clone. The mod only does it when something asks for the quests again", suspects = "org.infernalstudios.questlog.QuestlogClientEvents#mostRecentNotificationQuest")
public class UntrackedIssue001 {
    public static final VarHandle QUEST_MANAGER;

    static {
        QUEST_MANAGER = ReflectionHelper.getFieldFromClass(QuestlogClient.class, "QUEST_MANAGER_INSTANCE",
                QuestManager.class, true);
        // runtime integrity check
        ReflectionHelper.getFieldFromClass(QuestManager.class, "player", Player.class, false);
    }

    public UntrackedIssue001() {
        MinecraftForge.EVENT_BUS.addListener(this::updatePlayer);
    }

    // The last notification has the same manager
    private void updatePlayer(ClientPlayerNetworkEvent.Clone event) {
        var manager = (QuestManager) QUEST_MANAGER.get();
        if (manager != null)
            manager.player = event.getNewPlayer();
    }
}
