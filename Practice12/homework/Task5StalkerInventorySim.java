package semester1.practice12.homework;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Locale;
import java.util.Objects;

public class Task5StalkerInventorySim {
    public static void main(String[] args) {
        System.out.println("================ ☢️ S.T.A.L.K.E.R. 2: СПОРЯДЖЕННЯ СТАЛКЕРА ☢️ ================");
        Stalker skif = new Stalker("Скіф");
        System.out.println("Сталкер: " + skif.getCallSign() + " | Максимум слотів на поясі: " + Stalker.MAX_BELT_SLOTS);
        System.out.println();

        System.out.println("--- 1. Пояс артефактів (HashSet) ---");
        skif.equipArtifact(new Artifact("ART-1", "Медуза", 0.4, -2.0, 15));
        skif.equipArtifact(new Artifact("ART-2", "Душа", 0.5, 3.5, 25));
        skif.equipArtifact(new Artifact("ART-1", "Медуза", 0.4, -2.0, 15));
        skif.equipArtifact(new Artifact("ART-3", "Компас", 0.6, 2.5, 40));
        System.out.println();

        System.out.println("--- 2. Ревізія рюкзака через Iterator.remove() ---");
        Medkit simpleMedkit = new Medkit("MED-1", "Звичайна аптечка", 0.3, 1);
        skif.addToBackpack(simpleMedkit);
        skif.addToBackpack(new Medkit("MED-2", "Армійська аптечка", 0.4, 2));
        skif.addToBackpack(new Detector("DET-1", "Детектор Відгук", 0.5, 0));
        skif.addToBackpack(new Detector("DET-2", "Детектор Велес", 0.7, 85));
        simpleMedkit.use();
        int removed = skif.cleanBackpack();
        System.out.println("  Підсумок ревізії: видалено " + removed + " предмети, у рюкзаку залишилось "
                + skif.getBackpackCopy().size() + ".");
        System.out.println();

        System.out.println("--- 3. Загальний стан сталкера ---");
        System.out.println(String.format(Locale.US, "  • Пояс: %d артефакти | Сумарний захист: %d%% | Радіація: %+.2f мЗв/хв",
                skif.getBeltCopy().size(), skif.getTotalProtection(), skif.getNetRadiation()));
        String items = "";
        for (ZoneItem item : skif.getBackpackCopy()) {
            items += (items.isEmpty() ? "" : ", ") + item.getName() + " (" + item.getStatus() + ")";
        }
        System.out.println("  • Рюкзак: " + items);
        System.out.println(String.format(Locale.US, "  • Загальна вага спорядження: %.2f кг", skif.getTotalWeightKg()));
        System.out.println();

        System.out.println("--- 4. Синхронізація КПК (HashSet) ---");
        skif.visitLocation("Залісся");
        skif.visitLocation("Кордон");
        skif.visitLocation("Звалище");
        skif.visitLocation("Янтар");
        HashSet<String> ally = new HashSet<>();
        ally.add("Залісся");
        ally.add("Янтар");
        ally.add("Росток");
        ally.add("Прип'ять");

        HashSet<String> mine = skif.getVisitedLocationsCopy();
        System.out.println("  Локації Скіфа [" + mine.size() + "]:          " + mine);
        System.out.println("  Локації союзника [" + ally.size() + "]:       " + ally);
        System.out.println("  Спільні локації (A ∩ B):    " + skif.getCommonLocations(ally));
        System.out.println("  Нові цілі розвідки (B \\ A): " + skif.getNewLocationsFromAlly(ally));
        System.out.println("  Власний КПК не змінився [" + skif.getVisitedLocationsCopy().size() + "]: " + skif.getVisitedLocationsCopy());
        System.out.println("==============================================================================");
    }
}

abstract class ZoneItem {
    private final String id;
    private final String name;
    private final double weightKg;

    public ZoneItem(String id, String name, double weightKg) {
        if (weightKg <= 0) {
            throw new IllegalArgumentException("Вага предмета має бути більшою за 0!");
        }
        this.id = id;
        this.name = name;
        this.weightKg = weightKg;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getWeightKg() {
        return weightKg;
    }

    public abstract String getItemType();

    public abstract boolean isUsable();

    public abstract String getStatus();

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        ZoneItem other = (ZoneItem) o;
        return Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return getItemType() + " " + name + " (" + id + ")";
    }
}

class Artifact extends ZoneItem {
    private final double radiation;
    private final int protection;

    public Artifact(String id, String name, double weightKg, double radiation, int protection) {
        super(id, name, weightKg);
        this.radiation = radiation;
        this.protection = Math.max(0, protection);
    }

    public double getRadiation() {
        return radiation;
    }

    public int getProtection() {
        return protection;
    }

    @Override
    public String getItemType() {
        return "Артефакт";
    }

