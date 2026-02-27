package com.blakebalbin.deathplugin;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.Material;
import org.bukkit.World;
import java.util.Random;
import org.bukkit.Location;

// Game Logic

public class GameManager {

    // Constructor
    public GameManager() {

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
        if ((groundMaterial == Material.LAVA) || (groundMaterial == Material.WATER) || (groundMaterial == Material.MAGMA_BLOCK) || (groundMaterial == Material.CACTUS)) {
            return false;
        }

        // check if the head and feet block is air  
        if ((headMaterial == Material.AIR) && (feetMaterial == Material.AIR)) {
            return false;
        }

        if((!feetBlock.isCollidable()) && (!headBlock.isCollidable())) {
            return false;
        }
        
        if(groundBlock.isSolid()) {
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
        if(isSafe(randomLocation)) {
            player.teleport(randomLocation);
            player.sendMessage("Players teleported successfully.");
        } else {
            rtp(player);
        }
    }

    // game needs to teleport players, tick freeze, then start countdown, tick unfreeze once game starts.
    public void soloGame() {
        // teleport player to random location
        
        // freeze player
        // start countdown
        // unfreeze player
    }
}
