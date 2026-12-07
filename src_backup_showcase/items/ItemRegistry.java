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
        Equipment PrimaryWeaponTopSlotNotchedIronBroadswordwoodensword = new Equipment(1,
        "Iron Broadsword", EquipType.WEAPON, rarity.COMMON);
        PrimaryWeaponTopSlotNotchedIronBroadswordwoodensword.baseatkBonus = 8;
        PrimaryWeaponTopSlotNotchedIronBroadswordwoodensword.basedefBonus = 0;
        PrimaryWeaponTopSlotNotchedIronBroadswordwoodensword.basehpBonus = 10;

        Equipment SecondaryWeaponMiddleLeftSlotTemperedIronGladius = new Equipment(2, "Iron Shortsword",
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

        Equipment GaleRuneLongsword = new Equipment(9, "Steel Longsword", EquipType.WEAPON,
        rarity.UNCOMMON);
        GaleRuneLongsword.baseatkBonus = 16;
        GaleRuneLongsword.basedefBonus = 2;
        GaleRuneLongsword.basehpBonus = 20;

        Equipment JadeWindSabre = new Equipment(10, "Steel Sabre", EquipType.GAUNTLET, rarity.UNCOMMON);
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

        Equipment TempestRuneblade = new Equipment(17, "Runed Claymore", EquipType.WEAPON, rarity.RARE);
        TempestRuneblade.baseatkBonus = 28;
        TempestRuneblade.basedefBonus = 5;
        TempestRuneblade.basehpBonus = 40;

        Equipment FrostChainSpellblade = new Equipment(18, "Silver Falchion", EquipType.GAUNTLET,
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

        Equipment PhoenixSunblade = new Equipment(25, "Sovereign Greatsword", EquipType.WEAPON, rarity.LEGENDARY);
        PhoenixSunblade.baseatkBonus = 48;
        PhoenixSunblade.basedefBonus = 10;
        PhoenixSunblade.basehpBonus = 80;

        Equipment DragonscaleSunDagger = new Equipment(26, "Gilded Dagger", EquipType.GAUNTLET,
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

        Equipment DreadbladeOfTheAwakenedEye = new Equipment(33, "Bloodmoon Greatsword",
        EquipType.WEAPON, rarity.MYTHIC);
        DreadbladeOfTheAwakenedEye.baseatkBonus = 80;
        DreadbladeOfTheAwakenedEye.basedefBonus = 18;
        DreadbladeOfTheAwakenedEye.basehpBonus = 140;

        Equipment SpectralChainedTwinfang = new Equipment(34, "Crimson Stiletto", EquipType.GAUNTLET,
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

        Equipment AmethystDuskblade = new Equipment(79,
        "Dusk Claymore", EquipType.WEAPON, rarity.EPIC);
        AmethystDuskblade.description = "A twilight-forged greatsword humming with concentrated amethyst resonance.";

        Equipment VioletRunedDirgeblade = new Equipment(80,
        "Twilight Dirk", EquipType.GAUNTLET, rarity.EPIC);
        VioletRunedDirgeblade.description = "An off-hand runeblade etched with violet sigils that sever arcane wards.";

        Equipment AmethystVanguardPlate = new Equipment(81,
        "Amethyst Vanguard Plate", EquipType.CHEST, rarity.EPIC);
        AmethystVanguardPlate.description = "Reinforced twilight-steel breastplate inlaid with royal amethyst.";

        Equipment TwilightCrestGreathelm = new Equipment(82,
        "Twilight Crest Greathelm", EquipType.HEAD, rarity.EPIC);
        TwilightCrestGreathelm.description = "An imposing crested helm worn by wardens of the twilight sanctum.";

        Equipment ShadowstepAmethystGreaves = new Equipment(83,
        "Shadowstep Amethyst Greaves", EquipType.BOOTS, rarity.EPIC);
        ShadowstepAmethystGreaves.description = "Light-footed battle greaves infused with dusk crystal.";

        Equipment AmethystBastionAegis = new Equipment(84,
        "Amethyst Bastion Aegis", EquipType.SHIELD, rarity.EPIC);
        AmethystBastionAegis.description = "A heavy kite shield that disperses incoming blows into violet sparks.";

        Equipment AmethystSoulband = new Equipment(85,
        "Amethyst Soulband", EquipType.RING, rarity.EPIC);
        AmethystSoulband.description = "A twin-banded ring carved from royal amethyst to steady soul flow.";

        Equipment PendantOfTheTwilightVeil = new Equipment(86,
        "Pendant of the Twilight Veil", EquipType.ARTIFACT, rarity.EPIC);
        PendantOfTheTwilightVeil.description = "An ancient twilight medallion pulsing between shadow and starlight.";

        Equipment SoldiersRapier = new Equipment(87, "Soldier's Rapier", EquipType.WEAPON, rarity.COMMON);
        SoldiersRapier.description = "A light iron thrusting blade carried by garrison scouts.";
        Equipment WoodsmansAxe = new Equipment(88, "Woodsman's Axe", EquipType.WEAPON, rarity.COMMON);
        WoodsmansAxe.description = "A sturdy bearded iron axe built for heavy chopping blows.";
        Equipment SerratedDirk = new Equipment(89, "Serrated Dirk", EquipType.GAUNTLET, rarity.COMMON);
        SerratedDirk.description = "A jagged iron off-hand dagger for close-quarters parrying.";

        Equipment KnightsZweihander = new Equipment(90, "Knight's Zweihander", EquipType.WEAPON, rarity.UNCOMMON);
        KnightsZweihander.description = "A two-handed steel greatsword balanced for sweeping arcs.";
        Equipment ExecutionersCleaver = new Equipment(91, "Executioner's Cleaver", EquipType.WEAPON, rarity.UNCOMMON);
        ExecutionersCleaver.description = "A heavy-spined broadblade favored by frontier marshals.";
        Equipment VenomousHatchet = new Equipment(92, "Venomous Hatchet", EquipType.GAUNTLET, rarity.UNCOMMON);
        VenomousHatchet.description = "A tempered forest hatchet coated in bitter moss sap.";

        Equipment FrostbiteClaymore = new Equipment(93, "Frostbite Claymore", EquipType.WEAPON, rarity.RARE);
        FrostbiteClaymore.description = "A crystalline greatsword etched with northern rime runes.";
        Equipment GlacialHalberd = new Equipment(94, "Glacial Halberd", EquipType.WEAPON, rarity.RARE);
        GlacialHalberd.description = "A long poleaxe tipped with frost-tempered steel.";
        Equipment StormEdgeSaber = new Equipment(95, "Storm-Edge Saber", EquipType.GAUNTLET, rarity.RARE);
        StormEdgeSaber.description = "A swift curved blade crackling with static discharge.";

        Equipment AstralCrescentBlade = new Equipment(96, "Astral Crescent Blade", EquipType.WEAPON, rarity.EPIC);
        AstralCrescentBlade.description = "A twilight broadblade forged from star-iron and violet crystal.";
        Equipment ShadowsteelGreataxe = new Equipment(97, "Shadowsteel Greataxe", EquipType.WEAPON, rarity.EPIC);
        ShadowsteelGreataxe.description = "A twin-headed battleaxe quenched in deep cavern shadow.";
        Equipment PhantomFlamberge = new Equipment(98, "Phantom Flamberge", EquipType.GAUNTLET, rarity.EPIC);
        PhantomFlamberge.description = "A flame-waved rapier that leaves shimmering arcane trails.";

        Equipment SeraphicWingblade = new Equipment(99, "Seraphic Wingblade", EquipType.WEAPON, rarity.LEGENDARY);
        SeraphicWingblade.description = "A gilded longsword with winged crossguards blessed by solar light.";
        Equipment RoyalSunHalberd = new Equipment(100, "Royal Sun Halberd", EquipType.WEAPON, rarity.LEGENDARY);
        RoyalSunHalberd.description = "A ceremonial royal polearm gleaming with burnished gold.";
        Equipment SolarisFlameblade = new Equipment(101, "Solaris Flameblade", EquipType.GAUNTLET, rarity.LEGENDARY);
        SolarisFlameblade.description = "A radiant side-blade wreathed in living embers.";

        Equipment EclipseSoulrender = new Equipment(102, "Eclipse Soulrender", EquipType.WEAPON, rarity.MYTHIC);
        EclipseSoulrender.description = "A crimson-edged relic forged at the height of the Eternal Eclipse.";
        Equipment HellfireGreatblade = new Equipment(103, "Hellfire Greatblade", EquipType.WEAPON, rarity.MYTHIC);
        HellfireGreatblade.description = "A massive cursed greatsword burning with abyssal fury.";
        Equipment VoidCleaveScytheblade = new Equipment(104, "Void-Cleave Scytheblade", EquipType.GAUNTLET, rarity.MYTHIC);
        VoidCleaveScytheblade.description = "A shattered dimensional blade held together by pure void energy.";

        PrimaryWeaponTopSlotNotchedIronBroadswordwoodensword.image = loadSwordImage("/Items/Equipment/equip_01.png", "/SwordImage/Primary Weapon (Top Slot) — Notched Iron Broadsword.png");
        SecondaryWeaponMiddleLeftSlotTemperedIronGladius.image = loadSwordImage("/Items/Equipment/equip_02.png", "/SwordImage/Secondary Weapon (Middle-Left Slot) — Tempered Iron Gladius.png");
        ChestArmorCenterSlotRivetedBrigandineCuirass.image = loadSwordImage("/Items/Equipment/equip_03.png", "/SwordImage/Chest Armor (Center Slot) — Riveted Brigandine Cuirass.png");
        IronNasalBarbute.image = loadSwordImage("/Items/Equipment/equip_04.png", "/SwordImage/Helmet (Lower-Left Slot) — Iron Nasal Barbute.png");
        ShinnedCombatBoots.image = loadSwordImage("/Items/Equipment/equip_05.png", "/SwordImage/Boots (Lower-Right Slot) — Iron-Shinned Combat Boots.png");
        OakAndIronHeaterShield.image = loadSwordImage("/Items/Equipment/equip_06.png", "/SwordImage/Shield (Middle-Right Slot) — Oak & Iron Heater Shield.png");
        HammeredIronSignet.image = loadSwordImage("/Items/Equipment/equip_07.png", "/SwordImage/Ring (Bottom-Left Slot) — Hammered Iron Signet.png");
        EmberCrestPendant.image = loadSwordImage("/Items/Equipment/equip_08.png", "/SwordImage/Amulet (Bottom-Right Slot) — Ember Crest Pendant.png");

        GaleRuneLongsword.image = loadSwordImage("/Items/Equipment/equip_09.png", "/SwordImage/Primary Weapon (Top Slot) — Gale-Rune Longsword.png");
        JadeWindSabre.image = loadSwordImage("/Items/Equipment/equip_10.png", "/SwordImage/Secondary Weapon (Middle-Left Slot) — Jade Wind Sabre.png");
        EmeraldRangerCuirass.image = loadSwordImage("/Items/Equipment/equip_11.png", "/SwordImage/Chest Armor (Center Slot) — Emerald Ranger Cuirass.png");
        EmeraldWardenHelm.image = loadSwordImage("/Items/Equipment/equip_12.png", "/SwordImage/Helmet (Lower-Left Slot) — Emerald Warden Helm.png");
        WingedStriderGreaves.image = loadSwordImage("/Items/Equipment/equip_13.png", "/SwordImage/Boots (Lower-Right Slot) — Winged Strider Greaves.png");
        SilverTrimmedJadeKiteShield.image = loadSwordImage("/Items/Equipment/equip_14.png", "/SwordImage/Shield (Middle-Right Slot) — Silver-Trimmed Jade Kite Shield.png");
        ElvenEmeraldBand.image = loadSwordImage("/Items/Equipment/equip_15.png", "/SwordImage/Ring (Bottom-Left Slot) — Elven Emerald Band.png");
        JadeAegisTalisman.image = loadSwordImage("/Items/Equipment/equip_16.png", "/SwordImage/Amulet (Bottom-Right Slot) — Jade Aegis Talisman.png");

        TempestRuneblade.image = loadSwordImage("/Items/Equipment/equip_17.png", "/SwordImage/Primary Weapon (Top Slot) — Tempest Runeblade.png");
        FrostChainSpellblade.image = loadSwordImage("/Items/Equipment/equip_18.png", "/SwordImage/Secondary Weapon (Middle-Left Slot) — Frost-Chain Spellblade.png");
        ChainedSapphirePlate.image = loadSwordImage("/Items/Equipment/equip_19.png", "/SwordImage/Chest Armor (Center Slot) — Chained Sapphire Plate.png");
        StormVisorGreathelm.image = loadSwordImage("/Items/Equipment/equip_20.png", "/SwordImage/Helmet (Lower-Left Slot) — Storm-Visor Greathelm.png");
        RunicTempestSabatons.image = loadSwordImage("/Items/Equipment/equip_21.png", "/SwordImage/Boots (Lower-Right Slot) — Runic Tempest Sabatons.png");
        ChainedWardTowerShield.image = loadSwordImage("/Items/Equipment/equip_22.png", "/SwordImage/Shield (Middle-Right Slot) — Chained Ward Tower Shield.png");
        SapphireConduitRing.image = loadSwordImage("/Items/Equipment/equip_23.png", "/SwordImage/Ring (Bottom-Left Slot) — Sapphire Conduit Ring.png");
        ArcaneWardMedallion.image = loadSwordImage("/Items/Equipment/equip_24.png", "/SwordImage/Amulet (Bottom-Right Slot) — Arcane Ward Medallion.png");

        PhoenixSunblade.image = loadSwordImage("/Items/Equipment/equip_25.png", "/SwordImage/Primary Weapon — Phoenix Sunblade.png");
        DragonscaleSunDagger.image = loadSwordImage("/Items/Equipment/equip_26.png", "/SwordImage/Secondary Weapon — Dragonscale Sun-Dagger.png");
        PhoenixWingCuirass.image = loadSwordImage("/Items/Equipment/equip_27.png", "/SwordImage/Chest Armor — Phoenix Wing Cuirass.png");
        WingedSunlordGreathelm.image = loadSwordImage("/Items/Equipment/equip_28.png", "/SwordImage/Helmet — Winged Sunlord Greathelm.png");
        DragonscalePhoenixSabatons.image = loadSwordImage("/Items/Equipment/equip_29.png", "/SwordImage/Boots — Dragonscale Phoenix Sabatons.png");
        SolarAegisBulwark.image = loadSwordImage("/Items/Equipment/equip_30.png", "/SwordImage/Shield — Solar Aegis Bulwark.png");
        SignetOfTheSolarPhoenix.image = loadSwordImage("/Items/Equipment/equip_31.png", "/SwordImage/Ring — Signet of the Solar Phoenix.png");
        TalismanOfTheUndyingSun.image = loadSwordImage("/Items/Equipment/equip_32.png", "/SwordImage/Amulet — Talisman of the Undying Sun.png");

        DreadbladeOfTheAwakenedEye.image = loadSwordImage("/Items/Equipment/equip_33.png", "/SwordImage/Primary Weapon — Dreadblade of the Awakened Eye.png");
        SpectralChainedTwinfang.image = loadSwordImage("/Items/Equipment/equip_34.png", "/SwordImage/Secondary Weapon — Spectral-Chained Twinfang.png");
        AbyssalOverlordCuirass.image = loadSwordImage("/Items/Equipment/equip_35.png", "/SwordImage/Chest Armor — Abyssal Overlord Cuirass.png");
        HornedCrownOfTheAbyss.image = loadSwordImage("/Items/Equipment/equip_36.png", "/SwordImage/Helmet — Horned Crown of the Abyss.png");
        SpectralChainedDemonSabatons.image = loadSwordImage("/Items/Equipment/equip_37.png", "/SwordImage/Boots — Spectral-Chained Demon Sabatons.png");
        CursedAegisOfTheVoidEye.image = loadSwordImage("/Items/Equipment/equip_38.png", "/SwordImage/Shield — Cursed Aegis of the Void Eye.png");
        BandOfTheAllSeeingMaw.image = loadSwordImage("/Items/Equipment/equip_39.png", "/SwordImage/Ring — Band of the All-Seeing Maw.png");
        RelicPendantOfTheVoid.image = loadSwordImage("/Items/Equipment/equip_40.png", "/SwordImage/Amulet — Relic Pendant of the Void.png");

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

        AmethystDuskblade.image = loadSwordImage("/Items/Equipment/equip_79.png", null);
        VioletRunedDirgeblade.image = loadSwordImage("/Items/Equipment/equip_80.png", null);
        AmethystVanguardPlate.image = loadSwordImage("/Items/Equipment/equip_81.png", null);
        TwilightCrestGreathelm.image = loadSwordImage("/Items/Equipment/equip_82.png", null);
        ShadowstepAmethystGreaves.image = loadSwordImage("/Items/Equipment/equip_83.png", null);
        AmethystBastionAegis.image = loadSwordImage("/Items/Equipment/equip_84.png", null);
        AmethystSoulband.image = loadSwordImage("/Items/Equipment/equip_85.png", null);
        PendantOfTheTwilightVeil.image = loadSwordImage("/Items/Equipment/equip_86.png", null);

        registry(79, AmethystDuskblade);
        registry(80, VioletRunedDirgeblade);
        registry(81, AmethystVanguardPlate);
        registry(82, TwilightCrestGreathelm);
        registry(83, ShadowstepAmethystGreaves);
        registry(84, AmethystBastionAegis);
        registry(85, AmethystSoulband);
        registry(86, PendantOfTheTwilightVeil);

        SoldiersRapier.image = loadSwordImage("/Items/Equipment/equip_87.png", null);
        WoodsmansAxe.image = loadSwordImage("/Items/Equipment/equip_88.png", null);
        SerratedDirk.image = loadSwordImage("/Items/Equipment/equip_89.png", null);
        KnightsZweihander.image = loadSwordImage("/Items/Equipment/equip_90.png", null);
        ExecutionersCleaver.image = loadSwordImage("/Items/Equipment/equip_91.png", null);
        VenomousHatchet.image = loadSwordImage("/Items/Equipment/equip_92.png", null);
        FrostbiteClaymore.image = loadSwordImage("/Items/Equipment/equip_93.png", null);
        GlacialHalberd.image = loadSwordImage("/Items/Equipment/equip_94.png", null);
        StormEdgeSaber.image = loadSwordImage("/Items/Equipment/equip_95.png", null);
        AstralCrescentBlade.image = loadSwordImage("/Items/Equipment/equip_96.png", null);
        ShadowsteelGreataxe.image = loadSwordImage("/Items/Equipment/equip_97.png", null);
        PhantomFlamberge.image = loadSwordImage("/Items/Equipment/equip_98.png", null);
        SeraphicWingblade.image = loadSwordImage("/Items/Equipment/equip_99.png", null);
        RoyalSunHalberd.image = loadSwordImage("/Items/Equipment/equip_100.png", null);
        SolarisFlameblade.image = loadSwordImage("/Items/Equipment/equip_101.png", null);
        EclipseSoulrender.image = loadSwordImage("/Items/Equipment/equip_102.png", null);
        HellfireGreatblade.image = loadSwordImage("/Items/Equipment/equip_103.png", null);
        VoidCleaveScytheblade.image = loadSwordImage("/Items/Equipment/equip_104.png", null);

        registry(87, SoldiersRapier);
        registry(88, WoodsmansAxe);
        registry(89, SerratedDirk);
        registry(90, KnightsZweihander);
        registry(91, ExecutionersCleaver);
        registry(92, VenomousHatchet);
        registry(93, FrostbiteClaymore);
        registry(94, GlacialHalberd);
        registry(95, StormEdgeSaber);
        registry(96, AstralCrescentBlade);
        registry(97, ShadowsteelGreataxe);
        registry(98, PhantomFlamberge);
        registry(99, SeraphicWingblade);
        registry(100, RoyalSunHalberd);
        registry(101, SolarisFlameblade);
        registry(102, EclipseSoulrender);
        registry(103, HellfireGreatblade);
        registry(104, VoidCleaveScytheblade);

        SkillBook activeCommon = new SkillBook(41, "Novice Combat Manual", booktype.ACTIVESKILL, rarity.COMMON);
        SkillBook activeUncommon = new SkillBook(42, "Warrior's Combat Codex", booktype.ACTIVESKILL,
        rarity.UNCOMMON);
        SkillBook activeRare = new SkillBook(43, "Chronicle of Battle", booktype.ACTIVESKILL, rarity.RARE);
        SkillBook activeEpic = new SkillBook(44, "Heroic War Annals", booktype.ACTIVESKILL, rarity.EPIC);
        SkillBook activeLegendary = new SkillBook(45, "Sacred Tome of War", booktype.ACTIVESKILL,
        rarity.LEGENDARY);
        SkillBook activeMythic = new SkillBook(46, "Forbidden Grimoire of Ruin", booktype.ACTIVESKILL, rarity.MYTHIC);

        SkillBook passiveCommon = new SkillBook(47, "Manual of Vitality", booktype.PASSIVESKILL, rarity.COMMON);
        SkillBook passiveUncommon = new SkillBook(48, "Manual of Resilience", booktype.PASSIVESKILL,
        rarity.UNCOMMON);
        SkillBook passiveRare = new SkillBook(49, "Manuscript of Inner Potential", booktype.PASSIVESKILL, rarity.RARE);
        SkillBook passiveEpic = new SkillBook(50, "Manuscript of the Bastion", booktype.PASSIVESKILL, rarity.EPIC);
        SkillBook passiveLegendary = new SkillBook(51, "Sacred Tome of Revelation", booktype.PASSIVESKILL,
        rarity.LEGENDARY);
        SkillBook passiveMythic = new SkillBook(52, "Forbidden Grimoire of Genesis", booktype.PASSIVESKILL, rarity.MYTHIC);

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

        Material ironScrap = new Material(53, "Iron Scrap", rarity.COMMON,
        "Raw scrap metal used for repairing gear.");
        ironScrap.image = loadMaterialImage("Items/Materials/iron_scrap.png");

        Material enhanceStone = new Material(54, "Enhancement Stone", rarity.UNCOMMON,
        "Forging stone used to upgrade equipment (+1 to +15).");
        enhanceStone.image = loadMaterialImage("Items/Materials/enhance_stone.png");

        Material magicDust = new Material(55, "Magic Dust", rarity.RARE,
        "Arcane powder used to reforge equipment substats.");
        magicDust.image = loadMaterialImage("Items/Materials/magic_dust.png");

        Material lockCrystal = new Material(56, "Runic Lock Crystal", rarity.EPIC,
        "Locks desired substats during reforging.");
        lockCrystal.image = loadMaterialImage("Items/Materials/runic_lock_crystal.png");

        Material soulCore = new Material(57, "Ancient Soul Core", rarity.LEGENDARY,
        "Syncs low-level equipment to your current level.");
        soulCore.image = loadMaterialImage("Items/Materials/ancient_soul_core.png");

        Material protectScroll = new Material(58, "Protection Scroll", rarity.LEGENDARY,
        "Prevents downgrade on high-tier upgrade failure.");
        protectScroll.image = loadMaterialImage("Items/Materials/protection_scroll.png");

        registry(53, ironScrap);
        registry(54, enhanceStone);
        registry(55, magicDust);
        registry(56, lockCrystal);
        registry(57, soulCore);
        registry(58, protectScroll);

        Material botaneCore = new Material(231, "Botane Moss Core", rarity.UNCOMMON,
        "Emerald cavern core from The Botane. Used to craft T2-T3 gear and brew Vitality elixirs.");
        botaneCore.image = loadMaterialImage("Items/Materials/botane_moss_core.png");

        Material solarShard = new Material(232, "Solar Ember Shard", rarity.RARE,
        "Scorching ember from Sunset Valley. Used to craft T3-T4 gear and brew Fury elixirs.");
        solarShard.image = loadMaterialImage("Items/Materials/solar_ember_shard.png");

        Material rockyOre = new Material(233, "Rocky Obsidian Ore", rarity.EPIC,
        "Dense dark ore from Rocky Pass. Used to craft T4-T5 gear and brew Aegis elixirs.");
        rockyOre.image = loadMaterialImage("Items/Materials/rocky_obsidian_ore.png");

        Material sporeHeart = new Material(234, "Sporewood Heart", rarity.LEGENDARY,
        "Ancient heart from Sporewood Valley. Used to forge T5-T6 Abyssal gear and brew Legendary elixirs.");
        sporeHeart.image = loadMaterialImage("Items/Materials/sporewood_heart.png");

        registry(231, botaneCore);
        registry(232, solarShard);
        registry(233, rockyOre);
        registry(234, sporeHeart);

        SkillScroll scrollSoulRelease = new SkillScroll(105, "Scroll of Soul Release", rarity.UNCOMMON, 5, 100, 0);
        scrollSoulRelease.description = "Consume to learn [Soul Release] — the mandatory awakening for all Soul & Magic arts.";
        scrollSoulRelease.image = loadMaterialImage("Items/Scrolls/scroll_105.png");

        SkillScroll scrollSoulBarret = new SkillScroll(106, "Scroll of Soul Barret", rarity.RARE, 6, 450, 0);
        scrollSoulBarret.description = "Consume to learn [Soul Barret] — command your released Soul to unleash homing volleys.";
        scrollSoulBarret.image = loadMaterialImage("Items/Scrolls/scroll_106.png");

        SkillScroll scrollDarkBlister = new SkillScroll(107, "Scroll of Dark Blister", rarity.UNCOMMON, 1, 300, 0);
        scrollDarkBlister.description = "Consume to learn [Dark Blister] — launch a piercing wave of dark energy.";
        scrollDarkBlister.image = loadMaterialImage("Items/Scrolls/scroll_107.png");

        SkillScroll scrollNecroBall = new SkillScroll(108, "Scroll of Necro Ball", rarity.RARE, 2, 600, 0);
        scrollNecroBall.description = "Consume to learn [Necro Ball] — hurl a condensed necrotic orb of burst damage.";
        scrollNecroBall.image = loadMaterialImage("Items/Scrolls/scroll_108.png");

        SkillScroll scrollEtherealWhip = new SkillScroll(109, "Scroll of Ethereal Whip", rarity.EPIC, 3, 1200, 4);
        scrollEtherealWhip.description = "Consume to learn [Ethereal Whip] — call down a golden lightning lash at the cursor.";
        scrollEtherealWhip.image = loadMaterialImage("Items/Scrolls/scroll_109.png");

        SkillScroll scrollEnumaElish = new SkillScroll(110, "Scroll of Enuma Elish", rarity.MYTHIC, 4, 2400, 12);
        scrollEnumaElish.description = "Consume to learn [Enuma Elish] — unseal Ea and fire a screen-spanning crimson rupture.";
        scrollEnumaElish.image = loadMaterialImage("Items/Scrolls/scroll_110.png");

        registry(105, scrollSoulRelease);
        registry(106, scrollSoulBarret);
        registry(107, scrollDarkBlister);
        registry(108, scrollNecroBall);
        registry(109, scrollEtherealWhip);
        registry(110, scrollEnumaElish);

        SkillScroll scrollThunderBolt = new SkillScroll(111, "Scroll of Thunder Bolt", rarity.RARE, 7, 550, 2);
        scrollThunderBolt.description = "Consume to learn [Thunder Bolt] — fire a piercing lightning bird that stuns and triggers Overload.";
        scrollThunderBolt.image = loadMaterialImage("Items/Scrolls/scroll_111.png");

        SkillScroll scrollIceLance = new SkillScroll(112, "Scroll of Ice Lance", rarity.RARE, 8, 550, 2);
        scrollIceLance.description = "Consume to learn [Ice Lance] — hurl a piercing frost lance that freezes enemies for Shatter or Thermal Shock.";
        scrollIceLance.image = loadMaterialImage("Items/Scrolls/scroll_112.png");

        registry(111, scrollThunderBolt);
        SkillScroll scrollFireFist = new SkillScroll(113, "Scroll of Fire Fist", rarity.RARE, 9, 550, 2);
        scrollFireFist.description = "Consume to learn [Fire Fist] — launch a blazing fire fist that inflicts Burn and explodes in an AoE.";
        scrollFireFist.image = loadMaterialImage("Items/Scrolls/scroll_113.png");

        registry(112, scrollIceLance);
        SkillScroll scrollVineWhip = new SkillScroll(114, "Scroll of Vine Whip", rarity.RARE, 10, 550, 2);
        scrollVineWhip.description = "Consume to learn [Vine Whip] — lash a growing thorny vine in front of you and gain Nature aura for Sanctuary.";
        scrollVineWhip.image = loadMaterialImage("Items/Scrolls/scroll_114.png");

        registry(113, scrollFireFist);
        registry(114, scrollVineWhip);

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

        Consumable hpT1 = new Consumable(201, "Minor Health Vial", rarity.COMMON, Consumable.Consumabletype.POTION, p -> {
            int heal = Math.max(50, (int) Math.round(p.stats.basemaxhp * 0.25));
            p.stats.hp = Math.min(p.stats.basemaxhp, p.stats.hp + heal);
            return true;
        });
        hpT1.description = "Restores 25% Max HP (min 50 HP).";
        hpT1.image = loadMaterialImage("ItemAndResources/potions/hp_t1.png");
        registry(201, hpT1);

        Consumable hpT2 = new Consumable(202, "Health Flask", rarity.UNCOMMON, Consumable.Consumabletype.POTION, p -> {
            int heal = Math.max(100, (int) Math.round(p.stats.basemaxhp * 0.40));
            p.stats.hp = Math.min(p.stats.basemaxhp, p.stats.hp + heal);
            return true;
        });
        hpT2.description = "Restores 40% Max HP (min 100 HP).";
        hpT2.image = loadMaterialImage("ItemAndResources/potions/hp_t2.png");
        registry(202, hpT2);

        Consumable hpT3 = new Consumable(203, "Greater Health Potion", rarity.RARE, Consumable.Consumabletype.POTION, p -> {
            int heal = Math.max(180, (int) Math.round(p.stats.basemaxhp * 0.60));
            p.stats.hp = Math.min(p.stats.basemaxhp, p.stats.hp + heal);
            return true;
        });
        hpT3.description = "Restores 60% Max HP (min 180 HP).";
        hpT3.image = loadMaterialImage("ItemAndResources/potions/hp_t3.png");
        registry(203, hpT3);

        Consumable hpT4 = new Consumable(204, "Superior Crimson Draught", rarity.EPIC, Consumable.Consumabletype.POTION, p -> {
            int heal = Math.max(300, (int) Math.round(p.stats.basemaxhp * 0.85));
            p.stats.hp = Math.min(p.stats.basemaxhp, p.stats.hp + heal);
            if (p.statusmng != null) {
                if (p.statusmng.poison != null && p.statusmng.poison.active) p.statusmng.poison.deactivate();
                if (p.statusmng.burn != null && p.statusmng.burn.active) p.statusmng.burn.deactivate();
            }
            return true;
        });
        hpT4.description = "Restores 85% Max HP (min 300 HP) and cleanses Poison & Burn.";
        hpT4.image = loadMaterialImage("ItemAndResources/potions/hp_t4.png");
        registry(204, hpT4);

        Consumable hpT5 = new Consumable(205, "Elixir of Crimson Vitality", rarity.LEGENDARY, Consumable.Consumabletype.POTION, p -> {
            p.stats.hp = p.stats.basemaxhp;
            if (p.statusmng != null && p.statusmng.heal != null) {
                p.statusmng.trigger(p.statusmng.heal, p, 900);
            }
            return true;
        });
        hpT5.description = "Restores 100% Max HP and grants Healing aura for 15s.";
        hpT5.image = loadMaterialImage("ItemAndResources/potions/hp_t5.png");
        registry(205, hpT5);

        Consumable stamT1 = new Consumable(206, "Minor Stamina Vial", rarity.COMMON, Consumable.Consumabletype.POTION, p -> {
            int gain = Math.max(30, (int) Math.round(p.stats.basestamina * 0.30));
            p.stats.stamina = Math.min(p.stats.basestamina, p.stats.stamina + gain);
            return true;
        });
        stamT1.description = "Restores 30% Max Stamina (min 30).";
        stamT1.image = loadMaterialImage("ItemAndResources/potions/stamina_t1.png");
        registry(206, stamT1);

        Consumable stamT2 = new Consumable(207, "Stamina Flask", rarity.UNCOMMON, Consumable.Consumabletype.POTION, p -> {
            int gain = Math.max(55, (int) Math.round(p.stats.basestamina * 0.50));
            p.stats.stamina = Math.min(p.stats.basestamina, p.stats.stamina + gain);
            return true;
        });
        stamT2.description = "Restores 50% Max Stamina (min 55).";
        stamT2.image = loadMaterialImage("ItemAndResources/potions/stamina_t2.png");
        registry(207, stamT2);

        Consumable stamT3 = new Consumable(208, "Greater Stamina Tonic", rarity.RARE, Consumable.Consumabletype.POTION, p -> {
            int gain = Math.max(85, (int) Math.round(p.stats.basestamina * 0.75));
            p.stats.stamina = Math.min(p.stats.basestamina, p.stats.stamina + gain);
            return true;
        });
        stamT3.description = "Restores 75% Max Stamina (min 85).";
        stamT3.image = loadMaterialImage("ItemAndResources/potions/stamina_t3.png");
        registry(208, stamT3);

        Consumable stamT4 = new Consumable(209, "Superior Wind Draught", rarity.EPIC, Consumable.Consumabletype.POTION, p -> {
            p.stats.stamina = p.stats.basestamina;
            return true;
        });
        stamT4.description = "Instantly restores 100% Max Stamina.";
        stamT4.image = loadMaterialImage("ItemAndResources/potions/stamina_t4.png");
        registry(209, stamT4);

        Consumable stamT5 = new Consumable(210, "Elixir of Endless Wind", rarity.LEGENDARY, Consumable.Consumabletype.POTION, p -> {
            p.stats.stamina = p.stats.basestamina;
            if (p.statusmng != null && p.statusmng.nature != null) {
                p.statusmng.trigger(p.statusmng.nature, p, 3600);
            }
            return true;
        });
        stamT5.description = "Restores 100% Stamina and grants Nature regen aura for 1 min.";
        stamT5.image = loadMaterialImage("ItemAndResources/potions/stamina_t5.png");
        registry(210, stamT5);

        Consumable soulT1 = new Consumable(211, "Minor Soul Vial", rarity.COMMON, Consumable.Consumabletype.POTION, p -> {
            double gain = Math.max(25.0, p.stats.maxsoulEnergy * 0.25);
            p.stats.soulEnergy = Math.min(p.stats.maxsoulEnergy, p.stats.soulEnergy + gain);
            return true;
        });
        soulT1.description = "Restores 25% Max Soul Energy (min 25).";
        soulT1.image = loadMaterialImage("ItemAndResources/potions/soul_t1.png");
        registry(211, soulT1);

        Consumable soulT2 = new Consumable(212, "Soul Flask", rarity.UNCOMMON, Consumable.Consumabletype.POTION, p -> {
            double gain = Math.max(45.0, p.stats.maxsoulEnergy * 0.45);
            p.stats.soulEnergy = Math.min(p.stats.maxsoulEnergy, p.stats.soulEnergy + gain);
            return true;
        });
        soulT2.description = "Restores 45% Max Soul Energy (min 45).";
        soulT2.image = loadMaterialImage("ItemAndResources/potions/soul_t2.png");
        registry(212, soulT2);

        Consumable soulT3 = new Consumable(213, "Greater Soul Vessel", rarity.RARE, Consumable.Consumabletype.POTION, p -> {
            double gain = Math.max(70.0, p.stats.maxsoulEnergy * 0.65);
            p.stats.soulEnergy = Math.min(p.stats.maxsoulEnergy, p.stats.soulEnergy + gain);
            return true;
        });
        soulT3.description = "Restores 65% Max Soul Energy (min 70).";
        soulT3.image = loadMaterialImage("ItemAndResources/potions/soul_t3.png");
        registry(213, soulT3);

        Consumable soulT4 = new Consumable(214, "Superior Astral Phial", rarity.EPIC, Consumable.Consumabletype.POTION, p -> {
            double gain = Math.max(100.0, p.stats.maxsoulEnergy * 0.90);
            p.stats.soulEnergy = Math.min(p.stats.maxsoulEnergy, p.stats.soulEnergy + gain);
            return true;
        });
        soulT4.description = "Restores 90% Max Soul Energy (min 100).";
        soulT4.image = loadMaterialImage("ItemAndResources/potions/soul_t4.png");
        registry(214, soulT4);

        Consumable soulT5 = new Consumable(215, "Elixir of Astral Soul", rarity.LEGENDARY, Consumable.Consumabletype.POTION, p -> {
            p.stats.soulEnergy = p.stats.maxsoulEnergy;
            p.stats.hp = Math.min(p.stats.basemaxhp, p.stats.hp + (int) Math.round(p.stats.basemaxhp * 0.25));
            p.stats.stamina = Math.min(p.stats.basestamina, p.stats.stamina + (int) Math.round(p.stats.basestamina * 0.25));
            return true;
        });
        soulT5.description = "Restores 100% Soul Energy plus 25% HP & Stamina.";
        soulT5.image = loadMaterialImage("ItemAndResources/potions/soul_t5.png");
        registry(215, soulT5);

        Consumable furyT1 = new Consumable(216, "Mild Fury Tonic", rarity.COMMON, Consumable.Consumabletype.BUFF, p -> {
            if (p.statusmng == null || p.statusmng.buff == null) return false;
            p.statusmng.trigger(p.statusmng.buff, p, 3600);
            return true;
        });
        furyT1.description = "Grants Buff (+20% ATK, Haste, Mobility) for 1 min.";
        furyT1.image = loadMaterialImage("ItemAndResources/potions/fury_t1.png");
        registry(216, furyT1);

        Consumable furyT2 = new Consumable(217, "Fury Draught", rarity.UNCOMMON, Consumable.Consumabletype.BUFF, p -> {
            if (p.statusmng == null || p.statusmng.buff == null) return false;
            p.statusmng.trigger(p.statusmng.buff, p, 7200);
            return true;
        });
        furyT2.description = "Grants Buff (+20% ATK, Haste, Mobility) for 2 min.";
        furyT2.image = loadMaterialImage("ItemAndResources/potions/fury_t2.png");
        registry(217, furyT2);

        Consumable furyT3 = new Consumable(218, "Elixir of Fury", rarity.RARE, Consumable.Consumabletype.BUFF, p -> {
            if (p.statusmng == null || p.statusmng.buff == null) return false;
            p.statusmng.trigger(p.statusmng.buff, p, 10800);
            return true;
        });
        furyT3.description = "Grants Buff (+20% ATK, Haste, Mobility) for 3 min.";
        furyT3.image = loadMaterialImage("ItemAndResources/potions/fury_t3.png");
        registry(218, furyT3);

        Consumable furyT4 = new Consumable(219, "Superior Warcry Elixir", rarity.EPIC, Consumable.Consumabletype.BUFF, p -> {
            if (p.statusmng == null || p.statusmng.buff == null) return false;
            p.statusmng.trigger(p.statusmng.buff, p, 14400);
            return true;
        });
        furyT4.description = "Grants Buff (+20% ATK, Haste, Mobility) for 4 min.";
        furyT4.image = loadMaterialImage("ItemAndResources/potions/fury_t4.png");
        registry(219, furyT4);

        Consumable furyT5 = new Consumable(220, "Sovereign Berserk Elixir", rarity.LEGENDARY, Consumable.Consumabletype.BUFF, p -> {
            if (p.statusmng == null || p.statusmng.buff == null) return false;
            p.statusmng.trigger(p.statusmng.buff, p, 18000);
            p.stats.stamina = Math.min(p.stats.basestamina, p.stats.stamina + (int) Math.round(p.stats.basestamina * 0.25));
            return true;
        });
        furyT5.description = "Grants Buff (+20% ATK, Haste, Mobility) for 5 min + 25% Stamina.";
        furyT5.image = loadMaterialImage("ItemAndResources/potions/fury_t5.png");
        registry(220, furyT5);

        Consumable aegisT1 = new Consumable(221, "Minor Ward Vial", rarity.COMMON, Consumable.Consumabletype.BUFF, p -> {
            if (p.statusmng == null || p.statusmng.shield == null) return false;
            p.statusmng.trigger(p.statusmng.shield, p, 3600);
            return true;
        });
        aegisT1.description = "Grants Energy Shield barrier for 1 min.";
        aegisT1.image = loadMaterialImage("ItemAndResources/potions/aegis_t1.png");
        registry(221, aegisT1);

        Consumable aegisT2 = new Consumable(222, "Ward Flask", rarity.UNCOMMON, Consumable.Consumabletype.BUFF, p -> {
            if (p.statusmng == null || p.statusmng.shield == null) return false;
            p.statusmng.trigger(p.statusmng.shield, p, 7200);
            return true;
        });
        aegisT2.description = "Grants Energy Shield barrier for 2 min.";
        aegisT2.image = loadMaterialImage("ItemAndResources/potions/aegis_t2.png");
        registry(222, aegisT2);

        Consumable aegisT3 = new Consumable(223, "Aegis Renewal Flask", rarity.RARE, Consumable.Consumabletype.BUFF, p -> {
            if (p.statusmng == null || p.statusmng.shield == null || p.statusmng.heal == null) return false;
            p.statusmng.trigger(p.statusmng.shield, p, 10800);
            p.statusmng.trigger(p.statusmng.heal, p, 10800);
            return true;
        });
        aegisT3.description = "Grants Energy Shield barrier + HP regeneration for 3 min.";
        aegisT3.image = loadMaterialImage("ItemAndResources/potions/aegis_t3.png");
        registry(223, aegisT3);

        Consumable aegisT4 = new Consumable(224, "Sylvan Aegis Draught", rarity.EPIC, Consumable.Consumabletype.BUFF, p -> {
            if (p.statusmng == null || p.statusmng.shield == null || p.statusmng.nature == null) return false;
            p.statusmng.trigger(p.statusmng.shield, p, 14400);
            p.statusmng.trigger(p.statusmng.nature, p, 14400);
            return true;
        });
        aegisT4.description = "Grants Energy Shield + Nature aura (Mobility/Haste/Regen) for 4 min.";
        aegisT4.image = loadMaterialImage("ItemAndResources/potions/aegis_t4.png");
        registry(224, aegisT4);

        Consumable aegisT5 = new Consumable(225, "Sovereign Immortal Elixir", rarity.LEGENDARY, Consumable.Consumabletype.BUFF, p -> {
            if (p.statusmng == null || p.statusmng.buff == null || p.statusmng.shield == null || p.statusmng.nature == null) return false;
            p.statusmng.trigger(p.statusmng.buff, p, 18000);
            p.statusmng.trigger(p.statusmng.shield, p, 18000);
            p.statusmng.trigger(p.statusmng.nature, p, 18000);
            return true;
        });
        aegisT5.description = "Grants Fury Buff + Energy Shield + Nature aura for 5 min.";
        aegisT5.image = loadMaterialImage("ItemAndResources/potions/aegis_t5.png");
        registry(225, aegisT5);

        Consumable utilT1 = new Consumable(226, "Antidote Vial", rarity.COMMON, Consumable.Consumabletype.POTION, p -> {
            if (p.statusmng != null) {
                if (p.statusmng.poison != null && p.statusmng.poison.active) p.statusmng.poison.deactivate();
                if (p.statusmng.burn != null && p.statusmng.burn.active) p.statusmng.burn.deactivate();
            }
            return true;
        });
        utilT1.description = "Cleanses active Poison and Burn effects.";
        utilT1.image = loadMaterialImage("ItemAndResources/potions/util_t1.png");
        registry(226, utilT1);

        Consumable utilT2 = new Consumable(227, "Clarity Purifying Tonic", rarity.UNCOMMON, Consumable.Consumabletype.POTION, p -> {
            if (p.statusmng != null && p.statusmng.allStatuses != null) {
                for (StatusEffect.StatusEffect se : p.statusmng.allStatuses) {
                    if (se != null && se.active && (se.isDebuff || se.isCrowdControl)) se.deactivate();
                }
            }
            return true;
        });
        utilT2.description = "Cleanses all active Debuffs and Crowd Control.";
        utilT2.image = loadMaterialImage("ItemAndResources/potions/util_t2.png");
        registry(227, utilT2);

        Consumable utilT3 = new Consumable(228, "Panacea Elixir", rarity.RARE, Consumable.Consumabletype.POTION, p -> {
            if (p.statusmng != null && p.statusmng.allStatuses != null) {
                for (StatusEffect.StatusEffect se : p.statusmng.allStatuses) {
                    if (se != null && se.active && (se.isDebuff || se.isCrowdControl)) se.deactivate();
                }
            }
            p.stats.hp = Math.min(p.stats.basemaxhp, p.stats.hp + (int) Math.round(p.stats.basemaxhp * 0.35));
            p.stats.stamina = Math.min(p.stats.basestamina, p.stats.stamina + (int) Math.round(p.stats.basestamina * 0.35));
            p.stats.soulEnergy = Math.min(p.stats.maxsoulEnergy, p.stats.soulEnergy + p.stats.maxsoulEnergy * 0.35);
            return true;
        });
        utilT3.description = "Cleanses all Debuffs and restores 35% HP, Stamina & Soul.";
        utilT3.image = loadMaterialImage("ItemAndResources/potions/util_t3.png");
        registry(228, utilT3);

        Consumable utilT4 = new Consumable(229, "Scholar's Arcane Draught", rarity.EPIC, Consumable.Consumabletype.BUFF, p -> {
            p.stats.soulEnergy = Math.min(p.stats.maxsoulEnergy, p.stats.soulEnergy + p.stats.maxsoulEnergy * 0.50);
            p.stats.stamina = Math.min(p.stats.basestamina, p.stats.stamina + (int) Math.round(p.stats.basestamina * 0.50));
            if (p.statusmng != null && p.statusmng.nature != null) {
                p.statusmng.trigger(p.statusmng.nature, p, 10800);
            }
            return true;
        });
        utilT4.description = "Restores 50% Soul & Stamina and grants Nature aura for 3 min.";
        utilT4.image = loadMaterialImage("ItemAndResources/potions/util_t4.png");
        registry(229, utilT4);

        Consumable utilT5 = new Consumable(230, "Elixir of Second Wind", rarity.LEGENDARY, Consumable.Consumabletype.POTION, p -> {
            if (p.statusmng != null && p.statusmng.allStatuses != null) {
                for (StatusEffect.StatusEffect se : p.statusmng.allStatuses) {
                    if (se != null && se.active && (se.isDebuff || se.isCrowdControl)) se.deactivate();
                }
            }
            p.stats.hp = p.stats.basemaxhp;
            p.stats.energyshield = p.stats.maxenergyshield;
            p.stats.stamina = p.stats.basestamina;
            p.stats.soulEnergy = p.stats.maxsoulEnergy;
            return true;
        });
        utilT5.description = "Cleanses all Debuffs and fully restores HP, Shield, Stamina & Soul.";
        utilT5.image = loadMaterialImage("ItemAndResources/potions/util_t5.png");
        registry(230, utilT5);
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
            } else if (mold instanceof SkillScroll) {
                return new SkillScroll((SkillScroll) mold);
            } else if (mold instanceof SkillBook) {
                return new SkillBook((SkillBook) mold);
            } else if (mold instanceof Gem) {
                Gem gem = new Gem((Gem) mold);
                gem.count = Math.max(1, level);
                return gem;
            } else if (mold instanceof Consumable) {
                Consumable cons = new Consumable((Consumable) mold);
                cons.count = Math.max(1, level);
                return cons;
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
