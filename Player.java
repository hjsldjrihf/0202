package com.wendaoxiantu.data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 玩家角色数据类 - 核心属性系统
 */
public class Player implements Serializable {
    private static final long serialVersionUID = 1L;
    
    // 基础信息
    private String name = "修仙者";
    private int level = 1;
    private int realm = 0; // 0=炼气,1=筑基,2=金丹,3=元婴,4=化神,5=渡劫,6=真仙
    private int exp = 0;
    private int maxExp = 100;
    
    // 核心属性
    private int hp = 100;
    private int maxHp = 100;
    private int mp = 50;
    private int maxMp = 50;
    private int attack = 10;
    private int defense = 5;
    private int shenShi = 20; // 神识
    private int wuXing = 10;  // 悟性
    private int qiYun = 10;   // 气运
    
    // 五行灵根 (0-100)
    private int jinLingGen = 20; // 金
    private int muLingGen = 20;  // 木
    private int shuiLingGen = 20; // 水
    private int huoLingGen = 20;  // 火
    private int tuLingGen = 20;   // 土
    
    // 天道值 (0-100)
    private int haoRanTianDao = 50; // 浩然天道
    private int hunDunTianDao = 0;  // 混沌天道
    
    // 负面状态
    private double huoDuAccumulation = 0; // 火毒累积
    private int killCount = 0; // 杀戮值
    
    // 装备
    private Equipment weapon;
    private Equipment helmet;
    private Equipment armor;
    private Equipment accessory;
    
    // 功法
    private List<Skill> skills = new ArrayList<>();
    private Skill activeSkill;
    
    // 背包
    private Map<String, Integer> inventory = new HashMap<>();
    
    // 洞府等级
    private int caveLevel = 1;
    private int lingQiConcentration = 10; // 灵气浓度
    private int spiritStone = 100; // 灵石
    
    // 构造函数
    public Player() {
        // 初始功法
        skills.add(new Skill("火球术", Skill.TYPE_SPELL, 0, 150, 10, 0));
        activeSkill = skills.get(0);
    }
    
    // ===== 境界相关 =====
    public String getRealmName() {
        String[] realms = {"炼气", "筑基", "金丹", "元婴", "化神", "渡劫", "真仙"};
        return realms[Math.min(realm, realms.length - 1)];
    }
    
    public void gainExp(int amount) {
        this.exp += amount;
        while (this.exp >= maxExp) {
            this.exp -= maxExp;
            levelUp();
        }
    }
    
    private void levelUp() {
        level++;
        maxExp = (int)(maxExp * 1.2);
        maxHp += 10;
        hp = maxHp;
        maxMp += 5;
        mp = maxMp;
        attack += 2;
        defense += 1;
        shenShi += 1;
    }
    
    // ===== 灵根相关 =====
    public int getMainLingGen() {
        return Math.max(Math.max(Math.max(jinLingGen, muLingGen), 
               Math.max(shuiLingGen, huoLingGen)), tuLingGen);
    }
    
    public String getMainLingGenType() {
        int max = getMainLingGen();
        if (max == jinLingGen) return "金";
        if (max == muLingGen) return "木";
        if (max == shuiLingGen) return "水";
        if (max == huoLingGen) return "火";
        return "土";
    }
    
    /**
     * 灵根冲突指数计算
     */
    public double getConflictIndex() {
        return Math.abs(huoLingGen - shuiLingGen) / 100.0 + 
               Math.abs(jinLingGen - muLingGen) / 150.0;
    }
    
    /**
     * 检查是否触发灵力反噬
     */
    public boolean checkFanShi() {
        double conflict = getConflictIndex();
        if (conflict > 2.0) {
            double chance = (conflict - 2.0) * 0.2;
            return Math.random() < chance;
        }
        return false;
    }
    
    /**
     * 火毒累积
     */
    public void accumulateHuoDu() {
        huoDuAccumulation += (huoLingGen / 500.0);
        if (huoDuAccumulation > 100) huoDuAccumulation = 100;
    }
    
    /**
     * 火毒效果应用
     */
    public void applyHuoDuEffect() {
        if (huoDuAccumulation > 50) {
            int damage = (int)(maxHp * 0.02 * (huoDuAccumulation / 100));
            hp -= damage;
            if (hp < 1) hp = 1;
        }
    }
    
    // ===== 神识阈值检查 =====
    public boolean checkShenShiThreshold(int threshold) {
        return shenShi >= threshold;
    }
    
    /**
     * 真意领悟概率计算
     */
    public double getTrueMeaningChance(int threshold, double baseChance) {
        double ratio = (double)shenShi / threshold;
        double wuXingRatio = wuXing / 100.0;
        double equipmentBonus = getEquipmentWuXingBonus();
        return baseChance * Math.pow(ratio, 1.5) * wuXingRatio * (1 + equipmentBonus);
    }
    
