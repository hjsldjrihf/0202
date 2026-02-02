package com.wendaoxiantu;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.LinearInterpolator;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.wendaoxiantu.data.GameData;
import com.wendaoxiantu.data.Player;

/**
 * 渡劫界面
 */
public class TribulationActivity extends AppCompatActivity {
    
    private TextView tvTribulationInfo, tvThunderCount;
    private ProgressBar pbPlayerHp, pbTribulationProgress;
    private ImageView ivThunder;
    private Button btnUsePill, btnEndure;
    
    private Handler handler = new Handler(Looper.getMainLooper());
    private int thunderCount = 0;
    private int maxThunders;
    private boolean isTribulating = true;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tribulation);
        
        initViews();
        startTribulation();
    }
    
    private void initViews() {
        tvTribulationInfo = findViewById(R.id.tv_tribulation_info);
        tvThunderCount = findViewById(R.id.tv_thunder_count);
        pbPlayerHp = findViewById(R.id.pb_player_hp);
        pbTribulationProgress = findViewById(R.id.pb_tribulation_progress);
        ivThunder = findViewById(R.id.iv_thunder);
        btnUsePill = findViewById(R.id.btn_use_pill);
        btnEndure = findViewById(R.id.btn_endure);
        
        btnUsePill.setOnClickListener(v -> usePill());
        btnEndure.setOnClickListener(v -> endureThunder());
        
        // 初始化玩家血量
        Player player = GameData.getInstance().getPlayer();
        pbPlayerHp.setMax(player.getMaxHp());
        pbPlayerHp.setProgress(player.getHp());
        
        // 渡劫丹按钮状态
        btnUsePill.setEnabled(player.getItemCount("渡劫丹") > 0);
        if (player.getItemCount("渡劫丹") == 0) {
            btnUsePill.setAlpha(0.5f);
        }
    }
    
    private void startTribulation() {
        Player player = GameData.getInstance().getPlayer();
        
        // 根据境界确定雷劫数量
        maxThunders = 3 + player.getRealm() * 3;
        
        tvTribulationInfo.setText(String.format("%s天劫\n成功率: %.1f%%", 
                player.getRealmName(), player.getTribulationSuccessRate() * 100));
        
        pbTribulationProgress.setMax(maxThunders);
        pbTribulationProgress.setProgress(0);
        
        // 开始雷劫动画
        handler.postDelayed(this::nextThunder, 1000);
    }
    
    private void nextThunder() {
        if (!isTribulating) return;
        
        thunderCount++;
        tvThunderCount.setText(String.format("第 %d/%d 道雷劫", thunderCount, maxThunders));
        
        // 播放雷电动画
        playThunderAnimation();
        
        // 计算伤害
        Player player = GameData.getInstance().getPlayer();
        
        // 基础伤害
        int baseDamage = 50 + player.getRealm() * 30;
        
        // 混沌天道增加伤害
        double chaosBonus = 1 + (player.getHunDunTianDao() / 100.0) * 0.5;
        
        // 杀戮值增加伤害
        double killBonus = 1 + player.getKillCount() / 100.0;
        
        // 防御减免
        int damage = (int)(baseDamage * chaosBonus * killBonus - player.getDefense());
        damage = Math.max(5, damage);
        
        // 承受伤害
        player.setHp(player.getHp() - damage);
        pbPlayerHp.setProgress(player.getHp());
        
        tvTribulationInfo.append(String.format("\n承受 %d 点雷劫伤害", damage));
        
        // 检查是否死亡
        if (player.getHp() <= 0) {
            failTribulation();
            return;
        }
        
        pbTribulationProgress.setProgress(thunderCount);
        
        // 检查是否完成
        if (thunderCount >= maxThunders) {
            succeedTribulation();
            return;
        }
        
        // 下一道雷劫
        handler.postDelayed(this::nextThunder, 2000);
    }
    
    private void playThunderAnimation() {
        // 闪电动画
        ivThunder.setVisibility(View.VISIBLE);
        ivThunder.setAlpha(1f);
        
        ObjectAnimator fadeOut = ObjectAnimator.ofFloat(ivThunder, "alpha", 1f, 0f);
        fadeOut.setDuration(500);
        fadeOut.start();
        
        // 屏幕闪烁效果
        View rootView = getWindow().getDecorView();
        ObjectAnimator flash = ObjectAnimator.ofFloat(rootView, "alpha", 1f, 0.3f, 1f);
        flash.setDuration(300);
        flash.start();
    }
    
    private void usePill() {
        Player player = GameData.getInstance().getPlayer();
        
        if (player.consumeItem("渡劫丹", 1)) {
            // 恢复气血
            int heal = player.getMaxHp() / 3;
            player.setHp(Math.min(player.getMaxHp(), player.getHp() + heal));
            pbPlayerHp.setProgress(player.getHp());
            
            tvTribulationInfo.append("\n使用渡劫丹，恢复 " + heal + " 点气血");
            
            // 更新按钮状态
            btnUsePill.setEnabled(player.getItemCount("渡劫丹") > 0);
            if (player.getItemCount("渡劫丹") == 0) {
                btnUsePill.setAlpha(0.5f);
            }
        }
    }
    
    private void endureThunder() {
        // 硬抗雷劫，获得额外浩然天道
        Player player = GameData.getInstance().getPlayer();
        player.addHaoRanTianDao(2);
        tvTribulationInfo.append("\n以肉身硬抗，浩然天道+2");
    }
    
    private void succeedTribulation() {
        isTribulating = false;
        
        Player player = GameData.getInstance().getPlayer();
        boolean success = player.attemptTribulation();
        
        GameData.getInstance().saveGame();
        
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        if (success) {
            builder.setTitle("渡劫成功！");
            builder.setMessage(String.format("恭喜你突破至%s！\n\n" +
                    "气血: %d/%d\n" +
                    "真元: %d/%d\n" +
                    "攻击: %d\n" +
                    "防御: %d\n" +
                    "神识: %d",
                    player.getRealmDisplay(),
                    player.getHp(), player.getMaxHp(),
                    player.getMp(), player.getMaxMp(),
                    player.getAttack(),
                    player.getDefense(),
                    player.getShenShi()));
        } else {
            builder.setTitle("渡劫失败");
            builder.setMessage("天劫威力超出预期，突破失败...\n" +
                    "气血大损，需要修养恢复");
        }
        
        builder.setPositiveButton("确定", (d, w) -> {
            Intent intent = new Intent(this, GameActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();
        });
        builder.setCancelable(false);
        builder.show();
    }
    
    private void failTribulation() {
        isTribulating = false;
        
        Player player = GameData.getInstance().getPlayer();
        player.setHp(1);
        player.addHunDunTianDao(10);
        
        GameData.getInstance().saveGame();
        
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("渡劫失败");
        builder.setMessage("在天劫中陨落，侥幸保住一命...\n" +
                "混沌天道+10");
        builder.setPositiveButton("确定", (d, w) -> {
            Intent intent = new Intent(this, GameActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();
        });
        builder.setCancelable(false);
        builder.show();
    }
    
    @Override
    public void onBackPressed() {
        // 渡劫中不能退出
        if (!isTribulating) {
            super.onBackPressed();
        }
    }
}
