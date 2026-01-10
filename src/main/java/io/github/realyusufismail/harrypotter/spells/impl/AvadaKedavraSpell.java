package io.github.realyusufismail.harrypotter.spells.impl;

import io.github.realyusufismail.harrypotter.spells.Spell;
import io.github.realyusufismail.harrypotter.spells.SpellType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Avada Kedavra - The Killing Curse (Unforgivable Curse)
 *
 * WARNING: This is an UNFORGIVABLE CURSE with severe consequences!
 *
 * Effects:
 * - Launches a green projectile that travels until it hits an entity
 * - Instant death on direct hit (like an arrow but unavoidable)
 * - Green particle effects
 * - Creepy lightning/thunder sound in background
 *
 * SIDE EFFECTS for the caster (to discourage careless use):
 * - Damages the caster's soul (Wither effect)
 * - Reduces max health temporarily
 * - Negative karma/reputation system
 * - Chance of attracting hostile mobs
 * - Visual corruption effects
 *
 * This spell should NOT be used carelessly!
 *
 * TODO: Full implementation pending
 */
public class AvadaKedavraSpell extends Spell {

    // Spell configuration
    private static final int MANA_COST = 100; // Very high mana cost
    private static final int SPELL_COOLDOWN = 200; // 10 seconds - very long cooldown
    private static final int MIN_WAND_POWER = 200; // Requires powerful wand (Dragon/Elder)

    // Side effect configuration
    private static final int SOUL_DAMAGE_DURATION = 600; // 30 seconds of Wither
    private static final int CORRUPTION_CHANCE = 30; // 30% chance of attracting mobs

    public AvadaKedavraSpell() {
        super("avada_kedavra", MANA_COST, SPELL_COOLDOWN, SpellType.CURSE);
    }

    @Override
    public boolean cast(Player player, Level level, HitResult hitResult) {
        if (level.isClientSide()) {
            return false;
        }

        // TODO: Check wand power requirement
        // ItemStack wandStack = player.getMainHandItem();
        // if (wandStack.getItem() instanceof WandItem wand) {
        //     int wandPower = wand.getPowerPercentage();
        //     if (wandPower < MIN_WAND_POWER) {
        //         player.displayClientMessage(
        //             Component.literal("§4Your wand is not powerful enough!"),
        //             true
        //         );
        //         return false;
        //     }
        // }

        // TODO: Warning message
        // player.displayClientMessage(
        //     Component.literal("§2§l✦ Avada Kedavra! ✦§r §4(UNFORGIVABLE CURSE!)"),
        //     false
        // );

        // TODO: Launch the killing curse projectile
        launchKillingCurseProjectile(player, level);

        // TODO: Apply side effects to caster
        applyCasterSideEffects(player, (ServerLevel) level);

        // Play creepy sounds
        playCreepySounds(level, player.position());

        // TODO: Spawn corruption particles
        spawnCorruptionParticles((ServerLevel) level, player.position());

        return true;
    }

    @Override
    public void playEffects(Player player, Level level) {
        // TODO: Client-side visual effects
        // Spawn green particles
        // Play whooshing sound
    }

    /**
     * Launch the green projectile that travels until it hits an entity.
     * Similar to arrow mechanics but with custom behavior.
     *
     * TODO: Implementation pending
     * - Create KillingCurseProjectile entity
     * - Set velocity and direction
     * - Add green particle trail
     * - Make it travel until it hits entity or block
     */
    private void launchKillingCurseProjectile(Player player, Level level) {
        // TODO: Create custom projectile entity
        // KillingCurseProjectile projectile = new KillingCurseProjectile(level, player);
        // projectile.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 2.0F, 0.0F);
        // level.addFreshEntity(projectile);

        // TODO: Spawn green particles along projectile path
        // Vec3 lookVec = player.getLookAngle();
        // Vec3 startPos = player.getEyePosition();
        // for (int i = 0; i < 20; i++) {
        //     Vec3 particlePos = startPos.add(lookVec.scale(i * 0.5));
        //     ((ServerLevel) level).sendParticles(
        //         ParticleTypes.SOUL_FIRE_FLAME, // Green-ish particles
        //         particlePos.x, particlePos.y, particlePos.z,
        //         5, 0.1, 0.1, 0.1, 0.02
        //     );
        // }
    }

