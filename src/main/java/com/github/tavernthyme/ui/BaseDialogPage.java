package com.github.tavernthyme.ui;

import com.hypixel.hytale.builtin.adventure.objectives.ObjectivePlugin;
import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.protocol.SoundCategory;
import com.hypixel.hytale.protocol.packets.interface_.CustomPageLifetime;
import com.hypixel.hytale.protocol.packets.interface_.CustomUIEventBindingType;
import com.hypixel.hytale.protocol.packets.interface_.Page;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.asset.type.item.config.ItemDrop;
import com.hypixel.hytale.server.core.asset.type.item.config.ItemDropList;
import com.hypixel.hytale.server.core.asset.type.soundevent.config.SoundEvent;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.entity.entities.player.pages.InteractiveCustomUIPage;
import com.hypixel.hytale.server.core.entity.entities.player.pages.PageManager;
import com.hypixel.hytale.server.core.entity.entities.player.pages.choices.ChoiceBasePage;
import com.hypixel.hytale.server.core.inventory.InventoryComponent;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.inventory.container.CombinedItemContainer;
import com.hypixel.hytale.server.core.inventory.transaction.ItemStackSlotTransaction;
import com.hypixel.hytale.server.core.modules.entity.EntityModule;
import com.hypixel.hytale.server.core.modules.entity.component.TransformComponent;
import com.hypixel.hytale.server.core.ui.builder.EventData;
import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;
import com.hypixel.hytale.server.core.ui.builder.UIEventBuilder;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.SoundUtil;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import javax.annotation.Nonnull;
import java.util.*;


public class BaseDialogPage extends InteractiveCustomUIPage<BaseDialogPage.SettingsEventData> {
    public String pagePath = "Pages/BaseDialogPage.ui";
    public DialogAsset asset;
    public DialogChoiceElement[] elements;
    private int totalPages = 1;
    private int currentPage = 0;

    public BaseDialogPage(@Nonnull PlayerRef playerRef, String assetId) {
        super(playerRef, CustomPageLifetime.CanDismiss, SettingsEventData.CODEC);
        DialogAsset asset = DialogAsset.getAssetStore().getAssetMap().getAsset(assetId);
        assert asset != null;
        this.asset = asset;
        this.totalPages = asset.getPages().length;
    }

    @Override
    public void build(@Nonnull Ref<EntityStore> ref, @Nonnull UICommandBuilder cmd, @Nonnull UIEventBuilder events, @Nonnull Store<EntityStore> store) {
        this.elements = asset.getPage(currentPage).getElements();
        cmd.append(pagePath);
        cmd.clear("#ElementList");
        cmd.set("#DialogTitle.Text", Message.translation(this.asset.getTitle()));

        cmd.clear("#DialogContent");
        for (String content : this.asset.getPage(currentPage).getContent()) {
            HytaleLogger.forEnclosingClass().atInfo().log(content);
            cmd.appendInline("#DialogContent", content);
        }

        if (this.elements != null && this.elements.length != 0) {
            for (int i = 0; i < this.elements.length; i++) {
                String selector = "#ElementList[" + i + "]";
                DialogChoiceElement element = this.elements[i];
                element.addButton(cmd, selector);
                events.addEventBinding(CustomUIEventBindingType.Activating, selector, EventData.of("Index", String.valueOf(i)), false);
            }
        }
    }

