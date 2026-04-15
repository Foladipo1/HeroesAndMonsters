# CS611 - Assignment 4
## Legends of Valor
---------------------------------------------------------------------------
- Name: Mofolaoluwarera Oladipo / Ian Ding
- Email: foladipo@bu.edu / iding918@bu.edu
- Student ID: U13203597 / U662239752

## Files
---------------------------------------------------------------------------

Main.java: Entry point for the game. Creates and starts a Game instance.

Game.java: Core game loop for Legends of Valor. Manages hero selection,
lane assignment, round progression, hero and monster turns, terrain bonus
application, market access, wave spawning, win/loss detection, and board
display.

LivingEntity.java: Abstract base class for all living entities. Holds
name, HP, and level. Defines takeDamage, isAlive, and abstract dodge.

Hero.java: Abstract class extending LivingEntity. Adds hero-specific
fields like MP, strength, dexterity, agility, gold, exp, equipped weapon,
equipped armor, and inventory. Handles leveling up and dodge calculation.

Warrior.java: Extends Hero. Favored in strength and agility.

Sorcerer.java: Extends Hero. Favored in dexterity and agility.

Paladin.java: Extends Hero. Favored in strength and dexterity.

Monster.java: Abstract class extending LivingEntity. Adds monster-specific
fields like baseDamage, defense, and dodgeChance.

Dragon.java: Extends Monster. Favored in base damage.

Exoskeleton.java: Extends Monster. Favored in defense.

Spirit.java: Extends Monster. Favored in dodge chance.


Combatant.java: Interface defining shared battle behaviors.

Item.java: Abstract base class for all items. Holds name, price, level,
usesRemaining, and maxUses.

Weapon.java: Extends Item. Has damage and handsRequired fields.

Armor.java: Extends Item. Has damageReduction field.

Potion.java: Extends Item. Has effectAmount and attribute fields.


Spell.java: Abstract class extending Item. Has damage and manaCost.


FireSpell.java: Extends Spell. Reduces target monster defense by 10%.

IceSpell.java: Extends Spell. Reduces target monster base damage by 10%.

LightningSpell.java: Extends Spell. Reduces target monster dodge by 10%.

Inventory.java: Manages a hero's items. Handles adding, removing, using,
and filtering by type. 

Battle.java: Legacy from HM1. Not used in Legends of Valor. Combat is
handled inline in Game.java.

World.java: Generates the 8x8 Legends of Valor board. Places walls at
columns 2 and 5, Nexus rows at 0 and 7, and randomly distributes terrain
tiles (Plain, Bush, Cave, Koulou, Obstacle) in lane interiors.

Space.java: Abstract base class for all grid spaces. Holds row, col,
symbol, and abstract canEnter().

NexusSpace.java: Nexus cell for heroes or monsters. Hero Nexus doubles
as a market.

BushSpace.java: Grants +10% dexterity to heroes while occupied.

CaveSpace.java: Grants +10% agility to heroes while occupied.

KoulouSpace.java: Grants +10% strength to heroes while occupied.

ObstacleSpace.java: Blocks movement. Can be removed by a hero action.

CommonSpace.java: Plain space with no special attributes.

InaccessibleSpace.java: Wall space. Cannot be entered by anyone.

MarketSpace.java: Legacy from HM1. Not used in Legends of Valor.

Market.java: Stocks all items and handles buying, selling, and repairing.
Filters items by hero level.

Level.java: Legacy from HM1. Not used in Legends of Valor.

DataLoader.java: Static utility. Reads all resource files and returns
typed lists of heroes, monsters, and items.

Color.java: Utility class holding ANSI color codes and helper methods
for colored terminal output.

## Notes
---------------------------------------------------------------------------

1. **HeroUnit / MonsterUnit Inner Classes**: Rather than adding positional
state to Hero and Monster directly, Game.java wraps each entity in an
inner class (HeroUnit / MonsterUnit) that tracks row, col, lane, and
spawn point. 

2. **Market at Hero Nexus**: The market is accessed via NexusSpace.isMarket()
combined with a shared Market object in Game.java.

3. **BFS Lane Reachability**: World.java re-rolls terrain if BFS finds any
lane is fully blocked by obstacles. This guarantees the game is always
winnable without requiring manual board validation.

4. **Wave Spawning**: New monsters spawn every 8 rounds, one per lane,
leveled to the highest hero level. Monster indices increment globally
across all waves so board display always shows unique IDs (M1, M2, etc.).


## How to Compile and Run
---------------------------------------------------------------------------

On Mac/Linux/Git Bash:

cd Valor
mkdir -p out
javac -d out $(find . -name "*.java")
java -cp out Valor.Main

On windows:
cd Valor
mkdir -p out
javac -d out (Get-ChildItem -Recurse -Filter *.java | Select-Object -ExpandProperty FullName)
java -cp out Valor.Main

## Input/Output Example
---------------------------------------------------------------------------

========================================
         LEGENDS OF VALOR               
========================================
  Monsters are invading from the north.
  Defeat them, level up your heroes,
  and fight your way to the Monster Nexus to become a legend.

  Don't let the monsters reach your Nexus at the bottom, or it's game over!

========================================
  Type 10 at any time during your turn
  to view the full how-to-play guide.
========================================

Select exactly 3 heroes.

