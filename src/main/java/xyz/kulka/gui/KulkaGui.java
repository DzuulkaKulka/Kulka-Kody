package xyz.kulka.gui;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

import java.util.HashMap;
import java.util.Map;

public class KulkaGui implements InventoryHolder {

    public enum Type {
        MAIN, CODE_EDIT, COMMANDS, STATS
    }

    private final Type type;
    private final Map<String, Object> data = new HashMap<>();
    private Inventory inventory;

    public KulkaGui(Type type) {
        this.type = type;
    }

    public Type getType() { return type; }

    public void set(String key, Object value) { data.put(key, value); }

    public String getString(String key) { return (String) data.get(key); }

    public int getInt(String key) { return (int) data.getOrDefault(key, 0); }

    @Override
    public Inventory getInventory() { return inventory; }

    public void setInventory(Inventory inventory) { this.inventory = inventory; }
}
