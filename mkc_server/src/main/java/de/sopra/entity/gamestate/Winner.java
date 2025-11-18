package de.sopra.entity.gamestate;

import de.sopra.entity.config.WinCondition;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Winner {
    UUID playerID;
    WinCondition winCondition;
}
