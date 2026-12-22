package net.indanera.tfascension.data;

import java.util.concurrent.CompletableFuture;
import net.indanera.tfascension.TFAscension;
import net.indanera.tfascension.registry.ModEntities;
import net.indanera.tfascension.registry.ModTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.EntityTypeTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

final class ModEntityTags extends EntityTypeTagsProvider {
    ModEntityTags(PackOutput out, CompletableFuture<HolderLookup.Provider> lookup, ExistingFileHelper files) {
        super(out, lookup, TFAscension.MOD_ID, files);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(ModTags.CASTLE_GARRISON).add(ModEntities.RUNE_SENTINEL.get(), ModEntities.FIELDWEAVER.get(), ModEntities.GLOAM_WISP.get(),
                ModEntities.HOLLOW_COURTIER.get(), ModEntities.CHAIN_WARDEN.get(), ModEntities.GLOOM_CRAWLER.get(),
                ModEntities.SHACKLED_WRAITH.get(), ModEntities.BELLWARDEN.get(), ModEntities.GLOAMSMITH.get());
        tag(ModTags.DAWN_BLESSING_WARDS).add(ModEntities.GLOAMSMITH.get());
    }
}