    /**
     * Apply negative side effects to the caster for using an Unforgivable Curse.
     * This makes players think twice before using it!
     *
     * TODO: Implement all side effects
     * - Soul damage (Wither effect for 30 seconds)
     * - Temporary max health reduction (-2 hearts)
     * - Dark magic karma increase
     * - Chance to attract hostile mobs
     * - Visual corruption (darkened screen, particles)
     */
    private void applyCasterSideEffects(Player player, ServerLevel level) {
        // Warning about consequences
        // player.displayClientMessage(
        //     Component.literal("§8§oYou feel your soul darken..."),
        //     true
        // );

        // TODO: Soul damage - Wither effect
        // MobEffectInstance witherEffect = new MobEffectInstance(
        //     MobEffects.WITHER,
        //     SOUL_DAMAGE_DURATION,
        //     1, // Level 2 Wither
        //     false,
        //     true
        // );
        // player.addEffect(witherEffect);

        // TODO: Temporary max health reduction
        // AttributeInstance maxHealth = player.getAttribute(Attributes.MAX_HEALTH);
        // if (maxHealth != null) {
        //     maxHealth.addTransientModifier(new AttributeModifier(
        //         ResourceLocation.fromNamespaceAndPath("harrypottermod", "avada_kedavra_curse"),
        //         -4.0, // Lose 2 hearts
        //         AttributeModifier.Operation.ADD_VALUE
        //     ));
        // }

        // TODO: Karma/reputation decrease
        // player.getData(DARK_MAGIC_KARMA).set(player.getData(DARK_MAGIC_KARMA).get() + 10);

        // TODO: Chance to attract hostile mobs
        // if (level.random.nextInt(100) < CORRUPTION_CHANCE) {
        //     attractDarkCreatures(player, level);
        // }
    }

    /**
     * Play creepy ambient sounds to make the spell feel dark and dangerous.
     */
    private void playCreepySounds(Level level, Vec3 position) {
        // Lightning/thunder sound in background
        level.playSound(
            null,
            position.x, position.y, position.z,
            SoundEvents.LIGHTNING_BOLT_THUNDER,
            SoundSource.PLAYERS,
            0.3F, // Quiet, ambient
            0.8F  // Lower pitch for creepiness
        );

        // TODO: Add custom "Avada Kedavra" voice sound effect
        // level.playSound(
        //     null,
        //     position.x, position.y, position.z,
        //     HarryPotterSoundsInit.AVADA_KEDAVRA_CAST.get(),
        //     SoundSource.PLAYERS,
        //     1.0F,
        //     1.0F
        // );

        // Eerie wind/whisper sound
        level.playSound(
            null,
            position.x, position.y, position.z,
            SoundEvents.SOUL_ESCAPE,
            SoundSource.PLAYERS,
            0.5F,
            0.7F
        );
    }

    /**
     * Spawn dark corruption particles around the caster.
     *
     * TODO: Implementation pending
     * - Green soul fire particles
     * - Black smoke
     * - Dark aura effect
     */
    private void spawnCorruptionParticles(ServerLevel level, Vec3 position) {
        // TODO: Spawn dark particles around player
        // level.sendParticles(
        //     ParticleTypes.SOUL_FIRE_FLAME,
        //     position.x, position.y + 1.0, position.z,
        //     20, 0.5, 0.5, 0.5, 0.1
        // );

        // TODO: Black smoke particles
        // level.sendParticles(
        //     ParticleTypes.LARGE_SMOKE,
        //     position.x, position.y, position.z,
        //     10, 0.3, 0.3, 0.3, 0.05
        // );
    }

    /**
     * Attract dark creatures to the player as punishment for using dark magic.
     *
     * TODO: Implementation pending
     * - Spawn phantoms, vexes, or wither skeletons nearby
     * - Make them aggressive toward the caster
     * - Add visual warning effects
     */
    private void attractDarkCreatures(Player player, ServerLevel level) {
        // TODO: Spawn hostile mobs nearby
        // List<EntityType<?>> darkCreatures = List.of(
        //     EntityType.PHANTOM,
        //     EntityType.VEX,
        //     EntityType.WITHER_SKELETON
        // );
        //
        // EntityType<?> creatureType = darkCreatures.get(level.random.nextInt(darkCreatures.size()));
        // Vec3 spawnPos = player.position().add(
        //     level.random.nextInt(10) - 5,
        //     0,
        //     level.random.nextInt(10) - 5
        // );
        //
        // Entity creature = creatureType.create(level);
        // if (creature != null) {
        //     creature.moveTo(spawnPos);
        //     level.addFreshEntity(creature);
        // }
    }
}

