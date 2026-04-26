package com.github.tavernthyme.objectives;

import com.hypixel.hytale.builtin.adventure.objectives.Objective;
import com.hypixel.hytale.builtin.adventure.objectives.task.CountObjectiveTask;
import com.hypixel.hytale.builtin.adventure.objectives.transaction.RegistrationTransactionRecord;
import com.hypixel.hytale.builtin.adventure.objectives.transaction.TransactionRecord;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import javax.annotation.Nonnull;

public class PlaceBlockObjectiveTask extends CountObjectiveTask {
    HytaleLogger logger = HytaleLogger.forEnclosingClass();
    public static final BuilderCodec<PlaceBlockObjectiveTask> CODEC = BuilderCodec.builder(
                    PlaceBlockObjectiveTask.class, PlaceBlockObjectiveTask::new, CountObjectiveTask.CODEC
            )
            .build();

    protected PlaceBlockObjectiveTask() {}

    public PlaceBlockObjectiveTask(@Nonnull PlaceBlockObjectiveTaskAsset asset, int taskSetIndex, int taskIndex) {
        super(asset, taskSetIndex, taskIndex);
    }

    @Nonnull
    public PlaceBlockObjectiveTaskAsset getAsset() {
        return (PlaceBlockObjectiveTaskAsset) super.getAsset();
    }

    @Nonnull
    @Override
    protected TransactionRecord[] setup0(@Nonnull Objective objective, @Nonnull World world, @Nonnull Store<EntityStore> store) {
        return RegistrationTransactionRecord.wrap(this.eventRegistry);
    }
}
