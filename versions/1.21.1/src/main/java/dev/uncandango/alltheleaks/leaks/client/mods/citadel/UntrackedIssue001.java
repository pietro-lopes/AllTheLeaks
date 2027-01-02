package dev.uncandango.alltheleaks.leaks.client.mods.citadel;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "citadel", versionRange = "[2.7.0,)", mixins = "main.CitadelModelAnimatorMixin", description = "Clears `ModelAnimator#entity` when the client level changes", suspects = {
        "com.github.alexmodguy.alexscaves.client.model.BrainiacModel#animator",
        "com.github.alexmodguy.alexscaves.client.model.CandicornModel#animator",
        "com.github.alexmodguy.alexscaves.client.model.CaniacModel#animator",
        "com.github.alexmodguy.alexscaves.client.model.CorrodentModel#animator",
        "com.github.alexmodguy.alexscaves.client.model.DeepOneKnightModel#animator",
        "com.github.alexmodguy.alexscaves.client.model.DeepOneMageModel#animator",
        "com.github.alexmodguy.alexscaves.client.model.DeepOneModel#animator",
        "com.github.alexmodguy.alexscaves.client.model.ForsakenModel#animator",
        "com.github.alexmodguy.alexscaves.client.model.GammaroachModel#animator",
        "com.github.alexmodguy.alexscaves.client.model.GingerbreadManModel#animator",
        "com.github.alexmodguy.alexscaves.client.model.GrottoceratopsModel#animator",
        "com.github.alexmodguy.alexscaves.client.model.GummyBearModel#animator",
        "com.github.alexmodguy.alexscaves.client.model.HullbreakerModel#animator",
        "com.github.alexmodguy.alexscaves.client.model.LicowitchModel#animator",
        "com.github.alexmodguy.alexscaves.client.model.RelicheirusModel#animator",
        "com.github.alexmodguy.alexscaves.client.model.SauropodBaseModel#animator",
        "com.github.alexmodguy.alexscaves.client.model.TremorsaurusModel#animator",
        "com.github.alexmodguy.alexscaves.client.model.TremorzillaModel#animator",
        "com.github.alexmodguy.alexscaves.client.model.UnderzealotModel#animator",
        "com.github.alexmodguy.alexscaves.client.model.VallumraptorModel#animator",
        "com.github.alexmodguy.alexscaves.client.model.VesperModel#animator",
        "com.github.alexmodguy.alexscaves.client.model.WatcherModel#animator" })
public class UntrackedIssue001 {
}
