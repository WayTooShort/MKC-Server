package de.sopra.entity.config;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Represents a player in the game, including their role, name, and selected character.
 */
@NoArgsConstructor
@AllArgsConstructor
@Data
public class Player {
    public Role type;
    public String name;
    public Character character;

}
