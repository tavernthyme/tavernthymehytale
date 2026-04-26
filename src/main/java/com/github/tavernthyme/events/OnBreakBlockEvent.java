package com.github.tavernthyme.events;

import com.github.tavernthyme.ticking.PatronSpawnSystem;
import com.hypixel.hytale.component.ArchetypeChunk;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.component.system.EntityEventSystem;
import com.hypixel.hytale.math.vector.Vector3i;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.BlockType;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.event.events.ecs.BreakBlockEvent;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import org.checkerframework.checker.nullness.compatqual.NonNullDecl;
import org.checkerframework.checker.nullness.compatqual.NullableDecl;

import java.util.Objects;

public class OnBreakBlockEvent extends EntityEventSystem<EntityStore, BreakBlockEvent> {
    public OnBreakBlockEvent() {
        super(BreakBlockEvent.class);
    }

    @Override
    public void handle(int i, @NonNullDecl ArchetypeChunk<EntityStore> archetypeChunk, @NonNullDecl Store<EntityStore> store, @NonNullDecl CommandBuffer<EntityStore> commandBuffer, @NonNullDecl BreakBlockEvent breakBlockEvent) {
        BlockType targetBlockType = breakBlockEvent.getBlockType();
        String blockString = targetBlockType.getId();

        if (Objects.equals(blockString, "*Tavern_Thyme_Sign_Tier1_State_Definitions_On") || Objects.equals(blockString, "*Tavern_Thyme_Sign_Tier2_State_Definitions_On") || Objects.equals(blockString, "*Tavern_Thyme_Sign_Tier3_State_Definitions_On")){
            Ref<EntityStore> ref = archetypeChunk.getReferenceTo(i);
            Player player = store.getComponent(ref, Player.getComponentType());
            assert player != null;
            player.sendMessage(Message.translation("tavernthyme.interaction.tavern_sign.closingtime"));
            PatronSpawnSystem.stopSpawning();
        }
    }

    @NullableDecl
    @Override
    public Query<EntityStore> getQuery() {
        return Player.getComponentType();
    }
}
