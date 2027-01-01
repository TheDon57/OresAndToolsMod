package de.thedon.oresandtools.event;

import de.thedon.oresandtools.effect.ModEffects;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import de.thedon.oresandtools.item.custom.TomeItem;
import de.thedon.oresandtools.screen.custom.TomeMenu;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Enemy;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import de.thedon.oresandtools.effect.RadiationEffect;
import de.thedon.oresandtools.nuke.NukeAftermath;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import de.thedon.oresandtools.Config;
import de.thedon.oresandtools.OresAndToolsMod;
import de.thedon.oresandtools.item.ModItems;
import de.thedon.oresandtools.item.custom.HammerItem;
import de.thedon.oresandtools.util.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.TriState;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import de.thedon.oresandtools.entity.ModEntities;
import de.thedon.oresandtools.block.ModBlocks;
import de.thedon.oresandtools.block.entity.HatchingDragonEggBlockEntity;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.minecraft.util.RandomSource;
import org.jetbrains.annotations.Nullable;
import java.util.stream.Stream;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.item.ItemExpireEvent;
import net.neoforged.neoforge.event.entity.item.ItemTossEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.*;
import net.neoforged.neoforge.event.entity.player.AnvilCraftEvent;
import de.thedon.oresandtools.screen.custom.ModAnvilMenu;

public class ModEvents {
    @EventBusSubscriber(modid = OresAndToolsMod.MOD_ID)
    public static class NeoForgeEvents {
        /* Craters, mushroom clouds and fallout of nukes */
        @SubscribeEvent
        public static void onLevelTick(LevelTickEvent.Post event) {
            if (event.getLevel() instanceof ServerLevel level) {
                NukeAftermath.get(level).tick(level);
            }
        }

        private static final Set<BlockPos> HARVESTED_BLOCKS = new HashSet<>();
        /* The emerald experience bonuses, as shares added to what is dropped anyway */
        private static final String KILL_XP_BONUS = OresAndToolsMod.MOD_ID + ":kill_xp_bonus";

        /* The experience event doesn't say what killed the mob, so the bonus is noted on the mob when it dies.
         * Last, so a death another mod cancels leaves nothing behind */
        @SubscribeEvent(priority = EventPriority.LOWEST)
        public static void onKillWithEmerald(LivingDeathEvent event) {
            DamageSource source = event.getSource();
            Entity direct = source.getDirectEntity();
            double bonus = 0;
            if (direct != null && direct.getType() == ModEntities.EMERALD_ARROW.get()) {
                bonus = Config.emeraldArrowXpMultiplier - 1;
            } else if (direct instanceof Player && meleeWeapon(source).is(ModTags.Items.EMERALD_XP_TOOLS)) {
                bonus = Config.emeraldToolXpBonus;
            }
            if (bonus > 0) {
                event.getEntity().getPersistentData().putDouble(KILL_XP_BONUS, bonus);
            }
        }

        @SubscribeEvent
        public static void onMobExperienceDrop(LivingExperienceDropEvent event) {
            // What a dying player drops is their own experience, not a reward
            if (event.getEntity() instanceof Player) {
                return;
            }
            double bonus = event.getEntity().getPersistentData().getDoubleOr(KILL_XP_BONUS, 0)
                    + emeraldSetBonus(event.getAttackingPlayer());
            if (bonus > 0) {
                event.setDroppedExperience(addBonus(event.getDroppedExperience(), bonus, event.getEntity().getRandom()));
            }
        }

        // Low, so the experience from smelting is already added
        @SubscribeEvent(priority = EventPriority.LOW)
        public static void onBlockExperienceDrop(BlockDropsEvent event) {
            if (!(event.getBreaker() instanceof Player player) || event.getDroppedExperience() <= 0) {
                return;
            }
            double bonus = emeraldSetBonus(player);
            if (event.getTool().is(ModTags.Items.EMERALD_XP_TOOLS)) {
                bonus += Config.emeraldToolXpBonus;
            }
            if (bonus > 0) {
                event.setDroppedExperience(addBonus(event.getDroppedExperience(), bonus, player.getRandom()));
            }
        }

