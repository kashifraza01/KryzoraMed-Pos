package com.pos.premium.data.model;

public class Category {

    private int id;
    private String name;
    private int iconResId;
    private int colorResId;
    private int productCount;
    private boolean isSelected;

    public Category() {}

    public Category(int id, String name, int iconResId, int colorResId) {
        this.id = id;
        this.name = name;
        this.iconResId = iconResId;
        this.colorResId = colorResId;
    }

    
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getIconResId() { return iconResId; }
    public void setIconResId(int iconResId) { this.iconResId = iconResId; }

    public int getColorResId() { return colorResId; }
    public void setColorResId(int colorResId) { this.colorResId = colorResId; }

    public int getProductCount() { return productCount; }
    public void setProductCount(int productCount) { this.productCount = productCount; }

    public boolean isSelected() { return isSelected; }
    public void setSelected(boolean selected) { isSelected = selected; }
}
