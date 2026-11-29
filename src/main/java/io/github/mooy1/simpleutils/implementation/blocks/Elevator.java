package io.github.mooy1.simpleutils.implementation.blocks;

import java.util.List;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import com.xzavier0722.mc.plugin.slimefun4.storage.controller.SlimefunBlockData;
import com.xzavier0722.mc.plugin.slimefun4.storage.util.StorageCacheUtils;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.inventory.ItemStack;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import io.github.mooy1.infinitylib.common.Events;
import io.github.mooy1.simpleutils.SimpleUtils;
import io.github.thebusybiscuit.slimefun4.api.items.ItemGroup;
import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItem;
import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItemStack;
import io.github.thebusybiscuit.slimefun4.api.recipes.RecipeType;
import io.github.thebusybiscuit.slimefun4.core.handlers.BlockBreakHandler;
import io.github.thebusybiscuit.slimefun4.utils.tags.SlimefunTag;
import me.mrCookieSlime.Slimefun.Objects.handlers.BlockTicker;

public final class Elevator extends SlimefunItem implements Listener {

    public Elevator(ItemGroup category, SlimefunItemStack item, RecipeType recipeType, ItemStack[] recipe) {
        super(category, item, recipeType, recipe);

        Events.registerListener(this);

        // The elevator used to disguise itself as the block below it (block.setType(typeBelow) from
        // a BlockTicker). The disguise was removed: a Slimefun block that looks like an ore, a
        // spawner or a gravity block is treated as the real thing by everything that only looks at
        // the block type (e.g. the Pickaxe of Vein Mining), which allowed duplicating blocks.
    }

    @EventHandler
    private void onJump(@Nonnull PlayerMoveEvent e) {
        if (e.getTo() != null && e.getTo().getY() > e.getFrom().getY()
                && e.getFrom().getY() - e.getFrom().getBlockY() < 0.05) {
            Location check = elevatorUnder(e.getFrom());

            if (StorageCacheUtils.isBlock(check, getId())) {
                teleport(e, findElevator(check, 1));
            }
        }
    }

    @EventHandler
    private void onCrouch(@Nonnull PlayerToggleSneakEvent e) {
        if (e.isSneaking()) {
            Location check = elevatorUnder(e.getPlayer().getLocation());

            if (StorageCacheUtils.isBlock(check, getId())) {
                teleport(e, findElevator(check, -1));
            }
        }
    }

    /**
     * Finds the next elevator above (direction 1) or below (direction -1) the given one.
     * The result is looked up every time: the previous cache used mutable Locations as map
     * keys and modified them while computing, and was never invalidated when blocks changed
     * by other means than a player breaking them.
     */
    @Nullable
    private Location findElevator(@Nonnull Location from, int direction) {
        if (from.getWorld() == null) {
            return null;
        }

        int min = from.getWorld().getMinHeight();
        int max = from.getWorld().getMaxHeight();
        Location l = from.clone().add(0, 2 * direction, 0);

        while (l.add(0, direction, 0).getY() < max && l.getY() >= min) {
            if (StorageCacheUtils.isBlock(l, getId())) {
                return l;
            }
        }
        return null;
    }

    private static Location elevatorUnder(Location l) {
        // never modify the Location of the event, PlayerMoveEvent#getFrom() is live
        return l.clone().subtract(0, 1, 0).getBlock().getLocation();
    }

    private static void teleport(PlayerEvent e, Location to) {
        if (to != null) {
            to.setPitch(e.getPlayer().getLocation().getPitch());
            to.setYaw(e.getPlayer().getLocation().getYaw());
            e.getPlayer().teleport(to.add(.5, 1, .5));
            e.getPlayer().playSound(to, Sound.BLOCK_PISTON_CONTRACT, 1.0F, 1.8F);
        }
    }

}
