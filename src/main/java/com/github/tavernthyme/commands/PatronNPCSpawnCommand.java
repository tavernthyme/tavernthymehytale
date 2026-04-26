package com.github.tavernthyme.commands;

import com.github.tavernthyme.ticking.PatronSpawnSystem;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.math.util.ChunkUtil;
import com.hypixel.hytale.math.vector.Vector3i;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.BlockType;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractPlayerCommand;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.permissions.HytalePermissions;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.chunk.WorldChunk;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.core.util.TargetUtil;
import org.checkerframework.checker.nullness.compatqual.NonNullDecl;

import java.util.*;

public class PatronNPCSpawnCommand extends AbstractPlayerCommand {

    public PatronNPCSpawnCommand() {
        super("tavernThymeSpawnPatronStart", "spawning patrons");
        requirePermission (HytalePermissions.fromCommand("tavernThymeCommands"));
    }

    @Override
    protected void execute(@NonNullDecl CommandContext commandContext, @NonNullDecl Store<EntityStore> store, @NonNullDecl Ref<EntityStore> ref, @NonNullDecl PlayerRef playerRef, @NonNullDecl World world) {
        Player player = store.getComponent(ref, Player.getComponentType());
        if ( player == null )
        {
            return;
        }

        if ( player.getReference() == null )
        {
            return;
        }

        //todo: we should maybe get use distance for the standard interaction instead of using 8f
        Vector3i blockOrigin = TargetUtil.getTargetBlock(player.getReference(), 8f, Objects.requireNonNull(playerRef.getReference()).getStore());
        if ( blockOrigin == null )
        {
            return;
        }

        int x = blockOrigin.getX();
        int y = blockOrigin.getY();
        int z = blockOrigin.getZ();

        WorldChunk worldChunk = world.getChunkIfInMemory(ChunkUtil.indexChunkFromBlock(x, z));
        if ( worldChunk == null )
        {
            return;
        }

        int blockId = worldChunk.getBlock(x, y, z);
        BlockType blockType = BlockType.getAssetMap().getAsset(blockId);
        if ( blockType == null )
            return;

        String blockString = blockType.getId();
        int allowedBlockId = BlockType.getAssetMap().getIndex("Tavern_Thyme_Sign_Tier1");
        BlockType allowedBlockType = BlockType.getAssetMap().getAsset(allowedBlockId);
        String allowedBlockString = blockType.getId();

        if ( blockString ==  allowedBlockString )
        {
            commandContext.sendMessage(Message.translation("tavernthyme.commands.spawningPatrons"));
            PatronSpawnSystem.beginSpawning( blockOrigin, allowedBlockString, player );
        }
    }
}
