package com.nightmarecore.entity;

import net.minecraft.world.entity.ai.goal.ZombieAttackGoal;

/**
 * Vanilla zombie melee goal with a configurable cooldown. MeleeAttackGoal's
 * cooldown is hard-coded to 20 ticks; overriding the timing hooks lets the
 * Skull variant hit slower (or faster) using its own config value.
 */
public class NightmareAttackGoal extends ZombieAttackGoal {

    private final NightmareEntity nightmare;
    private int cooldown;

    public NightmareAttackGoal(NightmareEntity zombie, double speedModifier,
                               boolean followingTargetEvenIfNotSeen) {
        super(zombie, speedModifier, followingTargetEvenIfNotSeen);
        this.nightmare = zombie;
    }

    @Override
    public void tick() {
        if (this.cooldown > 0) {
            this.cooldown--;
        }
        super.tick();
    }

    @Override
    protected boolean isTimeToAttack() {
        return this.cooldown <= 0;
    }

    @Override
    protected int getTicksUntilNextAttack() {
        return this.cooldown;
    }

    @Override
    protected int getAttackInterval() {
        return this.adjustedTickDelay(this.nightmare.attackIntervalTicks());
    }

    @Override
    protected void resetAttackCooldown() {
        this.cooldown = this.adjustedTickDelay(this.nightmare.attackIntervalTicks());
    }
}
