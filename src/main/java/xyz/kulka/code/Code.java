package xyz.kulka.code;

import java.util.ArrayList;
import java.util.List;

public class Code {

    private String name;
    private List<String> commands;
    private int maxUses;
    private int maxPlayerUses;
    private int maxIpUses;
    private long minPlaytimeSeconds;
    private long cooldownSeconds;
    private boolean enabled;
    private String message;

    public Code(String name, int maxUses, int maxPlayerUses, int maxIpUses, boolean enabled, String message) {
        this.name = name;
        this.commands = new ArrayList<>();
        this.maxUses = maxUses;
        this.maxPlayerUses = maxPlayerUses;
        this.maxIpUses = maxIpUses;
        this.enabled = enabled;
        this.message = message;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public List<String> getCommands() { return commands; }
    public void setCommands(List<String> commands) { this.commands = commands; }

    public int getMaxUses() { return maxUses; }
    public void setMaxUses(int maxUses) { this.maxUses = maxUses; }

    public int getMaxPlayerUses() { return maxPlayerUses; }
    public void setMaxPlayerUses(int maxPlayerUses) { this.maxPlayerUses = maxPlayerUses; }

    public int getMaxIpUses() { return maxIpUses; }
    public void setMaxIpUses(int maxIpUses) { this.maxIpUses = maxIpUses; }

    public long getMinPlaytimeSeconds() { return minPlaytimeSeconds; }
    public void setMinPlaytimeSeconds(long seconds) { minPlaytimeSeconds = Math.max(0, seconds); }

    public long getCooldownSeconds() { return cooldownSeconds; }
    public void setCooldownSeconds(long seconds) { cooldownSeconds = Math.max(0, seconds); }

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
