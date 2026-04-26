package com.github.tavernthyme.interactions;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.codec.codecs.array.ArrayCodec;
import com.hypixel.hytale.codec.codecs.map.MapCodec;
import com.hypixel.hytale.codec.validation.Validators;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.math.iterator.BlockIterator;
import com.hypixel.hytale.math.util.ChunkUtil;
import com.hypixel.hytale.math.util.MathUtil;
import com.hypixel.hytale.math.vector.Vector3d;
import com.hypixel.hytale.protocol.InteractionState;
import com.hypixel.hytale.protocol.InteractionSyncData;
import com.hypixel.hytale.protocol.InteractionType;
import com.hypixel.hytale.protocol.SoundCategory;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.BlockType;
import com.hypixel.hytale.server.core.asset.type.item.config.Item;
import com.hypixel.hytale.server.core.asset.type.soundevent.config.SoundEvent;
import com.hypixel.hytale.server.core.entity.InteractionContext;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.inventory.InventoryComponent;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.inventory.container.CombinedItemContainer;
import com.hypixel.hytale.server.core.inventory.container.SimpleItemContainer;
import com.hypixel.hytale.server.core.inventory.transaction.ItemStackSlotTransaction;
import com.hypixel.hytale.server.core.modules.entity.EntityModule;
import com.hypixel.hytale.server.core.modules.entity.component.HeadRotation;
import com.hypixel.hytale.server.core.modules.entity.component.ModelComponent;
import com.hypixel.hytale.server.core.modules.entity.component.TransformComponent;
import com.hypixel.hytale.server.core.modules.interaction.interaction.CooldownHandler;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.InteractionConfiguration;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.SimpleInstantInteraction;
import com.hypixel.hytale.server.core.universe.world.SoundUtil;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.chunk.WorldChunk;
import com.hypixel.hytale.server.core.universe.world.chunk.section.BlockSection;
import com.hypixel.hytale.server.core.universe.world.storage.ChunkStore;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import org.checkerframework.checker.nullness.compatqual.NonNullDecl;

public class RefillContainerNonFluidInteraction extends SimpleInstantInteraction
{
    public static final BuilderCodec<RefillContainerNonFluidInteraction> CODEC = BuilderCodec.builder(
                    RefillContainerNonFluidInteraction.class, RefillContainerNonFluidInteraction::new, SimpleInstantInteraction.CODEC
            )
            .documentation("Refills a container item that is currently held with a non-fluid.")
            .appendInherited(
                    new KeyedCodec<>("States", new MapCodec<>(RefillContainerNonFluidInteraction.RefillState.CODEC, HashMap::new)),
                    (interaction, value) -> interaction.refillStateMap = value,
                    interaction -> interaction.refillStateMap,
                    (o, p) -> o.refillStateMap = p.refillStateMap
            )
            .addValidator(Validators.nonNull())
            .add()
            .afterDecode(RefillContainerNonFluidInteraction -> {
                RefillContainerNonFluidInteraction.allowedBlockIds = null;
                RefillContainerNonFluidInteraction.blockToState = null;
            })
            .build();
    protected Map<String, RefillContainerNonFluidInteraction.RefillState> refillStateMap;
    @Nullable
    protected int[] allowedBlockIds;
    @Nullable
    protected Int2ObjectMap<String> blockToState;

    public RefillContainerNonFluidInteraction() {
    }

    protected int[] getAllowedBlockIds() {
        if (this.allowedBlockIds == null) {
            this.allowedBlockIds = this.refillStateMap
                    .values()
                    .stream()
                    .map(RefillState::getAllowedBlocks)
                    .flatMap(Arrays::stream)
                    .mapToInt(key -> BlockType.getAssetMap().getIndex(key))
                    .toArray();
        }
        return this.allowedBlockIds;
    }

    protected Int2ObjectMap<String> getBlockToState() {
        if (this.blockToState == null) {
            this.blockToState = new Int2ObjectOpenHashMap<>();
            this.refillStateMap.forEach((s, refillState) -> {
                for (String key : refillState.getAllowedBlocks()) {
                    this.blockToState.put(BlockType.getAssetMap().getIndex(key), s);
                }
            });
        }
        return this.blockToState;
    }

