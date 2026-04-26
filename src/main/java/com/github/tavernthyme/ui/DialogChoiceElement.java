package com.github.tavernthyme.ui;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.codec.codecs.array.ArrayCodec;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;

import javax.annotation.Nonnull;
import java.util.Arrays;

public class DialogChoiceElement {
    public static final BuilderCodec<DialogChoiceElement> CODEC = BuilderCodec.builder(DialogChoiceElement.class, DialogChoiceElement::new)
            .append(
                    new KeyedCodec<>("DisplayNameKey", Codec.STRING),
                    (choiceElement, s) -> choiceElement.displayNameKey = s,
                    choiceElement -> choiceElement.displayNameKey
            )
            .add()
            .append(
                    new KeyedCodec<>("ElementPath", Codec.STRING),
                    (choiceElement, s) -> choiceElement.elementPath = s,
                    choiceElement -> choiceElement.elementPath
            )
            .add()
            .append(
                    new KeyedCodec<>("Interactions", new ArrayCodec<>(DialogChoiceInteraction.CODEC, DialogChoiceInteraction[]::new)),
                    (choiceElement, choiceInteractions) -> choiceElement.interactions = choiceInteractions,
                    choiceElement -> choiceElement.interactions
            )
            .add()
            .build();

    private String displayNameKey;
    private String elementPath;
    private DialogChoiceInteraction[] interactions;

    public String getElementPath() {
        return elementPath;
    }

    public DialogChoiceInteraction[] getInteractions() {
        return interactions;
    }

    public void addButton(@Nonnull UICommandBuilder commandBuilder, String selector) {
        commandBuilder.append("#ElementList", this.elementPath);
        commandBuilder.set(selector + ".Text", Message.translation(this.displayNameKey));
    }

    @Nonnull
    @Override
    public String toString() {
        return "ChoiceElement{displayNameKey='"
                + this.displayNameKey
                + "', interactions="
                + Arrays.toString(this.interactions);

    }
}
