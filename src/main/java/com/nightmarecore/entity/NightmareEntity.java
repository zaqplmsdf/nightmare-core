package com.nightmarecore.entity;

import com.nightmarecore.Config;
import com.nightmarecore.registry.ModEntities;
import com.nightmarecore.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.ZombieAttackGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * Shared implementation for the five Nightmare variants. All stats are loaded
 * from the nightmare config; defaults intentionally match a vanilla zombie.
 */
public class NightmareEntity extends Zombie implements GeoEntity {

    public static final String NIGHTMARE_TAG = "nightmare_core:nightmare";
    /** Floating eye: roughly a 1-block cube around the ~1.05-block model. */
    public static final float EYE_HITBOX_SIZE = 1.0F;
    /** Skull and heart use the normal zombie width but only a 1-block height. */
    public static final float SHORT_VARIANT_WIDTH = 0.6F;
    public static final float SHORT_VARIANT_HEIGHT = 1.0F;
    private final AnimatableInstanceCache animationCache = GeckoLibUtil.createInstanceCache(this);
    private int biteTicks;
    @Nullable
    private LivingEntity biteTarget;

    public NightmareEntity(EntityType<NightmareEntity> type, Level level) {
        super(type, level);

        this.getPersistentData().putBoolean(NIGHTMARE_TAG, true);
        this.setPersistenceRequired();
        this.setBaby(false);
        this.setCanBreakDoors(false);
        this.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        this.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);

