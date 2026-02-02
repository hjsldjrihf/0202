package com.wendaoxiantu.data;

import android.content.Context;
import android.content.SharedPreferences;
import com.google.gson.Gson;

/**
 * 游戏数据管理 - 存档/读档
 */
public class GameData {
    private static final String PREFS_NAME = "WenDaoXianTu_Save";
    private static final String KEY_PLAYER = "player_data";
    private static final String KEY_GAME_TIME = "game_time";
    
    private static GameData instance;
    private SharedPreferences prefs;
    private Gson gson;
    
    private Player player;
    private long gameTime = 0;
    
    private GameData(Context context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
        loadGame();
    }
    
    public static GameData getInstance(Context context) {
        if (instance == null) {
            instance = new GameData(context);
        }
        return instance;
    }
    
    public static GameData getInstance() {
        return instance;
    }
    
    /**
     * 创建新游戏
     */
    public void newGame(String playerName) {
        player = new Player();
        player.setName(playerName);
        gameTime = 0;
        saveGame();
    }
    
    /**
     * 加载游戏
     */
    public void loadGame() {
        String playerJson = prefs.getString(KEY_PLAYER, null);
        if (playerJson != null) {
            player = gson.fromJson(playerJson, Player.class);
        } else {
            player = new Player();
        }
        gameTime = prefs.getLong(KEY_GAME_TIME, 0);
    }
    
    /**
     * 保存游戏
     */
    public void saveGame() {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(KEY_PLAYER, gson.toJson(player));
        editor.putLong(KEY_GAME_TIME, gameTime);
        editor.apply();
    }
    
    /**
     * 获取玩家数据
     */
    public Player getPlayer() {
        return player;
    }
    
    /**
     * 更新游戏时间
     */
    public void addGameTime(long minutes) {
        gameTime += minutes;
    }
    
    public long getGameTime() {
        return gameTime;
    }
    
    /**
     * 检查是否有存档
     */
    public boolean hasSave() {
        return prefs.contains(KEY_PLAYER);
    }
    
    /**
     * 删除存档
     */
    public void deleteSave() {
        SharedPreferences.Editor editor = prefs.edit();
        editor.clear();
        editor.apply();
        player = new Player();
        gameTime = 0;
    }
}