Hero 1 class: 1.Warrior 2.Sorcerer 3.Paladin
1
1. Gaerdal_Ironhand | LVL:1 | HP:100 | MP:100 | STR:700 | DEX:600 | AGI:500
2. Sehanine_Monnbow | LVL:1 | HP:100 | MP:600 | STR:700 | DEX:500 | AGI:800
3. Muamman_Duathall | LVL:1 | HP:100 | MP:300 | STR:900 | DEX:750 | AGI:500
4. Flandal_Steelskin | LVL:1 | HP:100 | MP:200 | STR:750 | DEX:700 | AGI:650
5. Undefeated_Yoj | LVL:1 | HP:100 | MP:400 | STR:800 | DEX:700 | AGI:400
6. Eunoia_Cyn | LVL:1 | HP:100 | MP:400 | STR:700 | DEX:600 | AGI:800
1
Assign lane for Gaerdal_Ironhand: 1.Top 2.Mid 3.Bot
1

Hero 2 class: 1.Warrior 2.Sorcerer 3.Paladin
2
1. Rillifane_Rallathil | LVL:1 | HP:100 | MP:1300 | STR:750 | DEX:500 | AGI:450
2. Segojan_Earthcaller | LVL:1 | HP:100 | MP:900 | STR:800 | DEX:650 | AGI:500
3. Reign_Havoc | LVL:1 | HP:100 | MP:800 | STR:800 | DEX:800 | AGI:800
4. Reverie_Ashels | LVL:1 | HP:100 | MP:900 | STR:800 | DEX:400 | AGI:700
5. Kalabar | LVL:1 | HP:100 | MP:800 | STR:850 | DEX:600 | AGI:400
6. Skye_Soar | LVL:1 | HP:100 | MP:1000 | STR:700 | DEX:500 | AGI:400
2
Assign lane for Segojan_Earthcaller: 1.Top 2.Mid 3.Bot
2

Hero 3 class: 1.Warrior 2.Sorcerer 3.Paladin
3
1. Parzival | LVL:1 | HP:100 | MP:300 | STR:750 | DEX:700 | AGI:650
2. Sehanine_Moonbow | LVL:1 | HP:100 | MP:300 | STR:750 | DEX:700 | AGI:700
3. Skoraeus_Stonebones | LVL:1 | HP:100 | MP:250 | STR:650 | DEX:350 | AGI:600
4. Garl_Glittergold | LVL:1 | HP:100 | MP:100 | STR:600 | DEX:400 | AGI:500
5. Amaryllis_Astra | LVL:1 | HP:100 | MP:500 | STR:500 | DEX:500 | AGI:500
6. Caliber_Heist | LVL:1 | HP:100 | MP:400 | STR:400 | DEX:400 | AGI:400
3
Assign lane for Skoraeus_Stonebones: 1.Top 2.Mid 3.Bot
3

==== ROUND 1 ====

[ MN ][M1 ][ XX ][ MN ][M2 ][ XX ][ MN ][M3 ]
[ OB ][ KO ][ XX ][ BS ][ KO ][ XX ][ .. ][ KO ]
[ .. ][ .. ][ XX ][ CV ][ OB ][ XX ][ CV ][ BS ]
[ CV ][ BS ][ XX ][ CV ][ .. ][ XX ][ BS ][ BS ]
[ KO ][ OB ][ XX ][ .. ][ OB ][ XX ][ BS ][ KO ]
[ .. ][ OB ][ XX ][ CV ][ OB ][ XX ][ .. ][ KO ]
[ .. ][ .. ][ XX ][ .. ][ .. ][ XX ][ .. ][ CV ]
[H1 ][ HN ][ XX ][H2 ][ HN ][ XX ][H3 ][ HN ]

 HN =Hero Nexus(market)   MN =Monster Nexus   XX =Wall   OB =Obstacle   BS =Bush   CV =Cave   KO =Koulou   .. =Plain

Gaerdal_Ironhand | LVL:1 | HP:100 | MP:100 | Gold:1854 | (7,0)
Segojan_Earthcaller | LVL:1 | HP:100 | MP:900 | Gold:3000 | (7,3)
Skoraeus_Stonebones | LVL:1 | HP:100 | MP:250 | Gold:3000 | (7,6)
Heroes' turn

Gaerdal_Ironhand at (7,0) lane 1
At hero Nexus market. Open market now? (y/n)
n
1.Move 2.Attack 3.Cast Spell 4.Use Potion 5.Equip 6.Teleport 7.Recall 8.Remove Obstacle 9.Pass 10.Help 11.Quit
1
Move: 1.North 2.South 3.West 4.East
1

Segojan_Earthcaller at (7,3) lane 2
At hero Nexus market. Open market now? (y/n)
y
1.Buy 2.Sell 3.Repair 4.Exit
q
Enter a number from 1 to 4.
1
Category: 1.Weapons 2.Armor 3.Potions 4.Spells
3
1. Healing_Potion price:250 lvl:1
2. Strength_Potion price:200 lvl:1
2
Bought Strength_Potion
1.Buy 2.Sell 3.Repair 4.Exit
4
1.Move 2.Attack 3.Cast Spell 4.Use Potion 5.Equip 6.Teleport 7.Recall 8.Remove Obstacle 9.Pass 10.Help 11.Quit
11

Thanks for playing Legends of Valor. Goodbye!
