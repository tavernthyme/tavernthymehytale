package com.github.tavernthyme.utils;

import com.hypixel.hytale.server.npc.asset.builder.BuilderDescriptorState;
import com.hypixel.hytale.server.npc.asset.builder.BuilderSupport;
import com.hypixel.hytale.server.npc.corecomponents.builders.BuilderActionBase;
import com.hypixel.hytale.server.npc.instructions.Action;

import javax.annotation.Nonnull;

public class BuilderActionOpenMerchantDialog extends BuilderActionBase {
    public BuilderActionOpenMerchantDialog() {}

    @Nonnull
    @Override
    public String getShortDescription() {
        return "Open Merchant dialog UI.";
    }

    @Nonnull
    @Override
    public String getLongDescription() {
        return this.getShortDescription();
    }

    @Nonnull
    @Override
    public BuilderDescriptorState getBuilderDescriptorState() {
        return BuilderDescriptorState.Stable;
    }


    @Nonnull
    public Action build(@Nonnull BuilderSupport builderSupport) {
        return new ActionOpenMerchantDialog(this);
    }
}
