package semester1.practice14.homework;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

public class Task5GtaGarageAndHeistHub {
    public static void main(String[] args) {
        System.out.println("================ 🏎️ GTA: ЛОС-САНТОС — ГАРАЖ ТА ХАБ ПОГРАБУВАНЬ 🏎️ ================");
        LosSantosGarage<String, Vehicle> hub = new LosSantosGarage<>();

        System.out.println("[1. ПАРКУВАННЯ 5 АВТО У LINKEDHASHMAP ТА ОБЛІК ПО РАЙОНАХ В ENUMMAP]:");
        hub.parkVehicle("LS-001", new SportsCar("LS-001", "Pfister Comet SR", 1_145_000.0, 290, 95, false, 15), District.VINEWOOD);
        hub.parkVehicle("LS-002", new ArmoredVehicle("LS-002", "Karin Kuruma (Armored)", 698_000.0, 235, 100, false, 4), District.DOWNTOWN);
        hub.parkVehicle("LS-003", new SportsCar("LS-003", "Pegassi Zentorno", 725_000.0, 310, 0, false, 20), District.DEL_PERRO);
        hub.parkVehicle("LS-004", new ArmoredVehicle("LS-004", "HVY Insurgent Pick-Up", 1_795_000.0, 210, 88, true, 5), District.GROVE_STREET);
        hub.parkVehicle("LS-005", new SportsCar("LS-005", "Grotti Itali GTO", 1_965_000.0, 318, 100, false, 10), District.VINEWOOD);
        System.out.println();

        System.out.println("[2. МИТТЄВИЙ ПОШУК ЗА НОМЕРОМ (O(1)) ТА ТЮНІНГ У LOS SANTOS CUSTOMS]:");
        Vehicle found = hub.findByPlate("LS-001");
        if (found != null) {
            System.out.println("  🔍 Знайдено за O(1): " + found.getLicensePlate() + " -> " + found.getModel()
                    + " (поточна швидкість: " + found.getEffectiveTopSpeed() + " км/год)");
        }
        if (hub.upgradeSportsCarTurbo("LS-001", 35)) {
            System.out.println("  🔧 Встановлено турбо-тюнінг (+35 км/год) на LS-001!");
            System.out.println("     Нова ефективна швидкість: " + found.getEffectiveTopSpeed() + " км/год | Нова вартість: "
                    + money(found.calculateMarketValue()));
        }
        System.out.println();
        System.out.println("  🏁 Динамічний рейтинг швидкості ДО зачистки — getTopSpeedRanking() (TreeMap, reverseOrder):");
        printRanking(hub.getTopSpeedRanking(), "     ");
        System.out.println();

        System.out.println("[3. КОНФІСКАЦІЯ РОЗБИТИХ ТА РОЗШУКУВАНИХ АВТО ЧЕРЕЗ ITERATOR.REMOVE()]:");
        int removed = hub.confiscateDestroyedOrWanted();
        System.out.println("  Всього видалено: " + removed + " авто | Облік районів в EnumMap оновлено!");
        System.out.println();

        System.out.println("[4. ФІНАЛЬНИЙ СТАН АВТОПАРКУ ПІСЛЯ ЗАЧИСТКИ]:");
        Map<String, Vehicle> snapshot = hub.getVehiclesSnapshot();
        System.out.println("  Порядок паркування в гаражі (LinkedHashMap, " + snapshot.size() + " авто):");
        int i = 1;
        for (Vehicle v : snapshot.values()) {
            System.out.println(String.format(Locale.US, "    %d. %s | %-14s | %-22s | %d км/год | Вартість: %s",
                    i, v.getLicensePlate(), v.getVehicleClass(), v.getModel(), v.getEffectiveTopSpeed(), money(v.calculateMarketValue())));
            i++;
        }
        System.out.println();

        System.out.println("  Облік схованок по районах Лос-Сантоса (EnumMap):");
        hub.printDistricts();
        System.out.println();

        System.out.println("  Актуальний рейтинг швидкості — getTopSpeedRanking() (TreeMap, O(log n)):");
        printRanking(hub.getTopSpeedRanking(), "    ");
        System.out.println();

        System.out.println("  💰 Поліморфна загальна вартість готового до пограбування автопарку: " + money(hub.calculateTotalFleetValue()));
        System.out.println("===================================================================================");
    }

    static String money(double value) {
        return "$" + String.format(Locale.US, "%,.2f", value).replace(',', ' ');
    }

    static void printRanking(TreeMap<Integer, String> ranking, String indent) {
        int place = 1;
        for (Map.Entry<Integer, String> e : ranking.entrySet()) {
            System.out.println(indent + "#" + place + " | " + e.getKey() + " км/год — " + e.getValue());
            place++;
        }
    }
}

enum District {
    VINEWOOD, DOWNTOWN, DEL_PERRO, GROVE_STREET
}

abstract class Vehicle {
    private final String licensePlate;
    private final String model;
    private final double basePrice;
    private final int topSpeed;
    private int durability;
    private boolean wanted;

    public Vehicle(String licensePlate, String model, double basePrice, int topSpeed, int durability, boolean wanted) {
        this.licensePlate = licensePlate;
        this.model = model;
        this.basePrice = basePrice;
        this.topSpeed = topSpeed;
        this.durability = Math.max(0, Math.min(100, durability));
        this.wanted = wanted;
    }

