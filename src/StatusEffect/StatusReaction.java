package StatusEffect;

import java.awt.image.BufferedImage;

import GameStates.PlayState;
import entities.DamageText;
import entities.Enemy;
import entities.Entity;
import entities.FlyingEnemy;
import entities.GetImageClass;
import entities.Playertest;
import entities.SoundURL;
import entities.VFXDraw;

public class StatusReaction {
    public static final String REACTION_SHATTER = "SHATTER";
    public static final String REACTION_NIGHTMARE = "NIGHTMARE";

    public static final int THERMAL_AOE_RADIUS = 120;
    public static final int VENOM_AOE_RADIUS   = 160;
    public static final int OVERLOAD_AOE_RADIUS = 150;

    private static double matchAoeScale(int aoeRadiusPx, int vfxOpaqueWidthPx) {
        return (aoeRadiusPx * 2.0) / Math.max(1, vfxOpaqueWidthPx);
    }

    /**
     * Kênh 1: Phản ứng khi 2 Status cùng tồn tại trên một Entity.
     */
    public static void onStatusApplied(StatusManager mgr, StatusEffect applied, Entity source) {
        if (mgr == null || mgr.owner == null || applied == null || !applied.active) return;
        if (mgr.reactionCooldown > 0) return;

        Entity target = mgr.owner;
        if (target.stats == null || target.stats.hp <= 0) return;
        Entity caster = (source != null) ? source : applied.source;
        double potency = applied.potencyMultiplier;

        if ((applied instanceof BurnStatus || applied instanceof FrozenStatus)
        && isActive(mgr.burn) && isActive(mgr.frozen)) {
            mgr.reactionCooldown = 25;
            mgr.burn.deactivate();
            mgr.frozen.deactivate();

            int srcDmg = getBaseDmg(caster, target);
            double tsHpDmg = Math.min(target.stats.basemaxhp * 0.10, srcDmg * 1.50);
            int burst = Math.max(20, (int) Math.round((srcDmg * 0.45 + tsHpDmg) * potency));
            spawnReactionLabel(target, "THERMAL SHOCK!", new java.awt.Color(255, 165, 65));
            dealTrueReactionDamage(target, burst, true, entities.Element.FIRE);
            dealAoeReactionDamage(target, caster, THERMAL_AOE_RADIUS, (int) Math.round(burst * 0.70), true, false, 0, entities.Element.FIRE);
            if (mgr.debuff != null) {
                mgr.debuff.activate(caster, target, 240);
            }
            double scale = matchAoeScale(THERMAL_AOE_RADIUS, 82);
            spawnReactionVfx(target, new GetImageClass().loadReactionThermal(), scale, 1.0, SoundURL.REACTION_THERMAL_SHOCK, 8, 8);
            return;
        }

        if ((applied instanceof PoisonStatus || applied instanceof BurnStatus)
        && isActive(mgr.poison) && isActive(mgr.burn)) {
            mgr.reactionCooldown = 25;
            int remainingTicks = Math.max(60, mgr.poison.accumulateactivetime);
            int ticksLeft = Math.max(1, remainingTicks / Math.max(1, mgr.poison.tickInterval));
            int srcDmg = getBaseDmg(caster, target);
            double vdHpDmg = Math.min(target.stats.basemaxhp * mgr.poison.maxHpPercentPerTick, srcDmg * 0.60);
            int perTick = Math.max(mgr.poison.flatDamagePerTick,
            (int) Math.round((srcDmg * mgr.poison.sourceDmgPercent + vdHpDmg) * potency));
            int burst = Math.max(25, (int) Math.round(ticksLeft * perTick * 1.35));
            mgr.poison.deactivate();

            spawnReactionLabel(target, "VENOM DETONATE!", entities.Element.POISON.color);
            dealTrueReactionDamage(target, burst, true, entities.Element.POISON);
            dealAoeReactionDamage(target, caster, VENOM_AOE_RADIUS, (int) Math.round(burst * 0.75), true, true, 0, entities.Element.POISON);
            double scale = matchAoeScale(VENOM_AOE_RADIUS, 122);
            spawnReactionVfx(target, new GetImageClass().loadReactionVenom(), scale, 1.0, SoundURL.REACTION_VENOM_DETONATE, 7, 7);
            return;
        }

        if ((applied instanceof JudgmentStatus || applied instanceof CurseStatus)
        && isActive(mgr.judgment) && isActive(mgr.curse)) {
            mgr.reactionCooldown = 25;
            mgr.judgment.deactivate();
            mgr.curse.deactivate();

            int srcDmg = getBaseDmg(caster, target);
            int missingHp = Math.max(0, target.stats.basemaxhp - target.stats.hp);
            boolean lowHpCrit = target.stats.hp * 4 <= target.stats.basemaxhp;
            double deHpDmg = Math.min(missingHp * 0.12, srcDmg * 1.80);
            double dmg = (srcDmg * 0.80 + deHpDmg) * potency;
            if (lowHpCrit && caster != null && caster.stats != null) {
                dmg *= Math.max(1.5, caster.stats.critSeverity);
            }
            spawnReactionLabel(target, "DIVINE EXECUTION!", entities.Element.HOLY.color);
            dealTrueReactionDamage(target, Math.max(30, (int) Math.round(dmg)), true, entities.Element.HOLY);
            spawnReactionVfx(target, new GetImageClass().loadReactionDivine(), 1.6, 1.0, SoundURL.REACTION_DIVINE_EXECUTION, 9, 9);
            return;
        }

        if ((applied instanceof StunStatus || applied instanceof BurnStatus || applied instanceof JudgmentStatus)
        && isActive(mgr.stun) && (isActive(mgr.burn) || isActive(mgr.judgment))) {
            mgr.reactionCooldown = 30;
            mgr.stun.accumulateactivetime = Math.min(mgr.stun.MAX_ACTIVE_TIME, mgr.stun.accumulateactivetime + 30);
            int shockDmg = Math.max(15, (int) Math.round(getBaseDmg(caster, target) * 0.35 * potency));
            spawnReactionLabel(target, "OVERLOAD!", entities.Element.LIGHTNING.color);
            dealTrueReactionDamage(target, shockDmg, false, entities.Element.LIGHTNING);
            dealAoeReactionDamage(target, caster, OVERLOAD_AOE_RADIUS, shockDmg, false, false, 14, entities.Element.LIGHTNING);
            double scale = matchAoeScale(OVERLOAD_AOE_RADIUS, 100);
            spawnReactionVfx(target, new GetImageClass().loadReactionOverload(), scale, 1.0, SoundURL.REACTION_OVERLOAD, 7, 7);
            return;
        }

        if (((applied instanceof NatureStatus || applied instanceof HealStatus) && isActive(mgr.nature) && isActive(mgr.heal))
        || ((applied instanceof ShieldStatus || applied instanceof BuffStatus) && isActive(mgr.shield) && isActive(mgr.buff))) {
            mgr.reactionCooldown = 45;
            cleanseOneDebuff(mgr);
            int healAmt = Math.max(15, (int) Math.round(target.stats.basemaxhp * 0.10));
            target.stats.hp = Math.min(target.stats.basemaxhp, target.stats.hp + healAmt);
            if (target.stats.maxenergyshield > 0) {
                int shieldAmt = Math.max(10, (int) Math.round(target.stats.maxenergyshield * 0.15));
                target.stats.energyshield = Math.min(target.stats.maxenergyshield, target.stats.energyshield + shieldAmt);
            }
            spawnReactionLabel(target, "SANCTUARY!", new java.awt.Color(125, 250, 195));
            spawnReactionVfx(target, new GetImageClass().loadReactionSanctuary(), 1.6, 1.0, SoundURL.REACTION_SANCTUARY, 0, 0);
        }
    }

