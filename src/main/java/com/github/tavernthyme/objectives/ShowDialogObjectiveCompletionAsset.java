package com.github.tavernthyme.objectives;

import com.hypixel.hytale.builtin.adventure.objectives.config.completion.ObjectiveCompletionAsset;
import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;

public class ShowDialogObjectiveCompletionAsset extends ObjectiveCompletionAsset {
    public static final BuilderCodec<ShowDialogObjectiveCompletionAsset> CODEC = BuilderCodec.builder(
                    ShowDialogObjectiveCompletionAsset.class, ShowDialogObjectiveCompletionAsset::new, BASE_CODEC
            )
            .append(
                    new KeyedCodec<>("DialogId", Codec.STRING),
                    (objective, dialogId) -> objective.dialogId = dialogId,
                    objective -> objective.dialogId
            ).add().build();

    protected String dialogId;

    public String getDialogId() {
        return dialogId;
    }
}
