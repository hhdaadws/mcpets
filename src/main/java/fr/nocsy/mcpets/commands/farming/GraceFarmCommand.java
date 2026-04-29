package fr.nocsy.mcpets.commands.farming;

import fr.nocsy.mcpets.commands.CCommand;
import fr.nocsy.mcpets.commands.tabcompleters.GraceFarmCommandTabCompleter;
import fr.nocsy.mcpets.data.Pet;
import fr.nocsy.mcpets.data.sql.PlayerData;
import fr.nocsy.mcpets.farming.ChestBinding;
import fr.nocsy.mcpets.farming.GraceFarmConfig;
import fr.nocsy.mcpets.farming.GraceFarmManager;
import fr.nocsy.mcpets.farming.PetTalent;
import fr.nocsy.mcpets.farming.PetTalentRecord;
import fr.nocsy.mcpets.farming.PetTalentService;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.block.Block;
import org.bukkit.block.Container;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Optional;

public class GraceFarmCommand implements CCommand {

    private static final String PERMISSION = "mcpets.farm.use";
    private static final String ADMIN_PERMISSION = "mcpets.farm.admin";

    @Override
    public String getName() {
        return "mcpetsfarm";
    }

    @Override
    public String getPermission() {
        return PERMISSION;
    }

    @Override
    public TabCompleter getCompleter() {
        return new GraceFarmCommandTabCompleter();
    }

