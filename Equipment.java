package com.wendaoxiantu.data;

import java.io.Serializable;

/**
 * 装备系统 - 支持词条共鸣和成长
 */
public class Equipment implements Serializable {
    private static final long serialVersionUID = 1L;
    
    // 品质
    public static final int QUALITY_WHITE = 0;
    public static final int QUALITY_GREEN = 1;
    public static final int QUALITY_BLUE = 2;
    public static final int QUALITY_PURPLE = 3;
    public static final int QUALITY_ORANGE = 4;
    public static final int QUALITY_RED = 5;
    
    // 部位
    public static final int SLOT_WEAPON = 0;
    public static final int SLOT_HELMET = 1;
    public static final int SLOT_ARMOR = 2;
    public static final int SLOT_ACCESSORY = 3;
    
    private String name;
    private int slot; // 装备部位
    private int quality;
    private String element; // 金木水火土
    
    // 基础属性
    private int hpBonus;
    private int mpBonus;
    private int attackBonus;
    private int defenseBonus;
    private int shenShiBonus;
    private int wuXingBonus;
    private int qiYunBonus;
    
    // 元素伤害加成 (%)
    private double elementDamageBonus;
    
    // 特殊词条
    private String specialEffect;
    
    // 成长属性
    private int growthLevel = 0;
    private int maxGrowthLevel;
    private String growthMaterial; // 成长所需材料
    private int growthMaterialCost; // 每次成长所需材料数量
    
    // 套装标记
    private String setName;
    
    public Equipment(String name, int slot, int quality, String element) {
        this.name = name;
        this.slot = slot;
        this.quality = quality;
        this.element = element;
        this.maxGrowthLevel = 3 + quality; // 白=3,绿=4,蓝=5,紫=6,橙=7,红=8
    }
    
    /**
     * 获取品质名称
     */
    public String getQualityName() {
        String[] names = {"白", "绿", "蓝", "紫", "橙", "红"};
        return names[quality];
    }
    
    /**
     * 获取品质系数
     */
    public double getQualityMultiplier() {
        double[] multipliers = {0.8, 1.0, 1.2, 1.5, 2.0, 3.0};
        return multipliers[quality];
    }
    
    /**
     * 获取部位名称
     */
    public String getSlotName() {
        String[] names = {"武器", "头盔", "护甲", "饰品"};
        return names[slot];
    }
    
    /**
     * 成长装备
     */
    public boolean grow(int materialCount) {
        if (growthLevel >= maxGrowthLevel) return false;
        
        int canGrow = materialCount / growthMaterialCost;
        int willGrow = Math.min(canGrow, maxGrowthLevel - growthLevel);
        
        if (willGrow > 0) {
            growthLevel += willGrow;
            // 提升元素伤害加成
            elementDamageBonus += willGrow * 0.01 * getQualityMultiplier();
            return true;
        }
        return false;
    }
    
    /**
     * 获取完整属性描述
     */
    public String getFullDescription() {
        StringBuilder sb = new StringBuilder();
        sb.append("【").append(getQualityName()).append("").append(name).append("】\n");
        sb.append("部位: ").append(getSlotName()).append(" | 元素: ").append(element).append("\n");
        
        if (hpBonus > 0) sb.append("气血 +").append(hpBonus).append("\n");
        if (mpBonus > 0) sb.append("真元 +").append(mpBonus).append("\n");
        if (attackBonus > 0) sb.append("攻击 +").append(attackBonus).append("\n");
        if (defenseBonus > 0) sb.append("防御 +").append(defenseBonus).append("\n");
        if (shenShiBonus > 0) sb.append("神识 +").append(shenShiBonus).append("\n");
        if (wuXingBonus > 0) sb.append("悟性 +").append(wuXingBonus).append("\n");
        if (qiYunBonus > 0) sb.append("气运 +").append(qiYunBonus).append("\n");
        
        sb.append("元素伤害 +").append(String.format("%.1f", elementDamageBonus * 100)).append("%\n");
        
        if (specialEffect != null) {
            sb.append("特效: ").append(specialEffect).append("\n");
        }
        
        if (setName != null) {
            sb.append("套装: ").append(setName).append("\n");
        }
        
        sb.append("成长: ").append(growthLevel).append("/").append(maxGrowthLevel);
        
        return sb.toString();
    }
    
    // ===== 预设装备工厂方法 =====
    
    /**
     * 创建赤焰剑
     */
    public static Equipment createChiYanSword(int quality) {
        Equipment eq = new Equipment("赤焰剑", SLOT_WEAPON, quality, "火");
        eq.attackBonus = 50 + quality * 15;
        eq.elementDamageBonus = 0.25;
        eq.growthMaterial = "火精魄";
        eq.growthMaterialCost = 10;
        eq.setName = "赤焰套装";
        eq.specialEffect = "火系技能10%概率附加灼烧";
        return eq;
    }
    
    /**
     * 创建赤焰冠
     */
    public static Equipment createChiYanHelmet(int quality) {
        Equipment eq = new Equipment("赤焰冠", SLOT_HELMET, quality, "火");
        eq.hpBonus = 150 + quality * 30;
        eq.shenShiBonus = 10 + quality * 5;
        eq.growthMaterial = "火精魄";
        eq.growthMaterialCost = 15;
        eq.setName = "赤焰套装";
        eq.specialEffect = "火灵根修炼速度+20%";
        return eq;
    }
    
