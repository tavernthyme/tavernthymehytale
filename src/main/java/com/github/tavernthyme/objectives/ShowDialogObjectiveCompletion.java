package com.github.tavernthyme.objectives;

import com.hypixel.hytale.builtin.adventure.objectives.Objective;
import com.hypixel.hytale.builtin.adventure.objectives.completion.ObjectiveCompletion;
import com.hypixel.hytale.component.ComponentAccessor;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.github.tavernthyme.ui.BaseDialogPage;

import javax.annotation.Nonnull;

public class ShowDialogObjectiveCompletion extends ObjectiveCompletion {
    public ShowDialogObjectiveCompletion(@Nonnull ShowDialogObjectiveCompletionAsset asset) {
        super(asset);
    }

    @Nonnull
    public ShowDialogObjectiveCompletionAsset getAsset() {
        return (ShowDialogObjectiveCompletionAsset) super.getAsset();
    }

    @Override
    public void handle(@Nonnull Objective objective, @Nonnull ComponentAccessor<EntityStore> accessor) {
        String dialogId = this.getAsset().getDialogId();
        World world = Universe.get().getWorld(objective.getWorldUUID());
        Store<EntityStore> store = world.getEntityStore().getStore();
        objective.forEachParticipant((ref) -> {
            Player playerComponent = accessor.getComponent(ref, Player.getComponentType());
            PlayerRef playerRef = accessor.getComponent(ref, PlayerRef.getComponentType());
            playerComponent.getPageManager().openCustomPage(ref, store, new BaseDialogPage(playerRef, dialogId));
        });
    }
}
