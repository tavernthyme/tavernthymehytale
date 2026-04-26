package com.github.tavernthyme.ui;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;

public class DialogChoiceInteraction {
    public static final BuilderCodec<DialogChoiceInteraction> CODEC = BuilderCodec.builder(DialogChoiceInteraction.class, DialogChoiceInteraction::new)
            .append(
                    new KeyedCodec<>("Type", Codec.STRING),
                    (dialogChoiceInteraction, s) -> dialogChoiceInteraction.type = s,
                    dialogChoiceInteraction -> dialogChoiceInteraction.type
            ).add()
            .append(
                    new KeyedCodec<>("Id", Codec.STRING),
                    (dialogChoiceInteraction, s) -> dialogChoiceInteraction.id = s,
                    dialogChoiceInteraction -> dialogChoiceInteraction.id
            ).add()
            .append(
                    new KeyedCodec<>("Index", Codec.INTEGER),
                    (dialogChoiceInteraction, s) -> dialogChoiceInteraction.index = s,
                    dialogChoiceInteraction -> dialogChoiceInteraction.index
            ).add()
            .build();
    private String type;
    private String id;

    ;
    private Integer index;

    public String getType() {
        return type;
    }

    public Integer getIndex() {
        return index;
    }

    public String getId() {
        return id;
    }
}