    public String getLicensePlate() {
        return licensePlate;
    }

    public String getModel() {
        return model;
    }

    public double getBasePrice() {
        return basePrice;
    }

    public int getTopSpeed() {
        return topSpeed;
    }

    public int getDurability() {
        return durability;
    }

    public boolean isWanted() {
        return wanted;
    }

    public void setWanted(boolean wanted) {
        this.wanted = wanted;
    }

    public abstract String getVehicleClass();
    public abstract int getEffectiveTopSpeed();
    public abstract double calculateMarketValue();
}

class SportsCar extends Vehicle {
    private int turboBonus;

    public SportsCar(String licensePlate, String model, double basePrice, int topSpeed, int durability, boolean wanted, int turboBonus) {
        super(licensePlate, model, basePrice, topSpeed, durability, wanted);
        this.turboBonus = Math.max(0, turboBonus);
    }

    public void installTurboUpgrade(int extraSpeed) {
        if (extraSpeed > 0) {
            turboBonus += extraSpeed;
        }
    }

    @Override
    public String getVehicleClass() {
        return "SportsCar";
    }

    @Override
    public int getEffectiveTopSpeed() {
        return getTopSpeed() + turboBonus;
    }

    @Override
    public double calculateMarketValue() {
        return getBasePrice() + turboBonus * 1500.0;
    }
}

class ArmoredVehicle extends Vehicle {
    private final int armorLevel;

    public ArmoredVehicle(String licensePlate, String model, double basePrice, int topSpeed, int durability, boolean wanted, int armorLevel) {
        super(licensePlate, model, basePrice, topSpeed, durability, wanted);
        this.armorLevel = Math.max(1, Math.min(5, armorLevel));
    }

    @Override
    public String getVehicleClass() {
        return "ArmoredVehicle";
    }

    @Override
    public int getEffectiveTopSpeed() {
        return getTopSpeed();
    }

    @Override
    public double calculateMarketValue() {
        return getBasePrice() + armorLevel * 45000.0;
    }
}

class LosSantosGarage<K, T extends Vehicle> {
    private final LinkedHashMap<K, T> vehiclesByPlate = new LinkedHashMap<>();
    private final EnumMap<District, ArrayList<K>> districtSafehouses = new EnumMap<>(District.class);

    public LosSantosGarage() {
        for (District d : District.values()) {
            districtSafehouses.put(d, new ArrayList<>());
        }
    }

    public void parkVehicle(K plateKey, T vehicle, District district) {
        if (plateKey == null || vehicle == null || district == null) {
            System.out.println("  ⚠️ Не вдалося припаркувати авто: порожні дані!");
            return;
        }
        vehiclesByPlate.put(plateKey, vehicle);
        districtSafehouses.get(district).add(plateKey);

        String line = String.format(Locale.US, "  + %-15s%s | %-14s | %-23s | %d км/год | Міцність: %-4s | %s",
                "[" + district + "]", plateKey, vehicle.getVehicleClass(), vehicle.getModel(),
                vehicle.getEffectiveTopSpeed(), vehicle.getDurability() + "%", Task5GtaGarageAndHeistHub.money(vehicle.calculateMarketValue()));
        if (vehicle.isWanted()) {
            line += " [WANTED!]";
        }
        System.out.println(line);
    }

    public T findByPlate(K plateKey) {
        return vehiclesByPlate.get(plateKey);
    }

    public boolean upgradeSportsCarTurbo(K plateKey, int extraSpeed) {
        T v = vehiclesByPlate.get(plateKey);
        if (v instanceof SportsCar sc) {
            sc.installTurboUpgrade(extraSpeed);
            return true;
        }
        return false;
    }

    public TreeMap<Integer, String> getTopSpeedRanking() {
        TreeMap<Integer, String> ranking = new TreeMap<>(Collections.reverseOrder());
        for (T v : vehiclesByPlate.values()) {
            ranking.put(v.getEffectiveTopSpeed(), v.getLicensePlate() + " (" + v.getModel() + ")");
        }
        return ranking;
    }

    public int confiscateDestroyedOrWanted() {
        int count = 0;
        Iterator<Map.Entry<K, T>> it = vehiclesByPlate.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<K, T> entry = it.next();
            T v = entry.getValue();
            if (v.getDurability() == 0 || v.isWanted()) {
                String icon = v.getDurability() == 0 ? "🚨" : "🚔";
                String reason = v.getDurability() == 0 ? "Списано розбите авто (міцність 0%):" : "Конфісковано авто в розшуку LSPD:";
                System.out.println(String.format("  %s [Iterator.remove] %-35s %s (%s)", icon, reason, entry.getKey(), v.getModel()));
                for (ArrayList<K> plates : districtSafehouses.values()) {
                    plates.remove(entry.getKey());
                }
                it.remove();
                count++;
            }
        }
        return count;
    }

    public double calculateTotalFleetValue() {
        double total = 0;
        for (T v : vehiclesByPlate.values()) {
            total += v.calculateMarketValue();
        }
        return total;
    }

    public Map<K, T> getVehiclesSnapshot() {
        return new LinkedHashMap<>(vehiclesByPlate);
    }

    public void printDistricts() {
        for (Map.Entry<District, ArrayList<K>> e : districtSafehouses.entrySet()) {
            System.out.println(String.format("    %-12s -> %d авто %s", e.getKey(), e.getValue().size(), e.getValue()));
        }
    }
}
