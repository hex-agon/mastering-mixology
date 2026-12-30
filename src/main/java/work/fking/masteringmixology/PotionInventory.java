package work.fking.masteringmixology;

import net.runelite.api.Item;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

final class PotionInventory {
    private final Map<Integer, FinishedPotion> potionsBySlot = new HashMap<>();
    private final List<FinishedPotion> finishedAtStations = new ArrayList<>();

    void recordFinish(PotionType type, PotionModifier modifier) {
        finishedAtStations.add(new FinishedPotion(type, modifier));
    }

    void recordInspection(int slot, PotionType type, PotionModifier modifier) {
        potionsBySlot.put(slot, new FinishedPotion(type, modifier));
    }

    PotionModifier getModifier(int slot, PotionType type) {
        var potion = potionsBySlot.get(slot);
        return potion != null && potion.type == type ? potion.modifier : null;
    }

    void swapSlots(int sourceSlot, int targetSlot) {
        var source = potionsBySlot.remove(sourceSlot);
        var target = potionsBySlot.remove(targetSlot);
        if (source != null) {
            potionsBySlot.put(targetSlot, source);
        }
        if (target != null) {
            potionsBySlot.put(sourceSlot, target);
        }
    }

    boolean hasPendingFinishes() {
        return !finishedAtStations.isEmpty();
    }

    void update(Item[] items, boolean inventoryChanged) {
        var displacedPotions = new ArrayList<FinishedPotion>();
        var existingPotions = potionsBySlot.entrySet().iterator();
        while (existingPotions.hasNext()) {
            var entry = existingPotions.next();
            var slot = entry.getKey();
            var potion = entry.getValue();
            if (slot >= items.length || items[slot].getId() != potion.type.modifiedItemId()) {
                displacedPotions.add(potion);
                existingPotions.remove();
            }
        }

        for (int slot = 0; slot < items.length; slot++) {
            var itemId = items[slot].getId();
            var type = PotionType.fromItemId(itemId);
            if (type == null || itemId != type.modifiedItemId() || potionsBySlot.containsKey(slot)) {
                continue;
            }

            // all finished potions have same id, unf is unique due to being unf anyways
            var potion = takePotion(finishedAtStations, type);
            if (potion == null) {
                potion = takePotion(displacedPotions, type);
            }
            potionsBySlot.put(slot, potion != null ? potion : new FinishedPotion(type, null));
        }

        if (inventoryChanged) {
            finishedAtStations.clear();
        }
    }

    boolean updateFulfillment(List<PotionOrder> orders) {
        var availablePotions = new ArrayList<>(potionsBySlot.values());
        boolean changed = false;

        for (var order : orders) {
            var matchingPotion = availablePotions.stream()
                    .filter(potion -> potion.type == order.potionType() && potion.modifier == order.potionModifier())
                    .findFirst();
            boolean fulfilled = matchingPotion.isPresent();
            if (fulfilled != order.fulfilled()) {
                order.setFulfilled(fulfilled);
                changed = true;
            }
            matchingPotion.ifPresent(availablePotions::remove);
        }

        return changed;
    }

    void clear() {
        potionsBySlot.clear();
        finishedAtStations.clear();
    }

    private static FinishedPotion takePotion(List<FinishedPotion> potions, PotionType type) {
        var iterator = potions.iterator();
        while (iterator.hasNext()) {
            var potion = iterator.next();
            if (potion.type == type) {
                iterator.remove();
                return potion;
            }
        }
        return null;
    }

    private static final class FinishedPotion {
        private final PotionType type;
        private final PotionModifier modifier;

        private FinishedPotion(PotionType type, PotionModifier modifier) {
            this.type = type;
            this.modifier = modifier;
        }
    }
}