    /**
     * 创建赤焰甲
     */
    public static Equipment createChiYanArmor(int quality) {
        Equipment eq = new Equipment("赤焰甲", SLOT_ARMOR, quality, "火");
        eq.defenseBonus = 40 + quality * 10;
        eq.hpBonus = 100 + quality * 20;
        eq.growthMaterial = "火精魄";
        eq.growthMaterialCost = 20;
        eq.setName = "赤焰套装";
        eq.specialEffect = "火系技能消耗-15%";
        return eq;
    }
    
    /**
     * 创建赤焰戒
     */
    public static Equipment createChiYanRing(int quality) {
        Equipment eq = new Equipment("赤焰戒", SLOT_ACCESSORY, quality, "火");
        eq.shenShiBonus = 15 + quality * 5;
        eq.qiYunBonus = 5 + quality * 2;
        eq.growthMaterial = "火精魄";
        eq.growthMaterialCost = 25;
        eq.setName = "赤焰套装";
        eq.specialEffect = "火系技能10%概率附加灼烧";
        return eq;
    }
    
    /**
     * 创建玄冰剑
     */
    public static Equipment createXuanBingSword(int quality) {
        Equipment eq = new Equipment("玄冰剑", SLOT_WEAPON, quality, "水");
        eq.attackBonus = 45 + quality * 12;
        eq.elementDamageBonus = 0.22;
        eq.growthMaterial = "冰晶石";
        eq.growthMaterialCost = 10;
        eq.setName = "玄冰套装";
        eq.specialEffect = "水系技能15%概率冰冻敌人1秒";
        return eq;
    }
    
    /**
     * 随机生成装备
     */
    public static Equipment generateRandom(int slot, int playerLevel) {
        String[] elements = {"金", "木", "水", "火", "土"};
        String element = elements[(int)(Math.random() * elements.length)];
        
        // 根据玩家等级决定品质
        int qualityRoll = (int)(Math.random() * 100);
        int quality;
        if (qualityRoll < 40) quality = QUALITY_WHITE;
        else if (qualityRoll < 65) quality = QUALITY_GREEN;
        else if (qualityRoll < 82) quality = QUALITY_BLUE;
        else if (qualityRoll < 93) quality = QUALITY_PURPLE;
        else if (qualityRoll < 98) quality = QUALITY_ORANGE;
        else quality = QUALITY_RED;
        
        String name = element + getSlotBaseName(slot);
        Equipment eq = new Equipment(name, slot, quality, element);
        
        // 根据部位设置属性
        switch (slot) {
            case SLOT_WEAPON:
                eq.attackBonus = 20 + playerLevel * 3 + quality * 10;
                eq.elementDamageBonus = 0.15 + quality * 0.03;
                break;
            case SLOT_HELMET:
                eq.hpBonus = 80 + playerLevel * 5 + quality * 20;
                eq.shenShiBonus = 5 + quality * 3;
                break;
            case SLOT_ARMOR:
                eq.defenseBonus = 15 + playerLevel * 2 + quality * 8;
                eq.hpBonus = 50 + playerLevel * 3 + quality * 15;
                break;
            case SLOT_ACCESSORY:
                eq.wuXingBonus = 3 + quality * 2;
                eq.qiYunBonus = 2 + quality * 2;
                break;
        }
        
        eq.growthMaterial = element + "精魄";
        eq.growthMaterialCost = 10 + quality * 5;
        
        return eq;
    }
    
    private static String getSlotBaseName(int slot) {
        String[] names = {"之剑", "之冠", "之甲", "之戒"};
        return names[slot];
    }
    
    // ===== Getters & Setters =====
    public String getName() { return name; }
    public int getSlot() { return slot; }
    public int getQuality() { return quality; }
    public String getElement() { return element; }
    
    public int getHpBonus() { return hpBonus; }
    public void setHpBonus(int v) { hpBonus = v; }
    public int getMpBonus() { return mpBonus; }
    public void setMpBonus(int v) { mpBonus = v; }
    public int getAttackBonus() { return attackBonus; }
    public void setAttackBonus(int v) { attackBonus = v; }
    public int getDefenseBonus() { return defenseBonus; }
    public void setDefenseBonus(int v) { defenseBonus = v; }
    public int getShenShiBonus() { return shenShiBonus; }
    public void setShenShiBonus(int v) { shenShiBonus = v; }
    public int getWuXingBonus() { return wuXingBonus; }
    public void setWuXingBonus(int v) { wuXingBonus = v; }
    public int getQiYunBonus() { return qiYunBonus; }
    public void setQiYunBonus(int v) { qiYunBonus = v; }
    
    public double getElementDamageBonus() { return elementDamageBonus; }
    public void setElementDamageBonus(double v) { elementDamageBonus = v; }
    
    public String getSpecialEffect() { return specialEffect; }
    public void setSpecialEffect(String s) { specialEffect = s; }
    
    public int getGrowthLevel() { return growthLevel; }
    public int getMaxGrowthLevel() { return maxGrowthLevel; }
    public String getGrowthMaterial() { return growthMaterial; }
    public int getGrowthMaterialCost() { return growthMaterialCost; }
    
    public String getSetName() { return setName; }
    public void setSetName(String s) { setName = s; }
}
