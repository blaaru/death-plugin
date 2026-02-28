package com.blakebalbin.deathplugin;

import java.util.Random;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitTask;

/**
 * game manager class
 * 
 * ts holds game logic for both solo and duo games
 * isSafe method holds the logic for checking if rtp location is safe for
 * players
 * rtp method holds logic for random teleports
 */

public class GameManager {

    private final JavaPlugin plugin;
    private BukkitTask countdownTask;

    // Constructor
    public GameManager(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public boolean isSafe(Location location) {
        // the block below them should be solid, and no bad boy blocks
        // the block at their head and their feet should be air.

        // first grab location
        Block groundBlock = location.clone().add(0, -1, 0).getBlock();
        Block headBlock = location.clone().add(0, 2, 0).getBlock();
        Block feetBlock = location.getBlock();

        // now that you have location, check block for type
        Material groundMaterial = groundBlock.getType();
        Material headMaterial = headBlock.getType();
        Material feetMaterial = feetBlock.getType();

        // now that you have material, check ground for bad blocks
        // bad blocks would be, lava, water, magma, cactus,
        if ((groundMaterial == Material.LAVA) || (groundMaterial == Material.WATER)
                || (groundMaterial == Material.MAGMA_BLOCK) || (groundMaterial == Material.CACTUS)) {
            return false;
        }

        // check if the head and feet block is air
        if (!((headMaterial == Material.AIR)) || (!(feetMaterial == Material.AIR))) {
            return false;
        }

        if ((feetBlock.isCollidable()) || (headBlock.isCollidable())) {
            return false;
        }

        if (groundBlock.isSolid()) {
            return true;
        }

        return false;
    }

    public void rtp(Player player) {
        Random random = new Random();
        int maxRadius = 1000;

        int x = random.nextInt(maxRadius * 2) - maxRadius;
        int z = random.nextInt(maxRadius * 2) - maxRadius;

        World world = player.getWorld();
        Block highestBlock = world.getHighestBlockAt(x, z);
        int y = highestBlock.getY();
        Location randomLocation = new Location(world, x + 0.5, y + 1, z + 0.5);

        // if !isSafe, grab new location, else, teleport.
        if (isSafe(randomLocation)) {
            player.teleport(randomLocation);
            player.sendMessage("Players teleported successfully.");
        } else {
            rtp(player); // this is recursion?
        }
    }

    public void startCountdown(int seconds) {
        if (countdownTask != null)
            countdownTask.cancel(); // fuck if i know whats happening here

        Bukkit.broadcastMessage("Game starting in:");

        final int[] t = { seconds };
        countdownTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            if (t[0] <= 0) {
                Bukkit.broadcastMessage("Go!");
                countdownTask.cancel();
                countdownTask = null;
                return;
            }
            Bukkit.broadcastMessage("" + t[0]);
            t[0]--;
        }, 0L, 20L); // 20 ticks = 1 sec
    }

    

    // game needs to teleport players, tick freeze, then start countdown, tick
    // unfreeze once game starts.
    public void soloGame(Player player) {
        // teleport player to random location
        rtp(player);
        // start countdown
        startCountdown(5);
        // freeze player
        player.addPotionEffect(
            new PotionEffect(PotionEffectType.SLOWNESS, 115, 10),
                true
            );
        // give them blindness effect for 5 seconds
        player.addPotionEffect(
            new PotionEffect(PotionEffectType.BLINDNESS, 115, 1),
                true
            );
        // give them jump boost 128 amp
        player.addPotionEffect(
            new PotionEffect(PotionEffectType.JUMP_BOOST, 110, 128),
                true
            );
    }
}