    @Override
    public void execute(CommandSender sender, Command command, String label, String[] args) {
        if (args.length > 0 && args[0].equalsIgnoreCase("admin")) {
            admin(sender, args);
            return;
        }
        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cOnly players can use this command.");
            return;
        }
        if (!sender.hasPermission(PERMISSION)) {
            sender.sendMessage("§cYou do not have permission.");
            return;
        }
        if (!GraceFarmConfig.getInstance().isEnabled()) {
            player.sendMessage("§6[MCPets] §e恩赐农场功能未启用。");
            return;
        }
        if (args.length == 0) {
            usage(player);
            return;
        }
        switch (args[0].toLowerCase()) {
            case "start" -> start(player, args);
            case "stop" -> stop(player, args);
            case "chest" -> chest(player, args);
            case "unchest" -> unchest(player, args);
            case "status" -> status(player, args);
            default -> usage(player);
        }
    }

    private void start(Player player, String[] args) {
        if (!GraceFarmManager.isCustomCropsAvailable()) {
            player.sendMessage("§6[MCPets] §eCustomCrops 不可用，不能启动恩赐工作。");
            return;
        }
        Pet pet = resolvePet(player, args).orElse(null);
        if (pet == null) {
            return;
        }
        PetTalentRecord record = GraceFarmManager.ensureTalents(player, pet);
        if (!record.hasTalent(PetTalent.GRACE)) {
            player.sendMessage("§6[MCPets] §e这只宠物没有 §f恩赐 §e技能。");
            return;
        }
        GraceFarmManager.start(player, pet, player.getLocation());
        player.sendMessage("§6[MCPets] §a已让 §f" + pet.getId() + " §a从当前位置开始恩赐工作。");
    }

    private void stop(Player player, String[] args) {
        if (args.length >= 2 && args[1].equalsIgnoreCase("all")) {
            int stopped = GraceFarmManager.stopAll(player.getUniqueId());
            player.sendMessage("§6[MCPets] §e已停止 " + stopped + " 个恩赐任务。");
            return;
        }
        Pet pet = resolvePet(player, args).orElse(null);
        if (pet == null) {
            return;
        }
        boolean stopped = GraceFarmManager.stop(player.getUniqueId(), pet.getId());
        player.sendMessage(stopped ? "§6[MCPets] §e恩赐工作已停止。" : "§6[MCPets] §e这只宠物没有正在工作。");
    }

    private void chest(Player player, String[] args) {
        Pet pet = resolvePet(player, args).orElse(null);
        if (pet == null) {
            return;
        }
        PetTalentRecord record = GraceFarmManager.ensureTalents(player, pet);
        if (!record.hasTalent(PetTalent.DIMENSION_POCKET)) {
            player.sendMessage("§6[MCPets] §e这只宠物没有 §f次元口袋 §e技能。");
            return;
        }
        Block target = player.getTargetBlockExact(6);
        if (target == null || !(target.getState() instanceof Container)) {
            player.sendMessage("§6[MCPets] §e请看着一个箱子或木桶再执行绑定。");
            return;
        }
        record.chestBinding(ChestBinding.from(target.getLocation()));
        saveRecord(player, record);
        player.sendMessage("§6[MCPets] §a已绑定仓库：§f" + record.chestBinding().display());
    }

    private void unchest(Player player, String[] args) {
        Pet pet = resolvePet(player, args).orElse(null);
        if (pet == null) {
            return;
        }
        PetTalentService service = PetTalentService.forPlayer(player.getUniqueId());
        PetTalentRecord record = service.getRecord(pet.getId());
        record.chestBinding(null);
        service.save(record);
        PlayerData.get(player.getUniqueId()).save();
        player.sendMessage("§6[MCPets] §e已解除这只宠物的仓库绑定。");
    }

    private void status(Player player, String[] args) {
        Pet pet = resolvePet(player, args).orElse(null);
        if (pet == null) {
            return;
        }
        PetTalentRecord record = GraceFarmManager.ensureTalents(player, pet);
        String grace = record.hasTalent(PetTalent.GRACE) ? "有" : "无";
        String pocket = record.hasTalent(PetTalent.DIMENSION_POCKET) ? "有" : "无";
        String chest = record.chestBinding() == null ? "未绑定" : record.chestBinding().display();
        String running = GraceFarmManager.isRunning(player.getUniqueId(), pet.getId()) ? "工作中" : "未工作";
        player.sendMessage("§6[MCPets] §f" + pet.getId() + " §e状态：恩赐=" + grace + "，次元口袋=" + pocket + "，仓库=" + chest + "，" + running);
    }

    private void admin(CommandSender sender, String[] args) {
        if (!sender.hasPermission(ADMIN_PERMISSION)) {
            sender.sendMessage("§cYou do not have permission.");
            return;
        }
        if (args.length != 7
                || !args[1].equalsIgnoreCase("talent")
                || !args[2].equalsIgnoreCase("set")) {
            sender.sendMessage("§6[MCPets] §e用法：/mcpetsfarm admin talent set <player> <petId> <grace|dimension_pocket> <true|false>");
            return;
        }

        OfflinePlayer target = Bukkit.getOfflinePlayer(args[3]);
        String petId = args[4];
        Pet pet = Pet.getFromId(petId);
        if (pet == null) {
            sender.sendMessage("§6[MCPets] §e找不到宠物：§f" + petId);
            return;
        }

        PetTalent talent = PetTalent.fromKey(args[5]);
        if (talent == null) {
            sender.sendMessage("§6[MCPets] §e未知技能：§f" + args[5] + " §e，可用：grace, dimension_pocket");
            return;
        }

        Boolean granted = parseBoolean(args[6]);
        if (granted == null) {
            sender.sendMessage("§6[MCPets] §e最后一个参数只能是 true 或 false。");
            return;
        }

        PetTalentService service = PetTalentService.forPlayer(target.getUniqueId());
        PetTalentRecord record = service.setTalent(pet.getId(), talent, granted);
        PlayerData.get(target.getUniqueId()).save();
        String targetName = target.getName() == null ? args[3] : target.getName();
        sender.sendMessage("§6[MCPets] §a已设置 §f" + targetName + " §a的 §f" + record.petId()
                + " §a技能 §f" + talent.displayName() + " §a为 §f" + (granted ? "有" : "无"));
    }

    private Boolean parseBoolean(String raw) {
        if (raw.equalsIgnoreCase("true")) {
            return true;
        }
        if (raw.equalsIgnoreCase("false")) {
            return false;
        }
        return null;
    }

    private Optional<Pet> resolvePet(Player player, String[] args) {
        List<Pet> pets = Pet.getActivePetsForOwner(player.getUniqueId());
        if (pets.isEmpty()) {
            player.sendMessage("§6[MCPets] §e你身边没有已召唤的宠物。");
            return Optional.empty();
        }
        if (args.length >= 2 && !args[1].equalsIgnoreCase("all")) {
            return pets.stream()
                    .filter(pet -> pet.getId().equalsIgnoreCase(args[1]))
                    .findFirst()
                    .or(() -> {
                        player.sendMessage("§6[MCPets] §e找不到这只已召唤宠物。");
                        return Optional.empty();
                    });
        }
        if (pets.size() > 1) {
            player.sendMessage("§6[MCPets] §e你有多只宠物，请指定 petId。");
            return Optional.empty();
        }
        return Optional.of(pets.getFirst());
    }

    private void saveRecord(Player player, PetTalentRecord record) {
        PetTalentService service = PetTalentService.forPlayer(player.getUniqueId());
        service.save(record);
        PlayerData.get(player.getUniqueId()).save();
    }

    private void usage(Player player) {
        player.sendMessage("§6[MCPets] §e用法：/mcpetsfarm start|stop|chest|unchest|status [petId]");
    }
}