    @Override
    public boolean isUsable() {
        return true;
    }

    @Override
    public String getStatus() {
        return String.format(Locale.US, "%.1f кг | Радіація: %+.1f мЗв/хв | Захист: +%d%%", getWeightKg(), radiation, protection);
    }
}

class Medkit extends ZoneItem {
    private int usesLeft;

    public Medkit(String id, String name, double weightKg, int usesLeft) {
        super(id, name, weightKg);
        this.usesLeft = Math.max(0, usesLeft);
    }

    public boolean use() {
        if (usesLeft > 0) {
            usesLeft--;
            return true;
        }
        return false;
    }

    public int getUsesLeft() {
        return usesLeft;
    }

    @Override
    public String getItemType() {
        return "Аптечка";
    }

    @Override
    public boolean isUsable() {
        return usesLeft > 0;
    }

    @Override
    public String getStatus() {
        return usesLeft + (usesLeft == 1 ? " заряд" : (usesLeft >= 2 && usesLeft <= 4 ? " заряди" : " зарядів"));
    }
}

class Detector extends ZoneItem {
    private final int batteryPercent;

    public Detector(String id, String name, double weightKg, int batteryPercent) {
        super(id, name, weightKg);
        this.batteryPercent = Math.max(0, Math.min(100, batteryPercent));
    }

    public int getBatteryPercent() {
        return batteryPercent;
    }

    @Override
    public String getItemType() {
        return "Детектор";
    }

    @Override
    public boolean isUsable() {
        return batteryPercent > 0;
    }

    @Override
    public String getStatus() {
        return batteryPercent + "%";
    }
}

class Stalker {
    public static final int MAX_BELT_SLOTS = 4;

    private final String callSign;
    private final HashSet<Artifact> artifactBelt = new HashSet<>();
    private final ArrayList<ZoneItem> backpack = new ArrayList<>();
    private final HashSet<String> visitedLocations = new HashSet<>();

    public Stalker(String callSign) {
        this.callSign = callSign;
    }

    public String getCallSign() {
        return callSign;
    }

    public boolean equipArtifact(Artifact art) {
        if (art == null) {
            return false;
        }
        if (artifactBelt.size() >= MAX_BELT_SLOTS) {
            System.out.println("  ⚠️ Відхилено: на поясі немає вільних слотів для " + art.getName() + "!");
            return false;
        }
        if (!artifactBelt.add(art)) {
            System.out.println("  ⚠️ Відхилено (дублікат!): " + art.getName() + " (" + art.getId() + ") вже є на поясі!");
            return false;
        }
        System.out.println(String.format("  ✅ Надіто: %-6s [%s]", art.getName(), art.getStatus()));
        return true;
    }

    public void addToBackpack(ZoneItem item) {
        if (item != null) {
            backpack.add(item);
        }
    }

    public int cleanBackpack() {
        int removed = 0;
        Iterator<ZoneItem> it = backpack.iterator();
        while (it.hasNext()) {
            ZoneItem item = it.next();
            if (!item.isUsable()) {
                String reason = (item instanceof Detector d)
                        ? "непридатний: батарея " + d.getBatteryPercent() + "%"
                        : "непридатна: 0 зарядів";
                System.out.println(String.format("  🗑️ Викинуто %-11s %s (%s)", "[" + item.getItemType() + "]:", item.getName(), reason));
                it.remove();
                removed++;
            }
        }
        return removed;
    }

    public double getTotalWeightKg() {
        double sum = 0;
        for (Artifact a : artifactBelt) {
            sum += a.getWeightKg();
        }
        for (ZoneItem item : backpack) {
            sum += item.getWeightKg();
        }
        return sum;
    }

    public double getNetRadiation() {
        double sum = 0;
        for (Artifact a : artifactBelt) {
            sum += a.getRadiation();
        }
        return sum;
    }

    public int getTotalProtection() {
        int sum = 0;
        for (Artifact a : artifactBelt) {
            sum += a.getProtection();
        }
        return sum;
    }

    public HashSet<Artifact> getBeltCopy() {
        return new HashSet<>(artifactBelt);
    }

    public ArrayList<ZoneItem> getBackpackCopy() {
        return new ArrayList<>(backpack);
    }

    public void visitLocation(String location) {
        if (location != null && !location.isBlank()) {
            visitedLocations.add(location);
        }
    }

    public HashSet<String> getVisitedLocationsCopy() {
        return new HashSet<>(visitedLocations);
    }

    public HashSet<String> getCommonLocations(HashSet<String> ally) {
        HashSet<String> result = new HashSet<>(visitedLocations);
        result.retainAll(ally);
        return result;
    }

    public HashSet<String> getNewLocationsFromAlly(HashSet<String> ally) {
        HashSet<String> result = new HashSet<>(ally);
        result.removeAll(visitedLocations);
        return result;
    }
}
