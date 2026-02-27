package com.blakebalbin.deathplugin;

import io.papermc.lib.PaperLib;
import org.bukkit.plugin.java.JavaPlugin;

public class deathplugin extends JavaPlugin {

  @Override
  public void onEnable() {
    PaperLib.suggestPaper(this);
  
    new GameManager(this);
    saveDefaultConfig();
  }

  
}
