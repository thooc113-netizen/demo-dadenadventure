package entities;

import GameStates.PlayState;
import Map.Map;
import entities.Enemy.EnemyTier;
import items.Item;
import items.ItemRegistry;
import items.Rarity;

public class DropItemGenerate {
    final static java.util.Random rand = new java.util.Random();
    private static Map currentMap;

    public static void setCurrentMap(Map map) {
        currentMap = map;
    }

    public static Map getCurrentMap() {
        return currentMap;
    }

    public static void dropLoot(int monsterLevel, int spawnX, int spawnY, PlayState playState) {
        dropLoot(monsterLevel, EnemyTier.NORMAL, spawnX, spawnY, playState);
    }

    public static void dropLoot(int monsterLevel, EnemyTier tier, int spawnX, int spawnY, PlayState playState) {
        if (playState == null) return;
        if (playState.currentmap != null) {
            currentMap = playState.currentmap;
        }
        if (tier == null) {
            tier = EnemyTier.NORMAL;
        }

        grantMonsterExp(monsterLevel, tier, spawnX, spawnY, playState);

        double coinChance = switch (tier) {
            case NORMAL -> 0.75;
            case DEFECTIVE -> 0.90;
            case ELITE, BOSS -> 1.00;
        };
        if (rand.nextDouble() < coinChance) {
            double coinTierMult = switch (tier) {
                case NORMAL -> 1.0;
                case DEFECTIVE -> 2.0;
                case ELITE -> 3.2;
                case BOSS -> 7.0;
            };
            int baseValue = 6 + (monsterLevel * 5);
            int variance = rand.nextInt(monsterLevel + 4);
            int totalValue = (int) Math.round((baseValue + variance) * coinTierMult);

            int goldCount = 0;
            int silverCount = 0;
            int bronzeCount = 0;

            while (totalValue > 0) {
                if (totalValue >= 100) {
                    if (rand.nextInt(100) < 80) {
                        goldCount++;
                        totalValue -= 100;
                    } else {
                        silverCount += 10;
                        totalValue -= 100;
                    }
                } else if (totalValue >= 10) {
                    if (rand.nextInt(100) < 80) {
                        silverCount++;
                        totalValue -= 10;
                    } else {
                        bronzeCount += 5;
                        totalValue -= 5;
                    }
                } else {
                    bronzeCount += totalValue;
                    totalValue = 0;
                }
            }

            if (bronzeCount > 15) {
                silverCount += (bronzeCount / 10);
                bronzeCount = (bronzeCount % 10);
            }

            for (int i = 0; i < goldCount; i++) {
                playState.enemyList.add(new Currency(playState.gp, spawnX, spawnY, 16, 14, Currency.currencytype.gold));
            }
            for (int i = 0; i < silverCount; i++) {
                playState.enemyList.add(new Currency(playState.gp, spawnX, spawnY, 16, 14, Currency.currencytype.silver));
            }
            for (int i = 0; i < bronzeCount; i++) {
                playState.enemyList.add(new Currency(playState.gp, spawnX, spawnY, 16, 14, Currency.currencytype.bronze));
            }
        }

        int gemChance = switch (tier) {
            case NORMAL -> 12 + (monsterLevel / 10);
            case DEFECTIVE -> 45 + (monsterLevel / 6);
            case ELITE -> 85;
            case BOSS -> 100;
        };
        if (rand.nextInt(100) < Math.min(100, gemChance)) {
            int totalGems = switch (tier) {
                case NORMAL -> 1 + rand.nextInt(Math.max(1, 1 + monsterLevel / 15));
                case DEFECTIVE -> 2 + rand.nextInt(Math.max(2, 3 + monsterLevel / 8));
                case ELITE -> 6 + rand.nextInt(Math.max(3, 8 + monsterLevel / 5));
                case BOSS -> 22 + rand.nextInt(Math.max(8, 20 + monsterLevel / 2));
            };

            int chestCount = 0;
            int pouchCount = 0;
            int largeCount = 0;
            int smallCount = 0;

            while (totalGems > 0) {
                if (totalGems >= 100) {
                    if (rand.nextInt(100) < 75) {
                        chestCount++;
                    } else {
                        pouchCount += 2;
                    }
                    totalGems -= 100;
                } else if (totalGems >= 50) {
                    if (rand.nextInt(100) < 80) {
                        pouchCount++;
                        totalGems -= 50;
                    } else {
                        largeCount += 5;
                        totalGems -= 50;
                    }
                } else if (totalGems >= 10) {
                    if (rand.nextInt(100) < 80) {
                        largeCount++;
                        totalGems -= 10;
                    } else {
                        smallCount += 5;
                        totalGems -= 5;
                    }
                } else {
                    smallCount += totalGems;
                    totalGems = 0;
                }
            }

            if (smallCount > 10) {
                largeCount += (smallCount / 10);
                smallCount = (smallCount % 10);
            }

            for (int i = 0; i < chestCount; i++) {
                playState.enemyList.add(new Gem(playState.gp, spawnX, spawnY, 16, 16, Gem.GemTier.GEM_CHEST));
            }
            for (int i = 0; i < pouchCount; i++) {
                playState.enemyList.add(new Gem(playState.gp, spawnX, spawnY, 16, 16, Gem.GemTier.GEM_POUCH));
            }
            for (int i = 0; i < largeCount; i++) {
                playState.enemyList.add(new Gem(playState.gp, spawnX, spawnY, 16, 16, Gem.GemTier.LARGE_GEM));
            }
            for (int i = 0; i < smallCount; i++) {
                playState.enemyList.add(new Gem(playState.gp, spawnX, spawnY, 16, 16, Gem.GemTier.SMALL_GEM));
            }
        }

        int biomeMatId = getBiomeMaterialId(currentMap);
        if (biomeMatId > 0) {
            double biomeMatChance = switch (tier) {
                case NORMAL -> 0.08;
                case DEFECTIVE -> 0.25;
                case ELITE -> 0.65;
                case BOSS -> 1.00;
            };
            if (rand.nextDouble() < biomeMatChance) {
                int matQty = switch (tier) {
                    case NORMAL -> 1;
                    case DEFECTIVE -> 1;
                    case ELITE -> 1 + rand.nextInt(2);
                    case BOSS -> 3 + rand.nextInt(3);
                };
                Item matItem = ItemRegistry.createItem(biomeMatId, monsterLevel);
                if (matItem instanceof items.Material m) {
                    m.count = matQty;
                    playState.enemyList.add(new ItemDrop(playState.gp, spawnX, spawnY, m));
                }
            }
        }

        if (currentMap == null || currentMap.dropItemPool == null || currentMap.dropItemPool.length == 0) {
            return;
        }

        int rollAttempts = switch (tier) {
            case NORMAL -> 1;
            case DEFECTIVE -> 1;
            case ELITE -> 2;
            case BOSS -> 2;
        };
        double dropChance = switch (tier) {
            case NORMAL -> 0.10;
            case DEFECTIVE -> 0.24;
            case ELITE -> 0.45;
            case BOSS -> 0.85;
        };

        for (int i = 0; i < rollAttempts; i++) {
            if (rand.nextDouble() < dropChance) {
                int pickedId = pickWeightedItemId(currentMap.dropItemPool, monsterLevel, tier, currentMap.dropQualityBonus);
                Item droppedItem = ItemRegistry.createItem(pickedId, monsterLevel);
                if (droppedItem != null) {
                    ItemDrop physicalItem = new ItemDrop(playState.gp, spawnX, spawnY, droppedItem);
                    playState.enemyList.add(physicalItem);
                }
            }
        }
    }

