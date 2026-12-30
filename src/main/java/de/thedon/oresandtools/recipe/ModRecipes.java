package de.thedon.oresandtools.recipe;

import net.neoforged.neoforge.common.crafting.IngredientType;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import de.thedon.oresandtools.OresAndToolsMod;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModRecipes {
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = DeferredRegister.create(BuiltInRegistries.RECIPE_SERIALIZER, OresAndToolsMod.MOD_ID);

    public static final Supplier<RecipeSerializer<ObsidianShieldDecorationRecipe>> OBSIDIAN_SHIELD_DECORATION = register("crafting_special_obsidian_shielddecoration", new RecipeSerializer<>(ObsidianShieldDecorationRecipe.MAP_CODEC, ObsidianShieldDecorationRecipe.STREAM_CODEC));

    public static final DeferredRegister<IngredientType<?>> INGREDIENT_TYPES = DeferredRegister.create(NeoForgeRegistries.INGREDIENT_TYPES, OresAndToolsMod.MOD_ID);

    public static final Supplier<IngredientType<EmptyTomeIngredient>> EMPTY_TOME = INGREDIENT_TYPES.register("empty_tome",
            () -> new IngredientType<>(EmptyTomeIngredient.CODEC, EmptyTomeIngredient.STREAM_CODEC));

    private static <T extends Recipe<?>> Supplier<RecipeSerializer<T>> register(String name, RecipeSerializer<T> serializer) {
        return RECIPE_SERIALIZERS.register(name, () -> serializer);
    }

    public static void register(IEventBus eventBus) {
        RECIPE_SERIALIZERS.register(eventBus);
        INGREDIENT_TYPES.register(eventBus);
    }
}
