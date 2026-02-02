package com.wendaoxiantu;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.wendaoxiantu.data.Enemy;
import com.wendaoxiantu.data.Equipment;
import com.wendaoxiantu.data.GameData;
import com.wendaoxiantu.data.Player;
import com.wendaoxiantu.data.SecretRealm;

import java.util.ArrayList;
import java.util.List;

/**
 * 秘境探索界面
 */
public class SecretRealmActivity extends AppCompatActivity {
    
    private Spinner spinnerRealmType;
    private Button btnEnterRealm;
    private TextView tvRealmInfo;
    
    private SecretRealm currentRealm;
    private boolean inRealm = false;
    
    // 探索界面
    private LinearLayout layoutExploration;
    private TextView tvFloorInfo, tvEventInfo;
    private ProgressBar pbEnemyHp;
    private Button btnExplore, btnFight, btnFlee, btnNextFloor;
    private ListView lvEvents;
    
    private List<SecretRealm.FloorEvent> eventList = new ArrayList<>();
    private ArrayAdapter<String> eventAdapter;
    private SecretRealm.FloorEvent currentEvent;
    private Enemy currentEnemy;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_secret_realm);
        
        initViews();
    }
    
    private void initViews() {
        // 选择界面
        spinnerRealmType = findViewById(R.id.spinner_realm_type);
        btnEnterRealm = findViewById(R.id.btn_enter_realm);
        tvRealmInfo = findViewById(R.id.tv_realm_info);
        
        // 探索界面
        layoutExploration = findViewById(R.id.layout_exploration);
        tvFloorInfo = findViewById(R.id.tv_floor_info);
        tvEventInfo = findViewById(R.id.tv_event_info);
        pbEnemyHp = findViewById(R.id.pb_enemy_hp);
        btnExplore = findViewById(R.id.btn_explore);
        btnFight = findViewById(R.id.btn_fight);
        btnFlee = findViewById(R.id.btn_flee);
        btnNextFloor = findViewById(R.id.btn_next_floor);
        lvEvents = findViewById(R.id.lv_events);
        
        // 设置秘境类型选择器
        String[] realmTypes = {"灵气秘境", "遗迹秘境", "妖兽秘境", "天道秘境", "随机秘境"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, 
                android.R.layout.simple_spinner_item, realmTypes);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerRealmType.setAdapter(adapter);
        
        spinnerRealmType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                updateRealmInfo(position);
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
        
        btnEnterRealm.setOnClickListener(v -> enterRealm());
        btnExplore.setOnClickListener(v -> exploreEvent());
        btnFight.setOnClickListener(v -> fight());
        btnFlee.setOnClickListener(v -> flee());
        btnNextFloor.setOnClickListener(v -> nextFloor());
        
        // 事件列表适配器
        eventAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, new ArrayList<>());
        lvEvents.setAdapter(eventAdapter);
        
        showSelectionView();
    }
    
    private void updateRealmInfo(int type) {
        String[] descriptions = {
            "灵气秘境: 资源型秘境，怪物较弱，适合获取基础资源",
            "遗迹秘境: 探索型秘境，陷阱较多，可能获得功法残页",
            "妖兽秘境: 战斗型秘境，怪物较强，掉落妖丹和装备",
            "天道秘境: 特殊秘境，受天道值影响，可能改变天道",
            "随机秘境: 随机生成，难度根据你的境界调整"
        };
        tvRealmInfo.setText(descriptions[type]);
    }
    
    private void showSelectionView() {
        spinnerRealmType.setVisibility(View.VISIBLE);
        btnEnterRealm.setVisibility(View.VISIBLE);
        tvRealmInfo.setVisibility(View.VISIBLE);
        layoutExploration.setVisibility(View.GONE);
    }
    
    private void showExplorationView() {
        spinnerRealmType.setVisibility(View.GONE);
        btnEnterRealm.setVisibility(View.GONE);
        tvRealmInfo.setVisibility(View.GONE);
        layoutExploration.setVisibility(View.VISIBLE);
    }
    
    private void enterRealm() {
        Player player = GameData.getInstance().getPlayer();
        int type = spinnerRealmType.getSelectedItemPosition();
        
        // 创建秘境
        switch (type) {
            case 0:
                currentRealm = SecretRealm.createLingQiRealm();
                break;
            case 1:
                currentRealm = SecretRealm.createRuinsRealm();
                break;
            case 2:
                currentRealm = SecretRealm.createFenTianRealm();
                break;
            case 3:
                currentRealm = SecretRealm.createTianDaoRealm();
                break;
            default:
                currentRealm = SecretRealm.createRandomRealm(player.getLevel());
                break;
        }
        
        inRealm = true;
        showExplorationView();
        updateFloorInfo();
        
        Toast.makeText(this, "进入" + currentRealm.getName(), Toast.LENGTH_SHORT).show();
    }
    
    private void updateFloorInfo() {
        tvFloorInfo.setText(String.format("%s - 第%d/%d层", 
                currentRealm.getName(), 
                currentRealm.getCurrentFloor(), 
                currentRealm.getMaxFloor()));
        
        // 清空事件列表
        eventList.clear();
        eventAdapter.clear();
        
        SecretRealm.Floor floor = currentRealm.getCurrentFloor();
        for (SecretRealm.FloorEvent event : floor.getEvents()) {
            String status = event.isCompleted() ? "[已完成]" : "";
            eventAdapter.add(event.getTypeName() + ": " + event.getTitle() + status);
        }
        eventAdapter.notifyDataSetChanged();
        
        // 隐藏战斗按钮
        btnFight.setVisibility(View.GONE);
        btnFlee.setVisibility(View.GONE);
        pbEnemyHp.setVisibility(View.GONE);
        
        // 检查是否是Boss层
        if (floor.isBossFloor()) {
            btnExplore.setText("挑战Boss");
        } else {
            btnExplore.setText("探索");
        }
        
        btnNextFloor.setEnabled(false);
        btnNextFloor.setAlpha(0.5f);
    }
    
    private void exploreEvent() {
        SecretRealm.Floor floor = currentRealm.getCurrentFloor();
        
        // 寻找未完成的事件
        for (SecretRealm.FloorEvent event : floor.getEvents()) {
            if (!event.isCompleted()) {
                currentEvent = event;
                handleEvent(event);
                return;
            }
        }
        
        // 所有事件完成，可以进入下一层
        if (floor.isBossFloor() && floor.getBoss() != null) {
            // 挑战Boss
            currentEnemy = floor.getBoss();
            startBattle(currentEnemy);
        } else {
            btnNextFloor.setEnabled(true);
            btnNextFloor.setAlpha(1.0f);
            Toast.makeText(this, "本层探索完成，可以进入下一层", Toast.LENGTH_SHORT).show();
        }
    }
    
    private void handleEvent(SecretRealm.FloorEvent event) {
        tvEventInfo.setText(event.getTitle() + "\n" + event.getDescription());
        
        switch (event.getType()) {
            case SecretRealm.FloorEvent.TYPE_BATTLE:
                currentEnemy = event.getEnemy();
                startBattle(currentEnemy);
                break;
            case SecretRealm.FloorEvent.TYPE_CHEST:
                openChest(event);
                break;
            case SecretRealm.FloorEvent.TYPE_ENCOUNTER:
                handleEncounter(event);
                break;
            case SecretRealm.FloorEvent.TYPE_REST:
                rest();
                break;
            case SecretRealm.FloorEvent.TYPE_TRAP:
                triggerTrap(event);
                break;
        }
    }
    
    private void startBattle(Enemy enemy) {
        tvEventInfo.setText("遭遇 " + enemy.getName() + " (Lv." + enemy.getLevel() + ")\n" +
                "气血: " + enemy.getHp() + "/" + enemy.getMaxHp());
        
        pbEnemyHp.setMax(enemy.getMaxHp());
        pbEnemyHp.setProgress(enemy.getHp());
        pbEnemyHp.setVisibility(View.VISIBLE);
        
        btnFight.setVisibility(View.VISIBLE);
        btnFlee.setVisibility(View.VISIBLE);
        btnExplore.setEnabled(false);
    }
    
    private void fight() {
        Player player = GameData.getInstance().getPlayer();
        
        // 玩家攻击
        int damage = player.calculateDamage(player.getActiveSkill());
        int actualDamage = currentEnemy.takeDamage(damage);
        
        pbEnemyHp.setProgress(currentEnemy.getHp());
        
        StringBuilder battleLog = new StringBuilder();
        battleLog.append("你对").append(currentEnemy.getName()).append("造成").append(actualDamage).append("点伤害\n");
        
        if (currentEnemy.isDead()) {
            // 战斗胜利
            battleLog.append("击败 ").append(currentEnemy.getName()).append("！\n");
            battleLog.append("获得: ").append(currentEnemy.getExpReward()).append("修为, ")
                    .append(currentEnemy.getSpiritStoneReward()).append("灵石");
            
            player.gainExp(currentEnemy.getExpReward());
            player.addSpiritStone(currentEnemy.getSpiritStoneReward());
            
            // 掉落
            String drop = currentEnemy.getDrop();
            if (drop != null) {
                player.addItem(drop, 1);
                battleLog.append(", ").append(drop);
            }
            
            // 天道值变化
            if (currentRealm.getType() == SecretRealm.TYPE_MONSTER) {
                player.addHaoRanTianDao(2);
            }
            
            currentEvent.setCompleted(true);
            endBattle(battleLog.toString());
        } else {
            // 敌人反击
            int enemyDamage = Math.max(1, currentEnemy.getAttack() - player.getDefense());
            player.setHp(player.getHp() - enemyDamage);
            battleLog.append(currentEnemy.getName()).append("对你造成").append(enemyDamage).append("点伤害");
            
            // 检查玩家死亡
            if (player.getHp() <= 0) {
                battleLog.append("\n\n你战败了，被传送出秘境...");
                player.setHp(1);
                endExploration();
            }
            
            tvEventInfo.setText(battleLog.toString());
        }
    }
    
    private void flee() {
        if (Math.random() < 0.5) {
            Toast.makeText(this, "逃跑成功！", Toast.LENGTH_SHORT).show();
            endBattle(null);
        } else {
            Player player = GameData.getInstance().getPlayer();
            int damage = currentEnemy.getAttack() / 2;
            player.setHp(player.getHp() - damage);
            tvEventInfo.setText("逃跑失败！受到" + damage + "点伤害");
            
            if (player.getHp() <= 0) {
                player.setHp(1);
                endExploration();
            }
        }
    }
    
    private void endBattle(String message) {
        if (message != null) {
            tvEventInfo.setText(message);
        }
        
        btnFight.setVisibility(View.GONE);
        btnFlee.setVisibility(View.GONE);
        pbEnemyHp.setVisibility(View.GONE);
        btnExplore.setEnabled(true);
        
        updateFloorInfo();
    }
    
    private void openChest(SecretRealm.FloorEvent event) {
        Player player = GameData.getInstance().getPlayer();
        String item = event.getItemReward();
        int count = event.getItemCount();
        
        player.addItem(item, count);
        event.setCompleted(true);
        
        tvEventInfo.setText("打开宝箱，获得: " + item + " x" + count);
        
        // 气运触发额外奖励
        if (Math.random() * 100 < player.getQiYun()) {
            player.addItem("灵石", 10);
            tvEventInfo.append("\n气运触发！额外获得灵石x10");
        }
        
        updateFloorInfo();
    }
    
    private void handleEncounter(SecretRealm.FloorEvent event) {
        Player player = GameData.getInstance().getPlayer();
        
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(event.getTitle());
        builder.setMessage(event.getDescription());
        
        builder.setPositiveButton("接受", (d, w) -> {
            // 根据奇遇类型给予奖励
            String reward = event.getItemReward();
            if (reward != null) {
                if (reward.contains("好感度")) {
                    player.addHaoRanTianDao(5);
                    tvEventInfo.setText("帮助同道，浩然天道+5");
                } else if (reward.contains("禁术")) {
                    player.addHunDunTianDao(10);
                    player.addItem("禁术残页", 1);
                    tvEventInfo.setText("获得禁术残页，混沌天道+10");
                } else {
                    player.addItem(reward, 1);
                    tvEventInfo.setText("获得: " + reward);
                }
            }
            event.setCompleted(true);
            updateFloorInfo();
        });
        
        builder.setNegativeButton("拒绝", (d, w) -> {
            tvEventInfo.setText("你选择了离开...");
            event.setCompleted(true);
            updateFloorInfo();
        });
        
        builder.show();
    }
    
    private void rest() {
        Player player = GameData.getInstance().getPlayer();
        int hpRecover = player.getMaxHp() / 4;
        int mpRecover = player.getMaxMp() / 4;
        
        player.setHp(Math.min(player.getMaxHp(), player.getHp() + hpRecover));
        player.setMp(Math.min(player.getMaxMp(), player.getMp() + mpRecover));
        
        tvEventInfo.setText("休息恢复: 气血+" + hpRecover + " 真元+" + mpRecover);
        currentEvent.setCompleted(true);
        updateFloorInfo();
    }
    
    private void triggerTrap(SecretRealm.FloorEvent event) {
        Player player = GameData.getInstance().getPlayer();
        int damage = currentRealm.getCurrentFloor().getFloorNumber() * 5;
        
        player.setHp(player.getHp() - damage);
        tvEventInfo.setText("触发陷阱！受到" + damage + "点伤害");
        
        // 神识高可以部分规避
        if (player.getShenShi() > 150) {
            tvEventInfo.append("\n神识预警，伤害减半！");
        }
        
        currentEvent.setCompleted(true);
        updateFloorInfo();
    }
    
    private void nextFloor() {
        if (!currentRealm.nextFloor()) {
            // 秘境完成
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("秘境通关！");
            builder.setMessage("恭喜你完成了" + currentRealm.getName() + "！\n" +
                    "击败敌人: " + currentRealm.getEnemiesDefeated() + "\n" +
                    "开启宝箱: " + currentRealm.getChestsOpened());
            builder.setPositiveButton("确定", (d, w) -> endExploration());
            builder.show();
        } else {
            updateFloorInfo();
            Toast.makeText(this, "进入第" + currentRealm.getCurrentFloor() + "层", Toast.LENGTH_SHORT).show();
        }
    }
    
    private void endExploration() {
        inRealm = false;
        currentRealm = null;
        showSelectionView();
        GameData.getInstance().saveGame();
    }
    
    @Override
    public void onBackPressed() {
        if (inRealm) {
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("确认退出");
            builder.setMessage("退出秘境将丢失本次探索进度，确定退出？");
            builder.setPositiveButton("退出", (d, w) -> endExploration());
            builder.setNegativeButton("继续", null);
            builder.show();
        } else {
            super.onBackPressed();
        }
    }
}
