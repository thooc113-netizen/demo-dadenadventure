package Skill;

import java.awt.Color;
import entities.Entity;
import entities.Playertest;
import Skill.PassiveNode.NodeType;

public class PassiveSkillManager {
    public PassiveNode[] nodes;
    public Playertest player;
    public final int MAX_NODES = 140;

    // Unified Tier Colors (No Path Separation - Colored Strictly by Node Tier)
    public static final Color MINOR_COLOR    = new Color(120, 200, 255); // Crisp Ice Blue
    public static final Color MAJOR_COLOR    = new Color(255, 195, 55);  // Radiant Gold
    public static final Color KEYSTONE_COLOR = new Color(245, 75, 185);  // Mythic Amethyst-Crimson

    public PassiveSkillManager(Playertest p) {
        this.player = p;
        this.nodes = new PassiveNode[MAX_NODES];
        initNodes();
    }

    private PassiveNode addMinor(int id, String name, String desc, int[] parents, int x, int y) {
        PassiveNode n = new PassiveNode(player, id, name, desc, NodeType.MINOR, parents, x, y)
                .setThemeColor(MINOR_COLOR);
        nodes[id] = n;
        return n;
    }

    private PassiveNode addMajor(int id, String name, String desc, int[] parents, int x, int y) {
        PassiveNode n = new PassiveNode(player, id, name, desc, NodeType.MAJOR, parents, x, y)
                .setThemeColor(MAJOR_COLOR);
        nodes[id] = n;
        return n;
    }

    private void addKeystone(KeyStone ks) {
        ks.setThemeColor(KEYSTONE_COLOR);
        nodes[ks.id] = ks;
    }

