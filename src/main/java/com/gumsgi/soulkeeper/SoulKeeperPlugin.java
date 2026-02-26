package com.gumsgi.soulkeeper;

import com.gumsgi.soulkeeper.command.KeeperCommand;
import com.gumsgi.soulkeeper.command.SoulCommand;
import com.gumsgi.soulkeeper.item.KeeperItemFactory;
import com.gumsgi.soulkeeper.item.SoulItemFactory;
import com.gumsgi.soulkeeper.listener.CraftListener;
import com.gumsgi.soulkeeper.listener.PlayerDeathListener;
import com.gumsgi.soulkeeper.listener.PlayerJoinListener;
import com.gumsgi.soulkeeper.service.KeeperService;
import com.gumsgi.soulkeeper.service.SoulService;
import com.gumsgi.soulkeeper.storage.PlayerDataStore;
import com.gumsgi.soulkeeper.util.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.recipe.CraftingBookCategory;
import org.bukkit.plugin.java.JavaPlugin;

public class SoulKeeperPlugin extends JavaPlugin {

    private PlayerDataStore dataStore;
    private NamespacedKey soulRecipeKey;
    private NamespacedKey keeperRecipeKey;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        MessageUtil.init(getConfig());

        // Initialize Keys
        NamespacedKey itemTypeKey = new NamespacedKey(this, "item_type");
        NamespacedKey keeperChargesKey = new NamespacedKey(this, "keeper_charges");
        NamespacedKey keeperUidKey = new NamespacedKey(this, "keeper_uid");
        soulRecipeKey = new NamespacedKey(this, "soul_recipe");
        keeperRecipeKey = new NamespacedKey(this, "keeper_recipe");

        // Initialize Components (Dependency Injection)
        dataStore = new PlayerDataStore(this);
        SoulItemFactory soulFactory = new SoulItemFactory(itemTypeKey);
        KeeperItemFactory keeperFactory = new KeeperItemFactory(itemTypeKey, keeperChargesKey, keeperUidKey);

        SoulService soulService = new SoulService(dataStore, soulFactory, getConfig());
        KeeperService keeperService = new KeeperService(keeperFactory, getConfig());

        // Register Recipes
        registerRecipes(soulFactory, keeperFactory, keeperService.getDefaultCharges());

        // Register Listeners
        getServer().getPluginManager().registerEvents(new PlayerJoinListener(this, soulService), this);
        getServer().getPluginManager().registerEvents(
                new PlayerDeathListener(this, keeperService, soulService, soulFactory, keeperFactory), this);
        getServer().getPluginManager().registerEvents(new CraftListener(soulFactory), this);

        // Register Commands
        if (getCommand("soul") != null) {
            SoulCommand soulCmd = new SoulCommand(soulService, soulFactory);
            getCommand("soul").setExecutor(soulCmd);
            getCommand("soul").setTabCompleter(soulCmd);
        }

        if (getCommand("keeper") != null) {
            KeeperCommand keeperCmd = new KeeperCommand(keeperService);
            getCommand("keeper").setExecutor(keeperCmd);
            getCommand("keeper").setTabCompleter(keeperCmd);
        }

        // Start periodic Auto-Save Task (Synchronous down API specs for safety with
        // YamlConfiguration)
        int saveInterval = Math.max(10, getConfig().getInt("storage.auto-save-interval", 60));
        getServer().getScheduler().runTaskTimer(this, () -> dataStore.save(), saveInterval * 20L, saveInterval * 20L);

        getLogger().info("SoulKeeper has been successfully enabled!");
    }

    @Override
    public void onDisable() {
        if (dataStore != null) {
            dataStore.save();
        }
        getLogger().info("SoulKeeper has been successfully disabled!");
    }

    private void registerRecipes(SoulItemFactory soulFactory, KeeperItemFactory keeperFactory, int defaultCharges) {
        Bukkit.removeRecipe(soulRecipeKey);
        Bukkit.removeRecipe(keeperRecipeKey);

        ShapedRecipe soulRecipe = new ShapedRecipe(soulRecipeKey, soulFactory.createSoul(1));
        soulRecipe.shape(
                "DDD",
                "DND",
                "DND");
        soulRecipe.setIngredient('D', Material.DIAMOND);
        soulRecipe.setIngredient('N', Material.NETHERITE_INGOT);
        soulRecipe.setCategory(CraftingBookCategory.EQUIPMENT);

        ShapedRecipe keeperRecipe = new ShapedRecipe(keeperRecipeKey, keeperFactory.createKeeper(defaultCharges));
        keeperRecipe.shape(
                "DAD",
                "DSD",
                "DAD");
        keeperRecipe.setIngredient('D', Material.DIAMOND);
        keeperRecipe.setIngredient('A', Material.ANCIENT_DEBRIS);
        keeperRecipe.setIngredient('S', new RecipeChoice.ExactChoice(soulFactory.createSoul(1)));
        keeperRecipe.setCategory(CraftingBookCategory.EQUIPMENT);

        Bukkit.addRecipe(soulRecipe);
        Bukkit.addRecipe(keeperRecipe);
    }

    public NamespacedKey getSoulRecipeKey() {
        return soulRecipeKey;
    }

    public NamespacedKey getKeeperRecipeKey() {
        return keeperRecipeKey;
    }
}
