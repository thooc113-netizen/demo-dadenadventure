package items;

import items.Equipment.EquipType;
import items.Rarity.rarity;
import items.SkillBook.booktype;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import javax.imageio.ImageIO;

import entities.StatModifier.StatType;

public class ItemRegistry {
        private static HashMap<Integer, Item> itemTemplates = new HashMap<>();

        public static void loadData() {
                // ==========================================
                // 1. COMMON EQUIPMENT (IDs 1 - 8)
                // ==========================================
                Equipment PrimaryWeaponTopSlotNotchedIronBroadswordwoodensword = new Equipment(1,
                                "Notched Iron Broadsword", EquipType.WEAPON, rarity.COMMON);
                PrimaryWeaponTopSlotNotchedIronBroadswordwoodensword.baseatkBonus = 8;
                PrimaryWeaponTopSlotNotchedIronBroadswordwoodensword.basedefBonus = 0;
                PrimaryWeaponTopSlotNotchedIronBroadswordwoodensword.basehpBonus = 10;

                Equipment SecondaryWeaponMiddleLeftSlotTemperedIronGladius = new Equipment(2, "Tempered Iron Gladius",
                                EquipType.GAUNTLET, rarity.COMMON);
                SecondaryWeaponMiddleLeftSlotTemperedIronGladius.baseatkBonus = 10;
                SecondaryWeaponMiddleLeftSlotTemperedIronGladius.basedefBonus = 0;
                SecondaryWeaponMiddleLeftSlotTemperedIronGladius.basehpBonus = 0;

                Equipment ChestArmorCenterSlotRivetedBrigandineCuirass = new Equipment(3, "Riveted Brigandine Cuirass",
                                EquipType.CHEST, rarity.COMMON);
                ChestArmorCenterSlotRivetedBrigandineCuirass.baseatkBonus = 0;
                ChestArmorCenterSlotRivetedBrigandineCuirass.basedefBonus = 10;
                ChestArmorCenterSlotRivetedBrigandineCuirass.basehpBonus = 40;

                Equipment IronNasalBarbute = new Equipment(4, "Iron Nasal Barbute", EquipType.HEAD, rarity.COMMON);
                IronNasalBarbute.baseatkBonus = 0;
                IronNasalBarbute.basedefBonus = 6;
                IronNasalBarbute.basehpBonus = 25;

                Equipment ShinnedCombatBoots = new Equipment(5, "Iron-Shinned Combat Boots", EquipType.BOOTS,
                                rarity.COMMON);
                ShinnedCombatBoots.baseatkBonus = 0;
                ShinnedCombatBoots.basedefBonus = 5;
                ShinnedCombatBoots.basehpBonus = 20;

                Equipment OakAndIronHeaterShield = new Equipment(6, "Oak & Iron Heater Shield", EquipType.SHIELD,
                                rarity.COMMON);
                OakAndIronHeaterShield.baseatkBonus = 0;
                OakAndIronHeaterShield.basedefBonus = 12;
                OakAndIronHeaterShield.basehpBonus = 30;

                Equipment HammeredIronSignet = new Equipment(7, "Hammered Iron Signet", EquipType.RING, rarity.COMMON);
                HammeredIronSignet.baseatkBonus = 4;
                HammeredIronSignet.basedefBonus = 2;
                HammeredIronSignet.basehpBonus = 15;

                Equipment EmberCrestPendant = new Equipment(8, "Ember Crest Pendant", EquipType.ARTIFACT,
                                rarity.COMMON);
                EmberCrestPendant.baseatkBonus = 3;
                EmberCrestPendant.basedefBonus = 4;
                EmberCrestPendant.basehpBonus = 25;

                // ==========================================
                // 2. UNCOMMON EQUIPMENT (IDs 9 - 16)
                // ==========================================
                Equipment GaleRuneLongsword = new Equipment(9, "Gale-Rune Longsword", EquipType.WEAPON,
                                rarity.UNCOMMON);
                GaleRuneLongsword.baseatkBonus = 16;
                GaleRuneLongsword.basedefBonus = 2;
                GaleRuneLongsword.basehpBonus = 20;

                Equipment JadeWindSabre = new Equipment(10, "Jade Wind Sabre", EquipType.GAUNTLET, rarity.UNCOMMON);
                JadeWindSabre.baseatkBonus = 19;
                JadeWindSabre.basedefBonus = 0;
                JadeWindSabre.basehpBonus = 10;

                Equipment EmeraldRangerCuirass = new Equipment(11, "Emerald Ranger Cuirass", EquipType.CHEST,
                                rarity.UNCOMMON);
                EmeraldRangerCuirass.baseatkBonus = 0;
                EmeraldRangerCuirass.basedefBonus = 18;
                EmeraldRangerCuirass.basehpBonus = 75;

                Equipment EmeraldWardenHelm = new Equipment(12, "Emerald Warden Helm", EquipType.HEAD, rarity.UNCOMMON);
                EmeraldWardenHelm.baseatkBonus = 0;
                EmeraldWardenHelm.basedefBonus = 12;
                EmeraldWardenHelm.basehpBonus = 50;

                Equipment WingedStriderGreaves = new Equipment(13, "Winged Strider Greaves", EquipType.BOOTS,
                                rarity.UNCOMMON);
                WingedStriderGreaves.baseatkBonus = 2;
                WingedStriderGreaves.basedefBonus = 10;
                WingedStriderGreaves.basehpBonus = 40;

                Equipment SilverTrimmedJadeKiteShield = new Equipment(14, "Silver-Trimmed Jade Kite Shield",
                                EquipType.SHIELD, rarity.UNCOMMON);
                SilverTrimmedJadeKiteShield.baseatkBonus = 0;
                SilverTrimmedJadeKiteShield.basedefBonus = 22;
                SilverTrimmedJadeKiteShield.basehpBonus = 60;

                Equipment ElvenEmeraldBand = new Equipment(15, "Elven Emerald Band", EquipType.RING, rarity.UNCOMMON);
                ElvenEmeraldBand.baseatkBonus = 8;
                ElvenEmeraldBand.basedefBonus = 4;
                ElvenEmeraldBand.basehpBonus = 30;

                Equipment JadeAegisTalisman = new Equipment(16, "Jade Aegis Talisman", EquipType.ARTIFACT,
                                rarity.UNCOMMON);
                JadeAegisTalisman.baseatkBonus = 6;
                JadeAegisTalisman.basedefBonus = 8;
                JadeAegisTalisman.basehpBonus = 50;

                // ==========================================
                // 3. RARE EQUIPMENT (IDs 17 - 24)
                // ==========================================
                Equipment TempestRuneblade = new Equipment(17, "Tempest Runeblade", EquipType.WEAPON, rarity.RARE);
                TempestRuneblade.baseatkBonus = 28;
                TempestRuneblade.basedefBonus = 5;
                TempestRuneblade.basehpBonus = 40;

                Equipment FrostChainSpellblade = new Equipment(18, "Frost-Chain Spellblade", EquipType.GAUNTLET,
                                rarity.RARE);
                FrostChainSpellblade.baseatkBonus = 32;
                FrostChainSpellblade.basedefBonus = 0;
                FrostChainSpellblade.basehpBonus = 25;

                Equipment ChainedSapphirePlate = new Equipment(19, "Chained Sapphire Plate", EquipType.CHEST,
                                rarity.RARE);
                ChainedSapphirePlate.baseatkBonus = 0;
                ChainedSapphirePlate.basedefBonus = 30;
                ChainedSapphirePlate.basehpBonus = 130;

                Equipment StormVisorGreathelm = new Equipment(20, "Storm-Visor Greathelm", EquipType.HEAD, rarity.RARE);
                StormVisorGreathelm.baseatkBonus = 4;
                StormVisorGreathelm.basedefBonus = 20;
                StormVisorGreathelm.basehpBonus = 85;

                Equipment RunicTempestSabatons = new Equipment(21, "Runic Tempest Sabatons", EquipType.BOOTS,
                                rarity.RARE);
                RunicTempestSabatons.baseatkBonus = 4;
                RunicTempestSabatons.basedefBonus = 18;
                RunicTempestSabatons.basehpBonus = 70;

                Equipment ChainedWardTowerShield = new Equipment(22, "Chained Ward Tower Shield", EquipType.SHIELD,
                                rarity.RARE);
                ChainedWardTowerShield.baseatkBonus = 0;
                ChainedWardTowerShield.basedefBonus = 36;
                ChainedWardTowerShield.basehpBonus = 110;

                Equipment SapphireConduitRing = new Equipment(23, "Sapphire Conduit Ring", EquipType.RING, rarity.RARE);
                SapphireConduitRing.baseatkBonus = 15;
                SapphireConduitRing.basedefBonus = 8;
                SapphireConduitRing.basehpBonus = 55;

                Equipment ArcaneWardMedallion = new Equipment(24, "Arcane Ward Medallion", EquipType.ARTIFACT,
                                rarity.RARE);
                ArcaneWardMedallion.baseatkBonus = 12;
                ArcaneWardMedallion.basedefBonus = 14;
                ArcaneWardMedallion.basehpBonus = 90;

                // ==========================================
                // 4. LEGENDARY EQUIPMENT (IDs 25 - 32)
                // ==========================================
                Equipment PhoenixSunblade = new Equipment(25, "Phoenix Sunblade", EquipType.WEAPON, rarity.LEGENDARY);
                PhoenixSunblade.baseatkBonus = 48;
                PhoenixSunblade.basedefBonus = 10;
                PhoenixSunblade.basehpBonus = 80;

                Equipment DragonscaleSunDagger = new Equipment(26, "Dragonscale Sun-Dagger", EquipType.GAUNTLET,
                                rarity.LEGENDARY);
                DragonscaleSunDagger.baseatkBonus = 54;
                DragonscaleSunDagger.basedefBonus = 5;
                DragonscaleSunDagger.basehpBonus = 50;

                Equipment PhoenixWingCuirass = new Equipment(27, "Phoenix Wing Cuirass", EquipType.CHEST,
                                rarity.LEGENDARY);
                PhoenixWingCuirass.baseatkBonus = 8;
                PhoenixWingCuirass.basedefBonus = 50;
                PhoenixWingCuirass.basehpBonus = 220;

                Equipment WingedSunlordGreathelm = new Equipment(28, "Winged Sunlord Greathelm", EquipType.HEAD,
                                rarity.LEGENDARY);
                WingedSunlordGreathelm.baseatkBonus = 8;
                WingedSunlordGreathelm.basedefBonus = 35;
                WingedSunlordGreathelm.basehpBonus = 150;

                Equipment DragonscalePhoenixSabatons = new Equipment(29, "Dragonscale Phoenix Sabatons",
                                EquipType.BOOTS, rarity.LEGENDARY);
                DragonscalePhoenixSabatons.baseatkBonus = 8;
                DragonscalePhoenixSabatons.basedefBonus = 30;
                DragonscalePhoenixSabatons.basehpBonus = 120;

                Equipment SolarAegisBulwark = new Equipment(30, "Solar Aegis Bulwark", EquipType.SHIELD,
                                rarity.LEGENDARY);
                SolarAegisBulwark.baseatkBonus = 5;
                SolarAegisBulwark.basedefBonus = 60;
                SolarAegisBulwark.basehpBonus = 190;

                Equipment SignetOfTheSolarPhoenix = new Equipment(31, "Signet of the Solar Phoenix", EquipType.RING,
                                rarity.LEGENDARY);
                SignetOfTheSolarPhoenix.baseatkBonus = 26;
                SignetOfTheSolarPhoenix.basedefBonus = 14;
                SignetOfTheSolarPhoenix.basehpBonus = 100;

                Equipment TalismanOfTheUndyingSun = new Equipment(32, "Talisman of the Undying Sun", EquipType.ARTIFACT,
                                rarity.LEGENDARY);
                TalismanOfTheUndyingSun.baseatkBonus = 20;
                TalismanOfTheUndyingSun.basedefBonus = 25;
                TalismanOfTheUndyingSun.basehpBonus = 160;

                // ==========================================
                // 5. MYTHIC EQUIPMENT (IDs 33 - 40)
                // ==========================================
                Equipment DreadbladeOfTheAwakenedEye = new Equipment(33, "Dreadblade of the Awakened Eye",
                                EquipType.WEAPON, rarity.MYTHIC);
                DreadbladeOfTheAwakenedEye.baseatkBonus = 80;
                DreadbladeOfTheAwakenedEye.basedefBonus = 18;
                DreadbladeOfTheAwakenedEye.basehpBonus = 140;

                Equipment SpectralChainedTwinfang = new Equipment(34, "Spectral-Chained Twinfang", EquipType.GAUNTLET,
                                rarity.MYTHIC);
                SpectralChainedTwinfang.baseatkBonus = 90;
                SpectralChainedTwinfang.basedefBonus = 10;
                SpectralChainedTwinfang.basehpBonus = 100;

                Equipment AbyssalOverlordCuirass = new Equipment(35, "Abyssal Overlord Cuirass", EquipType.CHEST,
                                rarity.MYTHIC);
                AbyssalOverlordCuirass.baseatkBonus = 15;
                AbyssalOverlordCuirass.basedefBonus = 85;
                AbyssalOverlordCuirass.basehpBonus = 380;

                Equipment HornedCrownOfTheAbyss = new Equipment(36, "Horned Crown of the Abyss", EquipType.HEAD,
                                rarity.MYTHIC);
                HornedCrownOfTheAbyss.baseatkBonus = 15;
                HornedCrownOfTheAbyss.basedefBonus = 60;
                HornedCrownOfTheAbyss.basehpBonus = 260;

                Equipment SpectralChainedDemonSabatons = new Equipment(37, "Spectral-Chained Demon Sabatons",
                                EquipType.BOOTS, rarity.MYTHIC);
                SpectralChainedDemonSabatons.baseatkBonus = 15;
                SpectralChainedDemonSabatons.basedefBonus = 50;
                SpectralChainedDemonSabatons.basehpBonus = 210;

                Equipment CursedAegisOfTheVoidEye = new Equipment(38, "Cursed Aegis of the Void Eye", EquipType.SHIELD,
                                rarity.MYTHIC);
                CursedAegisOfTheVoidEye.baseatkBonus = 12;
                CursedAegisOfTheVoidEye.basedefBonus = 100;
                CursedAegisOfTheVoidEye.basehpBonus = 320;

                Equipment BandOfTheAllSeeingMaw = new Equipment(39, "Band of the All-Seeing Maw", EquipType.RING,
                                rarity.MYTHIC);
                BandOfTheAllSeeingMaw.baseatkBonus = 45;
                BandOfTheAllSeeingMaw.basedefBonus = 25;
                BandOfTheAllSeeingMaw.basehpBonus = 180;

                Equipment RelicPendantOfTheVoid = new Equipment(40, "Relic Pendant of the Void", EquipType.ARTIFACT,
                                rarity.MYTHIC);
                RelicPendantOfTheVoid.baseatkBonus = 35;
                RelicPendantOfTheVoid.basedefBonus = 42;
                RelicPendantOfTheVoid.basehpBonus = 280;

                // ==========================================
                // LOAD EQUIPMENT IMAGES FROM /SwordImage/
                // ==========================================
                // Common (1 - 8)
                PrimaryWeaponTopSlotNotchedIronBroadswordwoodensword.image = loadSwordImage(
                                "/SwordImage/Primary Weapon (Top Slot) — Notched Iron Broadsword.png",
                                "/SwordImage/Primary Weapon — Notched Iron Broadsword.png");
                SecondaryWeaponMiddleLeftSlotTemperedIronGladius.image = loadSwordImage(
                                "/SwordImage/Secondary Weapon (Middle-Left Slot) — Tempered Iron Gladius.png",
                                "/SwordImage/Secondary Weapon — Tempered Iron Gladius.png");
                ChestArmorCenterSlotRivetedBrigandineCuirass.image = loadSwordImage(
                                "/SwordImage/Chest Armor (Center Slot) — Riveted Brigandine Cuirass.png",
                                "/SwordImage/Chest Armor — Riveted Brigandine Cuirass.png");
                IronNasalBarbute.image = loadSwordImage(
                                "/SwordImage/Helmet (Lower-Left Slot) — Iron Nasal Barbute.png",
                                "/SwordImage/Helmet — Iron Nasal Barbute.png");
                ShinnedCombatBoots.image = loadSwordImage(
                                "/SwordImage/Boots (Lower-Right Slot) — Iron-Shinned Combat Boots.png",
                                "/SwordImage/Boots — Iron-Shinned Combat Boots.png");
                OakAndIronHeaterShield.image = loadSwordImage(
                                "/SwordImage/Shield (Middle-Right Slot) — Oak & Iron Heater Shield.png",
                                "/SwordImage/Shield — Oak & Iron Heater Shield.png");
                HammeredIronSignet.image = loadSwordImage(
                                "/SwordImage/Ring (Bottom-Left Slot) — Hammered Iron Signet.png",
                                "/SwordImage/Ring — Hammered Iron Signet.png");
                EmberCrestPendant.image = loadSwordImage(
                                "/SwordImage/Amulet (Bottom-Right Slot) — Ember Crest Pendant.png",
                                "/SwordImage/Amulet — Ember Crest Pendant.png");

                // Uncommon (9 - 16)
                GaleRuneLongsword.image = loadSwordImage(
                                "/SwordImage/Primary Weapon (Top Slot) — Gale-Rune Longsword.png",
                                "/SwordImage/Primary Weapon — Gale-Rune Longsword.png");
                JadeWindSabre.image = loadSwordImage(
                                "/SwordImage/Secondary Weapon (Middle-Left Slot) — Jade Wind Sabre.png",
                                "/SwordImage/Secondary Weapon — Jade Wind Sabre.png");
                EmeraldRangerCuirass.image = loadSwordImage(
                                "/SwordImage/Chest Armor (Center Slot) — Emerald Ranger Cuirass.png",
                                "/SwordImage/Chest Armor — Emerald Ranger Cuirass.png");
                EmeraldWardenHelm.image = loadSwordImage(
                                "/SwordImage/Helmet (Lower-Left Slot) — Emerald Warden Helm.png",
                                "/SwordImage/Helmet — Emerald Warden Helm.png");
                WingedStriderGreaves.image = loadSwordImage(
                                "/SwordImage/Boots (Lower-Right Slot) — Winged Strider Greaves.png",
                                "/SwordImage/Boots — Winged Strider Greaves.png");
                SilverTrimmedJadeKiteShield.image = loadSwordImage(
                                "/SwordImage/Shield (Middle-Right Slot) — Silver-Trimmed Jade Kite Shield.png",
                                "/SwordImage/Shield — Silver-Trimmed Jade Kite Shield.png");
                ElvenEmeraldBand.image = loadSwordImage(
                                "/SwordImage/Ring (Bottom-Left Slot) — Elven Emerald Band.png",
                                "/SwordImage/Ring — Elven Emerald Band.png");
                JadeAegisTalisman.image = loadSwordImage(
                                "/SwordImage/Amulet (Bottom-Right Slot) — Jade Aegis Talisman.png",
                                "/SwordImage/Amulet — Jade Aegis Talisman.png");

                // Rare (17 - 24)
                TempestRuneblade.image = loadSwordImage(
                                "/SwordImage/Primary Weapon (Top Slot) — Tempest Runeblade.png",
                                "/SwordImage/Primary Weapon — Tempest Runeblade.png");
                FrostChainSpellblade.image = loadSwordImage(
                                "/SwordImage/Secondary Weapon (Middle-Left Slot) — Frost-Chain Spellblade.png",
                                "/SwordImage/Secondary Weapon — Frost-Chain Spellblade.png");
                ChainedSapphirePlate.image = loadSwordImage(
                                "/SwordImage/Chest Armor (Center Slot) — Chained Sapphire Plate.png",
                                "/SwordImage/Chest Armor — Chained Sapphire Plate.png");
                StormVisorGreathelm.image = loadSwordImage(
                                "/SwordImage/Helmet (Lower-Left Slot) — Storm-Visor Greathelm.png",
                                "/SwordImage/Helmet — Storm-Visor Greathelm.png");
                RunicTempestSabatons.image = loadSwordImage(
                                "/SwordImage/Boots (Lower-Right Slot) — Runic Tempest Sabatons.png",
                                "/SwordImage/Boots — Runic Tempest Sabatons.png");
                ChainedWardTowerShield.image = loadSwordImage(
                                "/SwordImage/Shield (Middle-Right Slot) — Chained Ward Tower Shield.png",
                                "/SwordImage/Shield — Chained Ward Tower Shield.png");
                SapphireConduitRing.image = loadSwordImage(
                                "/SwordImage/Ring (Bottom-Left Slot) — Sapphire Conduit Ring.png",
                                "/SwordImage/Ring — Sapphire Conduit Ring.png");
                ArcaneWardMedallion.image = loadSwordImage(
                                "/SwordImage/Amulet (Bottom-Right Slot) — Arcane Ward Medallion.png",
                                "/SwordImage/Amulet — Arcane Ward Medallion.png");

                // Legendary (25 - 32)
                PhoenixSunblade.image = loadSwordImage(
                                "/SwordImage/Primary Weapon — Phoenix Sunblade.png",
                                "/SwordImage/Primary Weapon (Top Slot) — Phoenix Sunblade.png");
                DragonscaleSunDagger.image = loadSwordImage(
                                "/SwordImage/Secondary Weapon — Dragonscale Sun-Dagger.png",
                                "/SwordImage/Secondary Weapon (Middle-Left Slot) — Dragonscale Sun-Dagger.png");
                PhoenixWingCuirass.image = loadSwordImage(
                                "/SwordImage/Chest Armor — Phoenix Wing Cuirass.png",
                                "/SwordImage/Chest Armor (Center Slot) — Phoenix Wing Cuirass.png");
                WingedSunlordGreathelm.image = loadSwordImage(
                                "/SwordImage/Helmet — Winged Sunlord Greathelm.png",
                                "/SwordImage/Helmet (Lower-Left Slot) — Winged Sunlord Greathelm.png");
                DragonscalePhoenixSabatons.image = loadSwordImage(
                                "/SwordImage/Boots — Dragonscale Phoenix Sabatons.png",
                                "/SwordImage/Boots (Lower-Right Slot) — Dragonscale Phoenix Sabatons.png");
                SolarAegisBulwark.image = loadSwordImage(
                                "/SwordImage/Shield — Solar Aegis Bulwark.png",
                                "/SwordImage/Shield (Middle-Right Slot) — Solar Aegis Bulwark.png");
                SignetOfTheSolarPhoenix.image = loadSwordImage(
                                "/SwordImage/Ring — Signet of the Solar Phoenix.png",
                                "/SwordImage/Ring (Bottom-Left Slot) — Signet of the Solar Phoenix.png");
                TalismanOfTheUndyingSun.image = loadSwordImage(
                                "/SwordImage/Amulet — Talisman of the Undying Sun.png",
                                "/SwordImage/Amulet (Bottom-Right Slot) — Talisman of the Undying Sun.png");

                // Mythic (33 - 40)
                DreadbladeOfTheAwakenedEye.image = loadSwordImage(
                                "/SwordImage/Primary Weapon — Dreadblade of the Awakened Eye.png",
                                "/SwordImage/Primary Weapon (Top Slot) — Dreadblade of the Awakened Eye.png");
                SpectralChainedTwinfang.image = loadSwordImage(
                                "/SwordImage/Secondary Weapon — Spectral-Chained Twinfang.png",
                                "/SwordImage/Secondary Weapon (Middle-Left Slot) — Spectral-Chained Twinfang.png");
                AbyssalOverlordCuirass.image = loadSwordImage(
                                "/SwordImage/Chest Armor — Abyssal Overlord Cuirass.png",
                                "/SwordImage/Chest Armor (Center Slot) — Abyssal Overlord Cuirass.png");
                HornedCrownOfTheAbyss.image = loadSwordImage(
                                "/SwordImage/Helmet — Horned Crown of the Abyss.png",
                                "/SwordImage/Helmet (Lower-Left Slot) — Horned Crown of the Abyss.png");
                SpectralChainedDemonSabatons.image = loadSwordImage(
                                "/SwordImage/Boots — Spectral-Chained Demon Sabatons.png",
                                "/SwordImage/Boots (Lower-Right Slot) — Spectral-Chained Demon Sabatons.png");
                CursedAegisOfTheVoidEye.image = loadSwordImage(
                                "/SwordImage/Shield — Cursed Aegis of the Void Eye.png",
                                "/SwordImage/Shield (Middle-Right Slot) — Cursed Aegis of the Void Eye.png");
                BandOfTheAllSeeingMaw.image = loadSwordImage(
                                "/SwordImage/Ring — Band of the All-Seeing Maw.png",
                                "/SwordImage/Ring (Bottom-Left Slot) — Band of the All-Seeing Maw.png");
                RelicPendantOfTheVoid.image = loadSwordImage(
                                "/SwordImage/Amulet — Relic Pendant of the Void.png",
                                "/SwordImage/Amulet (Bottom-Right Slot) — Relic Pendant of the Void.png");

                // Register All Equipment (Continuous IDs 1 - 40)
                registry(1, PrimaryWeaponTopSlotNotchedIronBroadswordwoodensword);
                registry(2, SecondaryWeaponMiddleLeftSlotTemperedIronGladius);
                registry(3, ChestArmorCenterSlotRivetedBrigandineCuirass);
                registry(4, IronNasalBarbute);
                registry(5, ShinnedCombatBoots);
                registry(6, OakAndIronHeaterShield);
                registry(7, HammeredIronSignet);
                registry(8, EmberCrestPendant);

                registry(9, GaleRuneLongsword);
                registry(10, JadeWindSabre);
                registry(11, EmeraldRangerCuirass);
                registry(12, EmeraldWardenHelm);
                registry(13, WingedStriderGreaves);
                registry(14, SilverTrimmedJadeKiteShield);
                registry(15, ElvenEmeraldBand);
                registry(16, JadeAegisTalisman);

                registry(17, TempestRuneblade);
                registry(18, FrostChainSpellblade);
                registry(19, ChainedSapphirePlate);
                registry(20, StormVisorGreathelm);
                registry(21, RunicTempestSabatons);
                registry(22, ChainedWardTowerShield);
                registry(23, SapphireConduitRing);
                registry(24, ArcaneWardMedallion);

                registry(25, PhoenixSunblade);
                registry(26, DragonscaleSunDagger);
                registry(27, PhoenixWingCuirass);
                registry(28, WingedSunlordGreathelm);
                registry(29, DragonscalePhoenixSabatons);
                registry(30, SolarAegisBulwark);
                registry(31, SignetOfTheSolarPhoenix);
                registry(32, TalismanOfTheUndyingSun);

                registry(33, DreadbladeOfTheAwakenedEye);
                registry(34, SpectralChainedTwinfang);
                registry(35, AbyssalOverlordCuirass);
                registry(36, HornedCrownOfTheAbyss);
                registry(37, SpectralChainedDemonSabatons);
                registry(38, CursedAegisOfTheVoidEye);
                registry(39, BandOfTheAllSeeingMaw);
                registry(40, RelicPendantOfTheVoid);

                // ==========================================
                // 6. SKILL BOOKS (Continuous IDs 41 - 52)
                // ==========================================
                // Active Skill Books (41 - 46)
                SkillBook activeCommon = new SkillBook(41, "Bí Kíp Tân Binh", booktype.ACTIVESKILL, rarity.COMMON);
                SkillBook activeUncommon = new SkillBook(42, "Bí Kíp Chiến Binh", booktype.ACTIVESKILL,
                                rarity.UNCOMMON);
                SkillBook activeRare = new SkillBook(43, "Điển Tích Chiến Đấu", booktype.ACTIVESKILL, rarity.RARE);
                SkillBook activeEpic = new SkillBook(44, "Điển Tích Anh Hùng", booktype.ACTIVESKILL, rarity.EPIC);
                SkillBook activeLegendary = new SkillBook(45, "Thánh Thư Chiến Tranh", booktype.ACTIVESKILL,
                                rarity.LEGENDARY);
                SkillBook activeMythic = new SkillBook(46, "Cấm Thư Hủy Diệt", booktype.ACTIVESKILL, rarity.MYTHIC);

                // Passive Skill Books (47 - 52)
                SkillBook passiveCommon = new SkillBook(47, "Sổ Tay Thể Lực", booktype.PASSIVESKILL, rarity.COMMON);
                SkillBook passiveUncommon = new SkillBook(48, "Sổ Tay Kháng Cự", booktype.PASSIVESKILL,
                                rarity.UNCOMMON);
                SkillBook passiveRare = new SkillBook(49, "Bản Thảo Nội Tiềm", booktype.PASSIVESKILL, rarity.RARE);
                SkillBook passiveEpic = new SkillBook(50, "Bản Thảo Hộ Vệ", booktype.PASSIVESKILL, rarity.EPIC);
                SkillBook passiveLegendary = new SkillBook(51, "Thánh Thư Khải Huyền", booktype.PASSIVESKILL,
                                rarity.LEGENDARY);
                SkillBook passiveMythic = new SkillBook(52, "Cấm Thư Sáng Thế", booktype.PASSIVESKILL, rarity.MYTHIC);

                activeCommon.image = loadBookImage("/Items/Books/Active_Common.png",
                                "/SkillBook/Common Active Tome — Manual of the Iron Edge.png");
                activeUncommon.image = loadBookImage("/Items/Books/Active_Uncommon.png",
                                "/SkillBook/Uncommon Active Tome — Codex of Gale Strikes.png");
                activeRare.image = loadBookImage("/Items/Books/Active_Rare.png",
                                "/SkillBook/Rare Active Tome — Grimoire of Tempest & Rime.png");
                activeEpic.image = loadBookImage("/Items/Books/Active_Epic.png",
                                "/SkillBook/Legendary Active Tome — War-Tome of the Sunblade.png");
                activeLegendary.image = loadBookImage("/Items/Books/Active_Legendary.png",
                                "/SkillBook/Legendary Active Tome — War-Tome of the Sunblade.png");
                activeMythic.image = loadBookImage("/Items/Books/Active_Mythic.png",
                                "/SkillBook/Mythic Active Tome — Necronomicon of the Blood Vortex.png");

                passiveCommon.image = loadBookImage("/Items/Books/Passive_Common.png",
                                "/SkillBook/Common Passive Tome — Treatise of the Sturdy Guard.png");
                passiveUncommon.image = loadBookImage("/Items/Books/Passive_Uncommon.png",
                                "/SkillBook/Uncommon Passive Tome — Compendium of Vital Ward.png");
                passiveRare.image = loadBookImage("/Items/Books/Passive_Rare.png",
                                "/SkillBook/Rare Passive Tome — Chained Lexicon of the Aegis.png");
                passiveEpic.image = loadBookImage("/Items/Books/Passive_Epic.png",
                                "/SkillBook/Legendary Passive Tome — Phoenix Wing Scripture.png");
                passiveLegendary.image = loadBookImage("/Items/Books/Passive_Legendary.png",
                                "/SkillBook/Legendary Passive Tome — Phoenix Wing Scripture.png");
                passiveMythic.image = loadBookImage("/Items/Books/Passive_Mythic.png",
                                "/SkillBook/Mythic Passive Tome — Relic of the Immortal Eye.png");

                registry(41, activeCommon);
                registry(42, activeUncommon);
                registry(43, activeRare);
                registry(44, activeEpic);
                registry(45, activeLegendary);
                registry(46, activeMythic);
                registry(47, passiveCommon);
                registry(48, passiveUncommon);
                registry(49, passiveRare);
                registry(50, passiveEpic);
                registry(51, passiveLegendary);
                registry(52, passiveMythic);

                // ==========================================
                // 7. BLACKSMITH MATERIALS (IDs 53 - 58)
                // ==========================================
                // 53: Iron Scrap -> Code_Generated_Image (24).png (Mảnh sắt vụn xám)
                Material ironScrap = new Material(53, "Iron Scrap", rarity.COMMON,
                                "Raw scrap metal used for repairing gear.");
                ironScrap.image = loadMaterialImage("Code_Generated_Image (24).png");

                // 54: Enhancement Stone -> Code_Generated_Image (25).png (Đá cường hóa khắc cổ
                // tự vàng cam)
                Material enhanceStone = new Material(54, "Enhancement Stone", rarity.UNCOMMON,
                                "Forging stone used to upgrade equipment (+1 to +15).");
                enhanceStone.image = loadMaterialImage("Code_Generated_Image (25).png");

                // 55: Magic Dust -> Code_Generated_Image (26).png (Bụi phép thuật tím lấp lánh)
                Material magicDust = new Material(55, "Magic Dust", rarity.RARE,
                                "Arcane powder used to reforge equipment substats.");
                magicDust.image = loadMaterialImage("Code_Generated_Image (26).png");

                // 56: Runic Lock Crystal -> Code_Generated_Image (27).png (Tinh thể pha lê xanh
                // ngọc)
                Material lockCrystal = new Material(56, "Runic Lock Crystal", rarity.EPIC,
                                "Locks desired substats during reforging.");
                lockCrystal.image = loadMaterialImage("Code_Generated_Image (27).png");

                // 57: Ancient Soul Core -> Code_Generated_Image (28).png (Lõi linh hồn lửa đỏ
                // cam)
                Material soulCore = new Material(57, "Ancient Soul Core", rarity.LEGENDARY,
                                "Syncs low-level equipment to your current level.");
                soulCore.image = loadMaterialImage("Code_Generated_Image (28).png");

                // 58: Protection Scroll -> Hỗ trợ cả ảnh riêng hoặc dùng chung biểu tượng cổ tự
                // bảo hộ (25)
                Material protectScroll = new Material(58, "Protection Scroll", rarity.LEGENDARY,
                                "Prevents downgrade on high-tier upgrade failure.");
                protectScroll.image = loadMaterialImage("Code_Generated_Image (25).png");

                registry(53, ironScrap);
                registry(54, enhanceStone);
                registry(55, magicDust);
                registry(56, lockCrystal);
                registry(57, soulCore);
                registry(58, protectScroll);
                Gem gem59 = new Gem(59, "Chipped Crimson Shard", StatType.DAMAGE, rarity.UNCOMMON);
                gem59.image = loadMaterialImage("ItemAndResources/gems/gem_1.png");
                registry(59, gem59);

                Gem gem60 = new Gem(60, "Faceted Blood Ruby", StatType.DAMAGE, rarity.RARE);
                gem60.image = loadMaterialImage("ItemAndResources/gems/gem_2.png");
                registry(60, gem60);

                Gem gem61 = new Gem(61, "Octagonal Fury Ruby", StatType.DAMAGE, rarity.EPIC);
                gem61.image = loadMaterialImage("ItemAndResources/gems/gem_3.png");
                registry(61, gem61);

                Gem gem62 = new Gem(62, "Star-Cut Warlord Ruby", StatType.DAMAGE, rarity.LEGENDARY);
                gem62.image = loadMaterialImage("ItemAndResources/gems/gem_4.png");
                registry(62, gem62);

                Gem gem63 = new Gem(63, "Heart of the Crimson Abyss", StatType.DAMAGE, rarity.MYTHIC);
                gem63.image = loadMaterialImage("ItemAndResources/gems/gem_5.png");
                registry(63, gem63);

                // Defense Gems (gem_6 -> gem_10)
                Gem gem64 = new Gem(64, "Rough Cobalt Chunk", StatType.DEFENSE, rarity.UNCOMMON);
                gem64.image = loadMaterialImage("ItemAndResources/gems/gem_6.png");
                registry(64, gem64);

                Gem gem65 = new Gem(65, "Shield-Cut Azure Sapphire", StatType.DEFENSE, rarity.RARE);
                gem65.image = loadMaterialImage("ItemAndResources/gems/gem_7.png");
                registry(65, gem65);

                Gem gem66 = new Gem(66, "Bastion Prism Sapphire", StatType.DEFENSE, rarity.EPIC);
                gem66.image = loadMaterialImage("ItemAndResources/gems/gem_8.png");
                registry(66, gem66);

                Gem gem67 = new Gem(67, "Twelvefold Sentinel Sapphire", StatType.DEFENSE, rarity.LEGENDARY);
                gem67.image = loadMaterialImage("ItemAndResources/gems/gem_9.png");
                registry(67, gem67);

                Gem gem68 = new Gem(68, "Aegis of the Eternal Citadel", StatType.DEFENSE, rarity.MYTHIC);
                gem68.image = loadMaterialImage("ItemAndResources/gems/gem_10.png");
                registry(68, gem68);

                // Max Health Gems (gem_11 -> gem_15)
                Gem gem69 = new Gem(69, "Mossy Jade Pebble", StatType.HEALTH, rarity.COMMON);
                gem69.image = loadMaterialImage("ItemAndResources/gems/gem_11.png");
                registry(69, gem69);

                Gem gem70 = new Gem(70, "Lozenge Verdant Gem", StatType.HEALTH, rarity.UNCOMMON);
                gem70.image = loadMaterialImage("ItemAndResources/gems/gem_12.png");
                registry(70, gem70);

                Gem gem71 = new Gem(71, "Hexagonal Emerald of Life", StatType.HEALTH, rarity.RARE);
                gem71.image = loadMaterialImage("ItemAndResources/gems/gem_13.png");
                registry(71, gem71);

                Gem gem72 = new Gem(72, "Royal Step-Cut Emerald", StatType.HEALTH, rarity.EPIC);
                gem72.image = loadMaterialImage("ItemAndResources/gems/gem_14.png");
                registry(72, gem72);

                Gem gem73 = new Gem(73, "Relic Seed of Immortality", StatType.HEALTH, rarity.LEGENDARY);
                gem73.image = loadMaterialImage("ItemAndResources/gems/gem_15.png");
                registry(73, gem73);

                // Critical Rate Gems (gem_16 -> gem_20)
                Gem gem74 = new Gem(74, "Cracked Amber Splinter", StatType.CRITICAL_RATE, rarity.COMMON);
                gem74.image = loadMaterialImage("ItemAndResources/gems/gem_16.png");
                registry(74, gem74);

                Gem gem75 = new Gem(75, "Four-Point Amber Spark", StatType.CRITICAL_RATE, rarity.UNCOMMON);
                gem75.image = loadMaterialImage("ItemAndResources/gems/gem_17.png");
                registry(75, gem75);

                Gem gem76 = new Gem(76, "Six-Star Topaz of Focus", StatType.CRITICAL_RATE, rarity.RARE);
                gem76.image = loadMaterialImage("ItemAndResources/gems/gem_18.png");
                registry(76, gem76);

                Gem gem77 = new Gem(77, "Eight-Point Sunburst Amber", StatType.CRITICAL_RATE, rarity.EPIC);
                gem77.image = loadMaterialImage("ItemAndResources/gems/gem_19.png");
                registry(77, gem77);

                Gem gem78 = new Gem(78, "Radiant Nova of Precision", StatType.CRITICAL_RATE, rarity.LEGENDARY);
                gem78.image = loadMaterialImage("ItemAndResources/gems/gem_20.png");
                registry(78, gem78);
        }

