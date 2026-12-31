package de.thedon.oresandtools.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.world.Nameable;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/** Holds the name of the table, and gives the renderer a place to draw the egg from. */
public class AdvancedEnchantingTableBlockEntity extends BlockEntity implements Nameable {
    private static final Component DEFAULT_NAME = Component.translatable("container.oresandtools.advanced_enchanting");
    private @Nullable Component name;

    public AdvancedEnchantingTableBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ADVANCED_ENCHANTING_TABLE.get(), pos, state);
    }

    @Override
    public @NotNull Component getName() {
        return name != null ? name : DEFAULT_NAME;
    }

    @Override
    public @Nullable Component getCustomName() {
        return name;
    }

    @Override
    protected void saveAdditional(@NotNull ValueOutput output) {
        super.saveAdditional(output);
        output.storeNullable("CustomName", ComponentSerialization.CODEC, name);
    }

    @Override
    protected void loadAdditional(@NotNull ValueInput input) {
        super.loadAdditional(input);
        name = parseCustomNameSafe(input, "CustomName");
    }

    @Override
    protected void applyImplicitComponents(@NotNull DataComponentGetter components) {
        super.applyImplicitComponents(components);
        name = components.get(DataComponents.CUSTOM_NAME);
    }

    @Override
    protected void collectImplicitComponents(@NotNull DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        components.set(DataComponents.CUSTOM_NAME, name);
    }

    @SuppressWarnings("deprecation")
    @Override
    public void removeComponentsFromTag(@NotNull ValueOutput output) {
        output.discard("CustomName");
    }
}
