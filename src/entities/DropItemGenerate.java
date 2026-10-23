package entities;

import GameStates.PlayState;
import items.ItemRegistry;

public class DropItemGenerate {
    final static java.util.Random rand = new java.util.Random();
    static public void dropLoot(int monsterLevel, int spawnX, int spawnY, PlayState playState) {
    grantMonsterExp(monsterLevel , playState.player );
    int baseValue = 3 + (monsterLevel * 3); 
    int variance = rand.nextInt(monsterLevel + 3); 
    int totalValue = baseValue + variance;
   // if (rand.nextInt(100) < (2 + (monsterLevel / 10))) {
   //     playState.enemyList.add(new Currency(playState.gp, spawnX, spawnY, 16, 14, Currency.currencytype.gem));
   //}
    int goldCount = 0;
    int silverCount = 0;
    int bronzeCount = 0;
    if (rand.nextInt(100) < 100) {
            
            int randomItemId = rand.nextBoolean() ? 1 : 2; 
            
            
            items.Item droppedItem = ItemRegistry.createItem(randomItemId, monsterLevel);
            
            if (droppedItem != null) {
                
                ItemDrop physicalItem = new ItemDrop(playState.gp, spawnX, spawnY, droppedItem);
                
                playState.enemyList.add(physicalItem);
            }
        }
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
    public static void grantMonsterExp(int monsterLevel, Playertest player) {
        if (player == null) return;

        double baseExp = 15.0 * Math.pow(monsterLevel, 1.35);


        double randomVariance = 0.9 + (rand.nextDouble() * 0.2);

        int finalExpDrop = (int) Math.max(1, Math.round(baseExp *  randomVariance));

        boolean isLevelUp = player.stats.gainExp(finalExpDrop , player);
        if (isLevelUp) {
            player.gp.playSound(18); 
            player.generateSparkPartical(80, player.centerX, player.centerY, player.facingleft, 35, false);
        }
    }
}