    @Override
    protected void firstRun(@NonNullDecl InteractionType type, @NonNullDecl InteractionContext context, @NonNullDecl CooldownHandler cooldownHandler) {
        CommandBuffer<EntityStore> commandBuffer = context.getCommandBuffer();

        assert commandBuffer != null;

        InteractionSyncData state = context.getState();
        World world = commandBuffer.getExternalData().getWorld();
        Ref<EntityStore> ref = context.getEntity();
        Ref<EntityStore> targetRef = context.getTargetEntity();
        if (targetRef != null) {
            context.getState().state = InteractionState.Failed;
        } else {
            Player playerComponent = commandBuffer.getComponent(ref, Player.getComponentType());
            if (playerComponent == null) {
                state.state = InteractionState.Failed;
            } else {
                CombinedItemContainer inventory = InventoryComponent.getCombined(commandBuffer, ref, InventoryComponent.HOTBAR_FIRST);
                if (inventory == null) {
                    state.state = InteractionState.Failed;
                } else {
                    TransformComponent transformComponent = commandBuffer.getComponent(ref, TransformComponent.getComponentType());
                    if (transformComponent == null) {
                        state.state = InteractionState.Failed;
                    } else {
                        HeadRotation headRotationComponent = commandBuffer.getComponent(ref, HeadRotation.getComponentType());
                        if (headRotationComponent == null) {
                            state.state = InteractionState.Failed;
                        } else {
                            ModelComponent modelComponent = commandBuffer.getComponent(ref, ModelComponent.getComponentType());
                            if (modelComponent == null) {
                                state.state = InteractionState.Failed;
                            } else {
                                ItemStack heldItem = context.getHeldItem();
                                if (heldItem == null) {
                                    state.state = InteractionState.Failed;
                                } else {
                                    InteractionConfiguration heldItemInteractionConfig = heldItem.getItem().getInteractionConfig();
                                    float distance = heldItemInteractionConfig.getUseDistance(playerComponent.getGameMode());
                                    Vector3d fromPos = transformComponent.getPosition().clone();
                                    fromPos.y = fromPos.y + modelComponent.getModel().getEyeHeight(ref, commandBuffer);
                                    Vector3d lookDir = headRotationComponent.getDirection();
                                    Vector3d toPos = fromPos.clone().add(lookDir.scale(distance));
                                    AtomicBoolean refilled = new AtomicBoolean(false);
                                    BlockIterator.iterateFromTo(
                                            fromPos,
                                            toPos,
                                            (x, y, z, px, py, pz, qx, qy, qz) -> {
                                                Ref<ChunkStore> section = world.getChunkStore()
                                                        .getChunkSectionReference(ChunkUtil.chunkCoordinate(x), ChunkUtil.chunkCoordinate(y), ChunkUtil.chunkCoordinate(z));
                                                if (section == null) {
                                                    return true;
                                                } else {
                                                    BlockSection blockSection = section.getStore().getComponent(section, BlockSection.getComponentType());
                                                    if (blockSection == null) {
                                                        return true;
                                                    } else {
                                                        WorldChunk worldChunk = world.getChunkIfInMemory(ChunkUtil.indexChunkFromBlock(x, z));
                                                        int blockId = worldChunk.getBlock(x, y, z);
                                                        int[] allowedBlockIds = this.getAllowedBlockIds();
                                                        if (allowedBlockIds != null && !Arrays.stream(allowedBlockIds).anyMatch(i -> i == blockId)) {
                                                            state.state = InteractionState.Failed;
                                                            return true;
                                                        } else {
                                                            String newState = this.getBlockToState().get(blockId);
                                                            if (newState == null) {
                                                                state.state = InteractionState.Failed;
                                                                return false;
                                                            } else {
                                                                ItemStack current = context.getHeldItem();
                                                                Item newItemAsset = current.getItem().getItemForState(newState);
                                                                if (newItemAsset == null) {
                                                                    state.state = InteractionState.Failed;
                                                                    return false;
                                                                } else {
                                                                    RefillContainerNonFluidInteraction.RefillState refillState = this.refillStateMap.get(newState);
                                                                    if (newItemAsset.getId().equals(current.getItemId())) {
                                                                        if (refillState != null) {
                                                                            double newDurability = MathUtil.maxValue(refillState.durability, current.getMaxDurability());
                                                                            if (newDurability <= current.getDurability()) {
                                                                                state.state = InteractionState.Failed;
                                                                                return false;
                                                                            }

                                                                            ItemStack newItem = current.withIncreasedDurability(newDurability);
                                                                            ItemStackSlotTransaction transaction = context.getHeldItemContainer()
                                                                                    .setItemStackForSlot(context.getHeldItemSlot(), newItem);
                                                                            if (!transaction.succeeded()) {
                                                                                state.state = InteractionState.Failed;
                                                                                return false;
                                                                            }

                                                                            context.setHeldItem(newItem);
                                                                            refilled.set(true);

                                                                            int index = SoundEvent.getAssetMap().getIndex("SFX_Mug_Fill_Local");
                                                                            EntityStore store = world.getEntityStore();
                                                                            Ref<EntityStore> playerRef = playerComponent.getReference();
                                                                            TransformComponent transform = store.getStore().getComponent(playerRef, EntityModule.get().getTransformComponentType());
                                                                            SoundUtil.playSoundEvent3dToPlayer(playerRef, index, SoundCategory.UI, transform.getPosition(), store.getStore());

                                                                        }
                                                                    } else {
                                                                        ItemStackSlotTransaction removeEmptyTransaction = context.getHeldItemContainer()
                                                                                .removeItemStackFromSlot(context.getHeldItemSlot(), current, 1);
                                                                        if (!removeEmptyTransaction.succeeded()) {
                                                                            state.state = InteractionState.Failed;
                                                                            return false;
                                                                        }

                                                                        ItemStack refilledContainer = new ItemStack(newItemAsset.getId(), 1);
                                                                        if (refillState != null && refillState.durability > 0.0) {
                                                                            refilledContainer = refilledContainer.withDurability(refillState.durability);
                                                                        }

                                                                        if (current.getQuantity() == 1) {
                                                                            ItemStackSlotTransaction addFilledTransaction = context.getHeldItemContainer()
                                                                                    .setItemStackForSlot(context.getHeldItemSlot(), refilledContainer);
                                                                            if (!addFilledTransaction.succeeded()) {
                                                                                state.state = InteractionState.Failed;
                                                                                return false;
                                                                            }

                                                                            context.setHeldItem(refilledContainer);
                                                                        } else {
                                                                            SimpleItemContainer.addOrDropItemStack(
                                                                                    commandBuffer, ref, inventory.getContainerForSlot(context.getHeldItemSlot()), refilledContainer
                                                                            );
                                                                            context.setHeldItem(context.getHeldItemContainer().getItemStack(context.getHeldItemSlot()));
                                                                        }
                                                                    }

                                                                    return false;
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                    );
                                    if (!refilled.get()) {
                                        context.getState().state = InteractionState.Failed;
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    @Nonnull
    @Override
    public String toString() {
        return "RefillContainerAnyBlock{refillStateMap="
                + this.refillStateMap
                + ", allowedBlockIds="
                + Arrays.toString(this.allowedBlockIds)
                + ", blockToState="
                + this.blockToState
                + "} "
                + super.toString();
    }

    protected static class RefillState {
        public static final BuilderCodec<RefillContainerNonFluidInteraction.RefillState> CODEC = BuilderCodec.builder(
                        RefillContainerNonFluidInteraction.RefillState.class, RefillContainerNonFluidInteraction.RefillState::new
                )
                .append(
                        new KeyedCodec<>("Allowed Blocks", new ArrayCodec<>(Codec.STRING, String[]::new)),
                        (interaction, value) -> interaction.allowedBlocks = value,
                        interaction -> interaction.allowedBlocks
                )
                .addValidator(Validators.nonNull())
                .add()
                .addField(new KeyedCodec<>("Durability", Codec.DOUBLE), (interaction, value) -> interaction.durability = value, interaction -> interaction.durability)
                .build();
        protected String[] allowedBlocks;
        protected double durability = -1.0;

        protected RefillState() {
        }

        public String[] getAllowedBlocks() {
            return this.allowedBlocks;
        }

        public double getDurability() {
            return this.durability;
        }

        @Nonnull
        @Override
        public String toString() {
            return "RefillState{allowedBlocks="
                    + Arrays.toString((Object[])this.allowedBlocks)
                    + "', durability="
                    + this.durability
                    + "}";
        }
    }
}