    public static int getBiomeMaterialId(Map map) {
        if (map == null) return -1;
        String cls = map.getClass().getSimpleName();
        if (cls.startsWith("TheBotane")) return 231;
        if (cls.startsWith("SunsetValley")) return 232;
        if (cls.startsWith("RockyPass")) return 233;
        if (cls.startsWith("Sporewood")) return 234;
        return -1;
    }

    private static int pickWeightedItemId(int[] pool, int monsterLevel, EnemyTier tier, double mapQualityBonus) {
        double[] weights = new double[pool.length];
        double totalWeight = 0.0;

        double tierQualityMult = switch (tier) {
            case NORMAL -> 1.0;
            case DEFECTIVE -> 2.0;
            case ELITE -> 3.0;
            case BOSS -> 5.0;
        } * Math.max(1.0, mapQualityBonus);

        for (int i = 0; i < pool.length; i++) {
            Item template = ItemRegistry.createItem(pool[i], monsterLevel);
            if (template == null) {
                weights[i] = 0.0;
                continue;
            }
            Rarity.rarity r = (template.rarestatus != null && template.rarestatus.rare != null)
            ? template.rarestatus.rare
            : Rarity.rarity.COMMON;

            double w = switch (r) {
                case COMMON -> 100.0;
                case UNCOMMON -> 45.0 * Math.min(2.0, 1.0 + (tierQualityMult - 1.0) * 0.25);
                case RARE -> 15.0 * tierQualityMult;
                case EPIC -> 4.0 * tierQualityMult;
                case LEGENDARY -> 1.0 * tierQualityMult;
                case MYTHIC -> 0.25 * tierQualityMult;
            };
            weights[i] = w;
            totalWeight += w;
        }

        if (totalWeight <= 0.0) {
            return pool[rand.nextInt(pool.length)];
        }

        double roll = rand.nextDouble() * totalWeight;
        double cumulative = 0.0;
        for (int i = 0; i < pool.length; i++) {
            cumulative += weights[i];
            if (roll <= cumulative) {
                return pool[i];
            }
        }
        return pool[pool.length - 1];
    }