    /**
     * Kênh 2: Phản ứng khi đòn đánh va chạm Status (được đánh dấu từ DamageCal.dmgCalFunc).
     */
    public static void onHitReaction(Entity attacker, Entity target, String reactionType) {
        if (target == null || target.statusmng == null || reactionType == null) return;
        StatusManager mgr = target.statusmng;

        if (REACTION_SHATTER.equals(reactionType) && isActive(mgr.frozen)) {
            mgr.frozen.deactivate();
            if (mgr.debuff != null) {
                mgr.debuff.activate(attacker, target, 240);
            }
            int scaleFactor = (target instanceof Playertest) ? 2 : Math.max(1, (int) Math.round(target.scale));
            spawnReactionLabel(target, "SHATTER!", entities.Element.ICE.color);
            spawnReactionVfx(target, new GetImageClass().loadReactionShatter(), scaleFactor * 1.35, 1.0, SoundURL.REACTION_SHATTER, 9, 9);
        } else if (REACTION_NIGHTMARE.equals(reactionType) && (isActive(mgr.sleep) || isActive(mgr.charm))) {
            if (isActive(mgr.sleep)) mgr.sleep.deactivate();
            if (isActive(mgr.charm)) mgr.charm.deactivate();
            if (mgr.curse != null) {
                mgr.curse.activate(attacker, target, 240);
            }
            spawnReactionLabel(target, "NIGHTMARE!", entities.Element.DARK.color);
            spawnReactionVfx(target, new GetImageClass().loadReactionNightmare(), 1.5, 1.0, SoundURL.REACTION_NIGHTMARE, 8, 8);
        }
    }

