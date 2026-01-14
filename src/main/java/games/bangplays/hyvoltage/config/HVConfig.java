package games.bangplays.hyvoltage.config;

import com.google.gson.annotations.SerializedName;

/**
 * HyVoltage configuration.
 *
 * <p>HyVoltage itself has minimal configuration - only plugin-level settings like debug mode.
 * All electrical system parameters (voltage tiers, loss models, etc.) are managed through the API
 * by mods that use HyVoltage.</p>
 *
 * <p>This design allows multiple mods to coexist with different electrical configurations
 * without conflicts.</p>
 */
public class HVConfig {

    @SerializedName("debugMode")
    private boolean debugMode = false;

    /**
     * Get debug mode.
     *
     * <p>When enabled, HyVoltage will log detailed debug information about network
     * topology, power flow, and simulation state.</p>
     *
     * @return true if debug mode is enabled
     */
    public boolean isDebugMode() {
        return debugMode;
    }

    /**
     * Set debug mode.
     *
     * @param debugMode true to enable debug mode
     */
    public void setDebugMode(boolean debugMode) {
        this.debugMode = debugMode;
    }
}
