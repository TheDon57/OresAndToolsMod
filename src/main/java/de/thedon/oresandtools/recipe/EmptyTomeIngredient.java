package de.thedon.oresandtools.recipe;

import com.mojang.serialization.MapCodec;
import de.thedon.oresandtools.item.ModDataComponents;
import de.thedon.oresandtools.item.ModItems;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.crafting.ICustomIngredient;
import net.neoforged.neoforge.common.crafting.IngredientType;
import org.jetbrains.annotations.NotNull;

import java.util.stream.Stream;

/** A tome with nothing in it. Crafting with a filled one would destroy the experience. */
public enum EmptyTomeIngredient implements ICustomIngredient {
    INSTANCE;

    public static final MapCodec<EmptyTomeIngredient> CODEC = MapCodec.unit(INSTANCE);
    public static final StreamCodec<RegistryFriendlyByteBuf, EmptyTomeIngredient> STREAM_CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public boolean test(ItemStack stack) {
        return stack.is(ModItems.TOME.get()) && !stack.has(ModDataComponents.STORED_EXPERIENCE.get());
    }

    @Override
    public @NotNull Stream<Holder<Item>> items() {
        return Stream.of(ModItems.TOME.get().builtInRegistryHolder());
    }

    // The data of the stack matters, not only the item
    @Override
    public boolean isSimple() {
        return false;
    }

    @Override
    public @NotNull IngredientType<?> getType() {
        return ModRecipes.EMPTY_TOME.get();
    }
}
