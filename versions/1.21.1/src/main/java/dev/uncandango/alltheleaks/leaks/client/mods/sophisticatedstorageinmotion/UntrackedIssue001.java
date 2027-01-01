package dev.uncandango.alltheleaks.leaks.client.mods.sophisticatedstorageinmotion;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;

@Issue(modId = "sophisticatedstorageinmotion", versionRange = "[0.10,)", mixins = "main.MovingStorageItemRendererMixin", suspects = {
        "net.p3pp3rf1y.sophisticatedstorageinmotion.client.StorageBoatItemRenderer#STORAGE_BOAT_ITEM_RENDERER",
        "net.p3pp3rf1y.sophisticatedstorageinmotion.client.StorageMinecartItemRenderer#STORAGE_MINECART_ITEM_RENDERER",
        "net.p3pp3rf1y.sophisticatedstorageinmotion.client.MovingStorageItemRenderer#movingStorage" }, description = "Clears `MovingStorageItemRenderer#movingStorage` on client level update")
public class UntrackedIssue001 {
    static {
        // runtime integrity check
        ReflectionHelper.getClass("net.p3pp3rf1y.sophisticatedstorageinmotion.client.MovingStorageItemRenderer");
    }
}
