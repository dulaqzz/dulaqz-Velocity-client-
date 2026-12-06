package id.velocity.client.module;

public enum ModuleCategory {
    HUD("HUD"),
    VISUAL("Visual"),
    UTILITY("Utility");

    private final String displayName;

    ModuleCategory(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }
}
