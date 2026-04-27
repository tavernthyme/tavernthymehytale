package com.github.tavernthyme.ticking;

import com.hypixel.hytale.builtin.tagset.config.NPCGroup;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.math.util.ChunkUtil;
import com.hypixel.hytale.math.vector.Vector3d;
import com.hypixel.hytale.math.vector.Vector3f;
import com.hypixel.hytale.math.vector.Vector3i;
import com.hypixel.hytale.protocol.SoundCategory;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.BlockType;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.RotationTuple;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.modules.entity.EntityModule;
import com.hypixel.hytale.server.core.modules.entity.component.TransformComponent;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.SoundUtil;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.chunk.BlockChunk;
import com.hypixel.hytale.server.core.universe.world.chunk.WorldChunk;
import com.hypixel.hytale.server.core.universe.world.chunk.section.BlockSection;
import com.hypixel.hytale.server.core.universe.world.npc.INonPlayerCharacter;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.core.util.FillerBlockUtil;
import com.hypixel.hytale.server.npc.NPCPlugin;
import it.unimi.dsi.fastutil.Pair;

import java.util.Arrays;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public final class PatronSpawnSystem {

    // set the interval at which this tick loop executes
    private static final long TICK_INTERVAL_MS_T1 = 25000; //25 seconds
    private static final long TICK_INTERVAL_MS_T2 = 22000; //22 seconds
    private static final long TICK_INTERVAL_MS_T3 = 20000; //20 seconds
    private static final long TICK_DELAY_MS = 1000; //5 seconds
    private static final long TICK_MAX_MS = 180000; //3 minutes

    // setup some scheduler props
    private static ScheduledExecutorService scheduler;
    private static final AtomicBoolean running = new AtomicBoolean(false);
    private static ScheduledFuture<?> future;
    private static long startTime = -1;

    public PatronSpawnSystem(ScheduledExecutorService scheduler) {
        PatronSpawnSystem.scheduler = scheduler;
    }

    public static void beginSpawning( Vector3i blockOrigin, String blockName, Player player ){
        start( blockOrigin, blockName, player );
    }

    public static void stopSpawning(){
        stop();
    }

    // function to start the ticking (tick, tick, boom!)
    public static void start( Vector3i blockOrigin, String signTier, Player player ) {
        // check if the scheduler is already running and if so bail
        if (!running.compareAndSet(false, true)){
            return;
        }

        // schedule a repeating task
        long waitTime = getTickIntervalForTier( signTier );
        future = scheduler.scheduleAtFixedRate(() -> {
            long start = System.nanoTime();

            for (World world : Universe.get().getWorlds().values().toArray(new World[0])) {
                world.execute(() -> {
                    // get the store for this world
                    Store<EntityStore> store = world.getEntityStore().getStore();

                    try {
                        if ( startTime == -1 ) {
                            startTime = System.currentTimeMillis();
                        } else if ( startTime + TICK_MAX_MS < System.currentTimeMillis() ) {
                            changeBlockState( world, blockOrigin, player, true );
                            stop();
                        }

                        switch ( signTier ){
                            case "*Tavern_Thyme_Sign_Tier1_State_Definitions_On":
                                int random1 = ThreadLocalRandom.current().nextInt(1, 2);
                                for (int i = 1; i <= random1; i++) {
                                    spawnPatronOfTier( blockOrigin, signTier, world );
                                }
                                break;

                            case "*Tavern_Thyme_Sign_Tier2_State_Definitions_On":
                                int random2 = ThreadLocalRandom.current().nextInt(1, 3);
                                for (int i = 1; i <= random2; i++) {
                                    spawnPatronOfTier( blockOrigin, signTier, world );
                                }
                                break;

                            case "*Tavern_Thyme_Sign_Tier3_State_Definitions_On":
                                int random3 = ThreadLocalRandom.current().nextInt(1, 4);
                                for (int i = 1; i <= random3; i++) {
                                    spawnPatronOfTier( blockOrigin, signTier, world );
                                }
                                break;

                            default:
                                break;
                        }
                    } catch (Exception e) {
                        System.err.println(e.getMessage());
                    }
                });
            }

            long elapsed = System.nanoTime() - start;

            // Optional: log slow ticks
            if (elapsed > TimeUnit.MILLISECONDS.toNanos(waitTime)) {
                System.err.println("Tick overran interval: " +
                        TimeUnit.NANOSECONDS.toMillis(elapsed) + "ms");
            }

        }, TICK_DELAY_MS, waitTime, TimeUnit.MILLISECONDS);
    }

    public static void stop() {
        if (!running.compareAndSet(true, false)) return;
        if (future != null) future.cancel(false);
        startTime = -1;
    }

    private static void changeBlockState( World world, Vector3i blockOrigin, Player player, boolean changeBlockState ){
        int x = blockOrigin.getX();
        int y = blockOrigin.getY();
        int z = blockOrigin.getZ();
        WorldChunk chunk = world.getChunkIfInMemory(ChunkUtil.indexChunkFromBlock(x, z));
        if (chunk != null) {
            BlockType current = chunk.getBlockType(blockOrigin);
            if (current != null) {
                String currentState = current.getStateForBlock(current);
                if (currentState == null) {
                    currentState = "default";
                }

                String newBlock = current.getBlockKeyForState("Off");
                if (newBlock != null) {
                    int newBlockId = BlockType.getAssetMap().getIndex(newBlock);
                    if (newBlockId == Integer.MIN_VALUE) {
                        return;
                    }

                    BlockType newBlockType = BlockType.getAssetMap().getAsset(newBlockId);
                    if ( newBlockType != null ){
                        RotationTuple rotationTuple = RotationTuple.get(chunk.getChunkAccessor().getBlockRotationIndex(x, y, z));
                        int rotation = rotationTuple.index();

                        int settings = 260;
                        if ( changeBlockState ) {
                            settings |= 2;
                        }

                        //origin can sometimes be one above
                        WorldChunk worldChunk = world.getChunkIfInMemory(ChunkUtil.indexChunkFromBlock(x, z));
                        if ( worldChunk == null )
                        {
                            return;
                        }

                        BlockChunk blockChunk = worldChunk.getBlockChunk();
                        BlockSection blockSection = blockChunk.getSectionAtBlockY(y);
                        final int filler = blockSection.getFiller(x, y, z);

                        x = x - FillerBlockUtil.unpackX(filler);
                        y = y - FillerBlockUtil.unpackY(filler);
                        z = z - FillerBlockUtil.unpackZ(filler);

                        int finalSettings = settings;
                        int finalZ = z;
                        int finalY = y;
                        int finalX = x;
                        world.execute(() -> {
                            chunk.setBlock(finalX, finalY, finalZ, newBlockId, newBlockType, rotation, 0, finalSettings);
                        });

                        BlockType interactionStateBlock = current.getBlockForState("Off");
                        if (interactionStateBlock != null) {
                            int soundEventIndex = interactionStateBlock.getInteractionSoundEventIndex();
                            Ref<EntityStore> playerRef = player.getReference();
                            if ( playerRef == null ){
                                return;
                            }
                            EntityStore store = world.getEntityStore();
                            world.execute(() -> {
                                TransformComponent transform = store.getStore().getComponent(playerRef, EntityModule.get().getTransformComponentType());
                                SoundUtil.playSoundEvent3dToPlayer(playerRef, soundEventIndex, SoundCategory.SFX, transform.getPosition(), store.getStore());
                            });

                        }
                    }
                }
            }
        }


        world.sendMessage(Message.translation("tavernthyme.commands.stoppingPatrons"));
    }

    private static void spawnPatronOfTier( Vector3i blockOrigin, String signTier, World world ){
        try {
            // Spawn NPC near the Sign, but not on top of it
            Vector3d position = blockOrigin.toVector3d();
            position.setY( position.y + 1 );
            position.setX( position.x + ThreadLocalRandom.current().nextInt(2, 3 + 1) );
            position.setZ( position.z + ThreadLocalRandom.current().nextInt(2, 3 + 1) );

            // Define the initial rotation (facing direction) for the NPC
            Vector3f rotation = new Vector3f(0, ThreadLocalRandom.current().nextInt(0, 180), 0);

            var store = world.getChunkStore().getStore();
            Store<EntityStore> entityStore = store.getExternalData().getWorld().getEntityStore().getStore();

            String patronOfTier = patronRefOfTier( signTier , world );

            // Use the NPCPlugin helper to spawn the NPC.
            Pair<Ref<EntityStore>, INonPlayerCharacter> result = NPCPlugin.get().spawnNPC(entityStore, patronOfTier, null, position, rotation);

            if (result != null) {
                // Successfully spawned
                Ref<EntityStore> npcRef = result.first();
                // Retrieve the NPC interface if needed for further interaction
                INonPlayerCharacter npc = result.second();
            }
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }
    }

    private static long getTickIntervalForTier( String signTier ){
        long waitTime = TICK_INTERVAL_MS_T1;
        switch ( signTier ){
            case "*Tavern_Thyme_Sign_Tier1_State_Definitions_On":
                //Already Assigned as Default
                break;

            case "*Tavern_Thyme_Sign_Tier2_State_Definitions_On":
                waitTime = TICK_INTERVAL_MS_T2;
                break;

            case "*Tavern_Thyme_Sign_Tier3_State_Definitions_On":
                waitTime = TICK_INTERVAL_MS_T3;
                break;
        }
        return waitTime;
    }

    private static String patronRefOfTier(String signTier, World world){
        String patronToSpawnRef = "";

        switch ( signTier ){
            case "*Tavern_Thyme_Sign_Tier1_State_Definitions_On":
                NPCGroup npcGroup1 = NPCGroup.getAssetMap().getAsset("Tier1Patrons");
                if ( npcGroup1 != null ){
                    String[] npcStrings1 = npcGroup1.getIncludedTags();
                    if ( npcStrings1 != null ){
                        patronToSpawnRef = npcStrings1[ThreadLocalRandom.current().nextInt(0, npcStrings1.length + 1)];
                    }
                }
                break;

            case "*Tavern_Thyme_Sign_Tier2_State_Definitions_On":
                NPCGroup npcGroup2 = NPCGroup.getAssetMap().getAsset("Tier2Patrons");
                if ( npcGroup2 != null ){
                    String[] npcStrings2 = npcGroup2.getIncludedTags();
                    if ( npcStrings2 != null ){
                        patronToSpawnRef = npcStrings2[ThreadLocalRandom.current().nextInt(0, npcStrings2.length + 1)];
                    }
                }
                break;

            case "*Tavern_Thyme_Sign_Tier3_State_Definitions_On":
                NPCGroup npcGroup3 = NPCGroup.getAssetMap().getAsset("Tier3Patrons");
                if ( npcGroup3 != null ){
                    String[] npcStrings3 = npcGroup3.getIncludedTags();
                    if ( npcStrings3 != null ){
                        patronToSpawnRef = npcStrings3[ThreadLocalRandom.current().nextInt(0, npcStrings3.length + 1)];
                    }
                }
                break;

            default:
                break;

        }
        return patronToSpawnRef;
    }


}