        private static double emeraldSetBonus(@Nullable Player player) {
            if (player == null || Config.disableSetBonuses) {
                return 0;
            }
            boolean wearsSet = Stream.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET)
                    .allMatch(slot -> player.getItemBySlot(slot).is(ModTags.Items.EMERALD_ARMOR_SET));
            return wearsSet ? Config.emeraldSetXpBonus : 0;
        }

        // Like a furnace: the fraction is the chance for one more point, so small amounts get their share too
        private static int addBonus(int experience, double bonus, RandomSource random) {
            double boosted = experience * (1 + bonus);
            int points = Mth.floor(boosted);
            return random.nextDouble() < boosted - points ? points + 1 : points;
        }

        /* A tome on a lectern opens its own screen instead of the one for reading */
        @SubscribeEvent
        public static void onTomeOnLectern(PlayerInteractEvent.RightClickBlock event) {
            Player player = event.getEntity();
            // The server alone knows what lies on a lectern
            if (!(player instanceof ServerPlayer) || player.isSpectator()
                    || !(event.getLevel().getBlockEntity(event.getPos()) instanceof LecternBlockEntity lectern)
                    || !(lectern.getBook().getItem() instanceof TomeItem)) {
                return;
            }
            // As with any block, sneaking with something in hand uses the item instead
            if (player.isSecondaryUseActive()
                    && !(player.getMainHandItem().isEmpty() && player.getOffhandItem().isEmpty())) {
                return;
            }

            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
            player.openMenu(new SimpleMenuProvider((id, inventory, opener) -> new TomeMenu(id, lectern),
                    lectern.getBook().getHoverName()));
        }

        @SubscribeEvent
        public static void onHammerUsage(BreakBlockEvent event) {
            Player player = event.getPlayer();
            ItemStack mainHandItem = player.getMainHandItem();

            if(mainHandItem.getItem() instanceof HammerItem hammer && player instanceof ServerPlayer serverPlayer) {
                BlockPos initialBlockPos = event.getPos();
                if(HARVESTED_BLOCKS.contains(initialBlockPos)) {
                    return;
                }

                for(BlockPos pos : HammerItem.getBlocksToBeDestroyed(1, initialBlockPos, serverPlayer)) {
                    if(pos.equals(initialBlockPos) || !hammer.isCorrectToolForDrops(mainHandItem, event.getLevel().getBlockState(pos))) {
                        continue;
                    }

                    HARVESTED_BLOCKS.add(pos);
                    serverPlayer.gameMode.destroyBlock(pos);
                    HARVESTED_BLOCKS.remove(pos);
                }
            }
        }

        @SubscribeEvent
        public static void onAnvilUsed(AnvilCraftEvent.Post event) {
            if (event.getMenu() instanceof ModAnvilMenu menu) {
                menu.wear(event.getEntity());
            }
        }

        @SubscribeEvent
        public static void onLivingShieldBlocked(LivingShieldBlockEvent event) {
            ItemStack shield = event.getEntity().getItemBlockingWith();
            if (shield == null || !shield.is(ModItems.OBSIDIAN_SHIELD.get())) {
                return;
            }

            DamageSource source = event.getDamageSource();
            // Magic normally goes through shields. The blocked damage is 0 if it doesn't come from the front.
            if ((source.is(DamageTypes.MAGIC) || source.is(DamageTypes.INDIRECT_MAGIC)) && event.getBlockedDamage() > 0) {
                event.setBlocked(true);
            }

            // Obsidian is blast resistant: blocking an explosion doesn't wear the shield down
            if (source.is(DamageTypeTags.IS_EXPLOSION)) {
                event.setShieldDamage(0);
            }
        }

