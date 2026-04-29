package fr.nocsy.mcpets.commands.tabcompleters;

import fr.nocsy.mcpets.data.Pet;
import fr.nocsy.mcpets.farming.PetTalent;
import org.bukkit.Bukkit;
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
            for (String option : List.of("start", "stop", "chest", "unchest", "status", "admin")) {
                if (option.startsWith(args[0].toLowerCase())) {
                    completions.add(option);
                }
            }
            return completions;
        }

        if (args[0].equalsIgnoreCase("admin")) {
            if (args.length == 2) {
                addMatching(completions, "talent", args[1]);
            } else if (args.length == 3 && args[1].equalsIgnoreCase("talent")) {
                addMatching(completions, "set", args[2]);
            } else if (args.length == 4 && args[2].equalsIgnoreCase("set")) {
                Bukkit.getOnlinePlayers().forEach(player -> addMatching(completions, player.getName(), args[3]));
            } else if (args.length == 5 && args[2].equalsIgnoreCase("set")) {
                Pet.getObjectPets().forEach(pet -> addMatching(completions, pet.getId(), args[4]));
            } else if (args.length == 6 && args[2].equalsIgnoreCase("set")) {
                for (PetTalent talent : PetTalent.values()) {
                    addMatching(completions, talent.key(), args[5]);
                }
            } else if (args.length == 7 && args[2].equalsIgnoreCase("set")) {
                addMatching(completions, "true", args[6]);
                addMatching(completions, "false", args[6]);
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

    private void addMatching(List<String> completions, String option, String token) {
        if (option.toLowerCase().startsWith(token.toLowerCase())) {
            completions.add(option);
        }
    }
}
