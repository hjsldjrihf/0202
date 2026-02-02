package com.wendaoxiantu;

import android.app.Application;
import com.wendaoxiantu.data.GameData;

/**
 * 游戏应用类
 */
public class GameApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        // 初始化游戏数据
        GameData.getInstance(this);
    }
}
