package work.fking.masteringmixology;

import net.runelite.client.util.Text;

public enum PotionModifier {
    // Clicking the quick-time event on the Agitator gives 14 experience, this event can happen 1-2 times
    HOMOGENOUS(AlchemyObject.AGITATOR, 21, "Homogenous", "H"),
    // Each click on the Retort gives 2 experience for a max of 10 clicks
    CONCENTRATED(AlchemyObject.RETORT, 20, "Concentrated", "Co"),
    // Clicking the quick-time event on the Alembic gives 14 experience
    CRYSTALISED(AlchemyObject.ALEMBIC, 14, "Crystalised", "Cr");

    private static final PotionModifier[] TYPES = PotionModifier.values();

    private final AlchemyObject alchemyObject;
    private final int quickActionExperience;
    private final String inspectionName;
    private final String inventoryLabel;

    PotionModifier(AlchemyObject alchemyObject, int quickActionExperience, String inspectionName, String inventoryLabel) {
        this.alchemyObject = alchemyObject;
        this.quickActionExperience = quickActionExperience;
        this.inspectionName = inspectionName;
        this.inventoryLabel = inventoryLabel;
    }

    public static PotionModifier from(int potionModifierId) {
        if (potionModifierId < 0 || potionModifierId >= TYPES.length) {
            return null;
        }
        return TYPES[potionModifierId];
    }

    static PotionModifier fromInspection(String text) {
        if (text == null) {
            return null;
        }

        var description = Text.removeTags(text);
        if (description.startsWith("It's a vial of ")) {
            for (var modifier : TYPES) {
                if (description.contains(modifier.inspectionName)) {
                    return modifier;
                }
            }
        }
        return null;
    }

    String inventoryLabel() {
        return inventoryLabel;
    }

    public AlchemyObject alchemyObject() {
        return alchemyObject;
    }

    public int quickActionExperience() {
        return quickActionExperience;
    }
}
