package dev.hytalemodding.utils;

import com.hypixel.hytale.builtin.adventure.objectives.ObjectivePlugin;
import com.hypixel.hytale.builtin.adventure.objectives.components.ObjectiveHistoryComponent;
import com.hypixel.hytale.builtin.adventure.objectives.historydata.ObjectiveHistoryData;
import com.hypixel.hytale.builtin.adventure.shop.barter.BarterPage;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.npc.corecomponents.ActionBase;
import com.hypixel.hytale.server.npc.role.Role;
import com.hypixel.hytale.server.npc.sensorinfo.InfoProvider;
import dev.hytalemodding.ui.BaseDialogPage;
import org.checkerframework.checker.nullness.compatqual.NonNullDecl;

import javax.annotation.Nonnull;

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
        } else {
            PlayerRef playerRefComponent = store.getComponent(playerReference, PlayerRef.getComponentType());
            if (playerRefComponent == null) {
                return false;
            } else {
                Player playerComponent = store.getComponent(playerReference, Player.getComponentType());
                if (playerComponent == null) {
                    return false;
                } else {
                    ObjectiveHistoryComponent objectiveHistoryComponent = store.getComponent(playerReference, ObjectivePlugin.get().getObjectiveHistoryComponentType());
                    if (objectiveHistoryComponent != null) {
                        // TODO: Create reusable logic for determining place in quest line when talking to NPC.
                        ObjectiveHistoryData questOne = objectiveHistoryComponent.getObjectiveHistoryMap().get("Objective_TavernThyme_Tutorial_1");
                        ObjectiveHistoryData questTwo = objectiveHistoryComponent.getObjectiveHistoryMap().get("Objective_TavernThyme_Tutorial_2");
                        if (questOne != null && questOne.getTimesCompleted() > 0 && (questTwo == null || questTwo.getTimesCompleted() == 0)) {
                            playerComponent.getPageManager().openCustomPage(ref, store, new BaseDialogPage(playerRefComponent, "TutorialDialog1"));
                            return true;
                        }

                        if (questTwo != null && questTwo.getTimesCompleted() > 0) {
                            playerComponent.getPageManager().openCustomPage(ref, store, new BarterPage(playerRefComponent, "Tavern_Merchant"));
                            return true;
                        }
                    }

                    // Default case i.e. speaking to the merchant for the very first time.
                    playerComponent.getPageManager().openCustomPage(ref, store, new BaseDialogPage(playerRefComponent, "TutorialDialog0"));
                    return true;
                }
            }
        }
    }
}
