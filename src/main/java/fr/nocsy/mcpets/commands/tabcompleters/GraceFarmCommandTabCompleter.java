package fr.nocsy.mcpets.commands.tabcompleters;

import fr.nocsy.mcpets.data.Pet;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class GraceFarmCommandTabCompleter implements TabCompleter {

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();
        if (args.length == 1) {
            for (String option : List.of("start", "stop", "chest", "unchest", "status")) {
                if (option.startsWith(args[0].toLowerCase())) {
                    completions.add(option);
                }
            }
            return completions;
        }
        if (args.length == 2 && sender instanceof Player player) {
            for (Pet pet : Pet.getActivePetsForOwner(player.getUniqueId())) {
                if (pet.getId().toLowerCase().startsWith(args[1].toLowerCase())) {
                    completions.add(pet.getId());
                }
            }
        }
        return completions;
    }
}