        @SubscribeEvent
        public static void onPostPlayerTick(PlayerTickEvent.Post event) {
            Player player = event.getEntity();
            if (!player.level().isClientSide() && player.getMainHandItem().is(ModItems.URANIUM_INGOT.get())) {
                RadiationEffect.irradiate(player);
            }
        }

        /* The aura of the uranium set: hostile mobs near the wearer get radiation */
        /* The set bonus also keeps off potions of Radiation */
        @SubscribeEvent
        public static void onRadiationApplicable(MobEffectEvent.Applicable event) {
            if (event.getEffectInstance().is(ModEffects.RADIATION)
                    && RadiationEffect.wearsUraniumSet(event.getEntity())) {
                event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
            }
        }

        @SubscribeEvent
        public static void onUraniumAura(PlayerTickEvent.Post event) {
            Player player = event.getEntity();
            if (player.level().isClientSide() || player.tickCount % 10 != 0 || Config.radiationAuraRange == 0
                    || !player.isAlive() || player.isSpectator() || !RadiationEffect.wearsUraniumSet(player)) {
                return;
            }

            player.level().getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(Config.radiationAuraRange),
                            mob -> mob instanceof Enemy && mob.isAlive())
                    .forEach(RadiationEffect::contaminate);
        }

        @SubscribeEvent
        public static void onMeleeHit(LivingDamageEvent.Post event) {
            DamageSource source = event.getSource();
            ItemStack weapon = meleeWeapon(source);
            LivingEntity target = event.getEntity();
            if (weapon.is(ModTags.Items.IRRADIATING_WEAPONS)) {
                RadiationEffect.contaminate(target);
            }
            // Spears don't fire AttackEntityEvent, which lights up the undead for the other weapons
            if (source.is(DamageTypes.SPEAR) && weapon.is(ModTags.Items.IGNITION_ITEMS)) {
                igniteUndead(target);
            }
        }

        /** The weapon which dealt melee damage, empty for any other damage like thorns or arrows. */
        private static ItemStack meleeWeapon(DamageSource source) {
            if (!(source.getDirectEntity() instanceof LivingEntity attacker)) {
                return ItemStack.EMPTY;
            }
            if (source.is(DamageTypes.SPEAR)) {
                // A charging spear can be held in either hand
                return attacker.isUsingItem() ? attacker.getUseItem() : attacker.getMainHandItem();
            }
            return source.is(DamageTypes.PLAYER_ATTACK) || source.is(DamageTypes.MOB_ATTACK) ? attacker.getMainHandItem() : ItemStack.EMPTY;
        }

        private static void igniteUndead(Entity target) {
            if (!Config.disableMoltenFireAspect && target.isAlive()
                    && (target instanceof Zombie || target instanceof AbstractSkeleton)) {
                target.setRemainingFireTicks(Config.moltenFireAspectDuration);
            }
        }

        @SubscribeEvent
        public static void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
            if (event.getEntity() instanceof Player player) {
                EquipmentSlot[] equipmentSlots = new EquipmentSlot[]{
                        EquipmentSlot.HEAD,
                        EquipmentSlot.CHEST,
                        EquipmentSlot.LEGS,
                        EquipmentSlot.FEET
                };

                List<ItemStack> armorItems = Arrays.stream(equipmentSlots)
                        .map(player::getItemBySlot)
                        .toList();

                if (armorItems.size() == 4 && !Config.disableSetBonuses) {
                    if (armorItems.stream().allMatch(stack -> stack.is(ModTags.Items.ENDERITE_ARMOR_SET))) {
                        event.setCanceled(event.getSource().is(DamageTypes.ON_FIRE) || event.getSource().is(DamageTypes.IN_FIRE));
                        player.clearFire();
                    }
                    if (armorItems.stream().allMatch(stack -> stack.is(ModTags.Items.MOLTEN_ARMOR_SET))) {
                        DamageSource source = event.getSource();
                        if (source.getDirectEntity() instanceof LivingEntity living && source.is(DamageTypes.MOB_ATTACK)
                                && living.level() instanceof ServerLevel level) {
                            living.igniteForTicks(Config.moltenFireReflectDuration);
                            living.hurtServer(level, event.getSource(), event.getAmount() * (float)Config.moltenDamageReflectPercentage);
                        }
                    }
                }
            }
        }
    
        @SubscribeEvent
        public static void onAttackEntity(AttackEntityEvent event) {
            if (event.getEntity().getMainHandItem().is(ModTags.Items.IGNITION_ITEMS)) {
                igniteUndead(event.getTarget());
            }
        }

        @SubscribeEvent
        public static void onSmeltingToolDrops(BlockDropsEvent event) {
            if (!(event.getBreaker() instanceof Player player) || player.isShiftKeyDown()) {
                return;
            }

            ServerLevel level = event.getLevel();
            ItemStack tool = event.getTool();
            Holder<Enchantment> silkTouch = level.holderLookup(Registries.ENCHANTMENT).getOrThrow(Enchantments.SILK_TOUCH);
            if (!tool.is(ModTags.Items.SMELTING_TOOLS) || tool.getTagEnchantments().getLevel(silkTouch) > 0) {
                return;
            }

            float experience = 0;
            boolean smelted = false;
            for (ItemEntity drop : List.copyOf(event.getDrops())) {
                SingleRecipeInput input = new SingleRecipeInput(drop.getItem());
                var recipe = level.recipeAccess().getRecipeFor(RecipeType.SMELTING, input, level);
                if (recipe.isEmpty()) {
                    continue;
                }

                ItemStack result = recipe.get().value().assemble(input);
                if (result.isEmpty()) {
                    continue;
                }

                int inputCount = drop.getItem().getCount();
                experience += recipe.get().value().experience() * inputCount;
                setDrop(event, drop, result, result.getCount() * inputCount);
                smelted = true;
            }

            if (smelted) {
                Vec3 center = Vec3.atCenterOf(event.getPos());
                level.sendParticles(ParticleTypes.FLAME, center.x, center.y, center.z, 8, 0.25, 0.25, 0.25, 0.02);
            }

            // Like a furnace: the fraction is the chance for one more point
            int points = Mth.floor(experience);
            if (level.getRandom().nextFloat() < experience - points) {
                points++;
            }
            event.setDroppedExperience(event.getDroppedExperience() + points);
        }

        /** Replaces a drop with the given amount of the result, spread over as many stacks as needed. */
        private static void setDrop(BlockDropsEvent event, ItemEntity drop, ItemStack result, int count) {
            int stackSize = Math.min(count, result.getMaxStackSize());
            drop.setItem(result.copyWithCount(stackSize));

            for (int left = count - stackSize; left > 0; left -= stackSize) {
                stackSize = Math.min(left, result.getMaxStackSize());
                event.getDrops().add(new ItemEntity(event.getLevel(), drop.getX(), drop.getY(), drop.getZ(), result.copyWithCount(stackSize)));
            }
        }


        /* Netherite ingots thrown into lava heat up to molten ingots. The progress is saved on the item entity. */
        private static final String HEATABLE_KEY = OresAndToolsMod.MOD_ID + ":heatable";
        private static final String HEAT_KEY = OresAndToolsMod.MOD_ID + ":heat";
        private static final int TICKS_PER_HEATING_STAGE = 75;

        @SubscribeEvent
        public static void onItemToss(ItemTossEvent event) {
            ItemEntity itemEntity = event.getEntity();
            if (itemEntity.getItem().is(Items.NETHERITE_INGOT)) {
                itemEntity.getPersistentData().putBoolean(HEATABLE_KEY, true);
            }
        }

        // Post, because an item entity only knows it is in lava after its first tick
        @SubscribeEvent
        public static void onItemEntityTick(EntityTickEvent.Post event) {
            if (!(event.getEntity() instanceof ItemEntity ingot) || ingot.level().isClientSide() || ingot.isRemoved()) {
                return;
            }

            List<Item> stages = List.of(Items.NETHERITE_INGOT, ModItems.HEATING_INGOT_1.get(), ModItems.HEATING_INGOT_2.get(),
                    ModItems.HEATING_INGOT_3.get(), ModItems.MOLTEN_INGOT.get());
            ItemStack stack = ingot.getItem();
            int stage = stages.indexOf(stack.getItem());
            CompoundTag data = ingot.getPersistentData();

            // Not an ingot, already molten, or a netherite ingot which wasn't thrown by a player
            if (stage < 0 || stage == stages.size() - 1 || (stage == 0 && !data.getBooleanOr(HEATABLE_KEY, false))) {
                return;
            }

            if (!ingot.isInLava()) {
                if (stage > 0 || data.contains(HEAT_KEY)) {
                    // Cooled down
                    data.remove(HEAT_KEY);
                    data.putBoolean(HEATABLE_KEY, true);
                    ingot.setItem(stack.transmuteCopy(Items.NETHERITE_INGOT));
                    ingot.setDefaultPickUpDelay();
                }
                return;
            }

            int heat = data.getIntOr(HEAT_KEY, stage * TICKS_PER_HEATING_STAGE) + 1;
            int newStage = Math.min(heat / TICKS_PER_HEATING_STAGE, stages.size() - 1);

            if (newStage == stages.size() - 1) {
                data.remove(HEAT_KEY);
                data.remove(HEATABLE_KEY);
                ingot.setNoPickUpDelay();
            } else {
                data.putInt(HEAT_KEY, heat);
                // Also prevents merging, so every stack keeps its own progress
                ingot.setNeverPickUp();
            }

            if (newStage != stage) {
                ingot.setItem(stack.transmuteCopy(stages.get(newStage)));
            }
        }

        @SubscribeEvent
        public static void onItemExpire(ItemExpireEvent event) {
            ItemEntity itemEntity = event.getEntity();
            if (itemEntity.isInLava()) {
                Item item = itemEntity.getItem().getItem();
                if (item == Items.NETHERITE_INGOT ||
                    item == ModItems.MOLTEN_INGOT.get() ||
                    item == ModItems.HEATING_INGOT_1.get() ||
                    item == ModItems.HEATING_INGOT_2.get() ||
                    item == ModItems.HEATING_INGOT_3.get()) {
                    event.addExtraLife(1000);
                }
            }
        }
    
        @SubscribeEvent
        public static void onPreItemEntityPickup(ItemEntityPickupEvent.Pre event) {
            Item item = event.getItemEntity().getItem().getItem();
            if (item == ModItems.HEATING_INGOT_1.get() ||
                item == ModItems.HEATING_INGOT_2.get() ||
                item == ModItems.HEATING_INGOT_3.get()) {
                event.setCanPickup(TriState.FALSE);
            }
        }
        // A Dragon Egg set on a Block of Molten starts to hatch, and the dragon will belong to whoever put it there
        @SubscribeEvent(priority = EventPriority.LOWEST)
        public static void onDragonEggPlaced(BlockEvent.EntityPlaceEvent event) {
            LevelAccessor level = event.getLevel();
            BlockPos pos = event.getPos();
            if (level.isClientSide() || !(event.getEntity() instanceof Player player)
                    || !event.getPlacedBlock().is(Blocks.DRAGON_EGG)
                    || !level.getBlockState(pos.below()).is(ModBlocks.MOLTEN_BLOCK.get())) {
                return;
            }

            level.setBlock(pos, ModBlocks.HATCHING_DRAGON_EGG.get().defaultBlockState(), Block.UPDATE_ALL);
            if (level.getBlockEntity(pos) instanceof HatchingDragonEggBlockEntity egg) {
                egg.setOwner(player.getUUID());
            }
        }
    }

//    @EventBusSubscriber(modid = OresAndToolsMod.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
//    public static class ModEventBusEvents {
//
//    }
}
