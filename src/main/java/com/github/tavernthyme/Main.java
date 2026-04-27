package com.github.tavernthyme;

import com.github.tavernthyme.commands.StopPatronNPCSpawnCommand;
import com.github.tavernthyme.events.OnBreakBlockEvent;
import com.github.tavernthyme.events.PlaceBlock;
import com.github.tavernthyme.interactions.DespawnAllNPCsWithRoleName;
import com.github.tavernthyme.interactions.PlacementCountConditionForBlockList;
import com.github.tavernthyme.objectives.*;
import com.github.tavernthyme.ticking.PatronSpawnSystem;
import com.github.tavernthyme.ui.DialogAsset;
import com.github.tavernthyme.utils.BuilderActionOpenMerchantDialog;
import com.hypixel.hytale.assetstore.AssetRegistry;
import com.hypixel.hytale.assetstore.map.DefaultAssetMap;
import com.hypixel.hytale.builtin.adventure.objectives.ObjectivePlugin;
import com.hypixel.hytale.builtin.adventure.objectives.config.objectivesetup.SetupObjectiveLine;
import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.server.core.asset.HytaleAssetStore;
import com.hypixel.hytale.server.core.event.events.player.PlayerReadyEvent;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.Interaction;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.github.tavernthyme.events.PackLoadedEvent;
import com.github.tavernthyme.interactions.RefillContainerNonFluidInteraction;
import com.github.tavernthyme.commands.PatronNPCSpawnCommand;
import com.hypixel.hytale.server.npc.NPCPlugin;

import javax.annotation.Nonnull;
import java.util.concurrent.Executors;

public class Main extends JavaPlugin {

    public Main(@Nonnull JavaPluginInit init) {
        super(init);
    }
    public static final HytaleLogger LOGGER = HytaleLogger.forEnclosingClass();

    @Override
    protected void setup() {
        this.getEventRegistry().registerGlobal(PlayerReadyEvent.class, PackLoadedEvent::onPlayerReady);
        this.getEntityStoreRegistry().registerSystem(new OnBreakBlockEvent());
        this.getCommandRegistry().registerCommand(new PatronNPCSpawnCommand());
        this.getCommandRegistry().registerCommand(new StopPatronNPCSpawnCommand());

        new SetupObjectiveLine();

        new PatronSpawnSystem(Executors.newSingleThreadScheduledExecutor());

        Interaction.CODEC.register(
                "RefillContainerNonFluid",
                RefillContainerNonFluidInteraction.class,
                RefillContainerNonFluidInteraction.CODEC
        );

        Interaction.CODEC.register(
                "PlacementCountConditionForBlockList",
                PlacementCountConditionForBlockList.class,
                PlacementCountConditionForBlockList.CODEC
        );

        Interaction.CODEC.register(
                "DespawnAllNPCsWithRoleName",
                DespawnAllNPCsWithRoleName.class,
                DespawnAllNPCsWithRoleName.CODEC
        );

        NPCPlugin.get().registerCoreComponentType("OpenTutorial", BuilderActionOpenMerchantDialog::new);
        this.getEntityStoreRegistry().registerSystem(new PlaceBlock());
        ObjectivePlugin.get().registerTask(
                "PlaceBlock",
                PlaceBlockObjectiveTaskAsset.class,
                PlaceBlockObjectiveTaskAsset.CODEC,
                PlaceBlockObjectiveTask.class,
                PlaceBlockObjectiveTask.CODEC,
                PlaceBlockObjectiveTask::new
        );

        // Custom objective completions used in Objective asset files
        ObjectivePlugin.get().registerCompletion(
                "ShowDialog",
                ShowDialogObjectiveCompletionAsset.class,
                ShowDialogObjectiveCompletionAsset.CODEC,
                ShowDialogObjectiveCompletion::new
        );
        ObjectivePlugin.get().registerCompletion(
                "PlaySound",
                PlaySoundCompletionAsset.class,
                PlaySoundCompletionAsset.CODEC,
                PlaySoundCompletion::new
        );

        AssetRegistry.register(HytaleAssetStore.builder(DialogAsset.class, new DefaultAssetMap<>())
                .setPath("Dialog")
                .setCodec(DialogAsset.CODEC)
                .setKeyFunction(DialogAsset::getId)
                .build()
        );
    }
}