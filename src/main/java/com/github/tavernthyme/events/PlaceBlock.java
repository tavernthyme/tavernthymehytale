package com.github.tavernthyme.events;

import com.hypixel.hytale.builtin.adventure.objectives.Objective;
import com.hypixel.hytale.builtin.adventure.objectives.ObjectiveDataStore;
import com.hypixel.hytale.builtin.adventure.objectives.ObjectivePlugin;
import com.hypixel.hytale.builtin.adventure.objectives.task.ObjectiveTask;
import com.hypixel.hytale.component.ArchetypeChunk;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.component.system.EntityEventSystem;
import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.server.core.event.events.ecs.PlaceBlockEvent;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.github.tavernthyme.objectives.PlaceBlockObjectiveTask;
import com.github.tavernthyme.objectives.PlaceBlockObjectiveTaskAsset;
import org.checkerframework.checker.nullness.compatqual.NonNullDecl;

import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.UUID;


public class PlaceBlock extends EntityEventSystem<EntityStore, PlaceBlockEvent> {
    private HytaleLogger logger = HytaleLogger.forEnclosingClass();

    public PlaceBlock() {
        super(PlaceBlockEvent.class);
    }

    @Override
    public void handle(
            int index,
            @NonNullDecl ArchetypeChunk<EntityStore> archetypeChunk,
            @NonNullDecl Store<EntityStore> store,
            @NonNullDecl CommandBuffer<EntityStore> commandBuffer,
            @NonNullDecl PlaceBlockEvent placeBlockEvent
    ) {
        PlayerRef playerRef = archetypeChunk.getComponent(index, PlayerRef.getComponentType());
        if (playerRef != null) {
            UUID playerUuid = playerRef.getUuid();
            ItemStack itemStack = placeBlockEvent.getItemInHand();
            ObjectiveDataStore objectiveDataStore = ObjectivePlugin.get().getObjectiveDataStore();
            if (objectiveDataStore != null) {
                Collection<Objective> objectives = objectiveDataStore.getObjectiveCollection();

                for (Objective objective : objectives) {
                    if (objective.getObjectiveId().contains("Objective_TavernThyme_Tutorial")) {
                        if (objective.getActivePlayerUUIDs().contains(playerUuid)) {
                            for (ObjectiveTask task : objective.getCurrentTasks()) {
                                if (task instanceof PlaceBlockObjectiveTask placeBlockObjectiveTask) {
                                    if (placeBlockObjectiveTask.getAsset().getBlockTagOrItemIdField().getItemId().equals(itemStack.getItemId())) {
                                        placeBlockObjectiveTask.increaseTaskCompletion(store, playerRef.getReference(), 1, objective);
                                    }
                                }
                            }
                        }
                    }

                }
            }
        }
    }

    @Override
    public Query<EntityStore> getQuery() {
        return PlayerRef.getComponentType();
    }
}
