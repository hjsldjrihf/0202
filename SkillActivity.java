package com.wendaoxiantu;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.wendaoxiantu.data.GameData;
import com.wendaoxiantu.data.Player;
import com.wendaoxiantu.data.Skill;

import java.util.ArrayList;
import java.util.List;

/**
 * 功法界面
 */
public class SkillActivity extends AppCompatActivity {
    
    private ListView lvSkills;
    private TextView tvSkillDetail, tvActiveSkill;
    private Button btnLearn, btnUpgrade, btnComprehend, btnActivate;
    
    private List<Skill> skillList = new ArrayList<>();
    private Skill selectedSkill;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_skill);
        
        initViews();
        loadSkills();
    }
    
    private void initViews() {
        lvSkills = findViewById(R.id.lv_skills);
        tvSkillDetail = findViewById(R.id.tv_skill_detail);
        tvActiveSkill = findViewById(R.id.tv_active_skill);
        
        btnLearn = findViewById(R.id.btn_learn);
        btnUpgrade = findViewById(R.id.btn_upgrade);
        btnComprehend = findViewById(R.id.btn_comprehend);
        btnActivate = findViewById(R.id.btn_activate);
        
        // 技能列表点击
        lvSkills.setOnItemClickListener((parent, view, position, id) -> {
            selectedSkill = skillList.get(position);
            showSkillDetail(selectedSkill);
        });
        
        btnLearn.setOnClickListener(v -> showLearnDialog());
        btnUpgrade.setOnClickListener(v -> upgradeSkill());
        btnComprehend.setOnClickListener(v -> comprehendTrueMeaning());
        btnActivate.setOnClickListener(v -> activateSkill());
    }
    
    private void loadSkills() {
        Player player = GameData.getInstance().getPlayer();
        skillList = player.getSkills();
        
        List<String> skillNames = new ArrayList<>();
        for (Skill skill : skillList) {
            String active = (skill == player.getActiveSkill()) ? " [当前]" : "";
            skillNames.add(skill.getName() + " Lv." + skill.getLevel() + active);
        }
        
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, 
                android.R.layout.simple_list_item_1, skillNames);
        lvSkills.setAdapter(adapter);
        
        // 显示当前激活技能
        tvActiveSkill.setText("当前招式: " + player.getActiveSkill().getName());
    }
    
    private void showSkillDetail(Skill skill) {
        tvSkillDetail.setText(skill.getFullDescription());
        
        // 更新按钮状态
        Player player = GameData.getInstance().getPlayer();
        
        btnUpgrade.setEnabled(skill.getLevel() < skill.getMaxLevel());
        btnComprehend.setEnabled(skill.getTrueMeaningLevel() < Skill.TRUE_PERFECT &&
                player.checkShenShiThreshold(skill.getCurrentThreshold()));
        btnActivate.setEnabled(skill.getType() == Skill.TYPE_SPELL &&
                skill != player.getActiveSkill());
        
        // 显示真意领悟概率
        if (skill.getTrueMeaningLevel() < Skill.TRUE_PERFECT) {
            double chance = player.getTrueMeaningChance(skill.getCurrentThreshold(), 0.3);
            tvSkillDetail.append(String.format("\n\n真意领悟概率: %.1f%%", chance * 100));
        }
    }
    
    private void showLearnDialog() {
        Player player = GameData.getInstance().getPlayer();
        
        // 可学习的功法列表
        String[] availableSkills = {
            "离火诀 (火系心法)",
            "玄冰功 (水系心法)",
            "万剑归宗 (金系招式)",
            "血魔大法 (魔道禁术)",
            "浩然正气 (正道心法)",
            "凌波微步 (水系身法)"
        };
        
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("学习功法");
        builder.setItems(availableSkills, (dialog, which) -> {
            Skill newSkill = null;
            switch (which) {
                case 0: newSkill = Skill.createLiHuoJue(); break;
                case 1: newSkill = Skill.createXuanBingGong(); break;
                case 2: newSkill = Skill.createWanJianGuiZong(); break;
                case 3: newSkill = Skill.createXueMoDaFa(); break;
                case 4: newSkill = Skill.createHaoRanZhengQi(); break;
                case 5: newSkill = Skill.createLingBoWeiBu(); break;
            }
            
            if (newSkill != null) {
                // 检查冲突
                boolean hasConflict = false;
                for (Skill skill : player.getSkills()) {
                    if (newSkill.conflictsWith(skill)) {
                        hasConflict = true;
                        break;
                    }
                }
                
                if (hasConflict) {
                    // 检查是否触发反噬
                    if (player.checkFanShi()) {
                        player.setHp((int)(player.getHp() * 0.95));
                        player.setMp((int)(player.getMp() * 0.97));
                        Toast.makeText(this, "灵力反噬！气血和真元受损", Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(this, "警告：此功法与已有功法相克，修炼效率降低", Toast.LENGTH_LONG).show();
                    }
                }
                
                // 检查天道
                if (newSkill.isDemonic()) {
                    player.addHunDunTianDao(5);
                    Toast.makeText(this, "学习魔道功法，混沌天道+5", Toast.LENGTH_SHORT).show();
                } else if (newSkill.isRighteous()) {
                    player.addHaoRanTianDao(3);
                }
                
                player.getSkills().add(newSkill);
                Toast.makeText(this, "学习成功: " + newSkill.getName(), Toast.LENGTH_SHORT).show();
                loadSkills();
            }
        });
        
        builder.show();
    }
    
    private void upgradeSkill() {
        if (selectedSkill == null) return;
        
        Player player = GameData.getInstance().getPlayer();
        int cost = selectedSkill.getUpgradeCost();
        
        // 检查修为是否足够
        if (player.getExp() < cost) {
            Toast.makeText(this, "修为不足 (需要" + cost + ")", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // 消耗修为
        player.gainExp(-cost);
        
        // 升级
        boolean success = selectedSkill.upgrade(player);
        if (success) {
            Toast.makeText(this, "升级成功！" + selectedSkill.getName() + " Lv." + selectedSkill.getLevel(), 
                    Toast.LENGTH_SHORT).show();
            loadSkills();
            showSkillDetail(selectedSkill);
        }
    }
    
    private void comprehendTrueMeaning() {
        if (selectedSkill == null) return;
        
        Player player = GameData.getInstance().getPlayer();
        
        boolean success = selectedSkill.tryComprehendTrueMeaning(player);
        if (success) {
            String[] levels = {"", "初悟", "小成", "大成", "圆满"};
            Toast.makeText(this, "领悟成功！" + selectedSkill.getName() + "达到" + 
                    levels[selectedSkill.getTrueMeaningLevel()] + "境界", Toast.LENGTH_LONG).show();
            showSkillDetail(selectedSkill);
        } else {
            Toast.makeText(this, "领悟失败，神识和悟性还需提升", Toast.LENGTH_SHORT).show();
        }
    }
    
    private void activateSkill() {
        if (selectedSkill == null) return;
        
        Player player = GameData.getInstance().getPlayer();
        player.setActiveSkill(selectedSkill);
        
        Toast.makeText(this, "已激活: " + selectedSkill.getName(), Toast.LENGTH_SHORT).show();
        loadSkills();
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        loadSkills();
    }
}