    private void initNodes() {
        // =====================================================================
        // 1. TOP CROWN & DIAMOND ROOF (Nodes 0..14)
        // =====================================================================
        addMajor(0, "Origin of Awakening", "+25 Max HP, +10 Max Soul Energy", new int[] {}, 640, 100)
                .setBonusMaxHp(25).setBonusMaxSoulEnergy(10);
        nodes[0].unlocked = true;

        // Upper Antlers
        addMinor(1, "Swift Reflex I", "+2% Attack Haste", new int[] { 0 }, 595, 96).setBonusHaste(0.02);
        addMinor(2, "Keen Eye I", "+1.5% Critical Rate", new int[] { 1 }, 560, 108).setBonusCritRate(0.015);
        addMinor(3, "Iron Skin I", "+3 Defense", new int[] { 0 }, 685, 96).setBonusDefense(3);
        addMinor(4, "Vital Spark I", "+18 Max HP", new int[] { 3 }, 720, 108).setBonusMaxHp(18);

        // Central Diamond under Origin
        addMinor(5, "Striker's Edge I", "+3 Base Damage", new int[] { 0 }, 614, 124).setBonusDamage(3);
        addMinor(6, "Ward Initiate I", "+15 Max Energy Shield", new int[] { 0 }, 666, 124).setBonusMaxEnergyShield(15);
        addMinor(7, "Soul Conduit I", "+8 Max Soul Energy", new int[] { 5, 6 }, 640, 148).setBonusMaxSoulEnergy(8);

        // Left Roof Slope -> (460, 214)
        addMinor(8, "Brutal Force I", "+3 Base Damage", new int[] { 5 }, 576, 146).setBonusDamage(3);
        addMinor(9, "Sunder Edge I", "+2% Armor Penetration", new int[] { 8 }, 538, 168).setBonusArmorPen(0.02);
        addMinor(10, "Lethal Tempo I", "+2.5% Attack Haste", new int[] { 9 }, 500, 191).setBonusHaste(0.025);
        addMinor(11, "West Roof Nexus", "+20 Max HP, +2 Base Damage", new int[] { 10 }, 460, 214).setBonusMaxHp(20).setBonusDamage(2);

        // Right Roof Slope -> (780, 214)
        addMinor(12, "Sturdy Guard I", "+3 Defense", new int[] { 6 }, 704, 146).setBonusDefense(3);
        addMinor(13, "Arcane Mind I", "+2.5% Skill Recovery", new int[] { 12 }, 742, 168).setBonusSkillRecovery(0.025);
        addMinor(14, "East Roof Nexus", "+18 Max Energy Shield, +2 Defense", new int[] { 13 }, 780, 214).setBonusMaxEnergyShield(18).setBonusDefense(2);

        // =====================================================================
        // 2. UPPER-CENTER S-WAVE BRIDGE (Nodes 15..26)
        // =====================================================================
        addMinor(15, "Channeler's Step", "+2% Mobility", new int[] { 11 }, 502, 222).setBonusMobility(0.02);
        addMajor(16, "Crest of Precision", "+8 Base Damage, +3% Critical Rate", new int[] { 15 }, 542, 210)
                .setBonusDamage(8).setBonusCritRate(0.03);
        addMinor(17, "Ferocity I", "+6% Critical Severity", new int[] { 16 }, 562, 184).setBonusCritSeverity(0.06);
        addMinor(18, "Mind Quickening I", "+2.5% Skill Recovery", new int[] { 17 }, 592, 174).setBonusSkillRecovery(0.025);
        addMinor(19, "Soul Capacity I", "+10 Max Soul Energy", new int[] { 18 }, 620, 188).setBonusMaxSoulEnergy(10);

        // KEYSTONE 1: Arcane Spellweaver (Nestled inside Upper S-Wave)
        addKeystone(new SpellweaverKeystone(player, 20, new int[] { 19 }, 602, 212));

        addMinor(21, "Harmonic Flow I", "+2% Attack Haste", new int[] { 19 }, 612, 238).setBonusHaste(0.02);
        addMinor(22, "Luminous Core I", "+15 Max Energy Shield", new int[] { 21 }, 636, 254).setBonusMaxEnergyShield(15);
        addMinor(23, "Steadfast Will I", "+3% Control Resistance", new int[] { 22 }, 666, 250).setBonusControlResist(0.03);
        addMinor(24, "Aegis Link I", "+2% Block Rate", new int[] { 23 }, 690, 232).setBonusBlockRate(0.02);
        addMajor(25, "Crest of Resonance", "+30 Max Energy Shield, +4% Skill Recovery", new int[] { 24 }, 708, 210)
                .setBonusMaxEnergyShield(30).setBonusSkillRecovery(0.04);
        addMinor(26, "Astral Bridge", "+8 Max Soul Energy", new int[] { 25, 14 }, 746, 202).setBonusMaxSoulEnergy(8);

        // =====================================================================
        // 3. TOP-LEFT RADIAL FAN CLUSTER (Nodes 27..48)
        // =====================================================================
        addMinor(27, "Western Approach", "+3 Base Damage", new int[] { 11 }, 412, 214).setBonusDamage(3);
        addMinor(28, "Bloodied Edge I", "+6% Critical Severity", new int[] { 27 }, 366, 234).setBonusCritSeverity(0.06);
        addMajor(29, "Warlord's Star Hub", "+10 Base Damage, +3% Attack Haste", new int[] { 28 }, 316, 234)
                .setBonusDamage(10).setBonusHaste(0.03);

        // Upper-right branch from 27
        addMinor(30, "Piercing Gaze I", "+2% Armor Penetration", new int[] { 27 }, 390, 188).setBonusArmorPen(0.02);
        addMinor(31, "Piercing Gaze II", "+2.5% Armor Penetration", new int[] { 30 }, 408, 162).setBonusArmorPen(0.025);
        addMinor(32, "Piercing Gaze III", "+3% Armor Penetration", new int[] { 31 }, 426, 136).setBonusArmorPen(0.03);

        // Ray 1: Long Up-Left to Blood Frenzy Keystone
        addMinor(33, "Savage Might I", "+4 Base Damage", new int[] { 29 }, 284, 200).setBonusDamage(4);
        addMinor(34, "Savage Might II", "+4 Base Damage", new int[] { 33 }, 252, 172).setBonusDamage(4);
        addMinor(35, "Crimson Fury", "+8% Critical Severity", new int[] { 34 }, 218, 146).setBonusCritSeverity(0.08);
        // KEYSTONE 2: Blood Frenzy
        BloodFrenzyKeystone key =  new BloodFrenzyKeystone(player, 36, new int[] { 35 }, 180, 122);
        key.unlocked = false;
        addKeystone(key);

        // Ray 2: Up-Vertical Fork
        addMinor(37, "Battle Alacrity", "+2.5% Attack Haste", new int[] { 29 }, 316, 192).setBonusHaste(0.025);
        addMinor(38, "Twin Fang Left", "+1.5% Critical Rate", new int[] { 37 }, 298, 158).setBonusCritRate(0.015);
        addMinor(39, "Twin Fang Right", "+6% Critical Severity", new int[] { 37 }, 334, 158).setBonusCritSeverity(0.06);

        // Ray 3: Left Horizontal Diamond
        addMinor(40, "Vanguard Reach", "+3 Base Damage", new int[] { 29 }, 274, 234).setBonusDamage(3);
        addMinor(41, "Upper Blade Node", "+2.5% Attack Haste", new int[] { 40 }, 238, 214).setBonusHaste(0.025);
        addMinor(42, "Razor Tip I", "+2% Critical Rate", new int[] { 41 }, 202, 198).setBonusCritRate(0.02);
        addMinor(43, "Lower Blade Node", "+20 Max HP", new int[] { 40 }, 238, 254).setBonusMaxHp(20);
        addMinor(44, "Razor Tip II", "+2.5% Armor Penetration", new int[] { 43 }, 202, 270).setBonusArmorPen(0.025);
        addMajor(45, "crimson Vanguard Crest", "+12 Base Damage, +4% Armor Penetration", new int[] { 42, 44 }, 164, 234)
                .setBonusDamage(12).setBonusArmorPen(0.04);

        // Ray 4: Down-Left & Down-Vertical Spokes
        addMinor(46, "Outrider Stride I", "+2% Mobility", new int[] { 29 }, 284, 268).setBonusMobility(0.02);
        addMinor(47, "Outrider Stride II", "+2.5% Mobility", new int[] { 46 }, 252, 296).setBonusMobility(0.025);
        addMinor(48, "Stalwart Grip", "+25 Max HP", new int[] { 29 }, 316, 282).setBonusMaxHp(25);

        // =====================================================================
        // 4. TOP-RIGHT RADIAL FAN CLUSTER (Nodes 49..70)
        // =====================================================================
        addMinor(49, "Eastern Approach", "+3 Defense", new int[] { 14 }, 828, 214).setBonusDefense(3);
        addMinor(50, "Bastion Plating I", "+20 Max Energy Shield", new int[] { 49 }, 874, 214).setBonusMaxEnergyShield(20);
        addMajor(51, "Sentinel's Star Hub", "+10 Defense, +35 Max HP", new int[] { 50 }, 924, 214)
                .setBonusDefense(10).setBonusMaxHp(35);

        // Upper-left branch from 49
        addMinor(52, "Soul Preservation I", "Reduces Soul decay", new int[] { 49 }, 850, 186).setBonusSoulDecayReduction(0.001);
        addMinor(53, "Soul Preservation II", "+10 Max Soul Energy", new int[] { 52 }, 832, 160).setBonusMaxSoulEnergy(10);
        addMinor(54, "Soul Preservation III", "+3% Skill Recovery", new int[] { 53 }, 814, 134).setBonusSkillRecovery(0.03);

        // Ray 1: Long Up-Right to Emergency Shield Keystone
        addMinor(55, "Fortified Wall I", "+4 Defense", new int[] { 51 }, 956, 184).setBonusDefense(4);
        addMinor(56, "Fortified Wall II", "+25 Max HP", new int[] { 55 }, 988, 158).setBonusMaxHp(25);
        addMinor(57, "Aegis Barrier", "+25 Max Energy Shield", new int[] { 56 }, 1022, 134).setBonusMaxEnergyShield(25);
        // KEYSTONE 3: Emergency Aegis
        KeyStone key1 = new EmergencyShieldKeyStone(player, 58, new int[] { 57 }, 1060, 114);
        key1.unlocked = true;
        addKeystone(key1);

        // Ray 2: Up-Vertical Fork
        addMinor(59, "Shield Bearer", "+2% Block Rate", new int[] { 51 }, 924, 174).setBonusBlockRate(0.02);
        addMinor(60, "Tower Guard Left", "+3% Control Resistance", new int[] { 59 }, 906, 140).setBonusControlResist(0.03);
        addMinor(61, "Tower Guard Right", "+2% Block Rate", new int[] { 59 }, 942, 140).setBonusBlockRate(0.02);

        // Ray 3: Right Horizontal Diamond
        addMinor(62, "Citadel Reach", "+20 Max HP", new int[] { 51 }, 966, 214).setBonusMaxHp(20);
        addMinor(63, "Upper Ward Node", "+18 Max Energy Shield", new int[] { 62 }, 1002, 194).setBonusMaxEnergyShield(18);
        addMinor(64, "Prism Ward I", "+4 Defense", new int[] { 63 }, 1038, 178).setBonusDefense(4);
        addMinor(65, "Lower Ward Node", "+2% Block Rate", new int[] { 62 }, 1002, 234).setBonusBlockRate(0.02);
        addMinor(66, "Prism Ward II", "+3% Control Resistance", new int[] { 65 }, 1038, 250).setBonusControlResist(0.03);
        addMajor(67, "Sapphire Bulwark Crest", "+50 Max HP, +35 Max Energy Shield", new int[] { 64, 66 }, 1076, 214)
                .setBonusMaxHp(50).setBonusMaxEnergyShield(35);

        // Ray 4: Down-Right & Down-Vertical Spokes
        addMinor(68, "Iron Tenacity I", "+3% Control Resistance", new int[] { 51 }, 956, 248).setBonusControlResist(0.03);
        addMinor(69, "Iron Tenacity II", "+25 Max HP", new int[] { 68 }, 988, 276).setBonusMaxHp(25);
        addMinor(70, "Grounded Stance", "+4 Defense", new int[] { 51 }, 924, 264).setBonusDefense(4);

        // =====================================================================
        // 5. MID-LEFT CONSTELLATION & FIBONACCI SPIRAL (Nodes 71..86)
        // =====================================================================
        addMinor(71, "West Spine Link", "+3 Base Damage", new int[] { 11 }, 460, 278).setBonusDamage(3);
        addMinor(72, "Inner Focus I", "+2% Critical Rate", new int[] { 71 }, 514, 278).setBonusCritRate(0.02);
        addMinor(73, "Convergence Node", "+3% Attack Haste", new int[] { 72 }, 548, 304).setBonusHaste(0.03);
        addMinor(74, "Dueling Stance I", "+3 Base Damage", new int[] { 73 }, 516, 332).setBonusDamage(3);
        addMinor(75, "Dueling Stance II", "+6% Critical Severity", new int[] { 74 }, 492, 356).setBonusCritSeverity(0.06);
        addMajor(76, "Blade Master's Seal", "+10 Base Damage, +8% Critical Severity", new int[] { 73 }, 564, 344)
                .setBonusDamage(10).setBonusCritSeverity(0.08);

        // Iconic Left Fibonacci Spiral -> Crimson Executioner Keystone
        addMinor(77, "Spiral Entry", "+2.5% Armor Penetration", new int[] { 71 }, 404, 326).setBonusArmorPen(0.025);
        addMinor(78, "Spiral Coil I", "+3 Base Damage", new int[] { 77 }, 362, 360).setBonusDamage(3);
        addMinor(79, "Spiral Coil II", "+2% Attack Haste", new int[] { 78 }, 336, 404).setBonusHaste(0.02);
        addMinor(80, "Spiral Coil III", "+6% Critical Severity", new int[] { 79 }, 352, 448).setBonusCritSeverity(0.06);
        addMinor(81, "Spiral Coil IV", "+1.5% Critical Rate", new int[] { 80 }, 392, 470).setBonusCritRate(0.015);
        addMinor(82, "Spiral Coil V", "+4 Base Damage", new int[] { 81 }, 434, 446).setBonusDamage(4);
        addMinor(83, "Spiral Coil VI", "+2.5% Armor Penetration", new int[] { 82 }, 442, 404).setBonusArmorPen(0.025);
        addMinor(84, "Spiral Coil VII", "+2.5% Attack Haste", new int[] { 83 }, 414, 376).setBonusHaste(0.025);
        addMinor(85, "Spiral Inner Eye", "+8% Critical Severity", new int[] { 84 }, 380, 390).setBonusCritSeverity(0.08);
        // KEYSTONE 4: Crimson Executioner (Center of the Left Spiral!)
        addKeystone(new ExecutionerKeystone(player, 86, new int[] { 85 }, 396, 418));

        // =====================================================================
        // 6. CENTRAL A-FRAME PYRAMID & HEART CONSTELLATION (Nodes 87..114)
        // =====================================================================
        // KEYSTONE 5: Tempest Rhythm (Central Pyramid Apex!)
        addKeystone(new TempestRhythmKeystone(player, 87, new int[] { 73 }, 622, 344));
        addMinor(88, "Pendulum Core", "+12 Max Soul Energy, +2% Haste", new int[] { 87 }, 622, 384)
                .setBonusMaxSoulEnergy(12).setBonusHaste(0.02);

        // Left Slope of Central Pyramid
        addMinor(89, "West Pyramid Ascent I", "+3 Base Damage", new int[] { 87 }, 584, 382).setBonusDamage(3);
        addMinor(90, "West Pyramid Ascent II", "+2.5% Attack Haste", new int[] { 89 }, 548, 418).setBonusHaste(0.025);
        addMinor(91, "West Pyramid Ascent III", "+2% Critical Rate", new int[] { 90 }, 512, 454).setBonusCritRate(0.02);
        addMajor(92, "West Pyramid Cornerstone", "+12 Base Damage, +30 Max HP", new int[] { 91, 81 }, 472, 494)
                .setBonusDamage(12).setBonusMaxHp(30);

        // Right Slope of Central Pyramid
        addMinor(93, "East Pyramid Ascent I", "+18 Max Energy Shield", new int[] { 87 }, 660, 382).setBonusMaxEnergyShield(18);
        addMinor(94, "East Pyramid Ascent II", "+3% Skill Recovery", new int[] { 93 }, 696, 418).setBonusSkillRecovery(0.03);
        addMinor(95, "East Pyramid Ascent III", "+3 Defense", new int[] { 94 }, 732, 454).setBonusDefense(3);
        addMajor(96, "East Pyramid Cornerstone", "+40 Max Energy Shield, +8 Defense", new int[] { 95 }, 772, 494)
                .setBonusMaxEnergyShield(40).setBonusDefense(8);

        // Right Spine & Heart Loop
        addMinor(97, "East Spine Link", "+10 Max Soul Energy", new int[] { 14 }, 780, 298).setBonusMaxSoulEnergy(10);
        addMinor(98, "Starlight Descent I", "+2.5% Skill Recovery", new int[] { 97 }, 826, 346).setBonusSkillRecovery(0.025);
        addMinor(99, "Starlight Descent II", "+2% Mobility", new int[] { 98 }, 872, 394).setBonusMobility(0.02);
        addMinor(100, "Starlight Descent III", "+20 Max Energy Shield", new int[] { 99 }, 918, 442).setBonusMaxEnergyShield(20);

        // Heart Loop nestled at (752, 384)
        addMinor(101, "Heart Pulse I", "+20 Max HP", new int[] { 97 }, 742, 348).setBonusMaxHp(20);
        addMinor(102, "Heart Pulse II", "+15 Max Energy Shield", new int[] { 101 }, 718, 368).setBonusMaxEnergyShield(15);
        addMinor(103, "Heart Pulse III", "+3 Defense", new int[] { 102 }, 718, 398).setBonusDefense(3);
        addMinor(104, "Heart Apex", "+12 Max Soul Energy", new int[] { 103 }, 752, 424).setBonusMaxSoulEnergy(12);
        addMinor(105, "Heart Pulse IV", "+2.5% Skill Recovery", new int[] { 104 }, 786, 398).setBonusSkillRecovery(0.025);
        addMinor(106, "Heart Pulse V", "+20 Max HP", new int[] { 105 }, 786, 368).setBonusMaxHp(20);
        addMinor(107, "Heart Pulse VI", "Reduces Soul decay", new int[] { 106 }, 764, 348).setBonusSoulDecayReduction(0.001);
        addMajor(108, "Heart of Radiance", "+45 Max HP, +20 Max Soul Energy", new int[] { 102, 105 }, 752, 384)
                .setBonusMaxHp(45).setBonusMaxSoulEnergy(20);

        // Right Hook Spiral -> Soul Overdrive Keystone
        addMinor(109, "Emerald Hook I", "+2% Critical Rate", new int[] { 99 }, 856, 430).setBonusCritRate(0.02);
        addMinor(110, "Emerald Hook II", "+6% Critical Severity", new int[] { 109 }, 836, 454).setBonusCritSeverity(0.06);
        addMinor(111, "Emerald Hook III", "+3% Skill Recovery", new int[] { 110 }, 862, 474).setBonusSkillRecovery(0.03);
        addMinor(112, "Emerald Hook IV", "+10 Max Soul Energy", new int[] { 111 }, 848, 502).setBonusMaxSoulEnergy(10);
        addMinor(113, "Emerald Hook V", "+2% Critical Rate", new int[] { 112 }, 820, 492).setBonusCritRate(0.02);
        // KEYSTONE 6: Soul Overdrive (Right Hook Gem!)
        addKeystone(new SoulCritKeystone(player, 114, new int[] { 113 }, 808, 466));

        // =====================================================================
        // 7. BOTTOM-CENTER S-WAVE & LOWER WINGS (Nodes 115..139)
        // =====================================================================
        addMinor(115, "Nether Wave I", "+3 Base Damage", new int[] { 92 }, 512, 514).setBonusDamage(3);
        addMajor(116, "Nether Conduit West", "+8 Base Damage, +25 Max Energy Shield", new int[] { 115 }, 552, 524)
                .setBonusDamage(8).setBonusMaxEnergyShield(25);
        addMinor(117, "Nether Wave II", "+2.5% Armor Penetration", new int[] { 116 }, 574, 496).setBonusArmorPen(0.025);
        addMinor(118, "Nether Wave III", "+10 Max Soul Energy", new int[] { 117 }, 602, 480).setBonusMaxSoulEnergy(10);
        addMinor(119, "Nether Wave IV", "+6% Critical Severity", new int[] { 118 }, 630, 492).setBonusCritSeverity(0.06);
        // KEYSTONE 7: Abyssal Soul Pact (Bottom Center S-Wave Core!)
        addKeystone(new AbyssalPactKeystone(player, 120, new int[] { 119 }, 630, 524));

        addMinor(121, "Nether Wave V", "+3% Control Resistance", new int[] { 119 }, 658, 544).setBonusControlResist(0.03);
        addMinor(122, "Nether Wave VI", "+20 Max Energy Shield", new int[] { 121 }, 690, 536).setBonusMaxEnergyShield(20);
        addMajor(123, "Nether Conduit East", "+35 Max Energy Shield, +4% Skill Recovery", new int[] { 122, 96 }, 726, 514)
                .setBonusMaxEnergyShield(35).setBonusSkillRecovery(0.04);

        // Lower-Left Wing & Lattice -> Phantom Step Keystone
        addMinor(124, "Shadow Stride I", "+2.5% Mobility", new int[] { 79 }, 296, 444).setBonusMobility(0.025);
        addMinor(125, "Shadow Stride II", "+2% Block Rate", new int[] { 124, 92 }, 296, 514).setBonusBlockRate(0.02);
        addMinor(126, "Night Stalker I", "+2.5% Attack Haste", new int[] { 124 }, 246, 484).setBonusHaste(0.025);
        addMinor(127, "Night Stalker II", "+3 Base Damage", new int[] { 126 }, 196, 524).setBonusDamage(3);
        addMajor(128, "Duskblade Anchor", "+10 Base Damage, +5% Mobility", new int[] { 127 }, 146, 564)
                .setBonusDamage(10).setBonusMobility(0.05);
        addMinor(129, "Evasive Footwork I", "+2.5% Mobility", new int[] { 125, 92 }, 366, 548).setBonusMobility(0.025);
        addMinor(130, "Evasive Footwork II", "+2.5% Block Rate", new int[] { 129 }, 336, 594).setBonusBlockRate(0.025);
        // KEYSTONE 8: Phantom Step
        addKeystone(new PhantomStepKeystone(player, 131, new int[] { 126, 125, 130 }, 246, 584));

        // Lower-Right Wing & Diamond Cluster -> Ironclad Retribution Keystone
        addMinor(132, "Bastion Outer Link", "+4 Defense", new int[] { 100 }, 956, 484).setBonusDefense(4);
        addMinor(133, "Bastion March I", "+25 Max HP", new int[] { 132 }, 1004, 528).setBonusMaxHp(25);
        addMajor(134, "Colossus Anchor", "+12 Defense, +50 Max HP", new int[] { 133 }, 1054, 572)
                .setBonusDefense(12).setBonusMaxHp(50);
        addMinor(135, "Iron Lattice I", "+2% Block Rate", new int[] { 100, 96 }, 896, 514).setBonusBlockRate(0.02);
        addMinor(136, "Iron Lattice II", "+4 Defense", new int[] { 96, 135 }, 832, 554).setBonusDefense(4);
        addMinor(137, "Diamond Guard Left", "+25 Max Energy Shield", new int[] { 136 }, 796, 594).setBonusMaxEnergyShield(25);
        addMajor(138, "Diamond Guard Hub", "+10 Defense, +3% Block Rate", new int[] { 136 }, 868, 594)
                .setBonusDefense(10).setBonusBlockRate(0.03);
        // KEYSTONE 9: Ironclad Retribution
        addKeystone(new ThornsBastionKeystone(player, 139, new int[] { 132, 135, 138 }, 946, 584));
    }

