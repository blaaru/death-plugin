package com.blakebalbin.deathplugin;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/**
 * runcommand class
 * run command holds logic for running the main /run command
 * also parses parameters type shit
 */

public class RunCommand implements org.bukkit.command.CommandExecutor {

    private final GameManager gm;
    

    public RunCommand(GameManager gm) {
        this.gm = gm;
    }

    @Override
    public boolean onCommand(CommandSender sender, org.bukkit.command.Command command, String label, String[] args) {

        Player player = (Player) sender;
        if (!(sender instanceof Player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }
        
        if ((args.length == 0) || (args.length == 1)) {
            // run solo game
            gm.soloGame(player);
        } else if (args.length == 2) {
            // run 2 player game
        } else {
            sender.sendMessage("Invalid arguments. /run OR /run <player1> <player2>");
        }

        return true;
    }


}
