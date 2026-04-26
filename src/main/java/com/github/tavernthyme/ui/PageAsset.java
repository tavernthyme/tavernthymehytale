package com.github.tavernthyme.ui;

import com.hypixel.hytale.assetstore.AssetExtraInfo;
import com.hypixel.hytale.assetstore.codec.AssetBuilderCodec;
import com.hypixel.hytale.assetstore.map.DefaultAssetMap;
import com.hypixel.hytale.assetstore.map.JsonAssetWithMap;
import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.codecs.array.ArrayCodec;

public class PageAsset implements JsonAssetWithMap<String, DefaultAssetMap<String, PageAsset>> {
    public static final AssetBuilderCodec<String, PageAsset> CODEC = AssetBuilderCodec.builder(
                    PageAsset.class,
                    PageAsset::new,
                    Codec.STRING,
                    (t, id) -> t.id = id,
                    t -> t.id,
                    (t, data) -> t.data = data,
                    t -> t.data
            )
            .appendInherited(new KeyedCodec<>("Content", Codec.STRING_ARRAY),
                    (pageAsset, value) -> pageAsset.content = value,
                    pageAsset -> pageAsset.content,
                    (t, p) -> t.content = p.content
            ).add()
            .appendInherited(new KeyedCodec<>("Elements", new ArrayCodec<>(DialogChoiceElement.CODEC, DialogChoiceElement[]::new)),
                    (pageAsset, choiceElements) -> pageAsset.elements = choiceElements,
                    pageAsset -> pageAsset.elements,
                    (t, p) -> t.elements = p.elements
            ).add()
            .build();


    private String id;
    private AssetExtraInfo.Data data;
    private String[] content;
    private DialogChoiceElement[] elements;

    @Override
    public String getId() {
        return id;
    }

    public DialogChoiceElement[] getElements() {
        return elements;
    }

    public String[] getContent() {
        return content;
    }
}