    private double getEquipmentWuXingBonus() {
        double bonus = 0;
        if (helmet != null) bonus += helmet.getWuXingBonus();
        if (accessory != null) bonus += accessory.getWuXingBonus();
        return bonus;
    }
    
    // ===== 装备共鸣计算 =====
    public double getElementBonus(String element) {
        double bonus = 0;
        List<Equipment> equipped = getEquippedItems();
        int count = 0;
        for (Equipment eq : equipped) {
            if (eq.getElement().equals(element)) {
                count++;
                bonus += eq.getElementDamageBonus();
            }
        }
        // 元素共鸣加成
        if (count >= 2) {
            double lingGenBonus = 0;
            switch (element) {
                case "金": lingGenBonus = jinLingGen; break;
                case "木": lingGenBonus = muLingGen; break;
                case "水": lingGenBonus = shuiLingGen; break;
                case "火": lingGenBonus = huoLingGen; break;
                case "土": lingGenBonus = tuLingGen; break;
            }
            bonus += 0.15 * (1 + lingGenBonus / 500.0);
        }
        return bonus;
    }
    
    private List<Equipment> getEquippedItems() {
        List<Equipment> list = new ArrayList<>();
        if (weapon != null) list.add(weapon);
        if (helmet != null) list.add(helmet);
        if (armor != null) list.add(armor);
        if (accessory != null) list.add(accessory);
        return list;
    }
    
    // ===== 战斗伤害计算 =====
    public int calculateDamage(Skill skill) {
        // 基础伤害 = 攻击 × 功法倍率
        double damage = attack * (skill.getDamagePercent() / 100.0);
        
        // 灵根加成
        double lingGenBonus = 0;
        switch (skill.getElement()) {
            case "金": lingGenBonus = Math.sqrt(jinLingGen) * 0.15; break;
            case "木": lingGenBonus = Math.sqrt(muLingGen) * 0.15; break;
            case "水": lingGenBonus = Math.sqrt(shuiLingGen) * 0.15; break;
            case "火": 
                lingGenBonus = Math.sqrt(huoLingGen) * 0.15;
                accumulateHuoDu(); // 火系技能累积火毒
                break;
            case "土": lingGenBonus = Math.sqrt(tuLingGen) * 0.15; break;
        }
        damage *= (1 + lingGenBonus);
        
        // 装备元素加成
        damage *= (1 + getElementBonus(skill.getElement()));
        
        // 暴击判定
        double critChance = shenShi / 500.0;
        if (Math.random() < critChance) {
            double critMultiplier = 1.5 + shenShi / 1000.0;
            damage *= critMultiplier;
        }
        
        // 真意加成
        damage *= skill.getTrueMeaningMultiplier();
        
        // 天道加成
        if (skill.isRighteous() && haoRanTianDao > 70) {
            damage *= 1.2;
        } else if (skill.isDemonic() && hunDunTianDao > 70) {
            damage *= 1.3;
        }
        
        return (int)damage;
    }
    
    // ===== 修炼速度计算 =====
    public int getCultivationSpeed() {
        double baseSpeed = 1.0;
        double lingQiBonus = Math.pow(1 + lingQiConcentration / 100.0, 0.7);
        double wuXingBonus = wuXing / 100.0;
        double equipmentBonus = getEquipmentCultivationBonus();
        return (int)(baseSpeed * lingQiBonus * wuXingBonus * (1 + equipmentBonus) * 100);
    }
    
    private double getEquipmentCultivationBonus() {
        double bonus = 0;
        String mainElement = getMainLingGenType();
        List<Equipment> equipped = getEquippedItems();
        for (Equipment eq : equipped) {
            if (eq.getElement().equals(mainElement)) {
                bonus += 0.2; // 赤焰冠类装备效果
            }
        }
        return bonus;
    }
    
    // ===== 渡劫相关 =====
    public double getTribulationSuccessRate() {
        double baseRate = 0.5;
        double preparation = (hp / (double)maxHp) * 0.2 + 
                            (mp / (double)maxMp) * 0.15 + 
                            (defense / (10.0 + realm * 10)) * 0.15;
        double pillBonus = inventory.getOrDefault("渡劫丹", 0) > 0 ? 0.15 : 0;
        double equipmentBonus = 0; // 装备渡劫加成
        double tribulationPenalty = hunDunTianDao * 0.005; // 混沌天道惩罚
        
        return Math.min(0.95, baseRate + preparation + pillBonus + equipmentBonus - tribulationPenalty);
    }
    
