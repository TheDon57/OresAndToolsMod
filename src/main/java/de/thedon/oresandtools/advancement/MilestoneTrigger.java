package de.thedon.oresandtools.advancement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancements.triggers.Criterion;
import net.minecraft.advancements.triggers.SimpleCriterionTrigger;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

/** The trigger "oresandtools:milestone", for a {@link Milestone} the player reaches. */
public class MilestoneTrigger extends SimpleCriterionTrigger<MilestoneTrigger.TriggerInstance> {
    @Override
    public @NotNull Codec<TriggerInstance> codec() {
        return TriggerInstance.CODEC;
    }

    public void trigger(ServerPlayer player, Milestone milestone) {
        trigger(player, instance -> instance.milestone() == milestone);
    }

    public record TriggerInstance(Optional<Holder<LootItemCondition>> player, Milestone milestone)
            implements SimpleCriterionTrigger.SimpleInstance {
        public static final Codec<TriggerInstance> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                        LootItemCondition.CODEC.optionalFieldOf("player").forGetter(TriggerInstance::player),
                        StringRepresentable.fromEnum(Milestone::values).fieldOf("milestone")
                                .forGetter(TriggerInstance::milestone))
                .apply(instance, TriggerInstance::new));

        public static Criterion<TriggerInstance> reached(Milestone milestone) {
            return ModTriggers.MILESTONE.get().createCriterion(new TriggerInstance(Optional.empty(), milestone));
        }
    }
}
