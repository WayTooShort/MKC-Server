## Condensed Risk Variant Rules for AI Model

### 1. Game Objective
- **Players:** 2-7 (humans or AI)
- **Goal:** Achieve sole control of the entire realm
- **Characters:** Each player represents a unique character with specific colors for flags, units, and territories.

### 2. Victory Conditions
- **Immediate Victory:** Control all non-neutral territories.
- **End of Game:** If round limit is reached:
    1. Player with the most territories wins.
    2. Tie in territories: Player with more units wins.
    3. Tie in units: Player with more gold wins.
    4. Tie in gold: Random algorithm decides the winner.

### 3. Map and Territories
- **Map:** Divided into interconnected territories, each having 1-7 neighboring territories.
- **Terrain Types:** Plains, Water, Lava, Desert, Snow, Poison Forest.
- **Terrain Modifier:** Terrain affects combat (modifiers for each unit type).
- **Influence:** Different terrains affect unit combat effectiveness.
- **Gold Mines:** Increase territory income, require more units to control.
- **Control:** Territory control is established with a specific number of units, higher for territories with gold mines.

### 4. Units
- **Types:** Toasts, Dumbas, Koobras
- **Attributes:** Recruitment Cost, Maintenance Cost, Combat Strength
- **Desertion:** Units desert if maintenance costs are not met, calculated as a percentage of each unit type.

### 5. Rounds and Phases
- **Rounds:** Sequential phases in each round:
    1. **Supply Phase:** Calculate and distribute income, deduct maintenance costs.
    2. **Recruitment Phase:** Recruit units in controlled territories using available gold.
    3. **Movement Phase:** Decide unit movements to adjacent territories.
    4. **Combat Phase:** Engage in battles if units from different players occupy the same territory.
    5. **End Phase:** Check for desertions, territory control, and victory conditions.

### 5.1 Supply Phase
- **Income:** Sum of gold from controlled territories, affected by gold mines.
- **Maintenance:** Deduct gold for unit upkeep, set negative balances to zero.

### 5.2 Recruitment Phase
- **Recruitment:** Use gold to recruit units in controlled territories, adhering to maximum unit limits per territory.

### 5.3 Movement Phase
- **Movement:** Units can move to adjacent territories; all movements are hidden until executed by the server.

### 5.4 Combat Phase
- **Combat Resolution:** Based on unit numbers, combat strength, and terrain modifiers.
- **Combat Algorithm:** Calculate army strength, apply attack and defense bonuses, determine losses using a round-robin method.

#### 5.4.1 Combat example by references
```
Army A: Attacker
10 Toasts, 5 Dumbas, 3 Koobras
Army B: Defender
6 Toasts, 7 Dumbas, 2 Koobras
Terrain: Lava

Army Strength Calculation:
A = 10 * Toasts' Strength * Lava Modifier + 5 * Dumbas' Strength * Lava Modifier + 3 * Koobras' Strength * Lava Modifier
B = (6 * Toasts' Strength * Lava Modifier + 7 * Dumbas' Strength * Lava Modifier + 2 * Koobras' Strength * Lava Modifier) * Defense Bonus

Army A wins if A > B. Losses calculated and applied to units.
```

#### 5.4.2 Combat Example with Values
```
Armee A: Angreifer
10 Toasts, 5 Dumbas, 3 Koobras
Armee B: Verteidiger
6 Toasts, 7 Dumbas, 2 Koobras
Gebiet: Lava

ArmeestärkeA = 10 * 5 * 0.9 + 5 * 6 * 1.0 + 3 * 7 * 1.1 = 98.1
ArmeestärkeB = (6 * 5 * 0.9 + 7 * 6 * 1.0 + 2 * 7 * 1.1) * 1.1 = 92.84

Angreiferverlust = 44.56
Verteidigerverlust = 69.37
```

### 5.5 End Phase
- **Desertion:** Remove units if upkeep is unpaid.
- **Territory Control:** Update based on unit counts, check victory conditions.

### 6 Configuration Parameters
- **Game Configuration:** Determines unit costs, strengths, terrain modifiers, desertion rates, etc.