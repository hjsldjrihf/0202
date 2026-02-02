package com.wendaoxiantu.data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * 秘境探索系统 - Roguelike
 */
public class SecretRealm implements Serializable {
    private static final long serialVersionUID = 1L;
    
    // 秘境类型
    public static final int TYPE_LING_QI = 0;    // 灵气秘境
    public static final int TYPE_RUINS = 1;      // 遗迹秘境
    public static final int TYPE_MONSTER = 2;    // 妖兽秘境
    public static final int TYPE_TIAN_DAO = 3;   // 天道秘境
    
    private String name;
    private int type;
    private int difficulty; // 1-10
    private int currentFloor = 1;
    private int maxFloor;
    
    private List<Floor> floors = new ArrayList<>();
    private Random random = new Random();
    
    // 探索状态
    private boolean completed = false;
    private int enemiesDefeated = 0;
    private int chestsOpened = 0;
    
    public SecretRealm(String name, int type, int difficulty) {
        this.name = name;
        this.type = type;
        this.difficulty = difficulty;
        this.maxFloor = 5 + difficulty;
        generateFloors();
    }
    
    /**
     * 生成秘境楼层
     */
    private void generateFloors() {
        for (int i = 1; i <= maxFloor; i++) {
            Floor floor = new Floor(i);
            
            // 每层随机生成事件
            int eventCount = 2 + random.nextInt(3);
            for (int j = 0; j < eventCount; j++) {
                floor.addEvent(generateRandomEvent(i));
            }
            
            // Boss层
            if (i == maxFloor) {
                floor.setBossFloor(true);
                floor.setBoss(generateBoss(i));
            }
            
            floors.add(floor);
        }
    }
    
    /**
     * 生成随机事件
     */
    private FloorEvent generateRandomEvent(int floorNum) {
        int roll = random.nextInt(100);
        
        if (roll < 40) {
            // 战斗
            return new FloorEvent(FloorEvent.TYPE_BATTLE, "遭遇妖兽", 
                Enemy.createRandom(floorNum * 2));
        } else if (roll < 60) {
            // 宝箱
            String[] items = {"灵石", "回元丹", "火精魄", "冰晶石", "金精魄", "木精魄", "土精魄"};
            String item = items[random.nextInt(items.length)];
            return new FloorEvent(FloorEvent.TYPE_CHEST, "发现宝箱", item, 1 + random.nextInt(3));
        } else if (roll < 75) {
            // 奇遇
            return generateRandomEncounter();
        } else if (roll < 85) {
            // 休息点
            return new FloorEvent(FloorEvent.TYPE_REST, "安全区域", 
                "可以在此恢复气血和真元");
        } else {
            // 陷阱
            return new FloorEvent(FloorEvent.TYPE_TRAP, "触发陷阱", 
                "受到" + (floorNum * 5) + "点伤害");
        }
    }
    
    /**
     * 生成奇遇事件
     */
    private FloorEvent generateRandomEncounter() {
        String[] encounters = {
            "古修洞府", "神秘商人", "同道求助", "魔道诱惑", "天材地宝"
        };
        String encounter = encounters[random.nextInt(encounters.length)];
        
        String description;
        String reward = null;
        
        switch (encounter) {
            case "古修洞府":
                description = "发现一处古修洞府，里面可能有宝物";
                String[] ancientItems = {"功法残页", "古宝碎片", "灵脉核心"};
                reward = ancientItems[random.nextInt(ancientItems.length)];
                break;
            case "神秘商人":
                description = "遇到一位神秘商人，出售稀有物品";
                break;
            case "同道求助":
                description = "一位同道向你求助，帮助他将获得回报";
                reward = "好感度+10, 随机物品";
                break;
            case "魔道诱惑":
                description = "魔道修士向你展示禁术的力量";
                reward = "禁术残页";
                break;
            case "天材地宝":
                description = "发现珍稀的天材地宝";
                String[] treasures = {"千年灵芝", "万年人参", "凤凰羽毛"};
                reward = treasures[random.nextInt(treasures.length)];
                break;
            default:
                description = "遇到神秘事件";
        }
        
        return new FloorEvent(FloorEvent.TYPE_ENCOUNTER, encounter, description, reward);
    }
    
    /**
     * 生成Boss
     */
    private Enemy generateBoss(int floorNum) {
        String[] bossNames = {"赤焰蛟龙", "玄冰巨蟒", "金甲兽王", "木妖精灵", "土灵巨人"};
        String[] elements = {"火", "水", "金", "木", "土"};
        
        int index = random.nextInt(bossNames.length);
        return Enemy.createBoss(bossNames[index], floorNum * 2, elements[index]);
    }
    