        var health = this.getAttribute(Attributes.MAX_HEALTH);
        if (health != null) {
            double healthValue = stats().health().get();
            health.setBaseValue(healthValue);
            this.setHealth((float) healthValue);
        }
        var speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) {
            speed.setBaseValue(stats().movementSpeed().get());
        }
        var follow = this.getAttribute(Attributes.FOLLOW_RANGE);
        if (follow != null) {
            follow.setBaseValue(stats().followRange().get());
        }
        var armor = this.getAttribute(Attributes.ARMOR);
        if (armor != null) {
            armor.setBaseValue(stats().armor().get());
        }
        var damage = this.getAttribute(Attributes.ATTACK_DAMAGE);
        if (damage != null) {
            damage.setBaseValue(damageFor(level.getDifficulty()));
        }
        if (isEye() || isSkull() || isHeart()) {
            this.refreshDimensions();
        }
        if (isEye()) {
            this.setNoGravity(true);
            this.navigation = new FlyingPathNavigation(this, level);
        }
    }

    /**
     * Replaces the vanilla zombie attack goal with one whose cooldown comes
     * from the variant's attackIntervalTicks config (Skull defaults to 40).
     */
    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.removeAllGoals(goal -> goal instanceof ZombieAttackGoal);
        this.goalSelector.addGoal(2, new NightmareAttackGoal(this, 1.0D, false));
    }

    public int attackIntervalTicks() {
        return Math.max(1, stats().attackIntervalTicks().get());
    }

    public Config.VariantStats stats() {
        if (isEye()) {
            return Config.EYE;
        }
        if (isSkull()) {
            return Config.SKULL;
        }
        if (isHeart()) {
            return Config.HEART;
        }
        if (isShadow()) {
            return Config.SHADOW;
        }
        return Config.HAND;
    }

    private boolean isEye() {
        return this.getType() == ModEntities.RIFT_NIGHTMARE.get();
    }

    private boolean isSkull() {
        return this.getType() == ModEntities.ASHEN_NIGHTMARE.get();
    }

    private boolean isHeart() {
        return this.getType() == ModEntities.TIDAL_NIGHTMARE.get();
    }

    private boolean isShadow() {
        return this.getType() == ModEntities.VIGIL_NIGHTMARE.get();
    }

    private boolean isHand() {
        return this.getType() == ModEntities.HOLLOW_NIGHTMARE.get();
    }

    public float damageFor(Difficulty difficulty) {
        return switch (difficulty) {
            case EASY -> (float) (double) stats().attackEasy().get();
            case NORMAL -> (float) (double) stats().attackNormal().get();
            case HARD -> (float) (double) stats().attackHard().get();
            default -> 0.0F;
        };
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            return;
        }

        ServerLevel serverLevel = (ServerLevel) this.level();
        if (isEye() || isSkull() || isHeart()) {
            EntityDimensions expected = this.getDimensions(this.getPose());
            if (this.getBbWidth() != expected.width || this.getBbHeight() != expected.height) {
                this.refreshDimensions();
            }
        }
        if (isEye()) {
            this.tickBite();
            this.updateFlight();
        }
        if (this.tickCount % 20 == 0 && isInSunlight()) {
            float percent = (float) (double) stats().sunlightPercent().get() / 100.0F;
            float damage = this.getMaxHealth() * percent;
            if (damage > 0.0F) {
                this.invulnerableTime = 0;
                this.hurt(this.damageSources().magic(), damage);
                serverLevel.sendParticles(ParticleTypes.FLAME,
                        this.getX(), this.getY() + this.getBbHeight() * 0.5D, this.getZ(),
                        10, 0.35D, 0.5D, 0.35D, 0.02D);
            }
        } else if (this.tickCount % 40 == 0) {
            serverLevel.sendParticles(ParticleTypes.SOUL,
                    this.getX(), this.getY() + this.getBbHeight() * 0.5D, this.getZ(),
                    1, 0.25D, 0.35D, 0.25D, 0.0D);
        }

        int rangedCooldown = Math.max(5, Config.EYE_RANGED_COOLDOWN_TICKS.get());
        if (isEye() && this.tickCount % rangedCooldown == 0) {
            LivingEntity target = this.getTarget();
            double minDistance = Config.EYE_RANGED_DISTANCE.get();
            if (target != null && target.isAlive()
                    && this.distanceToSqr(target) > minDistance * minDistance
                    && this.distanceToSqr(target) < 400.0D
                    && this.hasLineOfSight(target)) {
                this.rangedAttack(target);
            }
        }
    }

    private void rangedAttack(LivingEntity target) {
        this.triggerAnim("attack", "glare");
        NightmareProjectile projectile = new NightmareProjectile(
                this.level(), this, (float) (double) Config.EYE_PROJECTILE_DAMAGE.get());
        double dx = target.getX() - this.getX();
        double dy = target.getEyeY() - projectile.getY();
        double dz = target.getZ() - this.getZ();
        projectile.shoot(dx, dy, dz, (float) (double) Config.EYE_PROJECTILE_SPEED.get(), 0.0F);
        this.level().addFreshEntity(projectile);
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                ModSounds.NIGHTMARE_EYE_GLARE.get(), SoundSource.HOSTILE, 0.9F, 1.0F);
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        if (isEye() && !this.level().isClientSide) {
            if (this.biteTicks > 0) {
                return false;
            }
            if (target instanceof LivingEntity living) {
                this.biteTicks = 10;
                this.biteTarget = living;
                this.triggerAnim("attack", "bite");
                this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                        ModSounds.NIGHTMARE_EYE_BITE.get(), SoundSource.HOSTILE, 0.9F, 1.0F);
                return true;
            }
        }

        boolean hit = super.doHurtTarget(target);
        if (hit && isSkull() && !this.level().isClientSide) {
            this.triggerAnim("attack", "skull_attack");
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                    ModSounds.NIGHTMARE_SKULL_ATTACK.get(), SoundSource.HOSTILE, 1.0F, 1.0F);
        }
        if (hit && isShadow() && !this.level().isClientSide) {
            this.triggerAnim("attack", "shadow_attack");
        }
        if (hit && isHand() && !this.level().isClientSide) {
            this.triggerAnim("attack", "hand_attack");
        }
        if (hit && isHand() && target instanceof LivingEntity living) {
            var effect = this.getRandom().nextBoolean() ? MobEffects.POISON : MobEffects.WITHER;
            living.addEffect(new MobEffectInstance(effect, Config.HAND_EFFECT_DURATION_TICKS.get(), 0));
        }
        return hit;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean hurt = super.hurt(source, amount);
        if (hurt && this.isAlive() && !this.level().isClientSide) {
            if (isShadow()) {
                this.triggerAnim("attack", "shadow_hurt");
            } else if (isHand()) {
                this.triggerAnim("attack", "hand_hurt");
            }
        }
        return hurt;
    }

    private void tickBite() {
        if (this.biteTicks <= 0) {
            return;
        }
        if (--this.biteTicks == 0) {
            LivingEntity target = this.biteTarget;
            this.biteTarget = null;
            if (target != null && target.isAlive() && this.distanceToSqr(target) <= 16.0D) {
                super.doHurtTarget(target);
            }
        }
    }

    private void updateFlight() {
        if (this.level().isClientSide) {
            return;
        }
        BlockHitResult hit = this.level().clip(new ClipContext(
                this.position(), this.position().add(0.0D, -16.0D, 0.0D),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, this));
        if (hit.getType() == HitResult.Type.MISS) {
            return;
        }

        double floor = hit.getLocation().y;
        double minY = floor + 0.5D;
        double maxY = floor + 2.0D;
        LivingEntity target = this.getTarget();
        double desiredY = target != null ? target.getEyeY() - 0.2D : floor + 1.0D;
        desiredY = Mth.clamp(desiredY, minY, maxY);

        double dy = desiredY - this.getY();
        if (Math.abs(dy) > 0.05D) {
            double step = Mth.clamp(dy * 0.25D, -0.12D, 0.12D);
            if (this.level().noCollision(this, this.getBoundingBox().move(0.0D, step, 0.0D))) {
                this.setPos(this.getX(), this.getY() + step, this.getZ());
            }
        }
        this.setDeltaMovement(this.getDeltaMovement().x, 0.0D, this.getDeltaMovement().z);
        this.fallDistance = 0.0F;
    }

    private boolean isInSunlight() {
        return this.level().isDay()
                && this.level().canSeeSky(this.blockPosition())
                && !this.level().isClientSide;
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        if (isEye()) {
            return EntityDimensions.scalable(EYE_HITBOX_SIZE, EYE_HITBOX_SIZE);
        }
        if (isSkull() || isHeart()) {
            return EntityDimensions.scalable(SHORT_VARIANT_WIDTH, SHORT_VARIANT_HEIGHT);
        }
        return super.getDimensions(pose);
    }

    /**
     * Zombie hard-codes a 1.74-block eye height for adults, which is far above
     * the 1-block hitboxes of the eye, skull and heart. Use the visual centres
     * of those models instead (the eye's iris sits at ~0.5 blocks after its
     * renderer offset).
     */
    @Override
    protected float getStandingEyeHeight(Pose pose, EntityDimensions dimensions) {
        if (isEye() || isHeart()) {
            return 0.5F;
        }
        if (isSkull()) {
            return 0.65F;
        }
        return super.getStandingEyeHeight(pose, dimensions);
    }

    @Override
    public boolean shouldShowName() {
        return false;
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        if (target instanceof AbstractVillager) {
            target = null;
        }
        super.setTarget(target);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        if (isEye()) {
            return ModSounds.NIGHTMARE_EYE_IDLE.get();
        }
        if (isSkull()) {
            return ModSounds.NIGHTMARE_SKULL_IDLE.get();
        }
        if (isHeart()) {
            return ModSounds.NIGHTMARE_HEART_IDLE.get();
        }
        if (isHand()) {
            return SoundEvents.SPIDER_AMBIENT;
        }
        if (isShadow()) {
            return null;
        }
        return super.getAmbientSound();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        if (isEye()) {
            return ModSounds.NIGHTMARE_EYE_HURT.get();
        }
        if (isSkull()) {
            return ModSounds.NIGHTMARE_SKULL_HURT.get();
        }
        if (isHeart()) {
            return ModSounds.NIGHTMARE_HEART_HURT.get();
        }
        if (isHand()) {
            return SoundEvents.SPIDER_HURT;
        }
        if (isShadow()) {
            return null;
        }
        return super.getHurtSound(source);
    }

    @Override
    protected SoundEvent getDeathSound() {
        if (isEye()) {
            return ModSounds.NIGHTMARE_EYE_DEATH.get();
        }
        if (isSkull()) {
            return ModSounds.NIGHTMARE_SKULL_DEATH.get();
        }
        if (isHeart()) {
            return ModSounds.NIGHTMARE_HEART_DEATH.get();
        }
        if (isHand()) {
            return SoundEvents.SPIDER_DEATH;
        }
        if (isShadow()) {
            return null;
        }
        return super.getDeathSound();
    }

    @Override
    protected float getSoundVolume() {
        return isShadow() ? 0.0F : super.getSoundVolume();
    }

    @Override
    public void playSound(SoundEvent sound, float volume, float pitch) {
        if (!isShadow()) {
            super.playSound(sound, volume, pitch);
        }
    }

    @Override
    public void playSound(SoundEvent sound) {
        if (!isShadow()) {
            super.playSound(sound);
        }
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        if (isShadow()) {
            return;
        }
        if (isHand()) {
            // Use the vanilla spider step sound for the crawling hand.
            this.playSound(SoundEvents.SPIDER_STEP, 0.15F, 1.0F);
            return;
        }
        super.playStepSound(pos, state);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "movement", 5, state -> {
            if (isHeart()) {
                // Crimson Flesh Organism: a single 4-second idle loop.
                return state.setAndContinue(RawAnimation.begin().thenLoop("idle"));
            }
            if (isShadow()) {
                // Nightmare Shadow: idle loop while standing, walk loop while moving.
                return state.setAndContinue(state.isMoving()
                        ? RawAnimation.begin().thenLoop("walk")
                        : RawAnimation.begin().thenLoop("idle"));
            }
            if (isHand()) {
                // Crawling hand: idle loop while standing, walk loop while moving.
                return state.setAndContinue(state.isMoving()
                        ? RawAnimation.begin().thenLoop("walk")
                        : RawAnimation.begin().thenLoop("idle"));
            }
            if (isSkull()) {
                // Parasitic Pod model: breathing idle while standing, eight-leg
                // walk cycle while moving.
                return state.setAndContinue(state.isMoving()
                        ? RawAnimation.begin().thenLoop("walk")
                        : RawAnimation.begin().thenLoop("idle"));
            }
            return state.setAndContinue(RawAnimation.begin().thenLoop("move"));
        }));
        controllers.add(new AnimationController<>(this, "attack", 0,
                state -> PlayState.STOP)
                .triggerableAnim("glare", RawAnimation.begin().thenPlay("glare"))
                .triggerableAnim("bite", RawAnimation.begin().thenPlay("bite"))
                .triggerableAnim("skull_attack", RawAnimation.begin().thenPlay("attack"))
                .triggerableAnim("shadow_attack", RawAnimation.begin().thenPlay("attack"))
                .triggerableAnim("shadow_hurt", RawAnimation.begin().thenPlay("hurt"))
                .triggerableAnim("hand_attack", RawAnimation.begin().thenPlay("attack"))
                .triggerableAnim("hand_hurt", RawAnimation.begin().thenPlay("hurt")));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.animationCache;
    }

    @Override
    protected boolean isSunSensitive() {
        return false;
    }

    @Override
    public int getExperienceReward() {
        return 5;
    }
}
