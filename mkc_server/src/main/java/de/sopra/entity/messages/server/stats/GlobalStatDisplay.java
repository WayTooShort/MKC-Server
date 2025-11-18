package de.sopra.entity.messages.server.stats;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
/**
 * Represents a display of global statistics, including the display name and value.
 */
@NoArgsConstructor
@AllArgsConstructor
@Data
public class GlobalStatDisplay {
    public String displayName;
    public String displayValue;
}
