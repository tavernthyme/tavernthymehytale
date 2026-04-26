package com.github.tavernthyme.objectives;

import com.hypixel.hytale.builtin.adventure.objectives.Objective;
import com.hypixel.hytale.builtin.adventure.objectives.completion.ObjectiveCompletion;
import com.hypixel.hytale.component.ComponentAccessor;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.protocol.SoundCategory;
import com.hypixel.hytale.server.core.asset.type.soundevent.config.SoundEvent;
import com.hypixel.hytale.server.core.modules.entity.EntityModule;
import com.hypixel.hytale.server.core.modules.entity.component.TransformComponent;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.SoundUtil;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import javax.annotation.Nonnull;

public class PlaySoundCompletion extends ObjectiveCompletion {
    public PlaySoundCompletion(@Nonnull PlaySoundCompletionAsset asset) {
        super(asset);
    }

    @Nonnull
    public PlaySoundCompletionAsset getAsset() {
        return (PlaySoundCompletionAsset) super.getAsset();
    }

    @Override
    public void handle(@Nonnull Objective objective, @Nonnull ComponentAccessor<EntityStore> accessor) {
        String soundId = this.getAsset().getSoundId();
        World world = Universe.get().getWorld(objective.getWorldUUID());
        if (world != null) {
            world.getPlayerRefs().forEach((ref) -> {
                Ref<EntityStore> playerRef = ref.getReference();
                if (playerRef != null) {
                    int index = SoundEvent.getAssetMap().getIndex(soundId);
                    EntityStore str = world.getEntityStore();
                    world.execute(() -> {
                        TransformComponent transform = str.getStore().getComponent(playerRef, EntityModule.get().getTransformComponentType());
                        SoundUtil.playSoundEvent3dToPlayer(playerRef, index, SoundCategory.UI, transform.getPosition(), str.getStore());
                    });
                }

            });

        }

    }
}
