package com.github.tavernthyme.objectives;

import com.hypixel.hytale.builtin.adventure.objectives.config.completion.ObjectiveCompletionAsset;
import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;

public class PlaySoundCompletionAsset extends ObjectiveCompletionAsset {
    public static final BuilderCodec<PlaySoundCompletionAsset> CODEC = BuilderCodec.builder(
            PlaySoundCompletionAsset.class, PlaySoundCompletionAsset::new, BASE_CODEC
    ).append(
            new KeyedCodec<>("SoundId", Codec.STRING),
            (completion, soundId) -> completion.soundId = soundId,
            completion -> completion.soundId
    ).add().build();

    private String soundId;

    public String getSoundId() {
        return soundId;
    }
}
