package de.thedon.oresandtools.attachment;

import de.thedon.oresandtools.item.custom.EnderTomeItem;
import de.thedon.oresandtools.item.custom.TomeItem;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import com.mojang.serialization.Codec;
import de.thedon.oresandtools.OresAndToolsMod;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class ModAttachments {
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, OresAndToolsMod.MOD_ID);

    /* The experience points a player has in Ender Tomes. Kept on death, like the contents of an Ender Chest */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> ENDER_EXPERIENCE = ATTACHMENTS.register(
            "ender_experience", () -> AttachmentType.builder(() -> 0L)
                    .serialize(Codec.LONG.fieldOf("points"))
                    .copyOnDeath()
                    // Only the player needs to know, for the tooltip and the glint
                    .sync((holder, player) -> holder == player, ByteBufCodecs.VAR_LONG)
                    .build());

    /* On a lectern with a tome: whether it is an Ender Tome. Follows from the book, so it isn't saved */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Boolean>> LECTERN_TOME = ATTACHMENTS.register(
            "lectern_tome", () -> AttachmentType.builder(() -> false)
                    .sync(ByteBufCodecs.BOOL)
                    .build());

    private ModAttachments() {
    }

    public static void updateLecternTome(LecternBlockEntity lectern) {
        // The client gets the value from the server, it doesn't know the book itself
        if (lectern.getLevel() != null && lectern.getLevel().isClientSide()) {
            return;
        }
        if (lectern.getBook().getItem() instanceof TomeItem tome) {
            lectern.setData(LECTERN_TOME, tome instanceof EnderTomeItem);
        } else if (lectern.hasData(LECTERN_TOME)) {
            lectern.removeData(LECTERN_TOME);
        }
    }

    public static void register(IEventBus eventBus) {
        ATTACHMENTS.register(eventBus);
    }
}
