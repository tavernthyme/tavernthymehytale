package com.github.tavernthyme.objectives;

import com.hypixel.hytale.builtin.adventure.objectives.config.task.BlockTagOrItemIdField;
import com.hypixel.hytale.builtin.adventure.objectives.config.task.CountObjectiveTaskAsset;
import com.hypixel.hytale.builtin.adventure.objectives.config.task.ObjectiveTaskAsset;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;

import javax.annotation.Nonnull;

public class PlaceBlockObjectiveTaskAsset extends CountObjectiveTaskAsset {
    @Nonnull
    public static final BuilderCodec<PlaceBlockObjectiveTaskAsset> CODEC = BuilderCodec.builder(PlaceBlockObjectiveTaskAsset.class, PlaceBlockObjectiveTaskAsset::new)
            .append(
                    new KeyedCodec<>("BlockTagOrItemId", BlockTagOrItemIdField.CODEC),
                    (asset, blockTagOrItemIdField) -> asset.blockTagOrItemIdField = blockTagOrItemIdField,
                    asset -> asset.blockTagOrItemIdField
            ).add()
            .build();

    protected BlockTagOrItemIdField blockTagOrItemIdField;

    public BlockTagOrItemIdField getBlockTagOrItemIdField() {
        return this.blockTagOrItemIdField;
    }

    @Override
    protected boolean matchesAsset0(ObjectiveTaskAsset task) {
        return task instanceof PlaceBlockObjectiveTaskAsset && ((PlaceBlockObjectiveTaskAsset) task).blockTagOrItemIdField.equals(this.blockTagOrItemIdField);
    }

    @Nonnull
    @Override
    public ObjectiveTaskAsset.TaskScope getTaskScope() {
        return TaskScope.PLAYER_AND_MARKER;
    }
}
