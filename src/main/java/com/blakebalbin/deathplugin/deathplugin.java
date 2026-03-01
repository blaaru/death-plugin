package com.blakebalbin.deathplugin;

import org.bukkit.plugin.java.JavaPlugin;
import io.papermc.lib.PaperLib;

/**
 * DeathPlugin main class
 * ts holds the main onEnable class which helps run stuff lol
 * idk what to put here lmfao
 */

public class DeathPlugin extends JavaPlugin {

  private GameManager gm;

  @Override
  public void onEnable() {
    gm = new GameManager(this);
    getServer().getPluginManager().registerEvents(gm, this);
    getCommand("run").setExecutor(new RunCommand(gm));
    PaperLib.suggestPaper(this);
    saveDefaultConfig();
  }

}
