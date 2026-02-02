package com.wendaoxiantu.data;

import java.io.Serializable;

/**
 * 敌人/怪物数据
 */
public class Enemy implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String name;
    private int level;
    private String element;
    
    private int hp;
    private int maxHp;
    private int attack;
    private int defense;
    
    // 掉落
    private String dropItem;
    private int dropChance; // 掉落概率(%)
    private int expReward;
    private int spiritStoneReward;
    
    // 特殊能力
    private boolean canApplyStatus = false;
    private String statusEffect;
    
    public Enemy(String name, int level, String element) {
        this.name = name;
        this.level = level;
        this.element = element;
        
        // 根据等级生成属性
        this.maxHp = 50 + level * 15;
        this.hp = maxHp;
        this.attack = 8 + level * 2;
        this.defense = 3 + level;
        
        this.expReward = level * 10;
        this.spiritStoneReward = level * 2;
    }
    
    /**
     * 受到伤害
     */
    public int takeDamage(int damage) {
        int actualDamage = Math.max(1, damage - defense);
        hp -= actualDamage;
        if (hp < 0) hp = 0;
        return actualDamage;
    }
    
    /**
     * 是否死亡
     */
    public boolean isDead() {
        return hp <= 0;
    }
    
    /**
     * 获取掉落物品
     */
    public String getDrop() {
        if (Math.random() * 100 < dropChance) {
            return dropItem;
        }
        return null;
    }
    
    // ===== 预设敌人 =====
    
    /**
     * 创建火属性妖兽
     */
    public static Enemy createFireBeast(int playerLevel) {
        int level = Math.max(1, playerLevel + (int)(Math.random() * 3) - 1);
        Enemy enemy = new Enemy("火灵兽", level, "火");
        enemy.dropItem = "火精魄";
        enemy.dropChance = 60;
        enemy.canApplyStatus = true;
        enemy.statusEffect = "灼烧";
        return enemy;
    }
    
    /**
     * 创建水属性妖兽
     */
    public static Enemy createWaterBeast(int playerLevel) {
        int level = Math.max(1, playerLevel + (int)(Math.random() * 3) - 1);
        Enemy enemy = new Enemy("水灵兽", level, "水");
        enemy.dropItem = "冰晶石";
        enemy.dropChance = 60;
        enemy.canApplyStatus = true;
        enemy.statusEffect = "冰冻";
        return enemy;
    }
    
    /**
     * 创建秘境Boss
     */
    public static Enemy createBoss(String name, int playerLevel, String element) {
        int level = playerLevel + 5;
        Enemy enemy = new Enemy(name, level, element);
        enemy.maxHp = (50 + level * 15) * 3;
        enemy.hp = enemy.maxHp;
        enemy.attack = (8 + level * 2) * 2;
        enemy.defense = (3 + level) * 2;
        enemy.expReward = level * 50;
        enemy.spiritStoneReward = level * 20;
        enemy.dropChance = 100;
        return enemy;
    }
    
    /**
     * 创建赤焰蛟龙
     */
    public static Enemy createChiYanJiaoLong(int playerLevel) {
        Enemy boss = createBoss("赤焰蛟龙", playerLevel, "火");
        boss.dropItem = "蛟龙妖丹";
        boss.canApplyStatus = true;
        boss.statusEffect = "龙焰灼烧";
        return boss;
    }
    
    /**
     * 创建随机敌人
     */
    public static Enemy createRandom(int playerLevel) {
        String[] elements = {"金", "木", "水", "火", "土"};
        String[] names = {"灵兽", "妖兽", "魔兽", "精怪", "傀儡"};
        
        String element = elements[(int)(Math.random() * elements.length)];
        String name = element + names[(int)(Math.random() * names.length)];
        
        int level = Math.max(1, playerLevel + (int)(Math.random() * 3) - 1);
        Enemy enemy = new Enemy(name, level, element);
        enemy.dropItem = element + "精魄";
        enemy.dropChance = 50;
        
        return enemy;
    }
    
    // ===== Getters & Setters =====
    public String getName() { return name; }
    public int getLevel() { return level; }
    public String getElement() { return element; }
    
    public int getHp() { return hp; }
    public int getMaxHp() { return maxHp; }
    public int getAttack() { return attack; }
    public int getDefense() { return defense; }
    
    public int getExpReward() { return expReward; }
    public int getSpiritStoneReward() { return spiritStoneReward; }
    
    public boolean canApplyStatus() { return canApplyStatus; }
    public String getStatusEffect() { return statusEffect; }
}