    @Override
    public void handleDataEvent(@Nonnull Ref<EntityStore> ref, @Nonnull Store<EntityStore> store, @Nonnull BaseDialogPage.SettingsEventData data) {
        DialogChoiceElement element = this.elements[data.getIndex()];
        DialogChoiceInteraction[] interactions = element.getInteractions();

        for (DialogChoiceInteraction interaction : interactions) {
            if (interaction.getType().equals("Close")) {
                Player player = store.ensureAndGetComponent(ref, Player.getComponentType());
                PageManager pageManager = player.getPageManager();
                pageManager.setPage(ref, store, Page.None);
            }

            if (interaction.getType().equals("GoToPage")) {
                this.currentPage = interaction.getIndex();
                rebuild();
            }

            if (interaction.getType().equals("DropList")) {
                String dropListId = interaction.getId();
                List<ItemDrop> dropList = new ArrayList<>();
                ItemDropList.getAssetMap().getAsset(dropListId).getContainer().getAllDrops(dropList);
                List<ItemStack> stacks = new ArrayList<>();

                for (ItemDrop drop : dropList) {
                    ItemStack stack = new ItemStack(drop.getItemId(), drop.getRandomQuantity(new Random()));
                    stacks.add(stack);
                }
                CombinedItemContainer inventory = InventoryComponent.getCombined(store, ref, InventoryComponent.HOTBAR_FIRST);

                for ( ItemStack stack : stacks ){
                    inventory.addItemStack(new ItemStack(stack.getItemId(), stack.getQuantity()));
                }

                // Play SFX for item pick-up acceptance
                Player player = store.ensureAndGetComponent(ref, Player.getComponentType());
                int index = SoundEvent.getAssetMap().getIndex("SFX_Player_Pickup_Item");
                World world = store.getExternalData().getWorld();
                EntityStore str = world.getEntityStore();
                world.execute(() -> {
                    TransformComponent transform = str.getStore().getComponent(player.getReference(), EntityModule.get().getTransformComponentType());
                    SoundUtil.playSoundEvent3dToPlayer(player.getReference(), index, SoundCategory.UI, transform.getPosition(), str.getStore());
                });
            }

            if (interaction.getType().equals("StartObjective")) {
                // Assign objective to player
                HashSet<UUID> playerSet = new HashSet<>();
                playerSet.add(playerRef.getUuid());
                Player player = store.ensureAndGetComponent(ref, Player.getComponentType());
                World world = store.getExternalData().getWorld();
                ObjectivePlugin.get().startObjective(interaction.getId(), playerSet, world.getWorldConfig().getUuid(), null, store);
                // Play SFX for objective acceptance
                int index = SoundEvent.getAssetMap().getIndex("SFX_Avatar_Powers_Enable_Local");
                EntityStore str = world.getEntityStore();
                world.execute(() -> {
                    TransformComponent transform = str.getStore().getComponent(player.getReference(), EntityModule.get().getTransformComponentType());
                    SoundUtil.playSoundEvent3dToPlayer(player.getReference(), index, SoundCategory.UI, transform.getPosition(), str.getStore());
                });
                // Close UI
                PageManager pageManager = player.getPageManager();
                pageManager.setPage(ref, store, Page.None);
            }

            if (interaction.getType().equals("StartObjectiveLine")) {
                // Start player objective line
                HashSet<UUID> playerSet = new HashSet<>();
                playerSet.add(playerRef.getUuid());
                Player player = store.ensureAndGetComponent(ref, Player.getComponentType());
                World world = store.getExternalData().getWorld();
                ObjectivePlugin.get().startObjectiveLine( store, interaction.getId(), playerSet, world.getWorldConfig().getUuid(), null );
                // Play SFX for objective acceptance
                int index = SoundEvent.getAssetMap().getIndex("SFX_Avatar_Powers_Enable_Local");
                EntityStore str = world.getEntityStore();
                world.execute(() -> {
                    TransformComponent transform = str.getStore().getComponent(player.getReference(), EntityModule.get().getTransformComponentType());
                    SoundUtil.playSoundEvent3dToPlayer(player.getReference(), index, SoundCategory.UI, transform.getPosition(), str.getStore());
                });
                // Close UI
                PageManager pageManager = player.getPageManager();
                pageManager.setPage(ref, store, Page.None);
            }
        }
    }

    public static class SettingsEventData {
        public static final BuilderCodec<BaseDialogPage.SettingsEventData> CODEC = BuilderCodec
                .builder(BaseDialogPage.SettingsEventData.class, BaseDialogPage.SettingsEventData::new)
                .append(new KeyedCodec<>("Index", Codec.STRING), (choicePageEventData, s) -> {
                    choicePageEventData.indexStr = s;
                    choicePageEventData.index = Integer.parseInt(s);
                }, choicePageEventData -> choicePageEventData.indexStr)
                .add()
                .build();
        static final String ELEMENT_INDEX = "Index";
        private String indexStr;
        private int index;

        public SettingsEventData() {
        }

        public int getIndex() {
            return this.index;
        }
    }
}