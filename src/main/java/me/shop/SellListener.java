package me.shop;

import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Map;

public class SellListener implements Listener {

    private static final MiniMessage MM = MiniMessage.miniMessage();
    private final ShopPlugin plugin;

    public SellListener(ShopPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onClose(InventoryCloseEvent e) {
        if (!(e.getInventory().getHolder() instanceof SellMenu)) return;
        if (!(e.getPlayer() instanceof Player player)) return;

        Economy eco = plugin.economy();
        double total = 0;
        int sold = 0;

        for (ItemStack item : e.getInventory().getContents()) {
            if (item == null || item.getType().isAir()) continue;
            double price = plugin.sellPrices().price(item.getType());
            if (price > 0) {
                total += price * item.getAmount();
                sold += item.getAmount();
            } else {
                // not sellable -> give it back
                Map<Integer, ItemStack> overflow = player.getInventory().addItem(item);
                overflow.values().forEach(i -> player.getWorld().dropItem(player.getLocation(), i));
            }
        }
        e.getInventory().clear();

        if (sold > 0) {
            eco.add(player.getUniqueId(), Economy.MONEY, total);
            player.sendMessage(MM.deserialize("<green>Sold <white>" + sold + " items<green> for <white>" + eco.format(total)));
        }
    }
}
