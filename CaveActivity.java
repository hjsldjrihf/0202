package com.wendaoxiantu;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.wendaoxiantu.data.Equipment;
import com.wendaoxiantu.data.GameData;
import com.wendaoxiantu.data.Player;

/**
 * 洞府系统界面
 */
public class CaveActivity extends AppCompatActivity {
    
    private TextView tvCaveInfo, tvLingQi, tvSpiritStone;
    private TextView tvInventory;
    private Button btnUpgradeCave, btnForge, btnAlchemy, btnGarden;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cave);
        
        initViews();
        updateUI();
    }
    
    private void initViews() {
        tvCaveInfo = findViewById(R.id.tv_cave_info);
        tvLingQi = findViewById(R.id.tv_lingqi);
        tvSpiritStone = findViewById(R.id.tv_spirit_stone);
        tvInventory = findViewById(R.id.tv_inventory);
        
        btnUpgradeCave = findViewById(R.id.btn_upgrade_cave);
        btnForge = findViewById(R.id.btn_forge);
        btnAlchemy = findViewById(R.id.btn_alchemy);
        btnGarden = findViewById(R.id.btn_garden);
        
        btnUpgradeCave.setOnClickListener(v -> upgradeCave());
        btnForge.setOnClickListener(v -> showForgeDialog());
        btnAlchemy.setOnClickListener(v -> showAlchemyDialog());
        btnGarden.setOnClickListener(v -> showGardenDialog());
    }
    
    private void updateUI() {
        Player player = GameData.getInstance().getPlayer();
        
        tvCaveInfo.setText(String.format("洞府等级: %d级", player.getCaveLevel()));
        tvLingQi.setText(String.format("灵气浓度: %d%%", player.getLingQiConcentration()));
        tvSpiritStone.setText(String.format("灵石: %d", player.getSpiritStone()));
        
        // 显示背包
        StringBuilder sb = new StringBuilder("背包:\n");
        for (String item : player.getInventory().keySet()) {
            int count = player.getInventory().get(item);
            if (count > 0) {
                sb.append(item).append(" x").append(count).append("\n");
            }
        }
        tvInventory.setText(sb.toString());
        
        // 升级按钮状态
        int upgradeCost = player.getCaveLevel() * 100;
        btnUpgradeCave.setText(String.format("升级洞府 (%d灵石)", upgradeCost));
        btnUpgradeCave.setEnabled(player.getSpiritStone() >= upgradeCost);
    }
    
    private void upgradeCave() {
        Player player = GameData.getInstance().getPlayer();
        int cost = player.getCaveLevel() * 100;
        
        if (player.spendSpiritStone(cost)) {
            player.setCaveLevel(player.getCaveLevel() + 1);
            player.setLingQiConcentration(player.getLingQiConcentration() + 10);
            Toast.makeText(this, "洞府升级成功！灵气浓度提升", Toast.LENGTH_SHORT).show();
            updateUI();
        }
    }
    
    private void showForgeDialog() {
        Player player = GameData.getInstance().getPlayer();
        
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("炼器台 (等级 " + player.getCaveLevel() + ")");
        
        String[] options = {"打造武器", "打造头盔", "打造护甲", "打造饰品", "强化装备"};
        builder.setItems(options, (dialog, which) -> {
            switch (which) {
                case 0:
                case 1:
                case 2:
                case 3:
                    forgeEquipment(which);
                    break;
                case 4:
                    showEnhanceDialog();
                    break;
            }
        });
        
        builder.show();
    }
    
    private void forgeEquipment(int slot) {
        Player player = GameData.getInstance().getPlayer();
        int cost = 50 + player.getCaveLevel() * 10;
        
        if (player.getSpiritStone() < cost) {
            Toast.makeText(this, "灵石不足", Toast.LENGTH_SHORT).show();
            return;
        }
        
        player.spendSpiritStone(cost);
        
        // 生成装备
        Equipment equipment = Equipment.generateRandom(slot, player.getLevel());
        
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("打造成功！");
        builder.setMessage(equipment.getFullDescription());
        
        builder.setPositiveButton("装备", (d, w) -> {
            switch (slot) {
                case Equipment.SLOT_WEAPON:
                    player.setWeapon(equipment);
                    break;
                case Equipment.SLOT_HELMET:
                    player.setHelmet(equipment);
                    break;
                case Equipment.SLOT_ARMOR:
                    player.setArmor(equipment);
                    break;
                case Equipment.SLOT_ACCESSORY:
                    player.setAccessory(equipment);
                    break;
            }
            Toast.makeText(this, "已装备" + equipment.getName(), Toast.LENGTH_SHORT).show();
        });
        
        builder.setNegativeButton("放入背包", null);
        builder.show();
    }
    
    private void showEnhanceDialog() {
        Player player = GameData.getInstance().getPlayer();
        
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("强化装备");
        
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(30, 20, 30, 20);
        
        // 选择装备
        TextView tv = new TextView(this);
        tv.setText("选择要强化的装备:");
        layout.addView(tv);
        
        Spinner spinner = new Spinner(this);
        String[] equipmentNames = new String[4];
        Equipment[] equipments = new Equipment[4];
        
        equipments[0] = player.getWeapon();
        equipments[1] = player.getHelmet();
        equipments[2] = player.getArmor();
        equipments[3] = player.getAccessory();
        
        for (int i = 0; i < 4; i++) {
            if (equipments[i] != null) {
                equipmentNames[i] = equipments[i].getName() + " (" + equipments[i].getQualityName() + ")";
            } else {
                equipmentNames[i] = "无";
            }
        }
        
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, 
                android.R.layout.simple_spinner_item, equipmentNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
        layout.addView(spinner);
        
        builder.setView(layout);
        
        builder.setPositiveButton("强化", (d, w) -> {
            int selected = spinner.getSelectedItemPosition();
            Equipment eq = equipments[selected];
            if (eq != null) {
                enhanceEquipment(eq);
            }
        });
        
        builder.setNegativeButton("取消", null);
        builder.show();
    }
    
    private void enhanceEquipment(Equipment equipment) {
        Player player = GameData.getInstance().getPlayer();
        String material = equipment.getGrowthMaterial();
        int cost = equipment.getGrowthMaterialCost();
        int have = player.getItemCount(material);
        
        if (have < cost) {
            Toast.makeText(this, material + "不足 (需要" + cost + ", 拥有" + have + ")", 
                    Toast.LENGTH_SHORT).show();
            return;
        }
        
        if (player.consumeItem(material, cost)) {
            boolean success = equipment.grow(cost);
            if (success) {
                Toast.makeText(this, "强化成功！", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "已达到最大成长等级", Toast.LENGTH_SHORT).show();
            }
            updateUI();
        }
    }
    
    private void showAlchemyDialog() {
        Player player = GameData.getInstance().getPlayer();
        
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("炼丹炉 (等级 " + player.getCaveLevel() + ")");
        
        String[] options = {
            "回元丹 (恢复真元) - 需要: 灵草x2",
            "淬体丹 (永久+气血) - 需要: 千年灵芝x1",
            "悟道丹 (临时+悟性) - 需要: 灵草x3",
            "冰心丹 (清除火毒) - 需要: 冰晶石x2"
        };
        
        builder.setItems(options, (dialog, which) -> {
            switch (which) {
                case 0:
                    makePill("回元丹", "灵草", 2);
                    break;
                case 1:
                    makePill("淬体丹", "千年灵芝", 1);
                    break;
                case 2:
                    makePill("悟道丹", "灵草", 3);
                    break;
                case 3:
                    makePill("冰心丹", "冰晶石", 2);
                    break;
            }
        });
        
        builder.show();
    }
    
    private void makePill(String pillName, String material, int cost) {
        Player player = GameData.getInstance().getPlayer();
        
        if (player.consumeItem(material, cost)) {
            player.addItem(pillName, 1);
            Toast.makeText(this, "炼制成功: " + pillName, Toast.LENGTH_SHORT).show();
            updateUI();
        } else {
            Toast.makeText(this, "材料不足: " + material, Toast.LENGTH_SHORT).show();
        }
    }
    
    private void showGardenDialog() {
        Player player = GameData.getInstance().getPlayer();
        
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("药园");
        
        // 计算产量
        int yield = (int)(2 * (1 + player.getMuLingGen() / 200.0));
        
        builder.setMessage(String.format("木灵根加成: %d%%\n预计产量: %d\n\n收获灵草？",
                (int)(player.getMuLingGen() / 2.0), yield));
        
        builder.setPositiveButton("收获", (d, w) -> {
            player.addItem("灵草", yield);
            Toast.makeText(this, "收获 " + yield + " 个灵草", Toast.LENGTH_SHORT).show();
            updateUI();
        });
        
        builder.setNegativeButton("取消", null);
        builder.show();
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        updateUI();
    }
}
