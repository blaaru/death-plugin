package com.blakebalbin.deathplugin;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class RunCommand implements org.bukkit.command.CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, org.bukkit.command.Command command, String label, String[] args) {
        
        if(!(sender instanceof Player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }

        if ((args.length == 0) || (args.length == 1)) {
            // run solo game
        } else if (args.length == 2) {
            // run 2 player game
        } else {
            sender.sendMessage("Invalid arguments. /run OR /run <player1> <player2>");
        }

        return true;
    }
    
}
