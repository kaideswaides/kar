package com.example.stalker;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class StalkerEntity extends Monster {
    private int stared, attackCooldown, soundTimer = 100, mimicTimer = 300, life;

    public StalkerEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 40).add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.ATTACK_DAMAGE, 7).add(Attributes.FOLLOW_RANGE, 64);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide || !isAlive()) return;
        if (++life > 6000) { discard(); return; }
        Player p = level().getNearestPlayer(this, 64);
        if (p == null || p.isCreative() || p.isSpectator()) { getNavigation().stop(); return; }

        getLookControl().setLookAt(p, 60, 60);
        if (attackCooldown > 0) attackCooldown--;

        if (isWatchedBy(p)) {
            // Freeze while seen. Stare for 3 seconds and it vanishes.
            getNavigation().stop();
            setDeltaMovement(0, getDeltaMovement().y, 0);
            if (++stared > 60) {
                play(StalkerMod.GIGGLE.get());
                discard();
                return;
            }
        } else {
            stared = 0;
            double dist = distanceTo(p);
            if (life % 10 == 0) getNavigation().moveTo(p, dist > 12 ? 1.15 : 0.8);
            if (dist < 2 && attackCooldown == 0 && hasLineOfSight(p)) {
                play(StalkerMod.GIGGLE.get());
                doHurtTarget(p);
                attackCooldown = 40;
            }
        }

        if (--soundTimer <= 0) {
            play(random.nextBoolean() ? StalkerMod.WHISPER.get() : StalkerMod.BREATH.get());
            soundTimer = 160 + random.nextInt(240);
        }
        if (--mimicTimer <= 0) {
            VoicePlugin.mimic(this, p.getUUID());
            mimicTimer = 300 + random.nextInt(500);
        }
    }

    private boolean isWatchedBy(Player p) {
        Vec3 toMe = getEyePosition().subtract(p.getEyePosition()).normalize();
        return p.getViewVector(1).normalize().dot(toMe) > 0.6 && p.hasLineOfSight(this);
    }

    private void play(SoundEvent s) {
        level().playSound(null, getX(), getY(), getZ(), s, SoundSource.HOSTILE, 1.2F, 0.9F + random.nextFloat() * 0.2F);
    }
}