    public static void grantMonsterExp(int monsterLevel, Playertest player) {
        grantMonsterExp(monsterLevel, EnemyTier.NORMAL, player);
    }

    public static void grantMonsterExp(int monsterLevel, EnemyTier tier, Playertest player) {
        GameStates.PlayState ps = (player != null && player.gp != null && player.gp.smg != null
        && player.gp.smg.currentstate instanceof GameStates.PlayState state) ? state : null;
        int sx = (player != null) ? player.centerX : 0;
        int sy = (player != null) ? (player.centerY - 30) : 0;
        grantMonsterExp(monsterLevel, tier, sx, sy, ps, player);
    }

    public static void grantMonsterExp(int monsterLevel, EnemyTier tier, int spawnX, int spawnY, PlayState playState) {
        grantMonsterExp(monsterLevel, tier, spawnX, spawnY, playState, playState != null ? playState.player : null);
    }

    private static void grantMonsterExp(int monsterLevel, EnemyTier tier, int spawnX, int spawnY,
    PlayState playState, Playertest player) {
        if (player == null) return;
        EnemyTier safeTier = (tier != null) ? tier : EnemyTier.NORMAL;
        double tierExpMult = switch (safeTier) {
            case NORMAL -> 1.0;
            case DEFECTIVE -> 2.0;
            case ELITE -> 3.5;
            case BOSS -> 8.0;
        };

        double baseExp = 15.0 * Math.pow(monsterLevel, 1.35) * tierExpMult;
        double randomVariance = 0.9 + (rand.nextDouble() * 0.2);
        int finalExpDrop = (int) Math.max(1, Math.round(baseExp * randomVariance));

        PlayState ps = playState;
        if (ps == null && player.gp != null && player.gp.smg != null
        && player.gp.smg.currentstate instanceof GameStates.PlayState state) {
            ps = state;
        }
        if (ps != null && ps.dmgtext != null) {
            java.awt.Color expColor = switch (safeTier) {
                case BOSS -> new java.awt.Color(255, 215, 75);
                case ELITE -> new java.awt.Color(115, 255, 195);
                default -> new java.awt.Color(110, 255, 145);
            };
            int expFontSize = (safeTier == EnemyTier.BOSS || safeTier == EnemyTier.ELITE) ? 23 : 20;
            ps.dmgtext.add(new DamageText(spawnX, spawnY - 28, "+" + finalExpDrop + " EXP",
            expColor, expFontSize, false, ps.gp));
        }

        boolean isLevelUp = player.stats.gainExp(finalExpDrop, player);
        if (isLevelUp) {
            player.gp.playSound(SoundURL.LEVEL_UP);
            if (ps != null) {
                VFXDraw levelUpVfx = new VFXDraw(0, -80, player.centerX, player.centerY,
                new GetImageClass().loadLevelUpVfx(), player, player.gp);
                levelUpVfx.followentity = true;
                levelUpVfx.speed = 1.5;
                levelUpVfx.vfxscale = 0.8;
                levelUpVfx.lit = true;
                levelUpVfx.lightradius = 160;
                levelUpVfx.color = new java.awt.Color(255, 225, 130);
                ps.forevfx.add(levelUpVfx);
                save.SaveManager.save(ps);
            }
        }
    }
}
