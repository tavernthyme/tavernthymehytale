package dev.hytalemodding;

import com.hypixel.hytale.assetstore.AssetRegistry;
import com.hypixel.hytale.assetstore.map.DefaultAssetMap;
import com.hypixel.hytale.builtin.adventure.objectives.ObjectivePlugin;
import com.hypixel.hytale.server.core.asset.HytaleAssetStore;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.hypixel.hytale.server.npc.NPCPlugin;
import dev.hytalemodding.events.PlaceBlock;
import dev.hytalemodding.objectives.*;
import dev.hytalemodding.utils.BuilderActionOpenMerchantDialog;
import dev.hytalemodding.ui.DialogAsset;

import javax.annotation.Nonnull;

public class TavernThymePlugin extends JavaPlugin {
    public TavernThymePlugin(@Nonnull JavaPluginInit init) {
        super(init);
    }

    @Override
    protected void setup() {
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
