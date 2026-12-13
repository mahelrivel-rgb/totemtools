package dev.totemtools.module;

public class NumberSetting {
    public final String name;
    public final double min, max, step;
    private double value;

    public NumberSetting(String name, double min, double max, double def, double step) {
        this.name = name; this.min = min; this.max = max; this.step = step;
        set(def);
    }

    public double get() { return value; }
    public int getInt() { return (int) Math.round(value); }

    public void set(double v) {
        v = Math.max(min, Math.min(max, v));
        if (step > 0) v = min + Math.round((v - min) / step) * step;
        this.value = Math.max(min, Math.min(max, v));
    }

    public double normalized() { return (value - min) / (max - min); }

    public String display() {
        return step >= 1 ? Integer.toString(getInt()) : String.format("%.1f", value);
    }
}
