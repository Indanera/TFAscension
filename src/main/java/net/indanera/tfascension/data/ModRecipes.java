package net.indanera.tfascension.data;

import java.util.concurrent.CompletableFuture;
import net.indanera.tfascension.TFAscension;
import net.indanera.tfascension.registry.ModBlocks;
import net.indanera.tfascension.registry.ModItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.data.recipes.SingleItemRecipeBuilder;
import net.minecraft.data.recipes.SmithingTransformRecipeBuilder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import twilightforest.init.TFBlocks;
import twilightforest.init.TFItems;

final class ModRecipes extends RecipeProvider {
    ModRecipes(PackOutput out, CompletableFuture<HolderLookup.Provider> lookup) {
        super(out, lookup);
    }

    @Override
    protected void buildRecipes(RecipeOutput out) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.GLOAMSTEEL_INGOT.get())
                .requires(ModItems.GLOAMSTEEL_FRAGMENT.get(), 4).requires(TFItems.KNIGHTMETAL_INGOT.get())
                .unlockedBy("has_fragment", has(ModItems.GLOAMSTEEL_FRAGMENT.get())).save(out);
        storage(out, ModItems.GLOAMSTEEL_INGOT.get(), ModBlocks.GLOAMSTEEL_BLOCK.get(), "gloamsteel");
        storage(out, ModItems.BELL_BRONZE_INGOT.get(), ModBlocks.BELL_BRONZE_BLOCK.get(), "bell_bronze");

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.GLOAM_BRICKS.get(), 8)
                .pattern("BBB").pattern("BFB").pattern("BBB")
                .define('B', TFBlocks.CASTLE_BRICK.get()).define('F', ModItems.GLOAMSTEEL_FRAGMENT.get())
                .unlockedBy("has_fragment", has(ModItems.GLOAMSTEEL_FRAGMENT.get())).save(out);
        stairBuilder(ModBlocks.GLOAM_BRICK_STAIRS.get(), Ingredient.of(ModBlocks.GLOAM_BRICKS.get()))
                .unlockedBy("has_bricks", has(ModBlocks.GLOAM_BRICKS.get())).save(out);
        slab(out, RecipeCategory.BUILDING_BLOCKS, ModBlocks.GLOAM_BRICK_SLAB.get(), ModBlocks.GLOAM_BRICKS.get());
        wall(out, RecipeCategory.BUILDING_BLOCKS, ModBlocks.GLOAM_BRICK_WALL.get(), ModBlocks.GLOAM_BRICKS.get());
        chiseled(out, RecipeCategory.BUILDING_BLOCKS, ModBlocks.CHISELED_GLOAM_BRICKS.get(), ModBlocks.GLOAM_BRICK_SLAB.get());
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(ModBlocks.GLOAM_BRICKS.get()), RecipeCategory.BUILDING_BLOCKS,
                        ModBlocks.CRACKED_GLOAM_BRICKS.get(), 0.1f, 200)
                .unlockedBy("has_bricks", has(ModBlocks.GLOAM_BRICKS.get())).save(out);
        for (ItemLike result : new ItemLike[]{ModBlocks.GLOAM_BRICK_STAIRS.get(), ModBlocks.GLOAM_BRICK_WALL.get(), ModBlocks.CHISELED_GLOAM_BRICKS.get()}) {
            stonecut(out, result, 1);
        }
        stonecut(out, ModBlocks.GLOAM_BRICK_SLAB.get(), 2);

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModBlocks.DAWN_LAMP.get())
                .pattern(" I ").pattern("IGI").pattern(" I ")
                .define('I', ModItems.BELL_BRONZE_INGOT.get()).define('G', Items.GLOWSTONE)
                .unlockedBy("has_bronze", has(ModItems.BELL_BRONZE_INGOT.get())).save(out);
        gear(out);
    }

    private void gear(RecipeOutput out) {
        var template = Ingredient.of(ModItems.DAWN_UPGRADE_TEMPLATE.get());
        var ingot = Ingredient.of(ModItems.GLOAMSTEEL_INGOT.get());
        Object[][] upgrades = {{TFItems.KNIGHTMETAL_HELMET.get(), ModItems.DAWN_HELMET.get()},
                {TFItems.KNIGHTMETAL_CHESTPLATE.get(), ModItems.DAWN_CHESTPLATE.get()},
                {TFItems.KNIGHTMETAL_LEGGINGS.get(), ModItems.DAWN_LEGGINGS.get()},
                {TFItems.KNIGHTMETAL_BOOTS.get(), ModItems.DAWN_BOOTS.get()},
                {TFItems.KNIGHTMETAL_SWORD.get(), ModItems.ECLIPSE_BLADE.get()}};
        for (Object[] u : upgrades) {
            Item result = (Item) u[1];
            SmithingTransformRecipeBuilder.smithing(template, Ingredient.of((ItemLike) u[0]), ingot, RecipeCategory.COMBAT, result)
                    .unlocks("has_template", has(ModItems.DAWN_UPGRADE_TEMPLATE.get()))
                    .save(out, TFAscension.id(getItemName(result) + "_smithing"));
        }
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.DAWN_UPGRADE_TEMPLATE.get(), 2)
                .pattern("FTF").pattern("FCF").pattern("FFF")
                .define('F', ModItems.GLOAMSTEEL_FRAGMENT.get()).define('T', ModItems.DAWN_UPGRADE_TEMPLATE.get())
                .define('C', ModBlocks.CHISELED_GLOAM_BRICKS.get())
                .unlockedBy("has_template", has(ModItems.DAWN_UPGRADE_TEMPLATE.get())).save(out);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.REGENT_SCEPTER.get())
                .pattern("YPB").pattern(" I ").pattern(" I ")
                .define('Y', ModItems.YELLOW_RUNE_SHARD.get()).define('P', ModItems.PINK_RUNE_SHARD.get())
                .define('B', ModItems.BLUE_RUNE_SHARD.get()).define('I', ModItems.GLOAMSTEEL_INGOT.get())
                .unlockedBy("has_ingot", has(ModItems.GLOAMSTEEL_INGOT.get())).save(out);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.BELL_HAMMER.get())
                .pattern("BBB").pattern("BSB").pattern(" S ")
                .define('B', ModItems.BELL_BRONZE_INGOT.get()).define('S', Items.STICK)
                .unlockedBy("has_bronze", has(ModItems.BELL_BRONZE_INGOT.get())).save(out);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.RUNE_BOW.get())
                .pattern(" IS").pattern("R S").pattern(" IS")
                .define('I', ModItems.GLOAMSTEEL_INGOT.get()).define('S', Items.STRING).define('R', ModItems.PINK_RUNE_SHARD.get())
                .unlockedBy("has_ingot", has(ModItems.GLOAMSTEEL_INGOT.get())).save(out);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.REGENT_KEY.get())
                .requires(ModBlocks.REGENT_TROPHY.get()).requires(ModItems.GLOAMSTEEL_INGOT.get())
                .requires(ModItems.YELLOW_RUNE_SHARD.get()).requires(ModItems.BLUE_RUNE_SHARD.get()).requires(ModItems.PINK_RUNE_SHARD.get())
                .unlockedBy("has_trophy", has(ModBlocks.REGENT_TROPHY.get())).save(out);
    }

    private static void storage(RecipeOutput out, ItemLike ingot, ItemLike block, String name) {
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, block).pattern("III").pattern("III").pattern("III")
                .define('I', ingot).unlockedBy("has_" + name, has(ingot)).save(out);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ingot, 9).requires(block)
                .unlockedBy("has_" + name + "_block", has(block)).save(out, TFAscension.id(name + "_ingot_from_block"));
    }

    private static void stonecut(RecipeOutput out, ItemLike result, int count) {
        SingleItemRecipeBuilder.stonecutting(Ingredient.of(ModBlocks.GLOAM_BRICKS.get()), RecipeCategory.BUILDING_BLOCKS, result, count)
                .unlockedBy("has_bricks", has(ModBlocks.GLOAM_BRICKS.get()))
                .save(out, TFAscension.id(getItemName(result) + "_from_gloam_bricks_stonecutting"));
    }
}
