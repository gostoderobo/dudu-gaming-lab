package br.com.duduai;

import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class DuduAIPlugin extends JavaPlugin implements Listener {
    private final Map<UUID, UUID> robots = new HashMap<>();
    private final Map<UUID, Boolean> following = new HashMap<>();
    private BukkitTask followTask;

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
        if (getCommand("dudu") != null) {
            getCommand("dudu").setExecutor((sender, command, label, args) -> {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage("Use este comando dentro do jogo.");
                    return true;
                }
                if (args.length == 0 || args[0].equalsIgnoreCase("ajuda")) {
                    help(player);
                    return true;
                }
                switch (args[0].toLowerCase()) {
                    case "criar" -> spawnRobot(player);
                    case "seguir" -> setFollowing(player, true);
                    case "parar" -> setFollowing(player, false);
                    case "vir" -> bringRobot(player);
                    case "remover" -> removeRobot(player);
                    default -> help(player);
                }
                return true;
            });
        }
        followTask = Bukkit.getScheduler().runTaskTimer(this, this::tickRobots, 20L, 20L);
        getLogger().info("Dudu AI Robot ativado.");
    }

    @Override
    public void onDisable() {
        if (followTask != null) followTask.cancel();
        for (UUID entityId : robots.values()) {
            Entity entity = Bukkit.getEntity(entityId);
            if (entity != null) entity.remove();
        }
        robots.clear();
        following.clear();
    }

    private void help(Player player) {
        player.sendMessage("§b§lDUDU AI ROBOT §7- comandos");
        player.sendMessage("§e/dudu criar §7- cria seu robo");
        player.sendMessage("§e/dudu seguir §7- acompanha voce");
        player.sendMessage("§e/dudu parar §7- espera no lugar");
        player.sendMessage("§e/dudu vir §7- vem ate voce");
        player.sendMessage("§e/dudu remover §7- remove o robo");
        player.sendMessage("§7No chat: §fDudu, oi");
    }

    private void spawnRobot(Player player) {
        removeRobot(player, false);
        Location location = player.getLocation().clone()
                .add(player.getLocation().getDirection().multiply(-1.8));
        ArmorStand bot = player.getWorld().spawn(location, ArmorStand.class, stand -> {
            stand.setCustomName("§b§lDUDU AI §f🤖");
            stand.setCustomNameVisible(true);
            stand.setVisible(true);
            stand.setGravity(false);
            stand.setArms(true);
            stand.setBasePlate(false);
            stand.setInvulnerable(true);
            stand.getEquipment().setHelmet(new ItemStack(Material.IRON_BLOCK));
            stand.getEquipment().setChestplate(new ItemStack(Material.IRON_CHESTPLATE));
            stand.getEquipment().setLeggings(new ItemStack(Material.IRON_LEGGINGS));
            stand.getEquipment().setBoots(new ItemStack(Material.IRON_BOOTS));
            stand.getEquipment().setItemInMainHand(new ItemStack(Material.REDSTONE_TORCH));
        });
        robots.put(player.getUniqueId(), bot.getUniqueId());
        following.put(player.getUniqueId(), true);
        player.sendMessage("§b[DUDU AI] §fOi! Sou seu robo companheiro. Use /dudu ajuda.");
    }

    private ArmorStand getRobot(Player player) {
        UUID id = robots.get(player.getUniqueId());
        if (id == null) return null;
        Entity entity = Bukkit.getEntity(id);
        return entity instanceof ArmorStand stand && stand.isValid() ? stand : null;
    }

    private void setFollowing(Player player, boolean value) {
        if (getRobot(player) == null) {
            player.sendMessage("§cPrimeiro crie o robo: /dudu criar");
            return;
        }
        following.put(player.getUniqueId(), value);
        player.sendMessage(value
                ? "§b[DUDU AI] §fVou acompanhar voce!"
                : "§b[DUDU AI] §fVou esperar aqui.");
    }

    private void bringRobot(Player player) {
        ArmorStand bot = getRobot(player);
        if (bot == null) {
            player.sendMessage("§cPrimeiro crie o robo: /dudu criar");
            return;
        }
        bot.teleport(behind(player));
        player.sendMessage("§b[DUDU AI] §fCheguei!");
    }

    private Location behind(Player player) {
        return player.getLocation().clone()
                .add(player.getLocation().getDirection().multiply(-1.8));
    }

    private void removeRobot(Player player) {
        removeRobot(player, true);
    }

    private void removeRobot(Player player, boolean message) {
        ArmorStand bot = getRobot(player);
        if (bot != null) bot.remove();
        robots.remove(player.getUniqueId());
        following.remove(player.getUniqueId());
        if (message) player.sendMessage("§b[DUDU AI] §fAte mais!");
    }

    private void tickRobots() {
        for (Map.Entry<UUID, UUID> entry : robots.entrySet()) {
            Player owner = Bukkit.getPlayer(entry.getKey());
            Entity entity = Bukkit.getEntity(entry.getValue());
            if (owner == null || !(entity instanceof ArmorStand bot) || !bot.isValid()) continue;
            if (!following.getOrDefault(entry.getKey(), true)) continue;
            if (!owner.getWorld().equals(bot.getWorld())) continue;
            if (bot.getLocation().distanceSquared(owner.getLocation()) > 25.0) {
                bot.teleport(behind(owner));
            }
        }
    }

    @EventHandler
    public void onChat(AsyncChatEvent event) {
        String message = PlainTextComponentSerializer.plainText()
                .serialize(event.message()).trim();
        if (!message.toLowerCase().startsWith("dudu,")) return;

        Player player = event.getPlayer();
        String request = message.substring(5).trim().toLowerCase();
        Bukkit.getScheduler().runTask(this, () -> {
            if (request.contains("oi") || request.contains("ola") || request.contains("olá")) {
                player.sendMessage("§b[DUDU AI] §fOla! Estou aqui com voce. 🤖");
            } else if (request.contains("seguir") || request.contains("me siga") || request.equals("vem")) {
                setFollowing(player, true);
            } else if (request.contains("parar") || request.contains("espera")) {
                setFollowing(player, false);
            } else if (request.contains("ajuda")) {
                help(player);
            } else {
                player.sendMessage("§b[DUDU AI] §fAinda estou aprendendo. Tente /dudu ajuda!");
            }
        });
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        // O robô fica no mundo se o dono sair; o plugin o remove ao reiniciar.
    }
}
