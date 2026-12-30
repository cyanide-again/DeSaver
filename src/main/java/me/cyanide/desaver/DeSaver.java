package me.cyanide.desaver;

import net.kyori.adventure.text.Component;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

public final class DeSaver extends JavaPlugin {

    @Override
    public void onEnable() {
        getCommand("desaver").setExecutor(this);
    }

    @Override
    public void onDisable() {
        
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        sender.sendMessage(Component.text(sender.toString()));
        sender.sendMessage(Component.text(command.toString()));
        sender.sendMessage(Component.text(label));
        sender.sendMessage(Component.text(args.toString()));
        return true;
    }
}
