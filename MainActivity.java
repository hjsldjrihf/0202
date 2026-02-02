package com.wendaoxiantu;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.wendaoxiantu.data.GameData;
import com.wendaoxiantu.data.Player;

/**
 * 主界面 - 开始游戏/继续游戏
 */
public class MainActivity extends AppCompatActivity {
    
    private Button btnContinue;
    private Button btnNewGame;
    private Button btnSettings;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        initViews();
        checkSaveData();
    }
    
    private void initViews() {
        btnContinue = findViewById(R.id.btn_continue);
        btnNewGame = findViewById(R.id.btn_new_game);
        btnSettings = findViewById(R.id.btn_settings);
        
        btnContinue.setOnClickListener(v -> continueGame());
        btnNewGame.setOnClickListener(v -> showNewGameDialog());
        btnSettings.setOnClickListener(v -> showSettings());
    }
    
    private void checkSaveData() {
        GameData gameData = GameData.getInstance(this);
        btnContinue.setEnabled(gameData.hasSave());
        if (!gameData.hasSave()) {
            btnContinue.setAlpha(0.5f);
        }
    }
    
    private void continueGame() {
        Intent intent = new Intent(this, GameActivity.class);
        startActivity(intent);
    }
    
    private void showNewGameDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("新建游戏");
        
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 30, 50, 30);
        
        TextView tv = new TextView(this);
        tv.setText("请输入道号：");
        layout.addView(tv);
        
        EditText editName = new EditText(this);
        editName.setHint("修仙者");
        layout.addView(editName);
        
        builder.setView(layout);
        
        builder.setPositiveButton("开始修仙", (dialog, which) -> {
            String name = editName.getText().toString().trim();
            if (name.isEmpty()) {
                name = "修仙者";
            }
            startNewGame(name);
        });
        
        builder.setNegativeButton("取消", null);
        
        // 如果有存档，提示覆盖
        if (GameData.getInstance(this).hasSave()) {
            builder.setMessage("警告：这将覆盖现有存档！");
        }
        
        builder.show();
    }
    
    private void startNewGame(String name) {
        GameData gameData = GameData.getInstance(this);
        gameData.deleteSave();
        gameData.newGame(name);
        
        Intent intent = new Intent(this, GameActivity.class);
        startActivity(intent);
    }
    
    private void showSettings() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("设置");
        
        String[] options = {"关于游戏", "删除存档"};
        builder.setItems(options, (dialog, which) -> {
            switch (which) {
                case 0:
                    showAbout();
                    break;
                case 1:
                    showDeleteConfirm();
                    break;
            }
        });
        
        builder.show();
    }
    
    private void showAbout() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("问道仙途 v1.0");
        builder.setMessage("凡人修仙，逆天改命\n\n" +
                "一款融合'灵气复苏'与'克系天道'的暗黑风格修仙游戏\n\n" +
                "核心系统：\n" +
                "• 人物属性与灵根系统\n" +
                "• 动态装备系统（词条共鸣与成长）\n" +
                "• 非线性功法系统（真意领悟）\n" +
                "• 洞府生存建造系统\n" +
                "• 秘境探索与天道系统\n\n" +
                "设计理念：系统即齿轮，数值即纽带");
        builder.setPositiveButton("确定", null);
        builder.show();
    }
    
    private void showDeleteConfirm() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("确认删除");
        builder.setMessage("确定要删除所有存档数据吗？此操作不可恢复！");
        builder.setPositiveButton("删除", (dialog, which) -> {
            GameData.getInstance(this).deleteSave();
            checkSaveData();
            Toast.makeText(this, "存档已删除", Toast.LENGTH_SHORT).show();
        });
        builder.setNegativeButton("取消", null);
        builder.show();
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        checkSaveData();
    }
}
