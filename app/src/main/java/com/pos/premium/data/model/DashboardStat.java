package com.pos.premium.data.model;

public class DashboardStat {

    private String title;
    private String value;
    private String subtitle;
    private int iconResId;
    private int backgroundResId;
    private double changePercentage;
    private boolean isPositiveChange;

    public DashboardStat() {}

    public DashboardStat(String title, String value, String subtitle, int iconResId, int backgroundResId) {
        this.title = title;
        this.value = value;
        this.subtitle = subtitle;
        this.iconResId = iconResId;
        this.backgroundResId = backgroundResId;
    }

    
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getValue() { return value; }
    public void setValue(String value) { this.value = value; }

    public String getSubtitle() { return subtitle; }
    public void setSubtitle(String subtitle) { this.subtitle = subtitle; }

    public int getIconResId() { return iconResId; }
    public void setIconResId(int iconResId) { this.iconResId = iconResId; }

    public int getBackgroundResId() { return backgroundResId; }
    public void setBackgroundResId(int backgroundResId) { this.backgroundResId = backgroundResId; }

    public double getChangePercentage() { return changePercentage; }
    public void setChangePercentage(double changePercentage) { this.changePercentage = changePercentage; }

    public boolean isPositiveChange() { return isPositiveChange; }
    public void setPositiveChange(boolean positiveChange) { isPositiveChange = positiveChange; }
}
