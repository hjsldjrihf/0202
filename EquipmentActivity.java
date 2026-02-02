package com.wendaoxiantu;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.wendaoxiantu.data.Equipment;
import com.wendaoxiantu.data.GameData;
import com.wendaoxiantu.data.Player;

/**
 * 装备界面
 */
public class EquipmentActivity extends AppCompatActivity {
    
    private TextView tvWeapon, tvHelmet, tvArmor, tvAccessory;
    private TextView tvResonanceInfo;
    private Button btnUnequipWeapon, btnUnequipHelmet, btnUnequipArmor, btnUnequipAccessory;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_equipment);
        
        initViews();
        updateUI();
    }
    
    private void initViews() {
        tvWeapon = findViewById(R.id.tv_weapon);
        tvHelmet = findViewById(R.id.tv_helmet);
        tvArmor = findViewById(R.id.tv_armor);
        tvAccessory = findViewById(R.id.tv_accessory);
        tvResonanceInfo = findViewById(R.id.tv_resonance_info);
        
        btnUnequipWeapon = findViewById(R.id.btn_unequip_weapon);
        btnUnequipHelmet = findViewById(R.id.btn_unequip_helmet);
        btnUnequipArmor = findViewById(R.id.btn_unequip_armor);
        btnUnequipAccessory = findViewById(R.id.btn_unequip_accessory);
        
        btnUnequipWeapon.setOnClickListener(v -> unequip(Equipment.SLOT_WEAPON));
        btnUnequipHelmet.setOnClickListener(v -> unequip(Equipment.SLOT_HELMET));
        btnUnequipArmor.setOnClickListener(v -> unequip(Equipment.SLOT_ARMOR));
        btnUnequipAccessory.setOnClickListener(v -> unequip(Equipment.SLOT_ACCESSORY));
        
        // 点击查看详情
        tvWeapon.setOnClickListener(v -> showEquipmentDetail(Equipment.SLOT_WEAPON));
        tvHelmet.setOnClickListener(v -> showEquipmentDetail(Equipment.SLOT_HELMET));
        tvArmor.setOnClickListener(v -> showEquipmentDetail(Equipment.SLOT_ARMOR));
        tvAccessory.setOnClickListener(v -> showEquipmentDetail(Equipment.SLOT_ACCESSORY));
    }
    
    private void updateUI() {
        Player player = GameData.getInstance().getPlayer();
        
        // 更新装备显示
        updateEquipmentSlot(tvWeapon, player.getWeapon(), "武器");
        updateEquipmentSlot(tvHelmet, player.getHelmet(), "头盔");
        updateEquipmentSlot(tvArmor, player.getArmor(), "护甲");
        updateEquipmentSlot(tvAccessory, player.getAccessory(), "饰品");
        
        // 更新按钮状态
        btnUnequipWeapon.setEnabled(player.getWeapon() != null);
        btnUnequipHelmet.setEnabled(player.getHelmet() != null);
        btnUnequipArmor.setEnabled(player.getArmor() != null);
        btnUnequipAccessory.setEnabled(player.getAccessory() != null);
        
        // 计算共鸣
        updateResonanceInfo(player);
    }
    
    private void updateEquipmentSlot(TextView tv, Equipment eq, String slotName) {
        if (eq != null) {
            tv.setText(String.format("%s: 【%s】%s", 
                    slotName, eq.getQualityName(), eq.getName()));
        } else {
            tv.setText(slotName + ": 无");
        }
    }
    
    private void updateResonanceInfo(Player player) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== 共鸣效果 ===\n");
        
        // 统计各元素装备数量
        int[] elementCounts = new int[5];
        String[] elements = {"金", "木", "水", "火", "土"};
        
        checkElement(player.getWeapon(), elements, elementCounts);
        checkElement(player.getHelmet(), elements, elementCounts);
        checkElement(player.getArmor(), elements, elementCounts);
        checkElement(player.getAccessory(), elements, elementCounts);
        
        // 检查套装
        String setName = checkSetBonus(player);
        if (setName != null) {
            sb.append("【").append(setName).append("】套装激活\n");
        }
        
        // 元素共鸣
        for (int i = 0; i < 5; i++) {
            if (elementCounts[i] >= 2) {
                double bonus = 0.15 * (1 + getLingGenValue(player, elements[i]) / 500.0);
                sb.append(String.format("%s元素共鸣(%d件): +%.1f%%伤害\n", 
                        elements[i], elementCounts[i], bonus * 100));
            }
        }
        
        // 灵根共鸣
        String mainLingGen = player.getMainLingGenType();
        for (int i = 0; i < 5; i++) {
            if (elements[i].equals(mainLingGen) && elementCounts[i] > 0) {
                sb.append("灵根共鸣: 与主灵根匹配，词条效果+25%\n");
                break;
            }
        }
        
        tvResonanceInfo.setText(sb.toString());
    }
    
    private void checkElement(Equipment eq, String[] elements, int[] counts) {
        if (eq == null) return;
        for (int i = 0; i < 5; i++) {
            if (eq.getElement().equals(elements[i])) {
                counts[i]++;
                break;
            }
        }
    }
    
    private int getLingGenValue(Player player, String element) {
        switch (element) {
            case "金": return player.getJinLingGen();
            case "木": return player.getMuLingGen();
            case "水": return player.getShuiLingGen();
            case "火": return player.getHuoLingGen();
            case "土": return player.getTuLingGen();
        }
        return 0;
    }
    
    private String checkSetBonus(Player player) {
        Equipment[] eqs = {player.getWeapon(), player.getHelmet(), 
                           player.getArmor(), player.getAccessory()};
        
        // 统计套装件数
        java.util.Map<String, Integer> setCounts = new java.util.HashMap<>();
        for (Equipment eq : eqs) {
            if (eq != null && eq.getSetName() != null) {
                setCounts.put(eq.getSetName(), setCounts.getOrDefault(eq.getSetName(), 0) + 1);
            }
        }
        
        // 返回最高套装
        String bestSet = null;
        int maxCount = 0;
        for (String set : setCounts.keySet()) {
            if (setCounts.get(set) > maxCount) {
                maxCount = setCounts.get(set);
                bestSet = set;
            }
        }
        
        return maxCount >= 2 ? bestSet : null;
    }
    
    private void showEquipmentDetail(int slot) {
        Player player = GameData.getInstance().getPlayer();
        Equipment eq = null;
        
        switch (slot) {
            case Equipment.SLOT_WEAPON: eq = player.getWeapon(); break;
            case Equipment.SLOT_HELMET: eq = player.getHelmet(); break;
            case Equipment.SLOT_ARMOR: eq = player.getArmor(); break;
            case Equipment.SLOT_ACCESSORY: eq = player.getAccessory(); break;
        }
        
        if (eq == null) return;
        
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(eq.getName());
        builder.setMessage(eq.getFullDescription());
        builder.setPositiveButton("确定", null);
        
        // 如果有成长空间，显示强化选项
        if (eq.getGrowthLevel() < eq.getMaxGrowthLevel()) {
            builder.setNeutralButton("强化", (d, w) -> showEnhanceDialog(eq));
        }
        
        builder.show();
    }
    
    private void showEnhanceDialog(Equipment equipment) {
        Player player = GameData.getInstance().getPlayer();
        String material = equipment.getGrowthMaterial();
        int cost = equipment.getGrowthMaterialCost();
        int have = player.getItemCount(material);
        
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("强化装备");
        builder.setMessage(String.format("需要: %s x%d\n拥有: %d\n\n确认强化？",
                material, cost, have));
        
        builder.setPositiveButton("强化", (d, w) -> {
            if (have >= cost) {
                if (player.consumeItem(material, cost)) {
                    boolean success = equipment.grow(cost);
                    if (success) {
                        Toast.makeText(this, "强化成功！", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "已达到最大成长等级", Toast.LENGTH_SHORT).show();
                    }
                    updateUI();
                }
            } else {
                Toast.makeText(this, "材料不足", Toast.LENGTH_SHORT).show();
            }
        });
        
        builder.setNegativeButton("取消", null);
        builder.show();
    }
    
    private void unequip(int slot) {
        Player player = GameData.getInstance().getPlayer();
        
        switch (slot) {
            case Equipment.SLOT_WEAPON:
                player.setWeapon(null);
                break;
            case Equipment.SLOT_HELMET:
                player.setHelmet(null);
                break;
            case Equipment.SLOT_ARMOR:
                player.setArmor(null);
                break;
            case Equipment.SLOT_ACCESSORY:
                player.setAccessory(null);
                break;
        }
        
        updateUI();
        Toast.makeText(this, "已卸下装备", Toast.LENGTH_SHORT).show();
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        updateUI();
    }
}
