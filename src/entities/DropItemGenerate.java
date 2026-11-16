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

        grantMonsterExp(monsterLevel, playState.player);

        // 1. Rớt tiền tệ (theo Darkrise: quái thường ~75% rớt bạc/xu, Elite/Boss 100%)
        double coinChance = switch (tier) {
            case NORMAL -> 0.75;
            case DEFECTIVE -> 0.90;
            case ELITE, BOSS -> 1.00;
        };
        if (rand.nextDouble() < coinChance) {
            double coinTierMult = switch (tier) {
                case NORMAL -> 1.0;
                case DEFECTIVE -> 1.8;
                case ELITE -> 2.5;
                case BOSS -> 5.0;
            };
            int baseValue = 3 + (monsterLevel * 3);
            int variance = rand.nextInt(monsterLevel + 3);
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

        // Rớt Gem tiền tệ: tính tổng Gem theo bậc quái + cấp độ rồi quy đổi thành các object GemTier
        int gemChance = switch (tier) {
            case NORMAL -> 12 + (monsterLevel / 10);
            case DEFECTIVE -> 45 + (monsterLevel / 6);
            case ELITE -> 85;
            case BOSS -> 100;
        };
        if (rand.nextInt(100) < Math.min(100, gemChance)) {
            int totalGems = switch (tier) {
                case NORMAL -> 1 + rand.nextInt(Math.max(1, 2 + monsterLevel / 12));
                case DEFECTIVE -> 4 + rand.nextInt(Math.max(2, 6 + monsterLevel / 6));
                case ELITE -> 12 + rand.nextInt(Math.max(4, 15 + monsterLevel / 4));
                case BOSS -> 55 + rand.nextInt(Math.max(10, 65 + monsterLevel));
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

        // 2. Rớt vật phẩm từ dải ID của currentMap theo trọng số độ hiếm kiểu Darkrise
        if (currentMap == null || currentMap.dropItemPool == null || currentMap.dropItemPool.length == 0) {
            return;
        }

        int rollAttempts = switch (tier) {
            case NORMAL -> 1;
            case DEFECTIVE -> 2;
            case ELITE -> 2;
            case BOSS -> 3;
        };
        double dropChance = switch (tier) {
            case NORMAL -> 0.22;
            case DEFECTIVE -> 0.45;
            case ELITE -> 0.75;
            case BOSS -> 1.00;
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
        if (player == null || !player.isAlive()) return;

        double baseExp = 15.0 * Math.pow(monsterLevel, 1.35);
        double randomVariance = 0.9 + (rand.nextDouble() * 0.2);
        int finalExpDrop = (int) Math.max(1, Math.round(baseExp * randomVariance));

        boolean isLevelUp = player.stats.gainExp(finalExpDrop, player);
        if (isLevelUp) {
            player.gp.playSound(SoundURL.LEVEL_UP);
        }
    }
}
