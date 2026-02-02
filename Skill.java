package com.wendaoxiantu.data;

import java.io.Serializable;

/**
 * 功法系统 - 支持真意领悟和冲突
 */
public class Skill implements Serializable {
    private static final long serialVersionUID = 1L;
    
    // 功法类型
    public static final int TYPE_HEART = 0;   // 心法（被动）
    public static final int TYPE_SPELL = 1;   // 招式（主动）
    public static final int TYPE_MOVEMENT = 2; // 身法
    
    // 真意层级
    public static final int TRUE_NONE = 0;      // 未领悟
    public static final int TRUE_INITIAL = 1;   // 初悟
    public static final int TRUE_SMALL = 2;     // 小成
    public static final int TRUE_GREAT = 3;     // 大成
    public static final int TRUE_PERFECT = 4;   // 圆满
    
    private String name;
    private int type;
    private int level = 1;
    private int maxLevel;
    
    // 功法属性
    private String element; // 金木水火土
    private int damagePercent; // 伤害倍率(%)
    private int mpCost; // 真元消耗
    private int cooldown; // 冷却回合
    
    // 神识阈值
    private int shenShiThreshold = 300;
    
    // 真意状态
    private int trueMeaningLevel = TRUE_NONE;
    
    // 功法特性
    private boolean isRighteous = false; // 正道功法
    private boolean isDemonic = false;   // 魔道功法
    
    // 冲突功法
    private String[] conflictSkills = {};
    
    // 描述
    private String description;
    
    public Skill(String name, int type, int elementIndex, int damagePercent, int mpCost, int cooldown) {
        this.name = name;
        this.type = type;
        this.damagePercent = damagePercent;
        this.mpCost = mpCost;
        this.cooldown = cooldown;
        this.maxLevel = 10;
        
        String[] elements = {"金", "木", "水", "火", "土"};
        this.element = elements[elementIndex];
    }
    
    /**
     * 获取类型名称
     */
    public String getTypeName() {
        String[] names = {"心法", "招式", "身法"};
        return names[type];
    }
    
    /**
     * 获取真意层级名称
     */
    public String getTrueMeaningName() {
        String[] names = {"未领悟", "初悟", "小成", "大成", "圆满"};
        return names[trueMeaningLevel];
    }
    
    /**
     * 获取真意伤害加成
     */
    public double getTrueMeaningMultiplier() {
        double[] multipliers = {1.0, 1.1, 1.25, 1.5, 2.0};
        return multipliers[trueMeaningLevel];
    }
    
    /**
     * 获取当前神识阈值
     */
    public int getCurrentThreshold() {
        double[] multipliers = {0.6, 1.0, 1.3, 1.8};
        if (trueMeaningLevel < multipliers.length) {
            return (int)(shenShiThreshold * multipliers[trueMeaningLevel]);
        }
        return Integer.MAX_VALUE;
    }
    
    /**
     * 尝试领悟真意
     */
    public boolean tryComprehendTrueMeaning(Player player) {
        if (trueMeaningLevel >= TRUE_PERFECT) return false;
        
        int threshold = getCurrentThreshold();
        if (!player.checkShenShiThreshold(threshold)) return false;
        
        double baseChance = 0.3;
        double chance = player.getTrueMeaningChance(threshold, baseChance);
        
        if (Math.random() < chance) {
            trueMeaningLevel++;
            return true;
        }
        return false;
    }
    
    /**
     * 获取功法完整描述
     */
    public String getFullDescription() {
        StringBuilder sb = new StringBuilder();
        sb.append("【").append(name).append("】").append(" Lv.").append(level).append("\n");
        sb.append("类型: ").append(getTypeName()).append(" | 元素: ").append(element).append("\n");
        sb.append("伤害倍率: ").append(damagePercent).append("%\n");
        sb.append("真元消耗: ").append(mpCost).append(" | 冷却: ").append(cooldown).append("回合\n");
        sb.append("真意: ").append(getTrueMeaningName()).append("\n");
        
        if (trueMeaningLevel < TRUE_PERFECT) {
            sb.append("下一层神识要求: ").append(getCurrentThreshold()).append("\n");
        }
        
        if (isRighteous) sb.append("【正道功法】\n");
        if (isDemonic) sb.append("【魔道功法】\n");
        
        if (description != null) {
            sb.append(description);
        }
        
        return sb.toString();
    }
    
    /**
     * 获取升级所需修为
     */
    public int getUpgradeCost() {
        return level * 100;
    }
    
    /**
     * 升级功法
     */
    public boolean upgrade(Player player) {
        if (level >= maxLevel) return false;
        
        // 检查是否有冲突
        for (String conflict : conflictSkills) {
            for (Skill skill : player.getSkills()) {
                if (skill.getName().equals(conflict)) {
                    // 有冲突，修炼效率降低
                    if (player.checkFanShi()) {
                        return false; // 触发反噬
                    }
                }
            }
        }
        
        level++;
        damagePercent += 10;
        
        // 提升对应灵根
        switch (element) {
            case "金": player.setJinLingGen(player.getJinLingGen() + 2); break;
            case "木": player.setMuLingGen(player.getMuLingGen() + 2); break;
            case "水": player.setShuiLingGen(player.getShuiLingGen() + 2); break;
            case "火": player.setHuoLingGen(player.getHuoLingGen() + 2); break;
            case "土": player.setTuLingGen(player.getTuLingGen() + 2); break;
        }
        
        return true;
    }
    
