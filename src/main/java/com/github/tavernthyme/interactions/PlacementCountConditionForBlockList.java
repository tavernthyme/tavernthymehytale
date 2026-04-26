package com.github.tavernthyme.interactions;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.codec.codecs.array.ArrayCodec;
import com.hypixel.hytale.protocol.InteractionState;
import com.hypixel.hytale.protocol.InteractionType;
import com.hypixel.hytale.protocol.WaitForDataFrom;
import com.hypixel.hytale.server.core.entity.InteractionContext;
import com.hypixel.hytale.server.core.modules.interaction.blocktrack.BlockCounter;
import com.hypixel.hytale.server.core.modules.interaction.interaction.CooldownHandler;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.SimpleInstantInteraction;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import org.checkerframework.checker.nullness.compatqual.NonNullDecl;

public class PlacementCountConditionForBlockList extends SimpleInstantInteraction {
    private String[] blockIds;
    private int value = 0;
    private boolean lessThan = true;

    public static final BuilderCodec<PlacementCountConditionForBlockList> CODEC = BuilderCodec.builder(PlacementCountConditionForBlockList.class, PlacementCountConditionForBlockList::new, SimpleInstantInteraction.CODEC)
            .<String[]>appendInherited(
                    new KeyedCodec<>("BlockIds", new ArrayCodec<>(Codec.STRING, String[]::new), true),
                    (interaction, value) -> interaction.blockIds = value,
                    interaction -> interaction.blockIds,
                    (interaction, parent) -> interaction.blockIds = parent.blockIds)
            .add()
            .append(
                    new KeyedCodec<>("Index", Codec.INTEGER),
                    (o, s) -> o.value = s,
                    o -> o.value
            ).add()
            .append(
                    new KeyedCodec<>("LessThan", Codec.BOOLEAN),
                    (o, v) -> o.lessThan = v,
                    o -> o.lessThan
            ).add()
            .build();

    @Override
    protected void firstRun(@NonNullDecl InteractionType interactionType, @NonNullDecl InteractionContext context, @NonNullDecl CooldownHandler cooldownHandler) {
        BlockCounter counter = (BlockCounter)((EntityStore)context.getCommandBuffer().getExternalData()).getWorld().getChunkStore().getStore().getResource(BlockCounter.getResourceType());
        int blockCount = 0;

        for ( String block : this.blockIds ){
            blockCount += counter.getBlockPlacementCount(block);
        }

        if (this.lessThan) {
            if (blockCount < this.value) {
                context.getState().state = InteractionState.Finished;
            } else {
                context.getState().state = InteractionState.Failed;
            }
        } else if (blockCount > this.value) {
            context.getState().state = InteractionState.Finished;
        } else {
            context.getState().state = InteractionState.Failed;
        }
    }

    @NonNullDecl
    public WaitForDataFrom getWaitForDataFrom() {
        return WaitForDataFrom.Server;
    }
}
