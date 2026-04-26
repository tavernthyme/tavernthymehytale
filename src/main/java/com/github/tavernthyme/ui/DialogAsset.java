package com.github.tavernthyme.ui;

import com.hypixel.hytale.assetstore.AssetExtraInfo;
import com.hypixel.hytale.assetstore.AssetRegistry;
import com.hypixel.hytale.assetstore.AssetStore;
import com.hypixel.hytale.assetstore.codec.AssetBuilderCodec;
import com.hypixel.hytale.assetstore.map.DefaultAssetMap;
import com.hypixel.hytale.assetstore.map.JsonAssetWithMap;
import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.codecs.array.ArrayCodec;

import javax.annotation.Nonnull;


public class DialogAsset implements JsonAssetWithMap<String, DefaultAssetMap<String, DialogAsset>> {
    public static final AssetBuilderCodec<String, DialogAsset> CODEC = AssetBuilderCodec.builder(DialogAsset.class, DialogAsset::new,
                    Codec.STRING,
                    (t, id) -> t.id = id,
                    t -> t.id,
                    (t, data) -> t.data = data,
                    t -> t.data)
            .appendInherited(new KeyedCodec<>("Title", Codec.STRING), (asset, value) -> asset.title = value, t -> t.title, (t, p) -> t.title = p.title).add()
            .appendInherited(new KeyedCodec<>("Pages", new ArrayCodec<>(PageAsset.CODEC, PageAsset[]::new)), (asset, value) -> asset.pages = value, asset -> asset.pages, (asset, parent) -> asset.pages = parent.pages)
            .add()
            .build();

    private static AssetStore<String, DialogAsset, DefaultAssetMap<String, DialogAsset>> ASSET_STORE;

    private String id;
    private AssetExtraInfo.Data data;
    private PageAsset[] pages;
    private String title;

    public static AssetStore<String, DialogAsset, DefaultAssetMap<String, DialogAsset>> getAssetStore() {
        if (ASSET_STORE == null) {
            ASSET_STORE = AssetRegistry.getAssetStore(DialogAsset.class);
        }
        return ASSET_STORE;
    }

    @Override
    public String getId() {
        return id;
    }

    public PageAsset[] getPages() {
        return pages;
    }

    public String getTitle() {
        return title;
    }

    @Nonnull
    public PageAsset getPage(int pageIndex) {
        return pages[pageIndex];
    }
}