    /**
     * 检查是否与另一功法冲突
     */
    public boolean conflictsWith(Skill other) {
        for (String conflict : conflictSkills) {
            if (conflict.equals(other.getName())) return true;
        }
        // 元素相克检查
        if ((element.equals("火") && other.element.equals("水")) ||
            (element.equals("水") && other.element.equals("火")) ||
            (element.equals("金") && other.element.equals("木")) ||
            (element.equals("木") && other.element.equals("金"))) {
            return true;
        }
        return false;
    }
    
    // ===== 预设功法 =====
    
    /**
     * 离火诀
     */
    public static Skill createLiHuoJue() {
        Skill skill = new Skill("离火诀", TYPE_HEART, 3, 150, 10, 0);
        skill.shenShiThreshold = 300;
        skill.description = "火系心法，修炼可提升火灵根\n" +
                           "小成: 火球术附加追踪\n" +
                           "大成: 火球分裂为3个\n" +
                           "圆满: 每3次火球术触发流星火雨";
        return skill;
    }
    
    /**
     * 玄冰功
     */
    public static Skill createXuanBingGong() {
        Skill skill = new Skill("玄冰功", TYPE_HEART, 2, 140, 12, 0);
        skill.shenShiThreshold = 300;
        skill.conflictSkills = new String[]{"离火诀"};
        skill.description = "水系心法，与火系功法相克\n" +
                           "小成: 冰锥附加减速\n" +
                           "大成: 冰冻范围扩大\n" +
                           "圆满: 冰冻后自动追击";
        return skill;
    }
    
    /**
     * 万剑归宗
     */
    public static Skill createWanJianGuiZong() {
        Skill skill = new Skill("万剑归宗", TYPE_SPELL, 0, 200, 25, 3);
        skill.shenShiThreshold = 500;
        skill.isRighteous = true;
        skill.description = "正道剑法，浩然天道加持\n" +
                           "小成: 剑气数量+2\n" +
                           "大成: 剑气可穿透\n" +
                           "圆满: 剑气数量翻倍";
        return skill;
    }
    
    /**
     * 血魔大法
     */
    public static Skill createXueMoDaFa() {
        Skill skill = new Skill("血魔大法", TYPE_HEART, 3, 180, 8, 0);
        skill.shenShiThreshold = 400;
        skill.isDemonic = true;
        skill.conflictSkills = new String[]{"浩然正气"};
        skill.description = "魔道禁术，以血为引\n" +
                           "小成: 吸血10%\n" +
                           "大成: 吸血20%，攻击附带恐惧\n" +
                           "圆满: 击杀刷新技能";
        return skill;
    }
    
    /**
     * 浩然正气
     */
    public static Skill createHaoRanZhengQi() {
        Skill skill = new Skill("浩然正气", TYPE_HEART, 0, 120, 5, 0);
        skill.shenShiThreshold = 350;
        skill.isRighteous = true;
        skill.conflictSkills = new String[]{"血魔大法"};
        skill.description = "正道心法，克制魔道\n" +
                           "小成: 全属性+5%\n" +
                           "大成: 魔道伤害减免30%\n" +
                           "圆满: 自动反击魔道攻击";
        return skill;
    }
    
    /**
     * 凌波微步
     */
    public static Skill createLingBoWeiBu() {
        Skill skill = new Skill("凌波微步", TYPE_MOVEMENT, 2, 0, 15, 2);
        skill.shenShiThreshold = 250;
        skill.description = "身法绝技，闪避后反击\n" +
                           "小成: 闪避率+15%\n" +
                           "大成: 闪避后自动反击\n" +
                           "圆满: 可连续闪避3次";
        return skill;
    }
    
    // ===== Getters & Setters =====
    public String getName() { return name; }
    public int getType() { return type; }
    public int getLevel() { return level; }
    public int getMaxLevel() { return maxLevel; }
    
    public String getElement() { return element; }
    public int getDamagePercent() { return damagePercent; }
    public int getMpCost() { return mpCost; }
    public int getCooldown() { return cooldown; }
    
    public int getTrueMeaningLevel() { return trueMeaningLevel; }
    public void setTrueMeaningLevel(int l) { trueMeaningLevel = l; }
    
    public boolean isRighteous() { return isRighteous; }
    public void setRighteous(boolean v) { isRighteous = v; }
    public boolean isDemonic() { return isDemonic; }
    public void setDemonic(boolean v) { isDemonic = v; }
    
    public String getDescription() { return description; }
    public void setDescription(String d) { description = d; }
}
