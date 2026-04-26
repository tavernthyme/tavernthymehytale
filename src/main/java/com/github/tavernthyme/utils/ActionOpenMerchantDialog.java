package com.github.tavernthyme.utils;

import com.github.tavernthyme.Main;
import com.hypixel.hytale.assetstore.map.DefaultAssetMap;
import com.hypixel.hytale.builtin.adventure.objectives.ObjectivePlugin;
import com.hypixel.hytale.builtin.adventure.objectives.components.ObjectiveHistoryComponent;
import com.hypixel.hytale.builtin.adventure.objectives.config.ObjectiveLineAsset;
import com.hypixel.hytale.builtin.adventure.objectives.historydata.ObjectiveHistoryData;
import com.hypixel.hytale.builtin.adventure.objectives.historydata.ObjectiveLineHistoryData;
import com.hypixel.hytale.builtin.adventure.shop.barter.BarterPage;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.npc.corecomponents.ActionBase;
import com.hypixel.hytale.server.npc.role.Role;
import com.hypixel.hytale.server.npc.sensorinfo.InfoProvider;
import com.github.tavernthyme.ui.BaseDialogPage;
import org.checkerframework.checker.nullness.compatqual.NonNullDecl;

import javax.annotation.Nonnull;
import java.util.Map;

public class ActionOpenMerchantDialog extends ActionBase {
    public ActionOpenMerchantDialog(@NonNullDecl BuilderActionOpenMerchantDialog builder) {
        super(builder);
    }

    @Override
    public boolean canExecute(@Nonnull Ref<EntityStore> ref, @Nonnull Role role, InfoProvider sensorInfo, double dt, @Nonnull Store<EntityStore> store) {
        return super.canExecute(ref, role, sensorInfo, dt, store) && role.getStateSupport().getInteractionIterationTarget() != null;
    }

    @Override
    public boolean execute(@Nonnull Ref<EntityStore> ref, @Nonnull Role role, InfoProvider sensorInfo, double dt, @Nonnull Store<EntityStore> store) {
        super.execute(ref, role, sensorInfo, dt, store);
        Ref<EntityStore> playerReference = role.getStateSupport().getInteractionIterationTarget();
        if (playerReference == null) {
            return false;
        }

        PlayerRef playerRefComponent = store.getComponent(playerReference, PlayerRef.getComponentType());
        if (playerRefComponent == null) {
            return false;
        }

        Player playerComponent = store.getComponent(playerReference, Player.getComponentType());
        if (playerComponent == null) {
            return false;
        }

        ObjectiveHistoryComponent objectiveHistoryComponent = store.getComponent(playerReference, ObjectivePlugin.get().getObjectiveHistoryComponentType());
        if (objectiveHistoryComponent != null) {


            //this only works if the quest line is done...
            ObjectiveLineHistoryData questLine = objectiveHistoryComponent.getObjectiveLineHistoryMap().get("ObjectiveLine_TavernThyme_Tutorial");
            if ( questLine != null ){
                ObjectiveHistoryData[] history = questLine.getObjectiveHistoryDataArray();

                int totalCompletions = 0;
                for ( ObjectiveHistoryData data : history ){
                    if ( data.getTimesCompleted() > 0 ){
                        totalCompletions++;
                    }
                }

                // We did all quests in the quest line, let's open the shop!
                if ( totalCompletions >= history.length ){
                    playerComponent.getPageManager().openCustomPage(ref, store, new BarterPage(playerRefComponent, "Tavern_Merchant"));
                    return true;
                }

            } else {
                String assetIdToShow = getAssetIdToShow(objectiveHistoryComponent, playerComponent);
                playerComponent.getPageManager().openCustomPage(ref, store, new BaseDialogPage(playerRefComponent, assetIdToShow));
                return true;
            }
        }
        return false;
    }

    @NonNullDecl
    private static String getAssetIdToShow(ObjectiveHistoryComponent objectiveHistoryComponent, Player player) {

        Map<String, ObjectiveHistoryData> historyMap = objectiveHistoryComponent.getObjectiveHistoryMap();
        DefaultAssetMap<String, ObjectiveLineAsset> objectLineAssetMap = ObjectiveLineAsset.getAssetMap();

        int iteratedThrough = 0;
        boolean foundCurrentQuest = false;
        ObjectiveLineAsset questLineAsset = objectLineAssetMap.getAsset("ObjectiveLine_TavernThyme_Tutorial");
        if ( questLineAsset != null ){
            String[] questLineIds = questLineAsset.getObjectiveIds();
            if ( questLineIds != null )
            {
                for ( String quest : questLineIds ){
                    iteratedThrough++;
                    if ( !ObjectivePlugin.get().canPlayerDoObjective(player, quest) ){
                        foundCurrentQuest = true;
                        break;
                    }
                }
            }
        }

        if ( !foundCurrentQuest ){
            return "TutorialDialog0";
        }

        if ( iteratedThrough == 1 ){
            return "TutorialDialogSpecial";
        }

        Main.LOGGER.atInfo().log("Quest Number we are on is: " + iteratedThrough);
        return "TutorialDialog" + (iteratedThrough-1);
    }
}