        private static BufferedImage loadMaterialImage(String fileName) {
                String[] candidatePaths = {
                                "/" + fileName,
                                "/ItemAndResources/" + fileName,
                                "/Inventory/" + fileName,
                                "/Items/" + fileName
                };
                for (String path : candidatePaths) {
                        try (InputStream is = ItemRegistry.class.getResourceAsStream(path)) {
                                if (is != null) {
                                        return ImageIO.read(is);
                                }
                        } catch (IOException e) {
                                e.printStackTrace();
                        }
                }
                System.err.println("Could not find material resource: /" + fileName);
                return null;
        }

        private static BufferedImage loadSwordImage(String primaryPath, String fallbackPath) {
                try {
                        InputStream is = ItemRegistry.class.getResourceAsStream(primaryPath);
                        if (is == null && fallbackPath != null) {
                                is = ItemRegistry.class.getResourceAsStream(fallbackPath);
                        }
                        if (is != null) {
                                return ImageIO.read(is);
                        } else {
                                System.err.println("Could not find resource: " + primaryPath);
                        }
                } catch (IOException e) {
                        e.printStackTrace();
                }
                return null;
        }

        private static BufferedImage loadBookImage(String primaryPath, String fallbackPath) {
                try {
                        InputStream is = ItemRegistry.class.getResourceAsStream(primaryPath);
                        if (is == null) {
                                is = ItemRegistry.class.getResourceAsStream(fallbackPath);
                        }
                        if (is != null) {
                                return ImageIO.read(is);
                        }
                        System.err.println("Could not find resource: " + primaryPath + " or " + fallbackPath);
                } catch (IOException e) {
                        e.printStackTrace();
                }
                return null;
        }

        public static void registry(int id, Item i) {
                itemTemplates.put(id, i);
        }

        public static Item createItem(int id, int level) {
                Item mold = itemTemplates.get(id);
                if (mold != null) {
                        if (mold instanceof Equipment) {
                                Equipment item = new Equipment((Equipment) mold);
                                item.level = Math.max(1, level);
                                item.calculateStats();
                                return item;
                        } else if (mold instanceof SkillBook) {
                                return new SkillBook((SkillBook) mold);
                        } else if (mold instanceof Gem) {
                                Gem gem = new Gem((Gem) mold);
                                gem.count = Math.max(1, level);
                                return gem;
                        } else if (mold instanceof Material) {
                                Material mat = new Material((Material) mold);
                                mat.count = Math.max(1, level);
                                return mat;
                        } else {
                                return new Item(mold);
                        }
                }
                return null;
        }
}