    /**
     * 尝试渡劫
     */
    public boolean attemptTribulation() {
        double successRate = getTribulationSuccessRate();
        boolean success = Math.random() < successRate;
        
        if (success) {
            realm++;
            haoRanTianDao += 15; // 正常渡劫增加浩然天道
            // 境界突破属性提升
            maxHp += 50;
            hp = maxHp;
            maxMp += 30;
            mp = maxMp;
            attack += 10;
            defense += 5;
            shenShi += 5;
        } else {
            // 渡劫失败惩罚
            hp = maxHp / 2;
            mp = maxMp / 2;
            hunDunTianDao += 10;
        }
        
        // 消耗渡劫丹
        if (inventory.getOrDefault("渡劫丹", 0) > 0) {
            inventory.put("渡劫丹", inventory.get("渡劫丹") - 1);
        }
        
        return success;
    }
    
    // ===== 背包操作 =====
    public void addItem(String item, int count) {
        inventory.put(item, inventory.getOrDefault(item, 0) + count);
    }
    
    public boolean consumeItem(String item, int count) {
        int current = inventory.getOrDefault(item, 0);
        if (current >= count) {
            inventory.put(item, current - count);
            return true;
        }
        return false;
    }
    
    public int getItemCount(String item) {
        return inventory.getOrDefault(item, 0);
    }
    
    // ===== Getters & Setters =====
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public int getLevel() { return level; }
    public int getRealm() { return realm; }
    public String getRealmDisplay() { return getRealmName() + " " + (level % 10 + 1) + "重"; }
    
    public int getExp() { return exp; }
    public int getMaxExp() { return maxExp; }
    
    public int getHp() { return hp; }
    public void setHp(int hp) { this.hp = Math.min(hp, maxHp); }
    public int getMaxHp() { return maxHp; }
    
    public int getMp() { return mp; }
    public void setMp(int mp) { this.mp = Math.min(mp, maxMp); }
    public int getMaxMp() { return maxMp; }
    
    public int getAttack() { return attack; }
    public int getDefense() { return defense; }
    public int getShenShi() { return shenShi; }
    public int getWuXing() { return wuXing; }
    public int getQiYun() { return qiYun; }
    
    public int getJinLingGen() { return jinLingGen; }
    public void setJinLingGen(int v) { jinLingGen = Math.min(100, v); }
    public int getMuLingGen() { return muLingGen; }
    public void setMuLingGen(int v) { muLingGen = Math.min(100, v); }
    public int getShuiLingGen() { return shuiLingGen; }
    public void setShuiLingGen(int v) { shuiLingGen = Math.min(100, v); }
    public int getHuoLingGen() { return huoLingGen; }
    public void setHuoLingGen(int v) { huoLingGen = Math.min(100, v); }
    public int getTuLingGen() { return tuLingGen; }
    public void setTuLingGen(int v) { tuLingGen = Math.min(100, v); }
    
    public int getHaoRanTianDao() { return haoRanTianDao; }
    public void addHaoRanTianDao(int v) { 
        haoRanTianDao = Math.min(100, Math.max(0, haoRanTianDao + v));
        hunDunTianDao = Math.min(100 - haoRanTianDao, hunDunTianDao);
    }
    public int getHunDunTianDao() { return hunDunTianDao; }
    public void addHunDunTianDao(int v) { 
        hunDunTianDao = Math.min(100, Math.max(0, hunDunTianDao + v));
        haoRanTianDao = Math.min(100 - hunDunTianDao, haoRanTianDao);
    }
    
    public double getHuoDuAccumulation() { return huoDuAccumulation; }
    public void reduceHuoDu(double amount) { huoDuAccumulation = Math.max(0, huoDuAccumulation - amount); }
    
    public int getKillCount() { return killCount; }
    public void addKillCount() { killCount++; }
    
    public Equipment getWeapon() { return weapon; }
    public void setWeapon(Equipment w) { this.weapon = w; }
    public Equipment getHelmet() { return helmet; }
    public void setHelmet(Equipment h) { this.helmet = h; }
    public Equipment getArmor() { return armor; }
    public void setArmor(Equipment a) { this.armor = a; }
    public Equipment getAccessory() { return accessory; }
    public void setAccessory(Equipment a) { this.accessory = a; }
    
    public List<Skill> getSkills() { return skills; }
    public Skill getActiveSkill() { return activeSkill; }
    public void setActiveSkill(Skill s) { this.activeSkill = s; }
    
    public Map<String, Integer> getInventory() { return inventory; }
    
    public int getCaveLevel() { return caveLevel; }
    public void setCaveLevel(int l) { this.caveLevel = l; }
    public int getLingQiConcentration() { return lingQiConcentration; }
    public void setLingQiConcentration(int c) { this.lingQiConcentration = c; }
    public int getSpiritStone() { return spiritStone; }
    public void addSpiritStone(int amount) { this.spiritStone += amount; }
    public boolean spendSpiritStone(int amount) {
        if (spiritStone >= amount) {
            spiritStone -= amount;
            return true;
        }
        return false;
    }
}
