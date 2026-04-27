package com.github.tavernthyme.interactions;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.component.*;
import com.hypixel.hytale.component.metric.ArchetypeChunkData;
import com.hypixel.hytale.protocol.InteractionState;
import com.hypixel.hytale.protocol.InteractionType;
import com.hypixel.hytale.server.core.entity.InteractionContext;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.modules.interaction.interaction.CooldownHandler;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.SimpleInstantInteraction;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.npc.NPCPlugin;
import com.hypixel.hytale.server.npc.entities.NPCEntity;
import org.checkerframework.checker.nullness.compatqual.NonNullDecl;

import java.util.Objects;

public class DespawnAllNPCsWithRoleName extends SimpleInstantInteraction {
    private String npcRoleName;

    public static final BuilderCodec<DespawnAllNPCsWithRoleName> CODEC = BuilderCodec.builder(DespawnAllNPCsWithRoleName.class, DespawnAllNPCsWithRoleName::new, SimpleInstantInteraction.CODEC)
            .append(
                    new KeyedCodec<>("NPC Role Name", Codec.STRING),
                    (o, s) -> o.npcRoleName = s,
                    o -> o.npcRoleName
            ).add()
            .build();

    @Override
    protected void firstRun(@NonNullDecl InteractionType interactionType, @NonNullDecl InteractionContext interactionContext, @NonNullDecl CooldownHandler cooldownHandler) {
        NPCPlugin npcModule = NPCPlugin.get();
        int roleIndex = npcModule.getIndex( this.npcRoleName );

        CommandBuffer<EntityStore> commandBuffer = interactionContext.getCommandBuffer();
        if ( commandBuffer == null ){
            return;
        }

        World world = commandBuffer.getExternalData().getWorld();
        var store = world.getChunkStore().getStore();
        Store<EntityStore> entityStore = store.getExternalData().getWorld().getEntityStore().getStore();

        interactionContext.getState().state = InteractionState.Failed;

        world.execute(() -> {
            entityStore.forEachChunk((ArchetypeChunk<EntityStore> chunk, CommandBuffer<EntityStore> buffer) -> {
                int size = chunk.size();
                for (int i = 0; i < size; i++) {
                    try {
                        Ref<EntityStore> entityRef = chunk.getReferenceTo(i);
                        NPCEntity entity = entityStore.getComponent(entityRef, Objects.requireNonNull(NPCEntity.getComponentType()));
                        if ( entity != null ){
                            if (Objects.equals(entity.getRoleName(), this.npcRoleName)){
                                commandBuffer.removeEntity(entityRef, RemoveReason.REMOVE);
                                interactionContext.getState().state = InteractionState.Finished;
                            }
                        }
                    } catch (Exception e) {
                        // Entity may have been despawned, skip it
                    }
                }
            });
        });
    }
}