    public boolean areConnected(int idA, int idB) {
        if (idA < 0 || idA >= MAX_NODES || idB < 0 || idB >= MAX_NODES) return false;
        PassiveNode a = nodes[idA];
        PassiveNode b = nodes[idB];
        if (a == null || b == null) return false;
        if (a.parentIds != null) {
            for (int p : a.parentIds) if (p == idB) return true;
        }
        if (b.parentIds != null) {
            for (int p : b.parentIds) if (p == idA) return true;
        }
        return false;
    }

    public boolean canUnlock(int nodeId) {
        if (nodeId < 0 || nodeId >= MAX_NODES || nodes[nodeId] == null)
            return false;

        PassiveNode target = nodes[nodeId];
        if (target.unlocked)
            return false;

        int cost = (target.nodetype == NodeType.KEYSTONE) ? 3 : (target.nodetype == NodeType.MAJOR ? 2 : 1);
        if (player.stats.passiveSkillPoints < cost)
            return false;

        if (target.parentIds == null || target.parentIds.length == 0)
            return true;

        // Check direct parents
        for (int parentId : target.parentIds) {
            if (parentId >= 0 && parentId < MAX_NODES && nodes[parentId] != null && nodes[parentId].unlocked) {
                return true;
            }
        }
        // Check bidirectional graph neighbors (allows traversing loops/bridges from either side)
        for (int i = 0; i < MAX_NODES; i++) {
            PassiveNode other = nodes[i];
            if (other != null && other.unlocked && other.parentIds != null) {
                for (int pid : other.parentIds) {
                    if (pid == nodeId) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public boolean unlockNode(int nodeId) {
        if (canUnlock(nodeId)) {
            PassiveNode target = nodes[nodeId];
            int cost = (target.nodetype == NodeType.KEYSTONE) ? 3 : (target.nodetype == NodeType.MAJOR ? 2 : 1);
            player.stats.passiveSkillPoints -= cost;
            target.unlocked = true;

            player.stats.updatePlayerStats(player);
            player.gp.playSound(entities.SoundURL.NODE_UNLOCK);
            return true;
        }
        return false;
    }

    public void applyAllPassives() {
        for (int i = 0; i < MAX_NODES; i++) {
            if (nodes[i] != null && nodes[i].unlocked) {
                nodes[i].boost();
            }
        }
    }

    public void update() {
        for (int i = 0; i < MAX_NODES; i++) {
            if (nodes[i] instanceof KeyStone ks) {
                ks.updateKeyStone();
            }
        }
    }

    public void notifyOnHitEnemy(Entity target, int finalDamage, boolean isCrit) {
        for (int i = 0; i < MAX_NODES; i++) {
            if (nodes[i] instanceof KeyStone ks && ks.unlocked) {
                ks.onHitEnemy(target, finalDamage, isCrit);
            }
        }
    }

    public void handleIncomingDamage(Entity attacker, int dmg) {
        for (int i = 0; i < MAX_NODES; i++) {
            if (nodes[i] instanceof KeyStone ks && ks.unlocked) {
                ks.damageTriggerChecker(attacker, dmg);
            }
        }
    }
}