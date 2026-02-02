package com.wendaoxiantu;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.wendaoxiantu.data.GameData;
import com.wendaoxiantu.data.Player;

/**
 * 游戏主界面 - 角色状态与主要操作
 */
public class GameActivity extends AppCompatActivity {
    
    private TextView tvName, tvRealm, tvLevel;
    private TextView tvHp, tvMp, tvAttack, tvDefense;
    private TextView tvShenShi, tvWuXing, tvQiYun;
    private TextView tvLingGen, tvTianDao, tvHuoDu;
    private ProgressBar pbHp, pbMp, pbExp;
    
    private Button btnCultivate, btnCave, btnSecretRealm;
    private Button btnEquipment, btnSkill, btnTribulation;
    
    private Handler handler = new Handler(Looper.getMainLooper());
    private Runnable cultivationRunnable;
    private boolean isCultivating = false;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);
        
        initViews();
        updateUI();
    }
    
    private void initViews() {
        // 基本信息
        tvName = findViewById(R.id.tv_name);
        tvRealm = findViewById(R.id.tv_realm);
        tvLevel = findViewById(R.id.tv_level);
        
        // 属性
        tvHp = findViewById(R.id.tv_hp);
        tvMp = findViewById(R.id.tv_mp);
        tvAttack = findViewById(R.id.tv_attack);
        tvDefense = findViewById(R.id.tv_defense);
        tvShenShi = findViewById(R.id.tv_shenshi);
        tvWuXing = findViewById(R.id.tv_wuxing);
        tvQiYun = findViewById(R.id.tv_qiyun);
        
        // 灵根与天道
        tvLingGen = findViewById(R.id.tv_linggen);
        tvTianDao = findViewById(R.id.tv_tiandao);
        tvHuoDu = findViewById(R.id.tv_huodu);
        
        // 进度条
        pbHp = findViewById(R.id.pb_hp);
        pbMp = findViewById(R.id.pb_mp);
        pbExp = findViewById(R.id.pb_exp);
        
        // 按钮
        btnCultivate = findViewById(R.id.btn_cultivate);
        btnCave = findViewById(R.id.btn_cave);
        btnSecretRealm = findViewById(R.id.btn_secret_realm);
        btnEquipment = findViewById(R.id.btn_equipment);
        btnSkill = findViewById(R.id.btn_skill);
        btnTribulation = findViewById(R.id.btn_tribulation);
        
        btnCultivate.setOnClickListener(v -> toggleCultivation());
        btnCave.setOnClickListener(v -> openCave());
        btnSecretRealm.setOnClickListener(v -> openSecretRealm());
        btnEquipment.setOnClickListener(v -> openEquipment());
        btnSkill.setOnClickListener(v -> openSkill());
        btnTribulation.setOnClickListener(v -> attemptTribulation());
    }
    
    private void updateUI() {
        Player player = GameData.getInstance().getPlayer();
        
        // 基本信息
        tvName.setText(player.getName());
        tvRealm.setText(player.getRealmDisplay());
        tvLevel.setText("等级: " + player.getLevel());
        
        // 属性
        tvHp.setText(String.format("气血: %d/%d", player.getHp(), player.getMaxHp()));
        tvMp.setText(String.format("真元: %d/%d", player.getMp(), player.getMaxMp()));
        tvAttack.setText("攻击: " + player.getAttack());
        tvDefense.setText("防御: " + player.getDefense());
        tvShenShi.setText("神识: " + player.getShenShi());
        tvWuXing.setText("悟性: " + player.getWuXing());
        tvQiYun.setText("气运: " + player.getQiYun());
        
        // 进度条
        pbHp.setMax(player.getMaxHp());
        pbHp.setProgress(player.getHp());
        pbMp.setMax(player.getMaxMp());
        pbMp.setProgress(player.getMp());
        pbExp.setMax(player.getMaxExp());
        pbExp.setProgress(player.getExp());
        
        // 灵根
        tvLingGen.setText(String.format("灵根: 金%d 木%d 水%d 火%d 土%d",
                player.getJinLingGen(), player.getMuLingGen(),
                player.getShuiLingGen(), player.getHuoLingGen(),
                player.getTuLingGen()));
        
        // 天道
        tvTianDao.setText(String.format("天道: 浩然%d 混沌%d",
                player.getHaoRanTianDao(), player.getHunDunTianDao()));
        
        // 火毒
        tvHuoDu.setText(String.format("火毒: %.1f%%", player.getHuoDuAccumulation()));
        
        // 渡劫按钮状态
        btnTribulation.setEnabled(player.getExp() >= player.getMaxExp());
        if (player.getExp() < player.getMaxExp()) {
            btnTribulation.setAlpha(0.5f);
        } else {
            btnTribulation.setAlpha(1.0f);
        }
    }
    
    /**
     * 切换修炼状态
     */
    private void toggleCultivation() {
        if (isCultivating) {
            stopCultivation();
        } else {
            startCultivation();
        }
    }
    
    private void startCultivation() {
        isCultivating = true;
        btnCultivate.setText("停止修炼");
        btnCultivate.setBackgroundColor(0xFFE74C3C); // 红色
        
        Player player = GameData.getInstance().getPlayer();
        int speed = player.getCultivationSpeed();
        
        cultivationRunnable = new Runnable() {
            @Override
            public void run() {
                if (!isCultivating) return;
                
                // 获得修为
                player.gainExp(1);
                
                // 应用火毒效果
                player.applyHuoDuEffect();
                
                // 恢复真元
                player.setMp(player.getMp() + 1);
                
                // 更新UI
                updateUI();
                
                // 继续修炼
                handler.postDelayed(this, 10000 / speed);
            }
        };
        
        handler.post(cultivationRunnable);
        Toast.makeText(this, "开始修炼...", Toast.LENGTH_SHORT).show();
    }
    
    private void stopCultivation() {
        isCultivating = false;
        btnCultivate.setText("开始修炼");
        btnCultivate.setBackgroundColor(0xFF27AE60); // 绿色
        handler.removeCallbacks(cultivationRunnable);
        
        // 保存游戏
        GameData.getInstance().saveGame();
        Toast.makeText(this, "修炼结束，已保存", Toast.LENGTH_SHORT).show();
    }
    
    private void openCave() {
        Intent intent = new Intent(this, CaveActivity.class);
        startActivity(intent);
    }
    
    private void openSecretRealm() {
        Intent intent = new Intent(this, SecretRealmActivity.class);
        startActivity(intent);
    }
    
    private void openEquipment() {
        Intent intent = new Intent(this, EquipmentActivity.class);
        startActivity(intent);
    }
    
    private void openSkill() {
        Intent intent = new Intent(this, SkillActivity.class);
        startActivity(intent);
    }
    
    private void attemptTribulation() {
        Player player = GameData.getInstance().getPlayer();
        
        if (player.getExp() < player.getMaxExp()) {
            Toast.makeText(this, "修为不足，无法渡劫", Toast.LENGTH_SHORT).show();
            return;
        }
        
        double successRate = player.getTribulationSuccessRate();
        
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("渡劫确认");
        builder.setMessage(String.format("当前境界: %s\n" +
                "渡劫成功率: %.1f%%\n\n" +
                "是否开始渡劫？",
                player.getRealmDisplay(), successRate * 100));
        
        builder.setPositiveButton("渡劫", (dialog, which) -> {
            Intent intent = new Intent(this, TribulationActivity.class);
            startActivity(intent);
        });
        
        builder.setNegativeButton("取消", null);
        builder.show();
    }
    
    @Override
    protected void onPause() {
        super.onPause();
        if (isCultivating) {
            stopCultivation();
        }
        GameData.getInstance().saveGame();
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        updateUI();
    }
}
