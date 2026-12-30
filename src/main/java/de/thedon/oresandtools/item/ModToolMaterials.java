package de.thedon.oresandtools.item;

import de.thedon.oresandtools.util.ModTags;
import net.minecraft.world.item.ToolMaterial;

public class ModToolMaterials {
    public static final ToolMaterial STEEL;
    public static final ToolMaterial ENDERITE;
    public static final ToolMaterial H_DIAMOND;
    public static final ToolMaterial MOLTEN;
    public static final ToolMaterial EMERALD;
    public static final ToolMaterial URANIUM;
    public static final ToolMaterial OBSIDIAN;

    static {
        STEEL = new ToolMaterial(ModTags.Blocks.INCORRECT_FOR_STEEL_TOOL, 500, 6.5f, 2.5f, 12, ModTags.Items.STEEL_TOOL_MATERIALS);
        EMERALD = new ToolMaterial(ModTags.Blocks.INCORRECT_FOR_EMERALD_TOOL, 991, 9.0f, 3.0f, 12, ModTags.Items.EMERALD_TOOL_MATERIALS);
        URANIUM = new ToolMaterial(ModTags.Blocks.INCORRECT_FOR_URANIUM_TOOL, 1200, 8.0f, 3.0f, 10, ModTags.Items.URANIUM_TOOL_MATERIALS);
        MOLTEN = new ToolMaterial(ModTags.Blocks.INCORRECT_FOR_MOLTEN_TOOL, 1422, 10.0f, 5.0f, 15, ModTags.Items.MOLTEN_TOOL_MATERIALS);
        H_DIAMOND = new ToolMaterial(ModTags.Blocks.INCORRECT_FOR_H_DIAMOND_TOOL, 2500, 8.5f, 3.5f, 10, ModTags.Items.H_DIAMOND_TOOL_MATERIALS);
        OBSIDIAN = new ToolMaterial(ModTags.Blocks.INCORRECT_FOR_OBSIDIAN_TOOL, 3121, 6.0f, 2.0f, 8, ModTags.Items.OBSIDIAN_TOOL_MATERIALS);
        ENDERITE = new ToolMaterial(ModTags.Blocks.INCORRECT_FOR_ENDERITE_TOOL, 4081, 11.0f, 6.0f, 20, ModTags.Items.ENDERITE_TOOL_MATERIALS);
    }
}