    /**
     * 获取当前楼层
     */
    public Floor getCurrentFloor() {
        if (currentFloor <= floors.size()) {
            return floors.get(currentFloor - 1);
        }
        return null;
    }
    
    /**
     * 进入下一层
     */
    public boolean nextFloor() {
        if (currentFloor < maxFloor) {
            currentFloor++;
            return true;
        }
        completed = true;
        return false;
    }
    
    // ===== 预设秘境 =====
    
    public static SecretRealm createFenTianRealm() {
        SecretRealm realm = new SecretRealm("焚天秘境", TYPE_MONSTER, 3);
        realm.name = "焚天秘境";
        return realm;
    }
    
    public static SecretRealm createXuanBingRealm() {
        SecretRealm realm = new SecretRealm("玄冰秘境", TYPE_MONSTER, 4);
        realm.name = "玄冰秘境";
        return realm;
    }
    
    public static SecretRealm createLingQiRealm() {
        return new SecretRealm("灵气秘境", TYPE_LING_QI, 1);
    }
    
    public static SecretRealm createRuinsRealm() {
        return new SecretRealm("遗迹秘境", TYPE_RUINS, 3);
    }
    
    public static SecretRealm createTianDaoRealm() {
        return new SecretRealm("天道秘境", TYPE_TIAN_DAO, 5);
    }
    
    public static SecretRealm createRandomRealm(int playerLevel) {
        int difficulty = Math.min(10, 1 + playerLevel / 5);
        int type = new Random().nextInt(4);
        String[] names = {"灵气秘境", "遗迹秘境", "妖兽秘境", "天道秘境"};
        return new SecretRealm(names[type], type, difficulty);
    }
    
    // ===== Getters =====
    public String getName() { return name; }
    public int getType() { return type; }
    public int getDifficulty() { return difficulty; }
    public int getCurrentFloor() { return currentFloor; }
    public int getMaxFloor() { return maxFloor; }
    public boolean isCompleted() { return completed; }
    public int getEnemiesDefeated() { return enemiesDefeated; }
    public int getChestsOpened() { return chestsOpened; }
    
    public void addEnemiesDefeated() { enemiesDefeated++; }
    public void addChestsOpened() { chestsOpened++; }
    
    /**
     * 楼层类
     */
    public static class Floor implements Serializable {
        private int floorNumber;
        private List<FloorEvent> events = new ArrayList<>();
        private boolean bossFloor = false;
        private Enemy boss;
        
        public Floor(int num) {
            this.floorNumber = num;
        }
        
        public void addEvent(FloorEvent event) {
            events.add(event);
        }
        
        public List<FloorEvent> getEvents() { return events; }
        public int getFloorNumber() { return floorNumber; }
        public boolean isBossFloor() { return bossFloor; }
        public void setBossFloor(boolean v) { bossFloor = v; }
        public Enemy getBoss() { return boss; }
        public void setBoss(Enemy b) { boss = b; }
    }
    
    /**
     * 楼层事件类
     */
    public static class FloorEvent implements Serializable {
        public static final int TYPE_BATTLE = 0;
        public static final int TYPE_CHEST = 1;
        public static final int TYPE_ENCOUNTER = 2;
        public static final int TYPE_REST = 3;
        public static final int TYPE_TRAP = 4;
        
        private int type;
        private String title;
        private String description;
        private Enemy enemy;
        private String itemReward;
        private int itemCount;
        private boolean completed = false;
        
        public FloorEvent(int type, String title, Enemy enemy) {
            this.type = type;
            this.title = title;
            this.enemy = enemy;
        }
        
        public FloorEvent(int type, String title, String item, int count) {
            this.type = type;
            this.title = title;
            this.itemReward = item;
            this.itemCount = count;
        }
        
        public FloorEvent(int type, String title, String description) {
            this.type = type;
            this.title = title;
            this.description = description;
        }
        
        public FloorEvent(int type, String title, String description, String reward) {
            this.type = type;
            this.title = title;
            this.description = description;
            this.itemReward = reward;
        }
        
        public int getType() { return type; }
        public String getTitle() { return title; }
        public String getDescription() { return description; }
        public Enemy getEnemy() { return enemy; }
        public String getItemReward() { return itemReward; }
        public int getItemCount() { return itemCount; }
        public boolean isCompleted() { return completed; }
        public void setCompleted(boolean v) { completed = v; }
        
        public String getTypeName() {
            String[] names = {"战斗", "宝箱", "奇遇", "休息", "陷阱"};
            return names[type];
        }
    }
}
