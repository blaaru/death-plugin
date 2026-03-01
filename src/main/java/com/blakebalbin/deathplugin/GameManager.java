package com.blakebalbin.deathplugin;

import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitTask;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;

/**
 * game manager class
 * 
 * ts holds game logic for both solo and duo games
 * isSafe method holds the logic for checking if rtp location is safe for
 * players
 * rtp method holds logic for random teleports
 */

public class GameManager implements Listener {

    private final JavaPlugin plugin;
    private BukkitTask countdownTask;
    private boolean gameOver = false;
    private String currentDeathMessage;
    private final String[] deathMessages = {
        "<player> was pricked to death",
        "<player> walked into a cactus while trying to escape <mob>",
        "<player> drowned",
        "<player> was blown up by <mob>",
        "<player> went off with a bang",
        "<player> was killed by magic",
        "<player> was slain by <mob>",
        "<player> fell out of the world",
        "<player> was squished too much",
        "<player> was stung to death",
        "<player> froze to death"
    };

    // Constructor
    public GameManager(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public String getRandomDeathMessage() {
        int index = ThreadLocalRandom.current().nextInt(deathMessages.length);
        return deathMessages[index];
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

    public void showDeathMessageTitle(Player player) {
        // grab death message
        currentDeathMessage = getRandomDeathMessage();
        
        Component mainTitle = Component.text("Your death message is...")
            .color(NamedTextColor.GREEN)
            .decorate(TextDecoration.BOLD);

        Component subTitle = Component.text(currentDeathMessage)
            .color(NamedTextColor.DARK_GREEN)
            .decorate(TextDecoration.BOLD);

        player.showTitle(
            net.kyori.adventure.title.Title.title(mainTitle,
                 subTitle,
                net.kyori.adventure.title.Title.Times.times(
                    java.time.Duration.ofMillis(500), // fade in
                    java.time.Duration.ofSeconds(2), // stay on
                    java.time.Duration.ofMillis(500) // fade out
                )
            )
        );
    }


    // game needs to teleport players, tick freeze, then start countdown, tick
    // unfreeze once game starts.
    public void newGame(Player player) {
        // set new game with game over as false
        gameOver = false;

        // Make sure players gamemode is survival
        player.setGameMode(GameMode.SURVIVAL);

        // teleport player to random location
        rtp(player);

        // start countdown
        startCountdown(5);

        // freeze player
        player.addPotionEffect(
            new PotionEffect(PotionEffectType.SLOWNESS, 100, 10),
                true
            );

        // give them blindness effect for 5 seconds
        player.addPotionEffect(
            new PotionEffect(PotionEffectType.BLINDNESS, 100, 1),
                true
            );

        // give them jump boost 128 amp
        player.addPotionEffect(
            new PotionEffect(PotionEffectType.JUMP_BOOST, 100, 128),
                true
            );

        // show death message on screen
        showDeathMessageTitle(player);
        
    }

    // onPlayerDeath checks for player death
    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent e) {
        currentDeathMessage = getRandomDeathMessage();

        if (gameOver) {
            return;
        }

        Player playerDied = e.getEntity();

        gameOver = true;

        endGame(playerDied);
        Bukkit.broadcastMessage(playerDied.getName() + " has won the game!");
    }

    public void endGame(Player player) {
        Location spawnLocation = player.getWorld().getSpawnLocation();
        player.setGameMode(GameMode.SPECTATOR);
        player.teleport(spawnLocation);

        Bukkit.broadcastMessage("To play again, hit '/run'");
    }

}