    private static boolean isActive(StatusEffect se) {
        return se != null && se.active;
    }

    private static int getBaseDmg(Entity caster, Entity target) {
        if (caster != null && caster.stats != null) return Math.max(1, caster.stats.basedamage);
        if (target != null && target.stats != null) return Math.max(1, target.stats.basedamage);
        return 1;
    }

    private static void cleanseOneDebuff(StatusManager mgr) {
        if (mgr.allStatuses == null) return;
        for (StatusEffect se : mgr.allStatuses) {
            if (se != null && se.active && se.isDebuff) {
                se.deactivate();
                return;
            }
        }
    }

    private static void spawnReactionLabel(Entity target, String label, java.awt.Color color) {
        if (target == null || target.gp == null || target.gp.smg == null
        || !(target.gp.smg.currentstate instanceof PlayState ps)) return;
        int tx = (target.collisionbox != null) ? target.centerX : target.x;
        int ty = (target.collisionbox != null) ? (target.collisionbox.y - 36) : (target.y - 120);
        ps.dmgtext.add(new DamageText(tx, ty, label, color, 26, true, target.gp));
    }

    private static void dealAoeReactionDamage(Entity origin, Entity caster, int radius, int aoeDmg,
    boolean isCritText, boolean applyPoison, int knockbackForce, entities.Element element) {
        if (origin.gp == null || origin.gp.smg == null || !(origin.gp.smg.currentstate instanceof PlayState ps)) return;
        int r2 = radius * radius;
        for (Entity e : ps.enemyList) {
            if (e == null || e == origin || !e.active || e.stats == null || e.stats.hp <= 0) continue;
            if (origin instanceof Playertest && !(e instanceof Enemy)) continue;
            int dx = e.centerX - origin.centerX;
            int dy = e.centerY - origin.centerY;
            if (dx * dx + dy * dy <= r2) {
                if (aoeDmg > 0) {
                    dealTrueReactionDamage(e, aoeDmg, isCritText, element);
                }
                if (applyPoison && e.statusmng != null && e.statusmng.poison != null) {
                    e.statusmng.poison.activate(caster, e, 240);
                }
                if (knockbackForce > 0) {
                    e.knockbackVelocity = (dx >= 0) ? knockbackForce : -knockbackForce;
                }
            }
        }
    }

    private static void dealTrueReactionDamage(Entity target, int dmg, boolean isCritText, entities.Element element) {
        if (target == null || target.stats == null || target.stats.hp <= 0) return;
        int finalDmg = Math.max(1, dmg);

        if (target.stats.energyshield > 0) {
            int remain = finalDmg - target.stats.energyshield;
            if (remain > 0) {
                target.stats.energyshield = 0;
                target.stats.hp = Math.max(0, target.stats.hp - remain);
            } else {
                target.stats.energyshield -= finalDmg;
            }
        } else {
            target.stats.hp = Math.max(0, target.stats.hp - finalDmg);
        }

        if (target.gp != null && target.gp.smg != null && target.gp.smg.currentstate instanceof PlayState ps) {
            int tx = (target.collisionbox != null) ? target.centerX : target.x;
            int ty = (target.collisionbox != null) ? (target.collisionbox.y - 10) : (target.y - 95);
            ps.dmgtext.add(new DamageText(tx, ty, finalDmg, isCritText, false, element, target.gp));
        }

        if (target.stats.hp <= 0) {
            if (target instanceof FlyingEnemy fe) {
                fe.transitionState(FlyingEnemy.FlyingState.FLY_TO_FALL);
            } else if (target.deadstate != null) {
                target.changeState(target.deadstate);
            }
        }
    }

    private static void spawnReactionVfx(Entity target, BufferedImage[] frames, double scale, double speed, int soundId, int shakeTime, int shakeIntensity) {
        if (target == null || target.gp == null) return;
        if (soundId >= 0) {
            target.gp.playSound(soundId);
        }
        if (shakeTime > 0 && shakeIntensity > 0) {
            target.gp.triggerCameraShake(shakeTime, shakeIntensity, true, true);
        }
        if (frames != null && frames.length > 0 && frames[0] != null
        && target.gp.smg != null && target.gp.smg.currentstate instanceof PlayState ps) {
            VFXDraw vfx = new VFXDraw(0, 0, target.centerX, target.centerY, frames, target, target.gp);
            vfx.vfxscale = 1.0;
            vfx.drawScale = scale;
            vfx.ignoreEntityScale = true;
            vfx.speed = speed;
            vfx.followentity = true;
            ps.forevfx.add(vfx);
        }
    }
}
