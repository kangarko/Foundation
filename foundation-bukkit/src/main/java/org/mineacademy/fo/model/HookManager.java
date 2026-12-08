package org.mineacademy.fo.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.OfflinePlayer;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.permissions.Permissible;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;
import org.mineacademy.fo.Common;
import org.mineacademy.fo.CommonCore;
import org.mineacademy.fo.PlayerUtil;
import org.mineacademy.fo.ReflectionUtil;
import org.mineacademy.fo.Valid;
import org.mineacademy.fo.ValidCore;
import org.mineacademy.fo.debug.Debugger;
import org.mineacademy.fo.exception.FoException;
import org.mineacademy.fo.platform.BukkitPlugin;
import org.mineacademy.fo.platform.FoundationPlayer;
import org.mineacademy.fo.platform.Platform;
import org.mineacademy.fo.region.Region;
import org.mineacademy.fo.remain.Remain;
import org.mvplugins.multiverse.core.MultiverseCoreApi;
import org.mvplugins.multiverse.core.world.MultiverseWorld;
import org.mvplugins.multiverse.external.vavr.control.Option;

import com.Zrips.CMI.CMI;
import com.Zrips.CMI.Containers.CMIUser;
import com.Zrips.CMI.Modules.TabList.TabListManager;
import com.alessiodp.parties.api.Parties;
import com.bekvon.bukkit.residence.Residence;
import com.bekvon.bukkit.residence.protection.ClaimedResidence;
import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.IUser;
import com.earth2me.essentials.User;
import com.earth2me.essentials.UserMap;
import com.massivecraft.factions.Rel;
import com.massivecraft.factions.entity.BoardColl;
import com.massivecraft.factions.entity.Faction;
import com.massivecraft.factions.entity.MPlayer;
import com.massivecraft.massivecore.ps.PS;
import com.palmergames.bukkit.towny.TownyUniverse;
import com.palmergames.bukkit.towny.object.Nation;
import com.palmergames.bukkit.towny.object.Resident;
import com.palmergames.bukkit.towny.object.Town;
import com.palmergames.bukkit.towny.object.TownBlock;
import com.palmergames.bukkit.towny.object.WorldCoord;
import com.sk89q.worldguard.protection.regions.ProtectedRegion;

import de.simonsator.partyandfriends.spigot.api.pafplayers.PAFPlayer;
import de.simonsator.partyandfriends.spigot.api.pafplayers.PAFPlayerManager;
import de.simonsator.partyandfriends.spigot.api.party.PartyManager;
import de.simonsator.partyandfriends.spigot.api.party.PlayerParty;
import dev.kitteh.factions.FLocation;
import dev.kitteh.factions.permissible.Relation;
import github.scarsz.discordsrv.DiscordSRV;
import github.scarsz.discordsrv.dependencies.jda.api.JDA;
import github.scarsz.discordsrv.dependencies.jda.api.entities.TextChannel;
import github.scarsz.discordsrv.util.DiscordUtil;
import io.lumine.mythic.api.MythicProvider;
import io.lumine.mythic.api.mobs.MobManager;
import io.lumine.mythic.core.mobs.ActiveMob;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import me.clip.placeholderapi.PlaceholderAPI;
import me.clip.placeholderapi.PlaceholderAPIPlugin;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import me.clip.placeholderapi.expansion.Relational;
import net.citizensnpcs.api.CitizensAPI;
import net.citizensnpcs.api.ai.EntityTarget;
import net.citizensnpcs.api.ai.tree.Behavior;
import net.citizensnpcs.api.npc.NPC;
import net.citizensnpcs.api.npc.NPCRegistry;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextReplacementConfig;
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;
import net.milkbowl.vault.chat.Chat;
import net.milkbowl.vault.economy.Economy;
import net.milkbowl.vault.permission.Permission;
import world.bentobox.bentobox.BentoBox;
import world.bentobox.bentobox.database.objects.Island;
import world.bentobox.bentobox.managers.IslandsManager;
import world.bentobox.bentobox.managers.RanksManager;

/**
 * Our main class for hooking into different plugins, providing you
 * convenient access to their methods.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class HookManager {

	// ------------------------------------------------------------------------------------------------------------
	// Store hook classes separately below, avoiding no such method/field errors
	// ------------------------------------------------------------------------------------------------------------

	private static AdvancedBanHook advancedBanHook;
	private static AdvancedVanishHook advancedVanishHook;
	private static AuthMeHook authMeHook;
	private static BanManagerHook banManagerHook;
	private static BentoBoxHook bentoBoxHook;
	private static BossHook bossHook;
	private static CitizensHook citizensHook;
	private static CMIHook CMIHook;
	private static DiscordSRVHook discordSRVHook;
	private static EssentialsHook essentialsHook;
	private static FactionsHook factionsHook;
	private static ItemsAdderHook itemsAdderHook;
	private static NexoHook nexoHook;
	private static CraftEngineHook craftEngineHook;
	private static LandsHook landsHook;
	private static LocketteProHook locketteProHook;
	private static PAFHook pafHook;
	private static PartiesHook partiesHook;
	private static LWCHook lwcHook;
	private static MultiverseHook multiverseHook;
	private static MVdWPlaceholderHook MVdWPlaceholderHook;
	private static MythicMobsHook mythicMobsHook;
	private static NickyHook nickyHook;
	private static PlaceholderAPIHook placeholderAPIHook;
	private static PlotSquaredHook plotSquaredHook;
	private static PremiumVanishHook premiumVanishHook;
	private static boolean packetEventsLoaded = false;
	private static ResidenceHook residenceHook;
	private static TownyHook townyHook;
	private static VaultHook vaultHook;
	private static WorldEditHook worldeditHook;
	private static WorldGuardHook worldguardHook;

	private static boolean liteBansDummyHook = false;
	private static boolean nbtAPIDummyHook = false;
	private static boolean nuVotifierDummyHook = false;
	private static boolean townyChatDummyHook = false;

	// ------------------------------------------------------------------------------------------------------------
	// Main loading method
	// ------------------------------------------------------------------------------------------------------------

	/**
	 * Detect various plugins and load their methods into this library so you can use it later.
	 */
	public static void loadDependencies() {

		if (Platform.isPluginInstalled("AdvancedBan"))
			advancedBanHook = new AdvancedBanHook();

		if (Platform.isPluginInstalled("AdvancedVanish"))
			advancedVanishHook = new AdvancedVanishHook();

		if (Platform.isPluginInstalled("AuthMe"))
			authMeHook = new AuthMeHook();

		if (Platform.isPluginInstalled("BanManager"))
			banManagerHook = new BanManagerHook();

		if (Platform.isPluginInstalled("BentoBox"))
			bentoBoxHook = new BentoBoxHook();

		if (Platform.isPluginInstalled("Boss"))
			bossHook = new BossHook();

		if (Platform.isPluginInstalled("Citizens"))
			if (ReflectionUtil.isClassAvailable("net.citizensnpcs.api.ai.tree.Behavior"))
				citizensHook = new CitizensHook();

			else
				CommonCore.logFramed("Failed to hook into Citizens!",
						"Ensure you're using Citizens 2.0.33+.",
						"If yes, report this issue to github.com/kangarko/" + Platform.getPlugin().getName() + "/issues");

		if (Platform.isPluginInstalled("CMI"))
			CMIHook = new CMIHook();

		if (Platform.isPluginInstalled("DiscordSRV"))
			if (ReflectionUtil.isClassAvailable("github.scarsz.discordsrv.dependencies.jda.api.entities.TextChannel")
					&& ReflectionUtil.isClassAvailable("github.scarsz.discordsrv.util.DiscordUtil"))
				discordSRVHook = new DiscordSRVHook();

			else
				CommonCore.logFramed(BukkitPlugin.getInstance().getName() + " failed to hook into DiscordSRV",
						"because the plugin is outdated (1.18.x is supported)!");

		if (Platform.isPluginInstalled("Essentials"))
			essentialsHook = new EssentialsHook();

		// Various kinds of Faction plugins. Forks share plugin names and version schemes,
		// so pick the flavour from the API classes that are actually on the classpath.
		if (Platform.isPluginInstalled("FactionsX") && !Platform.isPluginInstalled("Factions"))
			CommonCore.log("Note: If you want FactionX integration, install FactionsUUIDAPIProxy.");

		else if (Platform.isPluginInstalled("Factions") || Platform.isPluginInstalled("FactionsUUID")) {
			if (ReflectionUtil.isClassAvailable("dev.kitteh.factions.Factions"))
				factionsHook = new FactionsUUID();

			// FactionsUUID before the dev.kitteh rewrite, which is the only one running below
			// MC 1.21.7, and the FactionsUUIDAPIProxy bridge that implements part of it
			else if (ReflectionUtil.isClassAvailable("com.massivecraft.factions.FPlayers"))
				factionsHook = new FactionsUUIDLegacy();

			// Only the free version of MCore Factions is supported
			else if (ReflectionUtil.isClassAvailable("com.massivecraft.factions.entity.MPlayer"))
				factionsHook = new FactionsMassive();

			else
				CommonCore.warning("Found a Factions plugin exposing an API we do not recognize, its integration is disabled. Install FactionsUUID or the free MassiveCraft Factions.");
		}

		if (Platform.isPluginInstalled("ItemsAdder"))
			itemsAdderHook = new ItemsAdderHook();

		if (Platform.isPluginInstalled("Nexo"))
			nexoHook = new NexoHook();

		if (Platform.isPluginInstalled("CraftEngine"))
			craftEngineHook = new CraftEngineHook();

		if (Platform.isPluginInstalled("Lands"))
			landsHook = new LandsHook();

		if (Platform.isPluginInstalled("Spigot-Party-API-PAF"))
			pafHook = new PAFHook();

		if (Platform.isPluginInstalled("Parties"))
			partiesHook = new PartiesHook();

		if (Platform.isPluginInstalled("LiteBans"))
			liteBansDummyHook = true;

		if (Platform.isPluginInstalled("Lockette"))
			locketteProHook = new LocketteProHook();

		if (Platform.isPluginInstalled("LWC"))
			lwcHook = new LWCHook();

		if (Platform.isPluginInstalled("Multiverse-Core"))
			multiverseHook = new MultiverseHook();

		if (Platform.isPluginInstalled("MVdWPlaceholderAPI"))
			MVdWPlaceholderHook = new MVdWPlaceholderHook();

		if (Platform.isPluginInstalled("MythicMobs"))
			mythicMobsHook = new MythicMobsHook();

		if (Platform.isPluginInstalled("Nicky"))
			nickyHook = new NickyHook();

		if (Platform.isPluginInstalled("PlaceholderAPI"))
			placeholderAPIHook = new PlaceholderAPIHook();

		if (Platform.isPluginInstalled("PlotSquared")) {
			final String ver = Bukkit.getPluginManager().getPlugin("PlotSquared").getDescription().getVersion();

			if (ver.startsWith("7.") || ver.startsWith("6.") || ver.startsWith("5.") || ver.startsWith("3."))
				plotSquaredHook = new PlotSquaredHook();
			else
				CommonCore.warning("Could not hook into PlotSquared. Version 3.x, 5.x or 6.x required, you have " + ver);
		}

		if (Platform.isPluginInstalled("PremiumVanish"))
			premiumVanishHook = new PremiumVanishHook();

		if (Platform.isPluginInstalled("packetevents"))
			try {
				packetEventsLoaded = com.github.retrooper.packetevents.PacketEvents.getAPI() != null;

			} catch (final Throwable t) {
				packetEventsLoaded = false;

				CommonCore.warning("PacketEvents plugin is installed but its API failed to initialize. Please update PacketEvents. Packet features will be disabled.");
			}

		if (Platform.isPluginInstalled("Residence"))
			residenceHook = new ResidenceHook();

		if (Platform.isPluginInstalled("Towny"))
			townyHook = new TownyHook();

		if (Platform.isPluginInstalled("Vault"))
			vaultHook = new VaultHook();

		if (Platform.isPluginInstalled("WorldEdit") || Platform.isPluginInstalled("FastAsyncWorldEdit"))
			worldeditHook = new WorldEditHook();

		if (Platform.isPluginInstalled("WorldGuard"))
			worldguardHook = new WorldGuardHook(worldeditHook);

		// Dummy hooks.

		if (Platform.isPluginInstalled("NBTAPI"))
			nbtAPIDummyHook = true;

		if (Platform.isPluginInstalled("Votifier"))
			nuVotifierDummyHook = true;

		if (Platform.isPluginInstalled("TownyChat"))
			townyChatDummyHook = true;
	}

	// ------------------------------------------------------------------------------------------------------------
	// Methods for determining which plugins were loaded after you call the load method
	// ------------------------------------------------------------------------------------------------------------

	/**
	 * Is AdvancedBan loaded?
	 *
	 * @return
	 */
	public static boolean isAdvancedBanLoaded() {
		return advancedBanHook != null;
	}

	/**
	 * Is AdvancedVanish loaded?
	 *
	 * @return
	 */
	public static boolean isAdvancedVanishLoaded() {
		return advancedVanishHook != null;
	}

	/**
	 * Is AuthMe Reloaded loaded? We only support the latest version
	 *
	 * @return
	 */
	public static boolean isAuthMeLoaded() {
		return authMeHook != null;
	}

	/**
	 * Is BanManager loaded?
	 *
	 * @return
	 */
	public static boolean isBanManagerLoaded() {
		return banManagerHook != null;
	}

	/**
	 * Is BentoBox loaded?
	 *
	 * @return
	 */
	public static boolean isBentoBoxLoaded() {
		return bentoBoxHook != null;
	}

	/**
	 * Is Boss loaded?
	 *
	 * @return
	 */
	public static boolean isBossLoaded() {
		return bossHook != null;
	}

	/**
	 * Is CMI loaded?
	 *
	 * @return
	 */
	public static boolean isCMILoaded() {
		return CMIHook != null;
	}

	/**
	 * Is Citizens loaded?
	 *
	 * @return
	 */
	public static boolean isCitizensLoaded() {
		return citizensHook != null;
	}

	/**
	 * Is DiscordSRV loaded?
	 *
	 * @return
	 */
	public static boolean isDiscordSRVLoaded() {
		return discordSRVHook != null;
	}

	/**
	 * Is EssentialsX loaded?
	 *
	 * @return
	 */
	public static boolean isEssentialsLoaded() {
		return essentialsHook != null;
	}

	/**
	 * Are any Faction plugins loaded?
	 * We support FactionsUUID and the free Factions.
	 *
	 * @return
	 */
	public static boolean isFactionsLoaded() {
		return factionsHook != null;
	}

	/**
	 * Is FastAsyncWorldEdit loaded?
	 *
	 * @return
	 */
	public static boolean isFAWELoaded() {

		// Check for FastAsyncWorldEdit directly.
		final Plugin fawe = Bukkit.getPluginManager().getPlugin("FastAsyncWorldEdit");

		if (fawe != null && fawe.isEnabled())
			return true;

		// Check for legacy FastAsyncWorldEdit installations.
		final Plugin worldEdit = Bukkit.getPluginManager().getPlugin("WorldEdit");

		if (worldEdit != null && worldEdit.isEnabled() && "Fast Async WorldEdit plugin".equals(worldEdit.getDescription().getDescription()))
			return true;

		return false;
	}

	/**
	 * Is ItemsAdder loaded?
	 *
	 * @return
	 */
	public static boolean isItemsAdderLoaded() {
		return itemsAdderHook != null;
	}

	/**
	 * Is Nexo loaded?
	 *
	 * @return
	 */
	public static boolean isNexoLoaded() {
		return nexoHook != null;
	}

	/**
	 * Is CraftEngine loaded?
	 *
	 * @return
	 */
	public static boolean isCraftEngineLoaded() {
		return craftEngineHook != null;
	}

	/**
	 * Is Lands loaded?
	 *
	 * @return
	 */
	public static boolean isLandsLoaded() {
		return landsHook != null;
	}

	/**
	 * Is Party and Friends (PAF) loaded?
	 *
	 * @return
	 */
	public static boolean isPAFLoaded() {
		return pafHook != null;
	}

	/**
	 * Is Parties (AlessioDP) loaded?
	 *
	 * @return
	 */
	public static boolean isPartiesLoaded() {
		return partiesHook != null;
	}

	/**
	 * Is LiteBans loaded?
	 *
	 * @return
	 */
	public static boolean isLiteBansLoaded() {
		return liteBansDummyHook;
	}

	/**
	 * Is Lockette Pro loaded?
	 *
	 * @return
	 */
	public static boolean isLocketteProLoaded() {
		return locketteProHook != null;
	}

	/**
	 * Is LWC loaded?
	 *
	 * @return
	 */
	public static boolean isLWCLoaded() {
		return lwcHook != null;
	}

	/**
	 * Is Multiverse-Core loaded?
	 *
	 * @return
	 */
	public static boolean isMultiverseCoreLoaded() {
		return multiverseHook != null;
	}

	/**
	 * Is MVdWPlaceholderAPI loaded?
	 *
	 * @return
	 */
	public static boolean isMVdWPlaceholderAPILoaded() {
		return MVdWPlaceholderHook != null;
	}

	/**
	 * Is MythicMobs loaded?
	 *
	 * @return
	 */
	public static boolean isMythicMobsLoaded() {
		return mythicMobsHook != null;
	}

	/**
	 * Is NBTAPI loaded?
	 *
	 * @return
	 */
	public static boolean isNbtAPILoaded() {
		return nbtAPIDummyHook;
	}

	/**
	 * Is Nicky loaded?
	 *
	 * @return
	 */
	public static boolean isNickyLoaded() {
		return nickyHook != null;
	}

	/**
	 * Is nuVotifier loaded?
	 *
	 * @return
	 */
	public static boolean isNuVotifierLoaded() {
		return nuVotifierDummyHook;
	}

	/**
	 * Is PlaceholderAPI loaded?
	 *
	 * @return
	 */
	public static boolean isPlaceholderAPILoaded() {
		return placeholderAPIHook != null;
	}

	/**
	 * Is PlotSquared loaded?
	 *
	 * @return
	 */
	public static boolean isPlotSquaredLoaded() {
		return plotSquaredHook != null;
	}

	/**
	 * Is PremiumVanish loaded?
	 *
	 * @return
	 */
	public static boolean isPremiumVanishLoaded() {
		return premiumVanishHook != null;
	}

	/**
	 * Is PacketEvents loaded?
	 * <p>
	 * Checks both that the PacketEvents plugin is installed and that
	 * its API has been initialized.
	 *
	 * @return
	 */
	public static boolean isPacketEventsLoaded() {
		return packetEventsLoaded;
	}

	/**
	 * Is Residence loaded?
	 *
	 * @return
	 */
	public static boolean isResidenceLoaded() {
		return residenceHook != null;
	}

	/**
	 * Is Towny loaded?
	 *
	 * @return
	 */
	public static boolean isTownyLoaded() {
		return townyHook != null;
	}

	/**
	 * Is TownyChat loaded?
	 *
	 * @return
	 */
	public static boolean isTownyChatLoaded() {
		return townyHook != null && townyChatDummyHook;
	}

	/**
	 * Is Vault loaded?
	 *
	 * @return
	 */
	public static boolean isVaultLoaded() {
		return vaultHook != null;
	}

	/**
	 * Is WorldEdit loaded?
	 *
	 * @return
	 */
	public static boolean isWorldEditLoaded() {
		return worldeditHook != null || isFAWELoaded();
	}

	/**
	 * Is WorldGuard loaded?
	 *
	 * @return
	 */
	public static boolean isWorldGuardLoaded() {
		return worldguardHook != null;
	}

	// ------------------------------------------------------------------------------------------------------------
	//
	//
	// Delegate methods for use from other plugins
	//
	//
	// ------------------------------------------------------------------------------------------------------------

	// ------------------------------------------------------------------------------------------------------------
	// AuthMe
	// ------------------------------------------------------------------------------------------------------------

	/**
	 * Return true if the player is logged via AuthMe, or true if AuthMe is not installed.
	 *
	 * @param player the player to check.
	 * @return
	 */
	public static boolean isLogged(final Player player) {
		return !isAuthMeLoaded() || authMeHook.isLogged(player);
	}

	// ------------------------------------------------------------------------------------------------------------
	// Boss and MythicMobs.
	// ------------------------------------------------------------------------------------------------------------

	/**
	 * Returns the Boss name from the given entity, if Boss is installed
	 * and the given entity is a Boss, otherwise returns null.
	 *
	 * @param entity the entity to check.
	 * @return
	 */
	public static String getBossName(@NonNull final Entity entity) {
		return isBossLoaded() ? bossHook.getBossName(entity) : null;
	}

	/**
	 * Returns the name from the given entity, if MythicMobs is installed
	 * and the given entity is a MythicMob, otherwise returns null.
	 *
	 * @param entity the entity to check.
	 * @return
	 */
	public static String getMythicMobName(@NonNull final Entity entity) {
		return isMythicMobsLoaded() ? mythicMobsHook.getBossName(entity) : null;
	}

	// ------------------------------------------------------------------------------------------------------------
	// BentoBox
	// ------------------------------------------------------------------------------------------------------------

	/**
	 * Return the visitors for the specified player's island, or an empty
	 * set if it's null.
	 *
	 * @param player the player's island to check.
	 * @return
	 */
	public static Set<UUID> getBentoBoxVisitors(final Player player) {
		return isBentoBoxLoaded() ? bentoBoxHook.getIslandVisitors(player) : new HashSet<>();
	}

	/**
	 * Return the coops for the specified player's island, or an empty set
	 * if it's null.
	 *
	 * @param player the player's island to check.
	 * @return
	 */
	public static Set<UUID> getBentoBoxCoops(final Player player) {
		return isBentoBoxLoaded() ? bentoBoxHook.getIslandCoops(player) : new HashSet<>();
	}

	/**
	 * Return the trustees for the specified player's island, or an empty
	 * set if it's null.
	 *
	 * @param player the player's island to check.
	 * @return
	 */
	public static Set<UUID> getBentoBoxTrustees(final Player player) {
		return isBentoBoxLoaded() ? bentoBoxHook.getIslandTrustees(player) : new HashSet<>();
	}

	/**
	 * Return the members for the specified player's island, or an empty
	 * set if it's null.
	 *
	 * @param player the player's island to check.
	 * @return
	 */
	public static Set<UUID> getBentoBoxMembers(final Player player) {
		return isBentoBoxLoaded() ? bentoBoxHook.getIslandMembers(player) : new HashSet<>();
	}

	/**
	 * Return the subowners for the specified player's island, or an empty
	 * set if it's null.
	 *
	 * @param player the player's island to check.
	 * @return
	 */
	public static Set<UUID> getBentoBoxSubOwners(final Player player) {
		return isBentoBoxLoaded() ? bentoBoxHook.getIslandSubOwners(player) : new HashSet<>();
	}

	/**
	 * Return the owners for the specified player's island, or an empty set
	 * if it's null.
	 *
	 * @param player the player's island to check.
	 * @return
	 */
	public static Set<UUID> getBentoBoxOwners(final Player player) {
		return isBentoBoxLoaded() ? bentoBoxHook.getIslandOwners(player) : new HashSet<>();
	}

	/**
	 * Return the moderators for the specified player's island, or an empty
	 * set if it's null.
	 *
	 * @param player the player's island to check.
	 * @return
	 */
	public static Set<UUID> getBentoBoxMods(final Player player) {
		return isBentoBoxLoaded() ? bentoBoxHook.getIslandMods(player) : new HashSet<>();
	}

	/**
	 * Return the admins for the specified player's island, or an empty set
	 * if it's null.
	 *
	 * @param player the player's island to check.
	 * @return
	 */
	public static Set<UUID> getBentoBoxAdmins(final Player player) {
		return isBentoBoxLoaded() ? bentoBoxHook.getIslandAdmins(player) : new HashSet<>();
	}

	// ------------------------------------------------------------------------------------------------------------
	// Lands
	// ------------------------------------------------------------------------------------------------------------

	/**
	 * Return the players for the player's land, or an empty list if it's
	 * null.
	 *
	 * @param player the player's land to check.
	 * @return
	 */
	public static Collection<Player> getLandPlayers(final Player player) {
		return isLandsLoaded() ? landsHook.getLandPlayers(player) : new ArrayList<>();
	}

	// ------------------------------------------------------------------------------------------------------------
	// Parties (AlessioDP)
	// ------------------------------------------------------------------------------------------------------------

	/**
	 * Return true if two players are in the same Parties (AlessioDP) party.
	 *
	 * @param player1
	 * @param player2
	 * @return
	 */
	public static boolean isInSamePartiesParty(final Player player1, final Player player2) {
		return isPartiesLoaded() && partiesHook.isInSameParty(player1, player2);
	}

	// ------------------------------------------------------------------------------------------------------------
	// PAF (Party and Friends)
	// ------------------------------------------------------------------------------------------------------------

	/**
	 * Return true if two players are in the same Party and Friends party.
	 *
	 * @param player1
	 * @param player2
	 * @return
	 */
	public static boolean isInSamePAFParty(final Player player1, final Player player2) {
		return isPAFLoaded() && pafHook.isInSameParty(player1, player2);
	}

	// ------------------------------------------------------------------------------------------------------------
	// AdvancedVanish, CMI and EssentialsX
	// ------------------------------------------------------------------------------------------------------------

	/**
	 * Return true if the given player is AFK in EssentialsX or CMI, or
	 * false if neither plugin is present.
	 *
	 * @param player the player to check.
	 * @return
	 */
	public static boolean isAfk(final Player player) {
		final boolean essAFK = isEssentialsLoaded() && essentialsHook.isAfk(player.getName());
		final boolean cmiAFK = isCMILoaded() && CMIHook.isAfk(player);

		return essAFK || cmiAFK;
	}

	/**
	 * Return the custom AFK reason the given player set via "/afk reason"
	 * in EssentialsX or CMI, or null if no reason was given or neither
	 * plugin is present. Callers should gate on {@link #isAfk(Player)},
	 * we do not guarantee the reason is cleared once the player is back.
	 *
	 * The reason is raw player input, only ever insert it as plain text.
	 *
	 * @param player the player to check.
	 * @return
	 */
	public static String getAfkMessage(final Player player) {
		if (isEssentialsLoaded()) {
			final String message = essentialsHook.getAfkMessage(player.getName());

			if (message != null && !message.isEmpty())
				return message;
		}

		if (isCMILoaded()) {
			final String reason = CMIHook.getAfkReason(player);

			if (reason != null && !reason.isEmpty())
				return reason;
		}

		return null;
	}

	/**
	 * Return true if the given player is vanished in EssentialsX.
	 *
	 * @deprecated this does not call a metadata check for most plugins,
	 *             nor an NMS check. See {@link PlayerUtil#isVanished(Player)}.
	 * @param player the player to check.
	 * @return
	 */
	@Deprecated
	public static boolean isVanishedEssentials(final Player player) {
		return isEssentialsLoaded() && essentialsHook.isVanished(player.getName());
	}

	/**
	 * Return true if the given player is vanished in CMI.
	 *
	 * @deprecated this does not call a metadata check for most plugins,
	 *             nor an NMS check. See {@link PlayerUtil#isVanished(Player)}.
	 * @param player the player to check.
	 * @return
	 */
	@Deprecated
	public static boolean isVanishedCMI(final Player player) {
		return isCMILoaded() && CMIHook.isVanished(player);
	}

	/**
	 * Return true if the given player is vanished in AdvancedVanish.
	 *
	 * @deprecated this does not a call metadata check for most plugins,
	 *             nor an NMS check. See {@link PlayerUtil#isVanished(Player)}.
	 * @param player the player to check.
	 * @return
	 */
	@Deprecated
	public static boolean isVanishedAdvancedVanish(final Player player) {
		return isAdvancedVanishLoaded() && advancedVanishHook.isVanished(player);
	}

	/**
	 * Return true if the given player is vanished in PremiumVanish.
	 *
	 * @deprecated this does not a call metadata check for most plugins,
	 *             nor an NMS check. See {@link PlayerUtil#isVanished(Player)}.
	 * @param player the player to check.
	 * @return
	 */
	@Deprecated
	public static boolean isVanishedPremiumVanish(final Player player) {
		return isPremiumVanishLoaded() && premiumVanishHook.isVanished(player);
	}

	/**
	 * Returns if the player is vanished from plugins AdvancedVanish, CMI,
	 * PremiumVanish and EssentialsX.
	 *
	 * @param player
	 * @return
	 */
	public static boolean isVanished(final Player player) {

		if (isVanishedPremiumVanish(player))
			return true;

		if (isVanishedAdvancedVanish(player))
			return true;

		if (isVanishedCMI(player))
			return true;

		if (isVanishedEssentials(player))
			return true;

		return false;
	}

	/**
	 * Sets the vanish status for the player in AdvancedVanish, CMI,
	 * PremiumVanish and EssentialsX.
	 *
	 * @deprecated this does not remove the vanish metadata and NMS
	 * invisibility. Use {@link PlayerUtil#setVanished(Player, boolean)}
	 * for that.
	 * @param player   the player whose vanish status you want to set.
	 * @param vanished the state to set the player's vanish to.
	 */
	@Deprecated
	public static void setVanished(@NonNull final Player player, final boolean vanished) {
		if (isEssentialsLoaded())
			essentialsHook.setVanished(player.getName(), vanished);

		if (isCMILoaded())
			CMIHook.setVanished(player, vanished);

		if (isAdvancedVanishLoaded())
			advancedVanishHook.setVanished(player, vanished);

		if (isPremiumVanishLoaded())
			premiumVanishHook.setVanished(player, vanished);
	}

	/**
	 * Return true if the player is muted in AdvancedBan, BanManager, CMI, EssentialsX
	 * or LiteBans, or false if none of these plugins are present.
	 *
	 * @param uniqueId the player's unique id to check.
	 * @return
	 */
	public static boolean isMuted(final UUID uniqueId) {
		if (isAdvancedBanLoaded() && advancedBanHook.isMuted(uniqueId))
			return true;

		if (isEssentialsLoaded() && essentialsHook.isMuted(uniqueId))
			return true;

		if (isCMILoaded() && CMIHook.isMuted(uniqueId))
			return true;

		if (isBanManagerLoaded() && banManagerHook.isMuted(uniqueId))
			return true;

		if (isLiteBansLoaded() && LitebansTask.getInstance().isMuted(uniqueId))
			return true;

		return false;
	}

	/**
	 * Attempts to get the unmute time for the given player.
	 *
	 * The key in the tuple indicates if the player is muted,
	 * and the value is the unmute time.
	 *
	 * NOTE that the player can be muted and the unmute time can be 0
	 * for plugins who do not report such value.
	 *
	 * Supported plugins for mute: AdvancedBan, Essentials, CMI, BanManager, LiteBans.
	 * Whereof only AdvancedBan, CMI and LiteBans report the unmute time as well.
	 *
	 * @param uniqueId
	 * @return
	 */
	public static Tuple<Boolean, Long> getUnmuteTime(final UUID uniqueId) {
		if (isAdvancedBanLoaded()) {
			final long unmuteTime = advancedBanHook.getUnmuteTime(uniqueId);

			if (unmuteTime != 0)
				return new Tuple<>(true, unmuteTime);
		}

		if (isEssentialsLoaded() && essentialsHook.isMuted(uniqueId))
			return new Tuple<>(true, 0L);

		if (isCMILoaded()) {
			final long unmuteTime = CMIHook.getUnmuteTime(uniqueId);

			if (unmuteTime != 0)
				return new Tuple<>(true, unmuteTime);
		}

		if (isBanManagerLoaded() && banManagerHook.isMuted(uniqueId))
			return new Tuple<>(true, 0L);

		if (isLiteBansLoaded()) {
			final long unmuteTime = LitebansTask.getInstance().getUnmuteTime(uniqueId);

			if (unmuteTime != 0)
				return new Tuple<>(true, unmuteTime);
		}

		return new Tuple<>(false, 0L);
	}

	public static void loadMute(final UUID uniqueId) {
		Valid.checkAsync("Loading the mute of " + uniqueId + " queries a database, call it off the main thread");

		if (isLiteBansLoaded())
			LitebansTask.getInstance().loadMute(uniqueId);
	}

	public static boolean isBanned(final UUID uniqueId) {
		Valid.checkAsync("Checking the ban of " + uniqueId + " queries a database, call it off the main thread");

		return isLiteBansLoaded() && LitebansTask.getInstance().isBanned(uniqueId) || isBanManagerLoaded() && banManagerHook.isBanned(uniqueId);
	}

	/**
	 * Mutes the given player if LiteBans is installed. This expects you to
	 * have the /lmute command!
	 *
	 * @param targetPlayerName  the player to mute.
	 * @param durationTokenized the duration to mute the player for.
	 * @param reason            the reason to mute the player for.
	 */
	public static void setLiteBansMute(final String targetPlayerName, final String durationTokenized, final String reason) {
		if (isLiteBansLoaded())
			Platform.runTask(0, () -> {
				Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "lmute " + targetPlayerName + " " + durationTokenized + (reason == null || reason.isEmpty() ? "" : " " + reason));
			});
	}

	/**
	 * Unmutes the given player if LiteBans is installed. This expects you
	 * to have the /lunmute command!
	 *
	 * @param targetPlayerName the player to unmute.
	 */
	public static void setLiteBansUnmute(final String targetPlayerName) {
		if (isLiteBansLoaded())
			Platform.runTask(0, () -> {
				Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "lunmute " + targetPlayerName);
			});
	}

	/**
	 * Return true if the given player has god mode in EssentialsX or CMI,
	 * or false if neither plugin is present.
	 *
	 * @param player the player to check.
	 * @return
	 */
	public static boolean hasGodMode(final Player player) {
		final boolean essGodMode = isEssentialsLoaded() && essentialsHook.hasGodMode(player);
		final boolean cmiGodMode = isCMILoaded() && CMIHook.hasGodMode(player);

		return essGodMode || cmiGodMode;
	}

	/**
	 * Sets the player's god mode status in CMI and EssentialsX.
	 *
	 * @param player  the player whose god mode status you want to set.
	 * @param godMode the state to set the player's god mode to.
	 */
	public static void setGodMode(final Player player, final boolean godMode) {
		if (isEssentialsLoaded())
			essentialsHook.setGodMode(player, godMode);

		if (isCMILoaded())
			CMIHook.setGodMode(player, godMode);
	}

	/**
	 * Sets the player's last /back location in CMI and EssentialsX.
	 *
	 * @param player   the player whose /back location you want to set.
	 * @param location the location to set the player's /back location to.
	 */
	public static void setBackLocation(final Player player, final Location location) {
		if (isEssentialsLoaded())
			essentialsHook.setBackLocation(player.getName(), location);

		if (isCMILoaded())
			CMIHook.setLastTeleportLocation(player, location);
	}

	/**
	 * Sets the player's ignore status for the given target in CMI and Esse
	 *
	 * @param player the player whose ignore status you want to set.
	 * @param who    the target player who you want the player to ignore.
	 * @param ignore the state to set the player's ignore status to.
	 */
	public static void setIgnore(final UUID player, final UUID who, final boolean ignore) {
		if (isEssentialsLoaded())
			essentialsHook.setIgnore(player, who, ignore);

		if (isCMILoaded())
			CMIHook.setIgnore(player, who, ignore);
	}

	/**
	 * Return true if the player is ignoring another player in CMI or EssentialsX,
	 * or false if neither plugin is present.
	 *
	 * @param player the player to check.
	 * @param who    the target player to check.
	 * @return
	 */
	public static boolean isIgnoring(final UUID player, final UUID who) {
		ValidCore.checkBoolean(player != null, "Player to check ignore from cannot be null/empty");
		ValidCore.checkBoolean(who != null, "Player to check ignore to cannot be null/empty");

		return isEssentialsLoaded() ? essentialsHook.isIgnoring(player, who) : isCMILoaded() ? CMIHook.isIgnoring(player, who) : false;
	}

	/**
	 * Returns the colored nickname of the given recipient from CMI,
	 * EssentialsX or Nicky, or if it's a console, their name.
	 *
	 * @param player the player who's nickname you want to get.
	 * @return the nickname or null if the player is an NPC or does not have a nick
	 */
	public static String getNickOrNullColored(final Player player) {
		return getNickOrNull(player, false);
	}

	/**
	 * Returns the nickname, stripped of colors, for the given recipient from
	 * CMI, EssentialsX or Nicky, or if it's a console, their name.
	 *
	 * @param player the player whose nickname you want to get.
	 * @return the nickname or null if the player is an NPC or does not have an ick
	 */
	public static String getNickOrNullColorless(final Player player) {
		return getNickOrNull(player, true);
	}

	/*
	 * Returns the nickname for the given recipient from CMI, EssentialsX or
	 * Nicky, or if it's a console, their name.
	 */
	private static String getNickOrNull(@NonNull final Player player, final boolean stripColors) {
		if (isNPC(player))
			return null;

		final String nickyNick = isNickyLoaded() ? nickyHook.getNick(player) : null;
		final String essNick = isEssentialsLoaded() ? essentialsHook.getNick(player.getName()) : null;
		final String cmiNick = isCMILoaded() ? CMIHook.getNick(player) : null;

		final String nick = nickyNick != null ? nickyNick : cmiNick != null ? cmiNick : essNick != null ? essNick : null;

		return nick == null ? null : stripColors ? CompChatColor.stripColorCodes(nick) : nick;
	}

	/**
	 * Attempts to find a nickname from the given player name, defaulting to
	 * the given name if it's null. We only support CMI and EssentialsX.
	 *
	 * @param playerName the player name to use.
	 * @return
	 */
	public static String getNickFromName(final String playerName) {
		final String essNick = isEssentialsLoaded() ? essentialsHook.getNick(playerName) : null;
		final String cmiNick = isCMILoaded() ? CMIHook.getNick(playerName) : null;

		return cmiNick != null ? cmiNick : essNick != null ? essNick : playerName;
	}

	/**
	 * Sets the given player's nickname for CMI and EssentialsX.
	 *
	 * @param playerId the player whose nickname you want to set.
	 * @param nick     the nickname to set.
	 */
	public static void setNick(@NonNull final UUID playerId, String nick) {
		nick = SimpleComponent.fromMiniAmpersand(nick).toLegacySection(null, false);

		if (isEssentialsLoaded())
			essentialsHook.setNick(playerId, nick);

		if (isCMILoaded())
			CMIHook.setNick(playerId, nick);
	}

	/**
	 * Attempts to reverse lookup a player's name from their nickname.
	 * Only CMI and EssentialsX are supported.
	 *
	 * @param nick the nickname to use.
	 * @return
	 */
	public static String getNameFromNick(@NonNull final String nick) {
		final String essNick = isEssentialsLoaded() ? essentialsHook.getNameFromNick(nick) : nick;
		final String cmiNick = isCMILoaded() ? CMIHook.getNameFromNick(nick) : nick;

		return !essNick.equals(nick) && !"".equals(essNick) ? essNick : !cmiNick.equals(nick) && !"".equals(cmiNick) ? cmiNick : nick;
	}

	// ------------------------------------------------------------------------------------------------------------
	// EssentialsX
	// ------------------------------------------------------------------------------------------------------------

	/**
	 * Return the reply recipient for the given player, or null if it doesn't
	 * exist.
	 *
	 * @param player the player to check.
	 * @return
	 */
	public static Player getReplyTo(final Player player) {
		return isEssentialsLoaded() ? essentialsHook.getReplyTo(player.getName()) : null;
	}

	// ------------------------------------------------------------------------------------------------------------
	// Font images (ItemsAdder, Nexo, CraftEngine)
	// ------------------------------------------------------------------------------------------------------------

	/**
	 * Replace font images / emoji glyphs in the message via every loaded provider
	 * (ItemsAdder, Nexo, CraftEngine).
	 *
	 * @param component the message.
	 * @return
	 */
	public static SimpleComponent replaceFontImages(final SimpleComponent component) {
		return replaceFontImages(null, component);
	}

	/**
	 * Replace font images / emoji glyphs in the message via every loaded provider
	 * (ItemsAdder, Nexo, CraftEngine), gated by per-player permission where the
	 * provider supports it.
	 *
	 * @param player  the player to use.
	 * @param component the message.
	 * @return
	 */
	public static SimpleComponent replaceFontImages(final Player player, SimpleComponent component) {
		if (isItemsAdderLoaded())
			component = itemsAdderHook.replaceFontImages(player, component);

		if (isNexoLoaded())
			component = nexoHook.replaceFontImages(player, component);

		if (isCraftEngineLoaded())
			component = craftEngineHook.replaceFontImages(player, component);

		return component;
	}

	/**
	 * Replace font images / emoji glyphs in the message via every loaded provider
	 * (ItemsAdder, Nexo, CraftEngine).
	 *
	 * @param message the message.
	 * @return
	 */
	public static String replaceFontImagesLegacy(final String message) {
		return replaceFontImagesLegacy(null, message);
	}

	/**
	 * Replace font images / emoji glyphs in the message via every loaded provider
	 * (ItemsAdder, Nexo, CraftEngine), gated by per-player permission where the
	 * provider supports it.
	 *
	 * @param player  the player to use.
	 * @param message the message.
	 * @return
	 */
	public static String replaceFontImagesLegacy(final Player player, String message) {
		if (isItemsAdderLoaded())
			message = itemsAdderHook.replaceFontImagesLegacy(player, message);

		if (isNexoLoaded())
			message = nexoHook.replaceFontImagesLegacy(player, message);

		if (isCraftEngineLoaded())
			message = craftEngineHook.replaceFontImagesLegacy(player, message);

		return message;
	}

	/**
	 * Return true if the player may use the given Nexo glyph as gated by its
	 * per-glyph permission. Returns true for unknown glyph ids, for null players
	 * such as the console, while Nexo is still loading its content, or when
	 * Nexo is not installed.
	 *
	 * @param player  the player, null to always allow.
	 * @param glyphId the glyph id as written in a &lt;glyph:id&gt; or &lt;g:id&gt; tag.
	 * @return
	 */
	public static boolean canUseNexoGlyph(final Player player, @NonNull final String glyphId) {
		return !isNexoLoaded() || nexoHook.canUseGlyph(player, glyphId);
	}

	// ------------------------------------------------------------------------------------------------------------
	// Multiverse-Core
	// ------------------------------------------------------------------------------------------------------------

	/**
	 * Returns the world name's alias from Multiverse-Core.
	 *
	 * @param world the world to use.
	 * @return
	 */
	public static String getWorldAlias(final World world) {
		return isMultiverseCoreLoaded() ? multiverseHook.getWorldAlias(world.getName()) : world.getName();
	}

	// ------------------------------------------------------------------------------------------------------------
	// Towny
	// ------------------------------------------------------------------------------------------------------------

	/**
	 * Return the player's nation from Towny, or "" if it isn't loaded.
	 *
	 * @param player the player to check.
	 * @return
	 */
	public static String getNation(final Player player) {
		return isTownyLoaded() ? townyHook.getNationName(player) : "";
	}

	/**
	 * Return the player's town name from Towny, or "" if there is none.
	 *
	 * @param player the player to check.
	 * @return
	 */
	public static String getTownName(final Player player) {
		return isTownyLoaded() ? townyHook.getTownName(player) : "";
	}

	/**
	 * Return the online residents in the player's town, or an empty list.
	 *
	 * @param player the player's town to check.
	 * @return
	 */
	public static Collection<? extends Player> getTownResidentsOnline(final Player player) {
		return isTownyLoaded() ? townyHook.getTownResidentsOnline(player) : new ArrayList<>();
	}

	/**
	 * Return the online nation players in the player's nation, or an empty
	 * list.
	 *
	 * @param player the player's nation to check.
	 * @return
	 */
	public static Collection<? extends Player> getNationPlayersOnline(final Player player) {
		return isTownyLoaded() ? townyHook.getNationPlayersOnline(player) : new ArrayList<>();
	}

	/**
	 * Return the online nation players in the player's ally, or an empty list.
	 *
	 * @param player the player's ally to check.
	 * @return
	 */
	public static Collection<? extends Player> getAllyPlayersOnline(final Player player) {
		return isTownyLoaded() ? townyHook.getAllyPlayersOnline(player) : new ArrayList<>();
	}

	/**
	 * Return the town owner name at the given location, or null if there is none.
	 *
	 * @param location the location to check.
	 * @return
	 */
	public static String getTownOwner(final Location location) {
		return isTownyLoaded() ? townyHook.getTownOwner(location) : null;
	}

	/**
	 * Return the town name at the given location, or null if there is none.
	 *
	 * @param location the location to check.
	 * @return
	 */
	public static String getTown(final Location location) {
		return isTownyLoaded() ? townyHook.getTownName(location) : null;
	}

	/**
	 * Return a list of all loaded towns, or an empty list if there are none.
	 *
	 * @return
	 */
	public static List<String> getTowns() {
		return isTownyLoaded() ? townyHook.getTowns() : new ArrayList<>();
	}

	// ------------------------------------------------------------------------------------------------------------
	// Vault
	// ------------------------------------------------------------------------------------------------------------

	/**
	 * Return the player's prefix, or an empty string if they don't have one.
	 *
	 * @param player the player whose prefix you want to get.
	 * @return
	 */
	public static String getPlayerPrefix(@NonNull final Player player) {
		return isVaultLoaded() ? vaultHook.getPlayerPrefix(player) : "";
	}

	/**
	 * Return the player's suffix, or an empty string if they don't have one.
	 *
	 * @param player the player whose suffix you want to get.
	 * @return
	 */
	public static String getPlayerSuffix(@NonNull final Player player) {
		return isVaultLoaded() ? vaultHook.getPlayerSuffix(player) : "";
	}

	/**
	 * Return the player's permission group, or an empty string if they don't
	 * have one.
	 *
	 * @param player the player whose permission group you want to get.
	 * @return
	 */
	public static String getPlayerPermissionGroup(@NonNull final Player player) {
		return isVaultLoaded() ? vaultHook.getPlayerGroup(player) : "";
	}

	/**
	 * Return the player's balance from Vault (hooks into your economy plugin).
	 *
	 * @param player the player whose balance you want to get.
	 * @return
	 */
	public static double getBalance(@NonNull final Player player) {
		return isVaultLoaded() ? vaultHook.getBalance(player) : 0;
	}

	/**
	 * Return the singular currency name, or empty if Vault isn't loaded.
	 *
	 * @return
	 */
	public static String getCurrencySingular() {
		return isVaultLoaded() ? vaultHook.getCurrencyNameSG() : "";
	}

	/**
	 * Return the plural currency name, or empty if Vault isn't loaded.
	 *
	 * @return
	 */
	public static String getCurrencyPlural() {
		return isVaultLoaded() ? vaultHook.getCurrencyNamePL() : "";
	}

	/**
	 * Takes the given amount of money from the player if Vault is installed.
	 *
	 * @param player the player to take the money from.
	 * @param amount the amount of money to take.
	 */
	public static void withdraw(final Player player, final double amount) {
		if (isVaultLoaded())
			vaultHook.withdraw(player, amount);
	}

	/**
	 * Gives the given amount of money to the player if Vault is installed.
	 *
	 * @param player the player to give the money to.
	 * @param amount the amount of money to give.
	 */
	public static void deposit(final Player player, final double amount) {
		if (isVaultLoaded())
			vaultHook.deposit(player, amount);
	}

	/**
	 * Checks if the given player name has a certain permission using Vault,
	 * throwing an error if Vault is not present.
	 *
	 * @param offlinePlayer the player to check.
	 * @param perm          the permission to check.
	 *
	 * @return
	 */
	public static boolean hasVaultPermission(final OfflinePlayer offlinePlayer, final String perm) {
		ValidCore.checkBoolean(isVaultLoaded(), "hasVaultPermission called - Please install Vault to enable this functionality!");

		return vaultHook.hasPerm(offlinePlayer, perm);
	}

	/**
	 * Checks if the given command sender has the given permission.
	 *
	 * You are advised to do the following checks beforehand,
	 * this method does not have them for maximum performance:
	 *
	 * **SENDER AND PERMISSION MUST NOT BE NULL**
	 * **VAULT MUST BE INSTALLED**
	 *
	 * Returns NULL if Vault could not connect to a compatible Permission plugin.
	 * Returns TRUE or FALSE depending on the result of the Vault check.
	 * Returns FALSE on exception and fails silently by printing the error to the console.
	 *
	 * @param player
	 * @param permission
	 * @return
	 */
	public static Boolean hasVaultPermissionFast(final Player player, final String permission) {
		return vaultHook.hasPerm(player, permission);
	}

	/**
	 * Returns the player's primary permission group using Vault, or an empty
	 * string if they don't have one.
	 *
	 * @param player the player to check.
	 * @return
	 */
	public static String getPlayerPrimaryGroup(final Player player) {
		return isVaultLoaded() ? vaultHook.getPrimaryGroup(player) : "";
	}

	/**
	 * Returns the player's primary permission group using Vault, or an empty
	 * string if they don't have one.
	 *
	 * @param player the player to check.
	 * @return
	 */
	public static String getPlayerPrimaryGroup(final OfflinePlayer player) {
		return isVaultLoaded() ? vaultHook.getPrimaryGroup(player) : "";
	}

	/**
	 * Returns true if Vault was able to find a suitable chat plugin to hook
	 * into.
	 *
	 * @return
	 */
	public static boolean isChatIntegrated() {
		return isVaultLoaded() ? vaultHook.isChatIntegrated() : false;
	}

	/**
	 * Returns true if Vault was able to find a suitable economy plugin to
	 * hook into.
	 *
	 * @return
	 */
	public static boolean isEconomyIntegrated() {
		return isVaultLoaded() ? vaultHook.isEconomyIntegrated() : false;
	}

	/**
	 * Updates the Vault service providers.
	 *
	 * @deprecated internal use only.
	 */
	@Deprecated
	public static void updateVaultIntegration() {
		if (isVaultLoaded())
			vaultHook.setIntegration();
	}

	// ------------------------------------------------------------------------------------------------------------
	// PlaceholderAPI and MVdWPlaceholderAPI
	// ------------------------------------------------------------------------------------------------------------

	/**
	 * Uses PlaceholderAPI and MVdWPlaceholderAPI to replace placeholders in a
	 * message.
	 *
	 * @param player  the player to parse the placeholders against.
	 * @param message the message to parse the placeholders in.
	 *
	 * @deprecated MvdwPlaceholderAPI support is deprecated
	 * @return
	 */
	@Deprecated
	public static String replacePlaceholders(final OfflinePlayer player, String message) {
		if (message == null || "".equals(message.trim()))
			return message;

		message = isPlaceholderAPILoaded() ? placeholderAPIHook.replacePlaceholders(player, message) : message;
		message = isMVdWPlaceholderAPILoaded() ? MVdWPlaceholderHook.replacePlaceholders(player, message) : message;

		return message;
	}

	/**
	 * Uses PlaceholderAPI to replace the given variable in a message.
	 *
	 * @param player
	 * @param variable the full variable incl. plugin identifier, i.e. player_ping or chatcontrol_player_channels
	 *
	 * @return the value or null if not found or PAPI not installed
	 */
	public static String getPlaceholderAPIValue(final OfflinePlayer player, final String variable) {
		return isPlaceholderAPILoaded() ? placeholderAPIHook.getValue(player, variable) : null;
	}

	/**
	 * Reloads PlaceholderAPI hooks. We cache them for performance reasons as
	 * each fresh lookup takes ~0.03ms which can easily 100x for long formats
	 * such as those in ChatControl.
	 *
	 * @deprecated internal use only
	 */
	@Deprecated
	public static void reloadPlaceholderAPIHooks() {
		if (isPlaceholderAPILoaded())
			placeholderAPIHook.reloadHooks();
	}

	/**
	 * Uses PlaceholderAPI to replace relational placeholders in a message.
	 *
	 * @param one     the first player to compare.
	 * @param two     the second player to compare.
	 * @param message the message to parse the placeholders in.
	 * @return
	 */
	public static String replaceRelationPlaceholders(final Player one, final Player two, final String message) {
		if (message == null || "".equals(message.trim()))
			return message;

		return isPlaceholderAPILoaded() ? placeholderAPIHook.replaceRelationPlaceholders(one, two, message) : message;
	}

	/**
	 * Quick test for whether a string can possibly contain a PlaceholderAPI
	 * relational placeholder, mirroring {@link Variables#BRACKET_REL_VARIABLE_PATTERN}.
	 *
	 * @param message
	 * @return
	 */
	public static boolean hasRelationPlaceholder(final String message) {
		return message != null && (message.contains("{rel_") || message.contains("(rel_") || message.contains("%rel_"));
	}

	/**
	 * Uses PlaceholderAPI to replace relational placeholders in a message.
	 *
	 * @param one
	 * @param two
	 * @param component
	 * @return
	 */
	public static SimpleComponent replaceRelationPlaceholders(final FoundationPlayer one, final FoundationPlayer two, final SimpleComponent component) {
		return isPlaceholderAPILoaded() ? placeholderAPIHook.replaceRelationPlaceholders(one, two, component) : component;
	}

	// ------------------------------------------------------------------------------------------------------------
	// Factions
	// ------------------------------------------------------------------------------------------------------------

	/**
	 * Get all loaded Factions, or null if there are none.
	 *
	 * @return
	 */
	public static Collection<String> getFactions() {
		return isFactionsLoaded() ? factionsHook.getFactions() : null;
	}

	/**
	 * Return the player's faction, or null if they don't have one.
	 *
	 * @param player the player to check.
	 * @return
	 */
	public static String getFaction(final Player player) {
		return isFactionsLoaded() ? factionsHook.getFaction(player) : null;
	}

	/**
	 * Return the players in the player's faction, or empty if there are none.
	 *
	 * @param player the player's faction to check.
	 * @return
	 */
	public static Collection<? extends Player> getOnlineFactionPlayers(final Player player) {
		return isFactionsLoaded() ? factionsHook.getSameFactionPlayers(player) : new ArrayList<>();
	}

	/**
	 * Return the players in the player's faction ally list, or empty if there are none.
	 *
	 * @param player the player's faction to check.
	 * @param relation
	 * @return
	 */
	public static Collection<? extends Player> getRelatedFactionPlayers(final Player player, String relation) {
		return isFactionsLoaded() ? factionsHook.getRelatedFactionPlayers(player, relation) : new ArrayList<>();
	}

	/**
	 * Return a faction name at the given location, or null if there is none.
	 *
	 * @param location the location to check.
	 * @return
	 */
	public static String getFaction(final Location location) {
		return isFactionsLoaded() ? factionsHook.getFaction(location) : null;
	}

	/**
	 * Return the faction owner's name at the given location, or null if there
	 * is none.
	 *
	 * @param location the location to check.
	 * @return
	 */
	public static String getFactionOwner(final Location location) {
		return isFactionsLoaded() ? factionsHook.getFactionOwner(location) : null;
	}

	// ------------------------------------------------------------------------------------------------------------
	// LWC
	// ------------------------------------------------------------------------------------------------------------

	/**
	 * Return the owner of the given block in LWC, or null if there is none.
	 *
	 * @param block the block to check.
	 * @return
	 */
	public static String getLWCOwner(final Block block) {
		return isLWCLoaded() ? lwcHook.getOwner(block) : null;
	}

	// ------------------------------------------------------------------------------------------------------------
	// Lockette Pro
	// ------------------------------------------------------------------------------------------------------------

	/**
	 * Return if the given player owns the given block from Lockette Pro.
	 *
	 * @param block  the block to check.
	 * @param player the player to check.
	 * @return
	 */
	public static boolean isLocketteOwner(final Block block, final Player player) {
		return isLocketteProLoaded() ? locketteProHook.isOwner(block, player) : false;
	}

	// ------------------------------------------------------------------------------------------------------------
	// Residence
	// ------------------------------------------------------------------------------------------------------------

	/**
	 * Return a list of Residences, or an empty list if there are none.
	 *
	 * @return
	 */
	public static Collection<String> getResidences() {
		return isResidenceLoaded() ? residenceHook.getResidences() : new ArrayList<>();
	}

	/**
	 * Get the Residence name at the given location, or null if there is none.
	 *
	 * @param location the location to check.
	 * @return
	 */
	public static String getResidence(final Location location) {
		return isResidenceLoaded() ? residenceHook.getResidence(location) : null;
	}

	/**
	 * Get the Residence owner at the given location, or null if there is none.
	 *
	 * @param location the location to check.
	 * @return
	 */
	public static String getResidenceOwner(final Location location) {
		return isResidenceLoaded() ? residenceHook.getResidenceOwner(location) : null;
	}

	// ------------------------------------------------------------------------------------------------------------
	// WorldGuard
	// ------------------------------------------------------------------------------------------------------------

	/**
	 * Return a list of regions at the given location, or an empty list if
	 * there are none.
	 *
	 * @param loc the location to check.
	 * @return
	 */
	public static List<String> getRegions(final Location loc) {
		return isWorldGuardLoaded() ? worldguardHook.getRegionsAt(loc) : new ArrayList<>();
	}

	/**
	 * Return a list of loaded regions, or an empty list if there are none.
	 *
	 * @return
	 */
	public static List<String> getRegions() {
		return isWorldGuardLoaded() ? worldguardHook.getAllRegions() : new ArrayList<>();
	}

	/**
	 * Get our representation of a WorldGuard region by its name, or null if
	 * there are none.
	 *
	 * @param name the name to use.
	 * @return
	 */
	public static Region getRegion(final String name) {
		return isWorldGuardLoaded() ? worldguardHook.getRegion(name) : null;
	}

	// ------------------------------------------------------------------------------------------------------------
	// PlotSquared
	// ------------------------------------------------------------------------------------------------------------

	/**
	 * Get a list of players inside a plot, or empty if the plugin isn't loaded.
	 *
	 * @param players the player's location to check for players.
	 * @return
	 */
	public static Collection<? extends Player> getPlotPlayers(final Player players) {
		return isPlotSquaredLoaded() ? plotSquaredHook.getPlotPlayers(players) : new ArrayList<>();
	}

	// ------------------------------------------------------------------------------------------------------------
	// Citizens
	// ------------------------------------------------------------------------------------------------------------

	/**
	 * Return true if the entity is a Citizens NPC.
	 *
	 * @param entity the entity to check.
	 * @return
	 */
	public static boolean isNPC(final Entity entity) {
		return isCitizensLoaded() ? citizensHook.isNPC(entity) : false;
	}

	/**
	 * Return the target of the entity.
	 *
	 * @param entity the entity to check.
	 * @return
	 */
	public static Entity getNPCTarget(final Entity entity) {
		return isCitizensLoaded() ? citizensHook.getNPCTarget(entity) : null;
	}

	/**
	 * Attemps to destroy entity, if it is a Citizens NPC.
	 *
	 * @param entity
	 */
	public static void destroyNPC(final Entity entity) {
		if (isCitizensLoaded())
			citizensHook.destroyNPC(entity);
	}

	/**
	 * Adds behaviors to a Citizens NPC, supporting both modern (BehaviorController) and legacy (GoalController) Citizens API.
	 *
	 * @param npc the NPC object
	 * @param behaviors the Behavior instances to add
	 */
	public static void addNPCBehaviors(final Object npc, final Object... behaviors) {
		if (isCitizensLoaded())
			citizensHook.addBehaviors(npc, behaviors);
	}

	/**
	 * Clears all behaviors from a Citizens NPC, supporting both modern and legacy Citizens API.
	 *
	 * @param npc the NPC object
	 */
	public static void clearNPCBehaviors(final Object npc) {
		if (isCitizensLoaded())
			citizensHook.clearBehaviors(npc);
	}

	// ------------------------------------------------------------------------------------------------------------
	// DiscordSRV
	// ------------------------------------------------------------------------------------------------------------

	/**
	 * Return all linked Discord channels. You can link those in the config.yml
	 * of DiscordSRV.
	 *
	 * @return the linked channels, or an empty set if DiscordSRV is not loaded.
	 */
	public static Set<String> getDiscordChannels() {
		return isDiscordSRVLoaded() ? discordSRVHook.getChannels() : new HashSet<>();
	}

	/**
	 * Sends a message from the given sender to a certain channel on Discord
	 * using DiscordSRV.
	 * <p>
	 * Enhanced functionality is available if the sender is a player.
	 *
	 * @param sender  the sender to send the message from.
	 * @param channel the channel to send the message in.
	 * @param message the message to send.
	 */
	public static void sendDiscordMessage(final CommandSender sender, final String channel, @NonNull final String message) {
		if (isDiscordSRVLoaded())
			try {
				discordSRVHook.sendMessage(sender, channel, message);

			} catch (final LinkageError ex) {
				Common.logTimed(60 * 60, "Unable to send Discord message, is DiscordSRV up to date? Error: " + ex.getMessage() + ". This message only shows once per hour.");
			}
	}

	/**
	 * Send a message to a Discord channel if DiscordSRV is installed.
	 *
	 * @param channel the channel to send the message in, either a game channel name
	 *                linked in DiscordSRV's config.yml or a raw Discord channel ID.
	 * @param message the message to send.
	 */
	public static void sendDiscordMessage(@NonNull final String channel, @NonNull final String message) {
		if (isDiscordSRVLoaded())
			try {
				discordSRVHook.sendMessage(channel, message);

			} catch (final LinkageError ex) {
				Common.logTimed(60 * 60, "Unable to send Discord message, is DiscordSRV up to date? Error: " + ex.getMessage() + ". This message only shows once per hour.");
			}
	}

	/**
	 * Send a message to a Discord channel by ID if DiscordSRV is installed.
	 *
	 * @param channelId the channel id to send the message in.
	 * @param message the message to send.
	 */
	public static void sendDiscordMessage(final long channelId, @NonNull final String message) {
		if (isDiscordSRVLoaded())
			try {
				discordSRVHook.sendMessage(channelId, message);

			} catch (final LinkageError ex) {
				Common.logTimed(60 * 60, "Unable to send Discord message, is DiscordSRV up to date? Error: " + ex.getMessage() + ". This message only shows once per hour.");
			}
	}
}

// ------------------------------------------------------------------------------------------------------------
//
// Below are the individual classes responsible for hooking into third party plugins
// and getting data from them. Due to often changes we do not keep these documented.
//
// ------------------------------------------------------------------------------------------------------------

class AdvancedVanishHook {

	boolean isVanished(final Player player) {
		final Class<?> clazz = ReflectionUtil.lookupClass("me.quantiom.advancedvanish.util.AdvancedVanishAPI");
		final Object instance = ReflectionUtil.getStaticFieldContent(clazz, "INSTANCE");

		final Method isPlayerVanished = ReflectionUtil.getMethod(clazz, "isPlayerVanished", Player.class);

		return ReflectionUtil.invoke(isPlayerVanished, instance, player);
	}

	void setVanished(final Player player, final boolean vanished) {
		final Class<?> clazz = ReflectionUtil.lookupClass("me.quantiom.advancedvanish.util.AdvancedVanishAPI");
		final Object instance = ReflectionUtil.getStaticFieldContent(clazz, "INSTANCE");

		if (vanished) {
			if (!this.isVanished(player)) {
				final Method vanishPlayer = ReflectionUtil.getMethod(clazz, "vanishPlayer", Player.class, boolean.class);

				ReflectionUtil.invoke(vanishPlayer, instance, player, false);
			}

		} else if (this.isVanished(player)) {
			final Method unVanishPlayer = ReflectionUtil.getMethod(clazz, "unVanishPlayer", Player.class, boolean.class);

			ReflectionUtil.invoke(unVanishPlayer, instance, player, false);
		}
	}
}

class AuthMeHook {

	private final Object instance;
	private final Method isAuthenticated;

	AuthMeHook() {
		final Class<?> apiClass = ReflectionUtil.lookupClass("fr.xephi.authme.api.v3.AuthMeApi");
		final Method getInstance = ReflectionUtil.getMethod(apiClass, "getInstance");

		this.instance = ReflectionUtil.invokeStatic(getInstance);
		this.isAuthenticated = ReflectionUtil.getMethod(apiClass, "isAuthenticated", Player.class);
	}

	boolean isLogged(final Player player) {
		return ReflectionUtil.invoke(this.isAuthenticated, this.instance, player);
	}
}

class EssentialsHook {

	private final Essentials ess;

	EssentialsHook() {
		this.ess = (Essentials) Bukkit.getPluginManager().getPlugin("Essentials");
	}

	boolean hasGodMode(final Player player) {
		final User user = this.getUser(player.getName());

		return user != null ? user.isGodModeEnabled() : false;
	}

	void setGodMode(final Player player, final boolean godMode) {
		final User user = this.getUser(player.getName());

		if (user != null)
			user.setGodModeEnabled(godMode);
	}

	void setIgnore(final UUID player, final UUID toIgnore, final boolean ignore) {
		try {
			final com.earth2me.essentials.User user = this.ess.getUser(player);
			final com.earth2me.essentials.User toIgnoreUser = this.ess.getUser(toIgnore);

			if (toIgnoreUser != null)
				user.setIgnoredPlayer(toIgnoreUser, ignore);

		} catch (final Throwable t) {
		}
	}

	boolean isIgnoring(final UUID player, final UUID ignoringPlayer) {
		try {
			final com.earth2me.essentials.User user = this.ess.getUser(player);
			final com.earth2me.essentials.User ignored = this.ess.getUser(ignoringPlayer);

			return user != null && ignored != null && user.isIgnoredPlayer(ignored);

		} catch (final Throwable t) {
			return false;
		}
	}

	boolean isAfk(final String playerName) {
		final IUser user = this.getUser(playerName);

		return user != null ? user.isAfk() : false;
	}

	String getAfkMessage(final String playerName) {
		try {
			final IUser user = this.getUser(playerName);

			return user != null ? user.getAfkMessage() : null;
		} catch (final NoSuchMethodError ex) {
			return null;
		}
	}

	boolean isVanished(final String playerName) {
		final IUser user = this.getUser(playerName);

		return user != null ? user.isVanished() : false;
	}

	void setVanished(final String playerName, final boolean vanished) {
		final IUser user = this.getUser(playerName);

		if (user != null && user.isVanished() != vanished)
			user.setVanished(false);
	}

	boolean isMuted(final String playerName) {
		final com.earth2me.essentials.User user = this.getUser(playerName);

		return user != null ? user.isMuted() : false;
	}

	boolean isMuted(final UUID uniqueId) {
		final com.earth2me.essentials.User user = this.getUser(uniqueId);

		return user != null ? user.isMuted() : false;
	}

	Player getReplyTo(final String recipient) {
		final User user = this.getUser(recipient);

		if (user == null)
			return null;

		String replyPlayer = null;

		try {
			replyPlayer = user.getReplyRecipient().getName();

		} catch (final Throwable ex) {
			try {
				final Method getReplyTo = ReflectionUtil.getMethod(user.getClass(), "getReplyTo");

				if (getReplyTo != null) {
					final CommandSource commandSource = ReflectionUtil.invoke(getReplyTo, user);

					replyPlayer = commandSource == null ? null : commandSource.getPlayer().getName();
				}

			} catch (final Throwable t) {
				replyPlayer = null;
			}
		}

		final Player bukkitPlayer = replyPlayer == null ? null : Bukkit.getPlayer(replyPlayer);

		if (bukkitPlayer != null && bukkitPlayer.isOnline())
			return bukkitPlayer;

		return null;
	}

	String getNick(final String player) {
		final User user = this.getUser(player);

		if (user == null)
			return player;

		final String nick = user.getNickname();
		return nick == null || nick.isEmpty() ? null : nick;
	}

	void setNick(final UUID uniqueId, final String nick) {
		final User user = this.getUser(uniqueId);

		if (user != null) {
			final SimpleComponent nickComponent = SimpleComponent.fromMiniSection(nick);
			final boolean isEmpty = nick == null || nickComponent.toPlain().replace(" ", "").isEmpty();

			user.setNickname(isEmpty ? null : nick.trim());
		}
	}

	String getNameFromNick(String maybeNick) {
		maybeNick = SimpleComponent.fromMiniAmpersand(maybeNick).toPlain(null).toLowerCase();

		final UserMap users = this.ess.getUserMap();

		if (users != null)
			for (final UUID userId : users.getAllUniqueUsers()) {
				final User user = users.getUser(userId);

				if (user != null && user.getNickname() != null && CompChatColor.stripColorCodes(user.getNickname()).toLowerCase().equals(maybeNick))
					return CommonCore.getOrDefault(user.getName(), maybeNick);
			}

		return maybeNick;
	}

	void setBackLocation(final String player, final Location loc) {
		final User user = this.getUser(player);

		if (user != null)
			try {
				user.setLastLocation(loc);

			} catch (final Throwable t) {
			}
	}

	private User getUser(final String name) {
		User user = null;

		try {
			user = this.ess.getUser(name);
		} catch (final Throwable t) {
		}

		if (user != null)
			return user;

		if (this.ess.getUserMap() == null)
			return null;

		try {
			user = this.ess.getUserMap().getUser(name);
		} catch (final Throwable t) {
		}

		if (user != null)
			return user;

		try {
			final Method getUserFromBukkit = ReflectionUtil.getMethod(this.ess.getUserMap().getClass(), "getUserFromBukkit", String.class);

			if (getUserFromBukkit == null)
				user = this.ess.getUser(name);
			else
				user = ReflectionUtil.invoke(getUserFromBukkit, this.ess.getUserMap(), name);

		} catch (final Throwable ex) {
		}

		return user;
	}

	private User getUser(final UUID uniqueId) {
		if (this.ess.getUserMap() == null)
			return null;

		User user = null;

		try {
			user = this.ess.getUserMap().getUser(uniqueId);
		} catch (final Throwable t) {
		}

		if (user == null)
			try {
				user = this.ess.getUser(uniqueId);
			} catch (final Throwable ex) {
			}

		return user;
	}

}

class MultiverseHook {

	private Object legacyWorldManager;
	private Method legacyGetMVWorld;
	private Method legacyGetColoredWorldString;

	MultiverseHook() {
		final Plugin plugin = Bukkit.getPluginManager().getPlugin("Multiverse-Core");

		// Also support generations 2, 3, 4 give the api there didnt change much
		if (plugin != null && !plugin.getDescription().getVersion().startsWith("5")) {
			try {
				this.legacyWorldManager = plugin.getClass().getMethod("getMVWorldManager").invoke(plugin);
				this.legacyGetMVWorld = this.legacyWorldManager.getClass().getMethod("getMVWorld", String.class);

				final Class<?> mvWorld = Class.forName("com.onarandombox.MultiverseCore.api.MultiverseWorld");
				this.legacyGetColoredWorldString = mvWorld.getMethod("getColoredWorldString");

			} catch (final ReflectiveOperationException ex) {
				CommonCore.warning("Unable to hook into legacy Multiverse-Core 4. The plugin will continue normally, but world aliases will default to world names.");

				ex.printStackTrace();
			}
		}
	}

	String getWorldAlias(final String worldName) {
		if (this.legacyWorldManager != null) {
			try {
				final Object mvWorld = this.legacyGetMVWorld.invoke(this.legacyWorldManager, worldName);

				if (mvWorld != null)
					return (String) this.legacyGetColoredWorldString.invoke(mvWorld);

			} catch (final ReflectiveOperationException ex) {
				// Keep the world name out of the throttled line, logTimed caches by the whole string
				CommonCore.logTimed(60 * 60, "Unable to get world aliases from legacy Multiverse-Core 4, is it up to date? Error: " + CommonCore.getRootCause(ex)
						+ ". World names are shown instead. This message only shows once per hour.");
			}

			return worldName;
		}

		final MultiverseCoreApi api = MultiverseCoreApi.get();
		final Option<MultiverseWorld> worldOption = api.getWorldManager().getWorld(worldName);

		if (!worldOption.isEmpty()) {
			final MultiverseWorld world = worldOption.get();

			return world.getAliasOrName();
		}

		return worldName;
	}
}

class TownyHook {

	Collection<? extends Player> getTownResidentsOnline(final Player pl) {
		final List<Player> recipients = new ArrayList<>();
		final String playersTown = this.getTownName(pl);

		if (!playersTown.isEmpty())
			for (final Player online : Remain.getOnlinePlayers())
				if (playersTown.equals(this.getTownName(online)))
					recipients.add(online);

		return recipients;
	}

	Collection<? extends Player> getNationPlayersOnline(final Player pl) {
		final List<Player> recipients = new ArrayList<>();
		final String playerNation = this.getNationName(pl);

		if (!playerNation.isEmpty())
			for (final Player online : Remain.getOnlinePlayers())
				if (playerNation.equals(this.getNationName(online)))
					recipients.add(online);

		return recipients;
	}

	Collection<? extends Player> getAllyPlayersOnline(final Player pl) {
		final List<Player> recipients = new ArrayList<>();
		final Resident resident = this.getResident(pl);

		if (resident != null)
			for (final Player online : Remain.getOnlinePlayers()) {
				final Resident otherResident = this.getResident(online);

				if (otherResident != null && otherResident.isAlliedWith(resident))
					recipients.add(online);
			}

		return recipients;
	}

	String getTownName(final Player pl) {
		final Town t = this.getTown(pl);

		return t != null ? t.getName() : "";
	}

	String getNationName(final Player pl) {
		final Nation n = this.getNation(pl);

		return n != null ? n.getName() : "";
	}

	List<String> getTowns() {
		try {
			//import com.palmergames.bukkit.towny.object.TownyUniverse;

			return CommonCore.convertList(TownyUniverse.getInstance().getTowns(), Town::getName);

		} catch (final Throwable e) {
			return new ArrayList<>();
		}
	}

	String getTownName(final Location loc) {
		final Town town = this.getTown(loc);

		return town != null ? town.getName() : null;
	}

	private Town getTown(final Location loc) {
		try {
			final WorldCoord worldCoord = WorldCoord.parseWorldCoord(loc);
			final TownBlock townBlock = TownyUniverse.getInstance().getTownBlock(worldCoord);

			return townBlock != null ? townBlock.getTown() : null;

		} catch (final Throwable e) {
			return null;
		}
	}

	String getTownOwner(final Location loc) {
		try {
			final Town town = this.getTown(loc);

			return town != null ? town.getMayor().getName() : null;

		} catch (final Throwable e) {
			return null;
		}
	}

	private Nation getNation(final Player pl) {
		final Town town = this.getTown(pl);

		try {
			return town.getNation();

		} catch (final Throwable ex) {
			return null;
		}
	}

	private Town getTown(final Player pl) {
		final Resident res = this.getResident(pl);

		try {
			return res.getTown();

		} catch (final Throwable ex) {
			return null;
		}
	}

	private Resident getResident(final Player player) {
		try {
			return TownyUniverse.getInstance().getResident(player.getName());

		} catch (final Throwable e) {
			return null;
		}
	}
}

class VaultHook {

	private Chat chat;
	private Economy economy;
	private Permission permissions;

	VaultHook() {
		this.setIntegration();
	}

	void setIntegration() {
		final RegisteredServiceProvider<Economy> economyProvider = Bukkit.getServicesManager().getRegistration(Economy.class);
		final RegisteredServiceProvider<Chat> chatProvider = Bukkit.getServicesManager().getRegistration(Chat.class);
		final RegisteredServiceProvider<Permission> permProvider = Bukkit.getServicesManager().getRegistration(Permission.class);

		if (economyProvider != null)
			this.economy = economyProvider.getProvider();

		if (chatProvider != null)
			this.chat = chatProvider.getProvider();

		if (permProvider != null)
			this.permissions = permProvider.getProvider();
	}

	boolean isChatIntegrated() {
		return this.chat != null;
	}

	boolean isEconomyIntegrated() {
		return this.economy != null;
	}

	// ------------------------------------------------------------------------------
	// Economy
	// ------------------------------------------------------------------------------

	String getCurrencyNameSG() {
		return this.economy != null ? CommonCore.getOrEmpty(this.economy.currencyNameSingular()) : "Money";
	}

	String getCurrencyNamePL() {
		return this.economy != null ? CommonCore.getOrEmpty(this.economy.currencyNamePlural()) : "Money";
	}

	double getBalance(final Player player) {
		return this.economy != null ? this.economy.getBalance(player) : -1;
	}

	void withdraw(final Player player, final double amount) {
		if (this.economy != null)
			try {
				this.economy.withdrawPlayer(player.getName(), amount);

			} catch (final RuntimeException ex) {
				CommonCore.warning("Failed to withdraw " + amount + " from " + player.getName() + " with Vault, is the economy plugin running correctly?");

				ex.printStackTrace();
			}
	}

	void deposit(final Player player, final double amount) {
		if (this.economy != null)
			try {
				this.economy.depositPlayer(player.getName(), amount);

			} catch (final RuntimeException ex) {
				CommonCore.warning("Failed to deposit " + amount + " to " + player.getName() + " with Vault, is the economy plugin running correctly?");

				ex.printStackTrace();
			}
	}

	// ------------------------------------------------------------------------------
	// Permissions
	// ------------------------------------------------------------------------------

	Boolean hasPerm(final Player player, final String permission) {
		if (this.permissions == null)
			return null;

		try {
			return this.permissions.playerHas((World) null, player.getName(), permission);

		} catch (final Throwable t) {

			// Ignore non player entities and those disconnected
			if (player.isOnline())
				CommonCore.logTimed(60 * 60,
						"SEVERE: Unable to ask Vault plugin if " + player.getName() + " has '" + permission + "' permission, returning false. "
								+ "This error only shows every 60 minutes. "
								+ "Run /vault-info and check if your permissions plugin is running correctly.");

			return false;
		}
	}

	Boolean hasPerm(@NonNull final OfflinePlayer player, final String perm) {
		try {
			return this.permissions != null ? perm != null ? this.permissions.playerHas((String) null, player, perm) : true : null;

		} catch (final Throwable t) {

			// Ignore non player entities and those disconnected
			if (player.isOnline())
				CommonCore.logTimed(60 * 60,
						"SEVERE: Unable to ask Vault plugin if " + player.getName() + " has " + perm + " permission, returning false. "
								+ "This error only shows every 60 minutes. "
								+ "Run /vault-info and check if your permissions plugin is running correctly.");

			return false;
		}
	}

	Boolean hasPerm(@NonNull final String player, final String perm) {
		try {
			return this.permissions != null ? perm != null ? this.permissions.has((String) null, player, perm) : true : null;
		} catch (final RuntimeException t) {
			return false; // No supported plugin installed.
		}
	}

	Boolean hasPerm(@NonNull final String world, @NonNull final String player, final String perm) {
		try {
			return this.permissions != null ? perm != null ? this.permissions.has(world, player, perm) : true : null;
		} catch (final RuntimeException t) {
			return false; // No supported plugin installed.
		}
	}

	String getPrimaryGroup(final Player player) {
		try {
			return this.permissions != null ? this.permissions.getPrimaryGroup(player) : "";

		} catch (final RuntimeException t) {
			return ""; // No supported plugin installed.
		}
	}

	String getPrimaryGroup(final OfflinePlayer player) {
		try {
			return this.permissions != null ? this.permissions.getPrimaryGroup((String) null, player) : "";

		} catch (final RuntimeException t) {
			return ""; // No supported plugin installed.
		}
	}

	// ------------------------------------------------------------------------------
	// Prefix / Suffix
	// ------------------------------------------------------------------------------

	String getPlayerPrefix(final Player player) {
		try {
			return this.lookupVault(player, VaultPart.PREFIX);
		} catch (final RuntimeException t) {
			return ""; // No supported plugin installed.
		}
	}

	String getPlayerSuffix(final Player player) {
		try {
			return this.lookupVault(player, VaultPart.SUFFIX);
		} catch (final RuntimeException t) {
			return ""; // No supported plugin installed.
		}
	}

	String getPlayerGroup(final Player player) {
		try {
			return this.lookupVault(player, VaultPart.GROUP);
		} catch (final RuntimeException t) {
			return ""; // No supported plugin installed.
		}
	}

	private String lookupVault(final Player player, final VaultPart vaultPart) {
		if (this.chat == null)
			return "";

		final String[] groups = this.chat.getPlayerGroups(player);
		String fallback = vaultPart == VaultPart.PREFIX ? this.chat.getPlayerPrefix(player) : vaultPart == VaultPart.SUFFIX ? this.chat.getPlayerSuffix(player) : groups != null && groups.length > 0 ? groups[0] : "";

		if (fallback == null)
			fallback = "";

		if (vaultPart == VaultPart.PREFIX || vaultPart == VaultPart.SUFFIX)
			return fallback;

		final List<String> list = new ArrayList<>();

		if (!fallback.isEmpty())
			list.add(fallback);

		if (groups != null)
			for (final String group : groups) {
				final String part = vaultPart == VaultPart.PREFIX ? this.chat.getGroupPrefix(player.getWorld(), group) : vaultPart == VaultPart.SUFFIX ? this.chat.getGroupSuffix(player.getWorld(), group) : group;

				if (part != null && !part.isEmpty() && !list.contains(part))
					list.add(part);
			}

		return CommonCore.join(list, vaultPart == VaultPart.GROUP ? ", " : "");
	}

	enum VaultPart {
		PREFIX,
		SUFFIX,
		GROUP,
	}
}

final class PlaceholderAPIHook {

	private final FoundationPlaceholderAPIInjector injector;
	private final Set<String> skippedExpansions = ConcurrentHashMap.newKeySet();
	private Map<String, Object> hooks;

	PlaceholderAPIHook() {
		this.injector = new FoundationPlaceholderAPIInjector();

		try {
			this.injector.register();

		} catch (final Throwable throwable) {
			CommonCore.warning("Failed to inject our variables into PlaceholderAPI! This is NOT OUR BUG, check if PlaceholderAPI is loaded properly.");

			throwable.printStackTrace();
		}
	}

	void unregister() {
		if (this.injector != null)
			try {
				this.injector.unregister();

			} catch (final Throwable t) {
				// Silence, the plugin probably got removed in the meantime.
			}
	}

	String replacePlaceholders(final OfflinePlayer player, final String msg) {
		try {
			return this.setPlaceholders(player, msg);

		} catch (final Throwable t) {
			CommonCore.error(t,
					"PlaceholderAPI failed to replace variables!",
					"Player: " + (player == null ? "none" : player.getName()),
					"Message: " + msg,
					"Error: {error}");

			return msg;
		}
	}

	private Map<String, Object> getHooks() {
		if (this.hooks == null)
			this.reloadHooks();

		return this.hooks;
	}

	void reloadHooks() {
		this.hooks = new HashMap<>();

		final Collection<PlaceholderExpansion> expansions;

		try {
			expansions = PlaceholderAPIPlugin.getInstance().getLocalExpansionManager().getExpansions();

		} catch (final Throwable ex) {
			// Plugin deleted during reload

			return;
		}

		// MineAcademy edit: Case insensitive
		for (final PlaceholderExpansion expansion : expansions) {
			if (expansion == null)
				continue;

			final String expansionClass = expansion.getClass().getName();

			try {
				final String identifier = expansion.getIdentifier();

				if (identifier == null) {
					this.warnSkipped(expansionClass, "it is missing an identifier");

					continue;
				}

				this.hooks.put(identifier.toLowerCase(), expansion);

			} catch (final Throwable t) {
				this.warnSkipped(expansionClass, "it threw " + t + ", update the plugin that provides it");
			}
		}
	}

	private void warnSkipped(final String expansionClass, final String reason) {
		if (this.skippedExpansions.add(expansionClass))
			Common.warning("Skipping the PlaceholderAPI expansion " + expansionClass + " because " + reason + ". This is not our bug.");
	}

	private String setPlaceholders(final OfflinePlayer player, final String text) {
		return this.setPlaceholders(player, text, this.getHooks(), Variables.BRACKET_VARIABLE_PATTERN.matcher(text));
	}

	private String setPlaceholders(final OfflinePlayer player, String message, final Map<String, Object> hooks, final Matcher matcher) {
		while (matcher.find()) {
			String variable = matcher.group(1);
			boolean frontSpace = false;
			boolean backSpace = false;

			if (variable.startsWith("+")) {
				frontSpace = true;

				variable = variable.substring(1);
			}

			if (variable.endsWith("+")) {
				backSpace = true;

				variable = variable.substring(0, variable.length() - 1);
			}

			final int index = variable.indexOf("_");

			if (index <= 0 || index >= variable.length())
				continue;

			final String identifier = variable.substring(0, index).toLowerCase();
			final String params = variable.substring(index + 1);

			if (hooks.containsKey(identifier)) {
				String value = this.getValue(hooks.get(identifier), player, params);

				if (value != null) {
					value = Matcher.quoteReplacement(CompChatColor.translateColorCodes(value));

					final String lastColors = backSpace ? CompChatColor.getLastColors(value)
							.replace(CompChatColor.UNDERLINE.toString(), "")
							.replace(CompChatColor.STRIKETHROUGH.toString(), "")
							.replace(CompChatColor.MAGIC.toString(), "") : "";

					message = message.replaceAll(Pattern.quote(matcher.group()), value.isEmpty() ? ""
							: (frontSpace && !value.startsWith(" ") ? " " : "") + value
									+ (backSpace && !value.endsWith(" ") ? CompChatColor.RESET + lastColors + " " : ""));
				}
			}
		}

		return message;
	}

	private String getValue(final Object placeholderExpansion, final OfflinePlayer player, final String params) {
		try {
			return ((PlaceholderExpansion) placeholderExpansion).onRequest(player, params);

		} catch (final Throwable throwable) {
			final String message = throwable.getMessage();

			if (throwable instanceof NullPointerException && message != null && message.contains("Cannot invoke") && message.contains("is null")) {
				/*Common.logFramed(
						"Faulty extension " + placeholderExpansion.getClass(),
						"failed to replace '" + params + "'",
						"",
						"THIS IS NOT CAUSED BY US, BUT RATHER BY THE",
						"PLACEHOLDERAPI EXTENSION WHICH DOES NOT",
						"FOLLOW THE PARENT METHOD'S NULLABILITY.",
						"",
						"Alert their developers to account for null",
						"OfflinePlayer parameter as specified in",
						"PlaceholderAPI API docs. Printing the error",
						"below and returning empty value.");*/

				Common.logTimed(1 * 60 * 60, "Faulty extension " + placeholderExpansion.getClass() + " failed to replace '" + params + "' for player " + player
						+ " because the extension is not properly handling nullability (" + message + "). Report this error to them, not to us! This message only shows once per hour.");

			} else {
				Common.logFramed(
						"Error in extension " + placeholderExpansion.getClass(),
						"when replacing '" + params + "' for player " + player,
						"",
						"Alert their developers to fix it, as in most",
						"cases this is not caused by " + Platform.getPlugin().getName(),
						"but by the placeholder extension itself.",
						"Printing the error below and returning",
						"empty value.");

				throwable.printStackTrace();
				Common.log("(Please report the above error to the other plugin developers, see the above message for details. " + Platform.getPlugin().getName() + " will continue to work.)");
			}

			return "";
		}
	}

	String getValue(final OfflinePlayer player, final String variable) {
		final int index = variable.indexOf("_");

		String pluginIdentifier = "";
		String params = "";

		if (!(index <= 0 || index >= variable.length())) {
			pluginIdentifier = variable.substring(0, index).toLowerCase();
			params = variable.substring(index + 1);

			final Object expansion = this.getHooks().get(pluginIdentifier);

			if (expansion != null) {
				final String value = this.getValue(expansion, player, params);

				if (value != null)
					return value;
			}
		}

		return null;
	}

	String replaceRelationPlaceholders(final Player one, final Player two, String message) {
		try {
			final Map<String, Object> hooks = this.getHooks();

			if (!hooks.isEmpty()) {
				final Matcher matcher = Variables.BRACKET_REL_VARIABLE_PATTERN.matcher(message);

				while (matcher.find()) {
					final String format = matcher.group(2);
					final int index = format.indexOf("_");

					if (index <= 0 || index >= format.length())
						continue;

					final String identifier = format.substring(0, index);
					final String params = format.substring(index + 1);

					if (hooks.containsKey(identifier)) {
						final Object hook = hooks.get(identifier);

						if (hook instanceof Relational) {
							final Relational relational = (Relational) hook;
							final String value = one != null && two != null ? relational.onPlaceholderRequest(one, two, params) : "";

							if (value != null)
								message = message.replaceAll(Pattern.quote(matcher.group()), Matcher.quoteReplacement(CompChatColor.translateColorCodes(value)));
						}
					}
				}
			}

			// Native PAPI handles %rel_*% form which Foundation's bracket matcher does not
			if (one != null && two != null && message.indexOf("%rel_") >= 0)
				message = PlaceholderAPI.setRelationalPlaceholders(one, two, message);

			return message;

		} catch (final Throwable t) {
			CommonCore.error(t,
					"PlaceholderAPI failed to replace relation variables!",
					"Player one: " + one,
					"Player two: " + two,
					"Message: " + message,
					"Error: {error}");

			return message;
		}
	}

	SimpleComponent replaceRelationPlaceholders(final FoundationPlayer firstAudience, final FoundationPlayer secondAudience, final SimpleComponent component) {
		final Map<String, Object> hooks = this.getHooks();
		final boolean canReplace = firstAudience.isPlayer() && secondAudience.isPlayer();

		return component.replaceMatch(Variables.BRACKET_REL_VARIABLE_PATTERN, (matcher, input) -> {
			String text = input.content();

			try {
				final String format = matcher.group(2);
				final int index = format.indexOf("_");

				if (index <= 0 || index >= format.length())
					return input;

				final String identifier = format.substring(0, index);
				final String params = format.substring(index + 1);

				if (hooks.containsKey(identifier)) {
					final Object hook = hooks.get(identifier);

					if (hook instanceof Relational) {
						final Relational relational = (Relational) hook;
						final String value = canReplace ? relational.onPlaceholderRequest(firstAudience.getPlayer(), secondAudience.getPlayer(), params) : null;

						text = text.replaceAll(Pattern.quote(matcher.group()), value != null ? Matcher.quoteReplacement(CompChatColor.translateColorCodes(value)) : "");
					}
				}

			} catch (final Throwable throwable) {
				CommonCore.error(throwable,
						"PlaceholderAPI failed to replace relation variables!",
						"Player one: " + firstAudience,
						"Player two: " + secondAudience,
						"Variable: " + matcher.group(),
						"Component: " + component.toLegacySection(null),
						"Error: {error}");
			}

			return SimpleComponent.fromSection(text + "color").toAdventure(null);
		});
	}

	class FoundationPlaceholderAPIInjector extends PlaceholderExpansion {

		private final String cachedIdentifier;
		private final String cachedAuthor;
		private final String cachedVersion;

		FoundationPlaceholderAPIInjector() {
			final BukkitPlugin plugin = BukkitPlugin.getInstance();

			this.cachedIdentifier = plugin.getName().toLowerCase().replace("%", "").replace(" ", "").replace("_", "");
			this.cachedAuthor = plugin.getDescription().getAuthors().toString();
			this.cachedVersion = plugin.getVersion();
		}

		/**
		 * Because this is an internal class,
		 * you must override this method to let PlaceholderAPI know to not
		 * unregister your expansion class when PlaceholderAPI is reloaded.
		 *
		 * @return true to persist through reloads.
		 */
		@Override
		public boolean persist() {
			return true;
		}

		/**
		 * Because this is an internal class, this check is not needed
		 * and we can simply return true.
		 *
		 * @return always true since it's an internal class.
		 */
		@Override
		public boolean canRegister() {
			return true;
		}

		/**
		 * The name of the person who created this expansion should go here.
		 * <br>For convienience we return the author from the plugin.yml.
		 *
		 * @return the name of the author as a String.
		 */
		@Override
		public String getAuthor() {
			return this.cachedAuthor;
		}

		/**
		 * The placeholder identifier should go here.
		 * <br>This is what tells PlaceholderAPI to call our onRequest
		 * method to obtain a value if a placeholder starts with our
		 * identifier.
		 * <br>This must be unique and cannot contain % or _.
		 *
		 * @return The identifier in {@code %<identifier>_<value>%} as a String.
		 */
		@Override
		public String getIdentifier() {
			return this.cachedIdentifier;
		}

		/**
		 * This is the version of the expansion.
		 * <br>You don't have to use numbers, since it is set as a String.
		 * <p>
		 * For convenience we return the version from the plugin.yml.
		 *
		 * @return the version as a String.
		 */
		@Override
		public String getVersion() {
			return this.cachedVersion;
		}

		/**
		 * Replace Foundation variables but with our plugin name added as a
		 * prefix.
		 *
		 * We return null if an invalid placeholder (i.e. %ourplugin_nonexistingplaceholder%)
		 * is provided.
		 */
		@Override
		public String onRequest(final OfflinePlayer offlinePlayer, @NonNull String identifier) {
			final FoundationPlayer audience = offlinePlayer != null && offlinePlayer.isOnline() ? Platform.toPlayer(offlinePlayer.getPlayer()) : null;
			final boolean frontSpace = identifier.startsWith("+");
			final boolean backSpace = identifier.endsWith("+");

			identifier = frontSpace ? identifier.substring(1) : identifier;

			if (!identifier.isEmpty() && backSpace)
				identifier = identifier.substring(0, identifier.length() - 1);

			if (identifier.isEmpty())
				return null;

			try {
				for (final SimpleExpansion expansion : Variables.getExpansions()) {
					final String value = expansion.replacePlaceholders(audience, identifier);

					if (value != null) {
						final boolean emptyColorless = CompChatColor.stripColorCodes(value).isEmpty();
						final String lastColors = backSpace && !emptyColorless ? CompChatColor.getLastColors(value)
								.replace(CompChatColor.UNDERLINE.toString(), "")
								.replace(CompChatColor.STRIKETHROUGH.toString(), "")
								.replace(CompChatColor.MAGIC.toString(), "") : "";

						return (!value.isEmpty() && frontSpace && !emptyColorless ? " " : "") + value
								+ (!value.isEmpty() && backSpace && !emptyColorless ? CompChatColor.RESET + lastColors + " " : "");
					}
				}

			} catch (final Exception ex) {
				CommonCore.error(ex,
						"Error replacing PlaceholderAPI variables",
						"Identifier: " + identifier,
						"Player: " + offlinePlayer);
			}

			return null;
		}
	}
}

class NickyHook {

	NickyHook() {
	}

	String getNick(final Player player) {
		final Constructor<?> nickConstructor = ReflectionUtil.getConstructor("io.loyloy.nicky.Nick", Player.class);
		final Object nick = ReflectionUtil.instantiate(nickConstructor, player);
		String nickname = ReflectionUtil.invoke("get", nick);

		if (nickname != null) {
			final Method formatMethod = ReflectionUtil.getMethod(nick.getClass(), "format", String.class);

			if (formatMethod != null)
				nickname = ReflectionUtil.invoke(formatMethod, nick, nickname);
		}

		return nickname != null && !nickname.isEmpty() ? nickname : null;
	}
}

class MVdWPlaceholderHook {

	MVdWPlaceholderHook() {
	}

	String replacePlaceholders(final OfflinePlayer player, final String message) {

		if (player == null)
			return message;

		try {
			final Class<?> placeholderAPI = ReflectionUtil.lookupClass("be.maximvdw.placeholderapi.PlaceholderAPI");
			ValidCore.checkNotNull(placeholderAPI, "Failed to look up class be.maximvdw.placeholderapi.PlaceholderAPI");

			final Method replacePlaceholders = ReflectionUtil.getMethod(placeholderAPI, "replacePlaceholders", OfflinePlayer.class, String.class);
			ValidCore.checkNotNull(replacePlaceholders, "Failed to look up method PlaceholderAPI#replacePlaceholders(Player, String)");

			final String replaced = ReflectionUtil.invoke(replacePlaceholders, null, player, message);

			return replaced == null ? "" : replaced;

		} catch (final IllegalArgumentException ex) {
			if (!CommonCore.getOrEmpty(ex.getMessage()).contains("Illegal group reference"))
				ex.printStackTrace();

		} catch (final Throwable t) {
			CommonCore.error(t,
					"MvdWPlaceholderAPI placeholders failed!",
					"Player: " + player.getName(),
					"Message: '" + message + "'",
					"Consider writing to the developer of that library",
					"first as this may be a bug we cannot handle!",
					"",
					"Your chat message will appear without replacements.");
		}

		return message;
	}
}

class PremiumVanishHook {

	private final Method isInvisible;
	private final Method hidePlayer;
	private final Method showPlayer;

	public PremiumVanishHook() {
		final Class<?> clazz = ReflectionUtil.lookupClass("de.myzelyam.api.vanish.VanishAPI");

		this.isInvisible = ReflectionUtil.getMethod(clazz, "isInvisible", Player.class);
		this.hidePlayer = ReflectionUtil.getMethod(clazz, "hidePlayer", Player.class, boolean.class, boolean.class);
		this.showPlayer = ReflectionUtil.getMethod(clazz, "showPlayer", Player.class, boolean.class);
	}

	boolean isVanished(final Player player) {
		return ReflectionUtil.invokeStatic(this.isInvisible, player);
	}

	void setVanished(final Player player, final boolean vanished) {
		if (vanished) {
			if (!this.isVanished(player))
				ReflectionUtil.invokeStatic(this.hidePlayer, player, true, false);

		} else if (this.isVanished(player))
			ReflectionUtil.invokeStatic(this.showPlayer, player, true);
	}
}

class LWCHook {

	private final Class<?> mainClass;
	private final boolean enabled;

	private final Object instance;
	private final Method findProtection;

	LWCHook() {
		this.mainClass = ReflectionUtil.lookupClass("com.griefcraft.lwc.LWC");
		this.enabled = (boolean) ReflectionUtil.getStaticFieldContent(this.mainClass, "ENABLED");

		this.instance = ReflectionUtil.invokeStatic(this.mainClass, "getInstance");
		this.findProtection = ReflectionUtil.getMethod(this.mainClass, "findProtection", Block.class);
	}

	String getOwner(final Block block) {
		if (!this.enabled)
			return null;

		final Object protection = ReflectionUtil.invoke(this.findProtection, this.instance, block);

		if (protection != null) {
			final Object ownerUid = ReflectionUtil.invoke("getOwner", protection);

			if (ownerUid != null) {
				final OfflinePlayer offlinePlayer = Remain.getOfflinePlayerByUniqueId(UUID.fromString(ownerUid.toString()));

				if (offlinePlayer != null)
					return offlinePlayer.getName();
			}
		}

		return null;
	}
}

class LocketteProHook {

	boolean isOwner(final Block block, final Player player) {
		final Class<?> locketteProAPI = ReflectionUtil.lookupClass("me.crafter.mc.lockettepro.LocketteProAPI");
		final Method isProtected = ReflectionUtil.getMethod(locketteProAPI, "isProtected", Block.class);
		final Method isOwner = ReflectionUtil.getMethod(locketteProAPI, "isOwner", Block.class, Player.class);

		return (boolean) ReflectionUtil.invoke(isProtected, null, block) ? ReflectionUtil.invoke(isOwner, null, block, player) : false;
	}
}

class ResidenceHook {

	public Collection<String> getResidences() {
		return Residence.getInstance().getResidenceManager().getResidences().keySet();
	}

	public String getResidence(final Location loc) {
		final ClaimedResidence res = Residence.getInstance().getResidenceManager().getByLoc(loc);

		if (res != null)
			return res.getName();

		return null;
	}

	public String getResidenceOwner(final Location loc) {
		final ClaimedResidence res = Residence.getInstance().getResidenceManager().getByLoc(loc);

		if (res != null)
			return res.getOwner();

		return null;
	}
}

class WorldEditHook {

	public final boolean legacy;

	public WorldEditHook() {
		this.legacy = !ReflectionUtil.isClassAvailable("com.sk89q.worldedit.world.World");
	}
}

class WorldGuardHook {

	private final boolean legacy;

	public WorldGuardHook(final WorldEditHook we) {
		final Plugin wg = Bukkit.getPluginManager().getPlugin("WorldGuard");

		this.legacy = !wg.getDescription().getVersion().startsWith("7") || we != null && we.legacy;
	}

	public List<String> getRegionsAt(final Location location) {
		final List<String> list = new ArrayList<>();

		for (final ProtectedRegion region : this.getApplicableRegions(location)) {
			final String name = CompChatColor.stripColorCodes(region.getId());

			if (!name.startsWith("__"))
				list.add(name);
		}

		return list;
	}

	public Region getRegion(final String name) {
		for (final World w : Bukkit.getWorlds()) {
			final Object rm = this.getRegionManager(w);

			if (rm == null)
				continue;

			if (this.legacy)
				try {

					final Map<?, ?> regionMap = (Map<?, ?>) rm.getClass().getMethod("getRegions").invoke(rm);
					for (final Object regObj : regionMap.values()) {
						if (regObj == null)
							continue;

						if (CompChatColor.stripColorCodes(((ProtectedRegion) regObj).getId()).equals(name)) {

							final Class<?> clazz = regObj.getClass();
							final Method getMax = clazz.getMethod("getMaximumPoint");
							final Method getMin = clazz.getMethod("getMinimumPoint");

							final Object regMax = getMax.invoke(regObj);
							final Object regMin = getMin.invoke(regObj);

							final Class<?> vectorClass = Class.forName("com.sk89q.worldedit.BlockVector");
							final Method getX = vectorClass.getMethod("getX");
							final Method getY = vectorClass.getMethod("getY");
							final Method getZ = vectorClass.getMethod("getZ");

							final Location locMax;
							final Location locMin;
							locMax = new Location(w, (Double) getX.invoke(regMax), (Double) getY.invoke(regMax), (Double) getZ.invoke(regMax));
							locMin = new Location(w, (Double) getX.invoke(regMin), (Double) getY.invoke(regMin), (Double) getZ.invoke(regMin));

							return new Region(name, locMin, locMax);
						}
					}

				} catch (final Throwable t) {
					throw new FoException(t, "Failed WorldGuard 6 legacy hook");
				}
			else
				for (final ProtectedRegion reg : ((com.sk89q.worldguard.protection.managers.RegionManager) rm).getRegions().values())
					if (reg != null && reg.getId() != null && CompChatColor.stripColorCodes(reg.getId()).equals(name)) {
						//if(reg instanceof com.sk89q.worldguard.protection.regions.ProtectedCuboidRegion) {
						// just going to pretend that everything is a cuboid..
						final Location locMax;
						final Location locMin;
						final com.sk89q.worldedit.math.BlockVector3 regMax = reg.getMaximumPoint();
						final com.sk89q.worldedit.math.BlockVector3 regMin = reg.getMinimumPoint();

						locMax = new Location(w, regMax.getX(), regMax.getY(), regMax.getZ());
						locMin = new Location(w, regMin.getX(), regMin.getY(), regMin.getZ());

						return new Region(name, locMin, locMax);
					}
		}
		return null;
	}

	public List<String> getAllRegions() {
		final List<String> list = new ArrayList<>();

		for (final World w : Bukkit.getWorlds()) {
			final Object rm = this.getRegionManager(w);

			if (rm == null)
				continue;

			if (this.legacy)
				try {
					final Map<?, ?> regionMap = (Map<?, ?>) rm.getClass().getMethod("getRegions").invoke(rm);
					Method getId = null;
					for (final Object regObj : regionMap.values()) {
						if (regObj == null)
							continue;
						if (getId == null)
							getId = regObj.getClass().getMethod("getId");

						final String name = CompChatColor.stripColorCodes(getId.invoke(regObj).toString());

						if (!name.startsWith("__"))
							list.add(name);
					}
				} catch (final Throwable t) {
					throw new FoException(t, "Failed WorldGuard 6 legacy hook");
				}
			else
				((com.sk89q.worldguard.protection.managers.RegionManager) rm)
						.getRegions().values().forEach(reg -> {
							if (reg == null || reg.getId() == null)
								return;

							final String name = CompChatColor.stripColorCodes(reg.getId());

							if (!name.startsWith("__"))
								list.add(name);
						});
		}

		return list;
	}

	private Iterable<ProtectedRegion> getApplicableRegions(final Location loc) {
		final Object rm = this.getRegionManager(loc.getWorld());

		if (rm == null)
			return new ArrayList<>();

		if (this.legacy)
			try {
				return (Iterable<ProtectedRegion>) rm.getClass().getMethod("getApplicableRegions", Location.class).invoke(rm, loc);

			} catch (final Throwable t) {
				throw new FoException(t, "Failed WorldGuard 6 legacy hook");
			}

		return ((com.sk89q.worldguard.protection.managers.RegionManager) rm)
				.getApplicableRegions(com.sk89q.worldedit.math.BlockVector3.at(loc.getX(), loc.getY(), loc.getZ()));
	}

	private Object getRegionManager(final World w) {
		if (!Bukkit.getPluginManager().isPluginEnabled("WorldGuard"))
			return null;

		if (this.legacy)
			try {
				return Class.forName("com.sk89q.worldguard.bukkit.WGBukkit").getMethod("getRegionManager", World.class).invoke(null, w);

			} catch (final Throwable t) {
				throw new FoException(t, "Failed WorldGuard 6 legacy hook");
			}

		// Causes class errors.
		//return com.sk89q.worldguard.WorldGuard.getInstance().getPlatform().getRegionContainer().get(new com.sk89q.worldedit.bukkit.BukkitWorld(w));
		// Dynamically load modern WorldEdit.
		try {

			final Class<?> bwClass = Class.forName("com.sk89q.worldedit.bukkit.BukkitWorld");
			final Constructor<?> bwClassNew = bwClass.getConstructor(World.class);

			Object t = Class.forName("com.sk89q.worldguard.WorldGuard").getMethod("getInstance").invoke(null);
			t = t.getClass().getMethod("getPlatform").invoke(t);
			t = t.getClass().getMethod("getRegionContainer").invoke(t);
			return t.getClass().getMethod("get", Class.forName("com.sk89q.worldedit.world.World")).invoke(t, bwClassNew.newInstance(w));

		} catch (final Throwable t) {
			throw new FoException(t, "Failed WorldGuard hook");
		}
	}
}

abstract class FactionsHook {

	/**
	 * Get all loaded factions.
	 */
	abstract Collection<String> getFactions();

	/**
	 * Get the faction of the player.
	 */
	abstract String getFaction(Player player);

	/**
	 * Get the ID of the player's faction.
	 */
	abstract String getFactionId(Player player);

	/**
	 * Get the faction at the given location
	 */
	abstract String getFaction(Location location);

	/**
	 * Get the faction owner at the given location.
	 */
	abstract String getFactionOwner(Location location);

	/**
	 * Get all the factions allied to the Player's faction
	 */
	abstract List<String> getFactionRelationIDs(Player player, String relation);

	/**
	 * Get all players in the same faction, used for party chat.
	 */
	final Collection<? extends Player> getSameFactionPlayers(final Player player) {
		final List<Player> recipients = new ArrayList<>();
		final String playerFaction = this.getFaction(player);

		if (playerFaction != null && !playerFaction.isEmpty())
			for (final Player online : Remain.getOnlinePlayers()) {
				final String onlineFaction = this.getFaction(online);

				if (playerFaction.equals(onlineFaction))
					recipients.add(online);
			}

		return recipients;
	}

	/**
	 * Get all players from allied factions, used for party chat.
	 */
	final Collection<? extends Player> getRelatedFactionPlayers(final Player player, final String relation) {
		final List<Player> recipients = new ArrayList<>();
		final String factionId = this.getFactionId(player);
		final List<String> relatedFactions = this.getFactionRelationIDs(player, relation);

		if (relatedFactions != null && !relatedFactions.isEmpty())
			for (final Player online : Remain.getOnlinePlayers()) {
				if (online.equals(player))
					continue;
				final String onlineFactionId = this.getFactionId(online);
				final List<String> onlineRelatedFactions = this.getFactionRelationIDs(online, relation);
				if (relatedFactions.contains(onlineFactionId) && onlineRelatedFactions.contains(factionId))
					recipients.add(online);
			}

		return recipients;
	}
}

final class FactionsMassive extends FactionsHook {

	FactionsMassive() {
	}

	@Override
	public Collection<String> getFactions() {
		return CommonCore.convertList(com.massivecraft.factions.entity.FactionColl.get().getAll(), object -> CompChatColor.stripColorCodes(object.getName()));
	}

	@Override
	public String getFaction(final Player player) {
		try {
			return MPlayer.get(player.getUniqueId()).getFactionName();
		} catch (final Exception ex) {
			return null;
		}
	}

	@Override
	String getFactionId(Player player) {
		try {
			return MPlayer.get(player.getUniqueId()).getFaction().getId();
		} catch (final Exception ex) {
			return null;
		}
	}

	@Override
	public String getFaction(final Location location) {
		final Faction faction = BoardColl.get().getFactionAt(PS.valueOf(location));

		if (faction != null)
			return faction.getName();

		return null;
	}

	@Override
	public String getFactionOwner(final Location location) {
		final Faction faction = BoardColl.get().getFactionAt(PS.valueOf(location));

		if (faction != null)
			return faction.getLeader() != null ? faction.getLeader().getName() : null;

		return null;
	}

	@Override
	List<String> getFactionRelationIDs(Player player, String relation) {
		final List<String> relations = new ArrayList<>();

		final MPlayer mPlayer = MPlayer.get(player.getUniqueId());
		if (mPlayer == null)
			return relations;

		final Faction faction = mPlayer.getFaction();
		if (faction == null)
			return relations;

		final Map<String, Rel> relationWishes = faction.getRelationWishes();
		if (relationWishes == null)
			return relations;

		for (final Map.Entry<String, Rel> entry : relationWishes.entrySet()) {
			final String factionName = entry.getKey();
			final Rel factionRelation = entry.getValue();
			if (factionName != null && factionRelation != null && factionRelation.name().equalsIgnoreCase(relation))
				relations.add(factionName);
		}
		return relations;
	}
}

final class FactionsUUID extends FactionsHook {

	private Collection<dev.kitteh.factions.Faction> getFactionObjects() {
		try {
			final Object instance = this.factionsInstance();
			final List<dev.kitteh.factions.Faction> facs = (List<dev.kitteh.factions.Faction>) instance.getClass().getMethod("all").invoke(instance);

			return facs;
		} catch (final Throwable t) {
			t.printStackTrace();

			return null;
		}
	}

	@Override
	public Collection<String> getFactions() {
		final Collection<dev.kitteh.factions.Faction> factionObjects = this.getFactionObjects();

		if (factionObjects == null) {
			return new ArrayList<>();
		}

		return factionObjects.stream().map(dev.kitteh.factions.Faction::tag).collect(Collectors.toList());
	}

	private dev.kitteh.factions.Faction getFactionById(String tag) {
		final Collection<dev.kitteh.factions.Faction> factionObjects = this.getFactionObjects();
		if (factionObjects == null)
			return null;

		for (final dev.kitteh.factions.Faction f : factionObjects) {
			if (f.tag().equals(tag))
				return f;
		}
		return null;
	}

	@Override
	public String getFaction(final Player player) {
		try {
			final Object factionPlayers = this.fPlayers();
			final Object factionPlayer = factionPlayers.getClass().getMethod("get", UUID.class).invoke(factionPlayers, player.getUniqueId());
			final Object faction = factionPlayer != null ? factionPlayer.getClass().getMethod("faction").invoke(factionPlayer) : null;
			final Object factionName = faction != null ? faction.getClass().getMethod("tag").invoke(faction) : null;

			return factionName != null ? factionName.toString() : null;

		} catch (final ReflectiveOperationException ex) {
			ex.printStackTrace();

			return null;
		}
	}

	@Override
	String getFactionId(Player player) {
		try {
			final Object factionPlayers = this.fPlayers();
			final Object factionPlayer = factionPlayers.getClass().getMethod("get", UUID.class).invoke(factionPlayers, player.getUniqueId());
			final Object faction = factionPlayer != null ? factionPlayer.getClass().getMethod("faction").invoke(factionPlayer) : null;
			final Object factionId = faction != null ? faction.getClass().getMethod("id").invoke(faction) : null;

			return factionId != null ? factionId.toString() : null;

		} catch (final ReflectiveOperationException ex) {
			ex.printStackTrace();

			return null;
		}
	}

	@Override
	public String getFaction(final Location location) {
		final Object faction = this.findFaction(location);

		try {
			return faction != null ? faction.getClass().getMethod("tag").invoke(faction).toString() : null;
		} catch (final ReflectiveOperationException ex) {
			ex.printStackTrace();

			return null;
		}
	}

	@Override
	public String getFactionOwner(final Location location) {
		final Object faction = this.findFaction(location);

		if (faction == null)
			return null;

		try {
			// The faction admin is nullable, such as for a server faction like Wilderness
			final dev.kitteh.factions.FPlayer admin = (dev.kitteh.factions.FPlayer) faction.getClass().getMethod("admin").invoke(faction);

			return admin == null ? null : admin.name();

		} catch (final ReflectiveOperationException ex) {
			ex.printStackTrace();

			return null;
		}
	}

	@Override
	List<String> getFactionRelationIDs(Player player, String relation) {
		final List<String> relationList = new ArrayList<>();

		final dev.kitteh.factions.Faction playerFaction = this.getFactionById(this.getFaction(player));

		if (playerFaction == null)
			return relationList;

		final Collection<dev.kitteh.factions.Faction> factionObjects = this.getFactionObjects();
		if (factionObjects == null)
			return relationList;

		for (final dev.kitteh.factions.Faction faction : factionObjects) {
			if (faction.tag().equals(playerFaction.tag()))
				continue;

			final Relation rel = playerFaction.relationWish(faction);

			if (rel.name().equalsIgnoreCase(relation))
				relationList.add(String.valueOf(faction.id()));
		}

		return relationList;
	}

	private Object findFaction(final Location location) {
		final Class<dev.kitteh.factions.Board> factionBoard = dev.kitteh.factions.Board.class;

		try {
			return factionBoard.getMethod("factionAt", FLocation.class).invoke(factionBoard.getMethod("board").invoke(null), new dev.kitteh.factions.FLocation(location));
		} catch (final ReflectiveOperationException ex) {
			ex.printStackTrace();

			return null;
		}
	}

	private Object factionsInstance() {
		try {
			return Class.forName("dev.kitteh.factions.Factions").getDeclaredMethod("factions").invoke(null);
		} catch (final ReflectiveOperationException ex) {
			ex.printStackTrace();

			throw new FoException(ex);
		}
	}

	private Object fPlayers() {
		try {
			return Class.forName("dev.kitteh.factions.FPlayers").getDeclaredMethod("fPlayers").invoke(null);
		} catch (final ReflectiveOperationException ex) {
			ex.printStackTrace();

			throw new FoException(ex);
		}
	}
}

/*
 * FactionsUUID before the dev.kitteh rewrite, and the FactionsUUIDAPIProxy bridge for
 * FactionsX, which implements a subset. They speak the com.massivecraft.factions API,
 * which we cannot import since the build compiles against FactionsUUID 4, hence
 * resolving every member reflectively.
 */
final class FactionsUUIDLegacy extends FactionsHook {

	// Resolved against the API types once, since the runtime classes are subclasses that
	// declare nothing, so a per-call lookup by name walks and throws its way up to them
	private final Method factionsInstance;
	private final Method factionTags;
	private final Method allFactions;
	private final Method factionId;
	private final Method factionTag;
	private final Method factionAdmin;
	private final Method relationWish;
	private final Method playersInstance;
	private final Method playerByBukkit;
	private final Method playerFaction;
	private final Method playerName;
	private final Method boardInstance;
	private final Method factionAt;
	private final Constructor<?> locationConstructor;

	FactionsUUIDLegacy() {
		final Class<?> factionsClass = ReflectionUtil.lookupClass("com.massivecraft.factions.Factions");
		final Class<?> factionClass = ReflectionUtil.lookupClass("com.massivecraft.factions.Faction");
		final Class<?> playersClass = ReflectionUtil.lookupClass("com.massivecraft.factions.FPlayers");
		final Class<?> playerClass = ReflectionUtil.lookupClass("com.massivecraft.factions.FPlayer");
		final Class<?> boardClass = ReflectionUtil.lookupClass("com.massivecraft.factions.Board");
		final Class<?> locationClass = ReflectionUtil.lookupClass("com.massivecraft.factions.FLocation");

		this.factionsInstance = ReflectionUtil.getMethod(factionsClass, "getInstance");
		this.factionTags = ReflectionUtil.getMethod(factionsClass, "getFactionTags");
		this.allFactions = ReflectionUtil.getMethod(factionsClass, "getAllFactions");
		this.factionId = ReflectionUtil.getMethod(factionClass, "getId");
		this.factionTag = ReflectionUtil.getMethod(factionClass, "getTag");
		this.factionAdmin = ReflectionUtil.getMethod(factionClass, "getFPlayerAdmin");
		this.relationWish = ReflectionUtil.getMethod(factionClass, "getRelationWish", factionClass);
		this.playersInstance = ReflectionUtil.getMethod(playersClass, "getInstance");
		this.playerByBukkit = ReflectionUtil.getMethod(playersClass, "getByPlayer", Player.class);
		this.playerFaction = ReflectionUtil.getMethod(playerClass, "getFaction");
		this.playerName = ReflectionUtil.getMethod(playerClass, "getName");
		this.boardInstance = ReflectionUtil.getMethod(boardClass, "getInstance");
		this.factionAt = ReflectionUtil.getMethod(boardClass, "getFactionAt", locationClass);
		this.locationConstructor = ReflectionUtil.getConstructor(locationClass, Location.class);
	}

	@Override
	public Collection<String> getFactions() {
		return ReflectionUtil.invoke(this.factionTags, ReflectionUtil.invokeStatic(this.factionsInstance));
	}

	@Override
	public String getFaction(final Player player) {
		final Object faction = this.findFaction(player);

		if (faction == null)
			return null;

		return ReflectionUtil.invoke(this.factionTag, faction);
	}

	@Override
	String getFactionId(final Player player) {
		final Object faction = this.findFaction(player);

		if (faction == null)
			return null;

		return ReflectionUtil.invoke(this.factionId, faction);
	}

	@Override
	public String getFaction(final Location location) {
		final Object faction = this.findFaction(location);

		if (faction == null)
			return null;

		return ReflectionUtil.invoke(this.factionTag, faction);
	}

	@Override
	public String getFactionOwner(final Location location) {
		final Object faction = this.findFaction(location);

		if (faction == null)
			return null;

		final Object admin = ReflectionUtil.invoke(this.factionAdmin, faction);

		if (admin == null)
			return null;

		return ReflectionUtil.invoke(this.playerName, admin);
	}

	@Override
	List<String> getFactionRelationIDs(final Player player, final String relation) {
		final List<String> relations = new ArrayList<>();

		// The FactionsUUIDAPIProxy bridge only implements part of the API and has no relations
		if (this.allFactions == null || this.relationWish == null)
			return relations;

		final Object playerFaction = this.findFaction(player);

		if (playerFaction == null)
			return relations;

		final String playerFactionId = ReflectionUtil.invoke(this.factionId, playerFaction);
		final Collection<?> factions = ReflectionUtil.invoke(this.allFactions, ReflectionUtil.invokeStatic(this.factionsInstance));

		for (final Object faction : factions) {
			final String factionId = ReflectionUtil.invoke(this.factionId, faction);

			if (factionId.equals(playerFactionId))
				continue;

			final Enum<?> wish = ReflectionUtil.invoke(this.relationWish, playerFaction, faction);

			if (wish.name().equalsIgnoreCase(relation))
				relations.add(factionId);
		}

		return relations;
	}

	private Object findFaction(final Player player) {
		final Object players = ReflectionUtil.invokeStatic(this.playersInstance);
		final Object factionPlayer = ReflectionUtil.invoke(this.playerByBukkit, players, player);

		if (factionPlayer == null)
			return null;

		return ReflectionUtil.invoke(this.playerFaction, factionPlayer);
	}

	private Object findFaction(final Location location) {
		final Object board = ReflectionUtil.invokeStatic(this.boardInstance);
		final Object factionLocation = ReflectionUtil.instantiate(this.locationConstructor, location);

		return ReflectionUtil.invoke(this.factionAt, board, factionLocation);
	}
}

class PlotSquaredHook {

	private final boolean legacy;

	/**
	 *
	 */
	PlotSquaredHook() {
		final Plugin plugin = Bukkit.getPluginManager().getPlugin("PlotSquared");
		ValidCore.checkNotNull(plugin, "PlotSquared not hooked yet!");

		this.legacy = plugin.getDescription().getVersion().startsWith("3");
	}

	List<Player> getPlotPlayers(final Player player) {
		final List<Player> players = new ArrayList<>();

		final Class<?> plotPlayerClass = ReflectionUtil.lookupClass((this.legacy ? "com.intellectualcrafters.plot.object" : "com.plotsquared.core.player") + ".PlotPlayer");
		Method wrap;

		try {
			wrap = plotPlayerClass.getMethod("from", Object.class);

		} catch (final ReflectiveOperationException ex3) {
			try {
				wrap = plotPlayerClass.getMethod("wrap", Object.class);

			} catch (final ReflectiveOperationException ex2) {
				try {
					wrap = plotPlayerClass.getMethod("wrap", Player.class);

				} catch (final ReflectiveOperationException ex) {
					throw new FoException(ex3, "PlotSquared could not convert " + player.getName() + " into PlotPlayer! Is the integration outdated?");
				}
			}
		}

		final Object plotPlayer = ReflectionUtil.invokeStatic(wrap, player);
		ValidCore.checkNotNull(plotPlayer, "Failed to convert player " + player.getName() + " to PlotPlayer!");

		final Object currentPlot = ReflectionUtil.invoke("getCurrentPlot", plotPlayer);

		if (currentPlot != null)
			for (final Object playerInPlot : (Iterable<?>) ReflectionUtil.invoke("getPlayersInPlot", currentPlot)) {
				final UUID id = ReflectionUtil.invoke("getUUID", playerInPlot);
				final Player online = Bukkit.getPlayer(id);

				if (online != null && online.isOnline())
					players.add(online);
			}

		return players;
	}
}

class CMIHook {

	boolean isVanished(final Player player) {
		try {
			final CMIUser user = this.getUser(player);

			return user != null && user.isVanished();
		} catch (final NoClassDefFoundError ex) {
			return false;
		}
	}

	void setVanished(final Player player, final boolean vanished) {
		try {
			final CMIUser user = this.getUser(player);

			if (user != null && user.isVanished() != vanished)
				user.setVanished(false);
		} catch (final NoClassDefFoundError ex) {
		}
	}

	boolean isAfk(final Player player) {
		try {
			final CMIUser user = this.getUser(player);

			return user != null && user.isAfk();
		} catch (final NoClassDefFoundError ex) {
			return false;
		}
	}

	String getAfkReason(final Player player) {
		try {
			final CMIUser user = this.getUser(player);

			return user != null ? user.getAfkReason() : null;
		} catch (final NoClassDefFoundError | NoSuchMethodError ex) {
			return null;
		}
	}

	boolean isMuted(final UUID uniqueId) {
		final CMIUser user = this.getUser(uniqueId);

		try {
			return user != null && user.getMutedUntil() != 0 && user.getMutedUntil() != null && user.getMutedUntil() > System.currentTimeMillis();

		} catch (final Exception ex) {
			return false;
		}
	}

	long getUnmuteTime(final UUID uniqueId) {
		final CMIUser user = this.getUser(uniqueId);

		try {
			return user != null && user.getMutedUntil() != null && user.getMutedUntil() > System.currentTimeMillis() ? user.getMutedUntil() : 0L;

		} catch (final Exception ex) {
			return 0L;
		}
	}

	boolean hasGodMode(final Player player) {
		try {
			final CMIUser user = this.getUser(player);

			return user != null ? user.isGod() : false;
		} catch (final NoClassDefFoundError ex) {
			return false;
		}
	}

	void setGodMode(final Player player, final boolean godMode) {
		final CMIUser user = this.getUser(player);

		try {
			if (user != null)
				CMI.getInstance().getNMS().changeGodMode(player, godMode);

		} catch (final Throwable tt) {
			try {
				final Method setGod = CMIUser.class.getMethod("setGod", Boolean.class);

				setGod.invoke(user, godMode);

			} catch (final Throwable t) {
				// unavailable
			}
		}
	}

	void setLastTeleportLocation(final Player player, final Location location) {
		try {
			final CMIUser user = this.getUser(player);

			user.getClass().getMethod("setLastTeleportLocation", Location.class).invoke(user, location);
		} catch (final Throwable t) {
			// Silently fail.
		}
	}

	void setIgnore(final UUID player, final UUID who, final boolean ignore) {
		try {
			final CMIUser user = CMI.getInstance().getPlayerManager().getUser(player);

			if (ignore)
				user.addIgnore(who, true /* Save now. */);
			else
				user.removeIgnore(who);

		} catch (final NoClassDefFoundError ex) {
		}
	}

	boolean isIgnoring(final UUID player, final UUID who) {
		try {
			final CMIUser user = CMI.getInstance().getPlayerManager().getUser(player);

			return user.isIgnoring(who);

		} catch (final NullPointerException ex) {
			return false;
		}
	}

	String getNick(final Player player) {
		final CMIUser user = this.getUser(player);
		final String nick = user == null ? null : user.getNickName();

		return nick == null || "".equals(nick) ? null : nick;
	}

	String getNick(final String playerName) {
		final CMIUser user = this.getUser(playerName);
		final String nick = user == null ? null : user.getNickName();

		return nick == null || "".equals(nick) ? null : nick;
	}

	void setNick(final UUID uniqueId, final String nick) {
		final CMIUser user = this.getUser(uniqueId);
		final TabListManager tabManager = CMI.getInstance().getTabListManager();

		if (user != null) {
			final boolean isEmpty = nick == null || CompChatColor.stripColorCodes(nick).replace(" ", "").isEmpty();

			user.setNickName(isEmpty ? null : CompChatColor.translateColorCodes(nick), true);
			user.updateDisplayName();

			if (tabManager.isUpdatesOnNickChange())
				tabManager.updateTabList(3);
		}
	}

	String getNameFromNick(String nick) {
		nick = CompChatColor.stripColorCodes(nick).toLowerCase();

		for (final CMIUser user : CMI.getInstance().getPlayerManager().getAllUsers().values())
			if (user != null && user.getNickName() != null && CompChatColor.stripColorCodes(user.getNickName()).toLowerCase().equals(nick))
				return CommonCore.getOrDefault(user.getName(), nick);

		return nick;
	}

	private CMIUser getUser(final Player player) {
		try {
			return CMI.getInstance().getPlayerManager().getUser(player);
		} catch (final NoClassDefFoundError ex) {
			return null;
		}
	}

	private CMIUser getUser(final UUID uniqueId) {
		try {
			return CMI.getInstance().getPlayerManager().getUser(uniqueId);
		} catch (final NoClassDefFoundError ex) {
			return null;
		}
	}

	private CMIUser getUser(final String name) {
		try {
			return CMI.getInstance().getPlayerManager().getUser(name);
		} catch (final NoClassDefFoundError ex) {
			return null;
		}
	}
}

class CitizensHook {

	private final boolean modernCitizens;

	CitizensHook() {
		this.modernCitizens = ReflectionUtil.isClassAvailable("net.citizensnpcs.api.ai.BehaviorController");
	}

	boolean isNPC(final Entity entity) {
		try {
			final NPCRegistry reg = CitizensAPI.getNPCRegistry();

			return reg != null ? reg.isNPC(entity) : false;
		} catch (final NoClassDefFoundError | IllegalStateException err) {
			CommonCore.logTimed(60 * 30, "Unable to check if " + entity + " is Citizens NPC, got " + err + ". This error only shows once per 30min.");

			return false;
		}
	}

	Entity getNPCTarget(final Entity entity) {
		try {
			final NPCRegistry reg = CitizensAPI.getNPCRegistry();

			if (reg == null)
				return null;

			final NPC npc = reg.getNPC(entity);

			if (npc != null) {
				final EntityTarget target = npc.getNavigator().getEntityTarget();

				if (target != null)
					return target.getTarget();
			}

		} catch (final NoClassDefFoundError | IllegalStateException err) {
			CommonCore.logTimed(60 * 30, "Unable to get NPC target for " + entity + ", got " + err + ". This error only shows once per 30min.");
		}

		return null;
	}

	void destroyNPC(final Entity entity) {
		try {
			final NPCRegistry reg = CitizensAPI.getNPCRegistry();

			if (reg == null)
				return;

			final NPC npc = reg.getNPC(entity);

			if (npc != null)
				npc.destroy();

		} catch (final NoClassDefFoundError | IllegalStateException err) {
			CommonCore.logTimed(60 * 30, "Unable to destroy NPC " + entity + ", got " + err + ". This error only shows once per 30min.");
		}
	}

	void addBehaviors(final Object npcObject, final Object... behaviors) {
		try {
			final Object controller = this.getController(npcObject);

			if (this.modernCitizens) {
				final java.lang.reflect.Method addBehavior = controller.getClass().getMethod("addBehavior", Behavior.class);

				for (final Object behavior : behaviors)
					addBehavior.invoke(controller, behavior);

			} else {
				final java.lang.reflect.Method addBehavior = controller.getClass().getMethod("addBehavior", Behavior.class, int.class);

				for (int i = 0; i < behaviors.length; i++)
					addBehavior.invoke(controller, behaviors[i], i + 1);
			}

		} catch (final ReflectiveOperationException ex) {
			throw new RuntimeException("Failed to add behaviors to Citizens NPC", ex);
		}
	}

	void clearBehaviors(final Object npcObject) {
		try {
			final Object controller = this.getController(npcObject);

			controller.getClass().getMethod("clear").invoke(controller);

			// Citizens 2.0.42 bug: SimpleBehaviorController.clear() resets the
			// Selector but leaves the controller's private `executing` boolean
			// stuck true whenever a behavior was RUNNING at clear time. The
			// next tick then skips the empty-list shouldExecute guard and
			// crashes in Selector.getNextBehavior with Random.nextInt(0).
			// Force-reset the flag here so callers do not have to.
			if (this.modernCitizens)
				try {
					final java.lang.reflect.Field executing = controller.getClass().getDeclaredField("executing");

					executing.setAccessible(true);
					executing.setBoolean(controller, false);

				} catch (final Throwable t) {
					// Citizens renamed the field — log once so we notice the drift.
					CommonCore.logTimed(60 * 30, "Could not reset Citizens BehaviorController.executing flag: " + t.getClass().getSimpleName() + ": " + t.getMessage()
							+ ". This message only shows once per 30 minutes.");
				}

		} catch (final ReflectiveOperationException ex) {
			throw new RuntimeException("Failed to clear behaviors on Citizens NPC", ex);
		}
	}

	private Object getController(final Object npcObject) throws ReflectiveOperationException {
		final String methodName = this.modernCitizens ? "getDefaultBehaviorController" : "getDefaultGoalController";

		return npcObject.getClass().getMethod(methodName).invoke(npcObject);
	}
}

class DiscordSRVHook {

	// Raw Discord channel ID, capped at 19 digits so parseUnsignedLong never overflows
	private static final Pattern CHANNEL_ID_PATTERN = Pattern.compile("\\d{17,19}");

	Set<String> getChannels() {
		return DiscordSRV.getPlugin().getChannels().keySet();
	}

	boolean sendMessage(final String channel, final String message) {
		if (CHANNEL_ID_PATTERN.matcher(channel).matches())
			return this.sendMessage(Long.parseUnsignedLong(channel), message);

		return this.sendMessage(null, channel, message);
	}

	boolean sendMessage(final CommandSender sender, final String channel, final String message) {
		if (DiscordSRV.getPlugin().getJda() == null) {
			Debugger.debug("discord", "Unable to locate JDA. Not sending message to channel '" + channel + "': " + message);

			return false;
		}

		final TextChannel textChannel = DiscordSRV.getPlugin().getDestinationTextChannelForGameChannelName(channel);

		// The channel is not configured in the config.yml of Discord,
		// so we can ignore it.
		if (textChannel == null) {

			// Keep the message out of the throttled line, logTimed caches by the whole string
			// and a message carrying variables would log on every single call.
			Common.logTimed(60 * 60, "[MC->Discord] Could not find Discord channel '" + channel + "'. Available: " + String.join(", ", this.getChannels())
					+ ". Either link the channel by name in DiscordSRV/config.yml or use the raw Discord channel ID instead."
					+ " Set Debug to [discord] in settings.yml to see the dropped messages. This message only shows once per hour.");

			Debugger.debug("discord", "[MC->Discord] Not sending to channel '" + channel + "': " + message);

			return false;
		}

		return this.sendMessage0(sender, textChannel, message);
	}

	boolean sendMessage(final long channelId, final String message) {
		final JDA jda = DiscordSRV.getPlugin().getJda();

		if (jda == null) {
			Debugger.debug("discord", "Unable to locate JDA. Not sending message to channel ID " + channelId + ": " + message);

			return false;
		}

		final TextChannel textChannel = jda.getTextChannelById(channelId);

		if (textChannel == null) {
			Common.logTimed(60 * 60, "[MC->Discord] Could not find Discord channel ID '" + channelId + "'."
					+ " Check the ID is correct and that the DiscordSRV bot is in that server and can see the channel."
					+ " Set Debug to [discord] in settings.yml to see the dropped messages. This message only shows once per hour.");

			Debugger.debug("discord", "[MC->Discord] Not sending to channel ID " + channelId + ": " + message);

			return false;
		}

		return this.sendMessage0(null, textChannel, message);
	}

	private boolean sendMessage0(final CommandSender sender, @NonNull final TextChannel textChannel, String message) {
		message = CompChatColor.stripColorCodes(message);

		if (message.replace(" ", "").isEmpty())
			return false;

		if (sender instanceof Player) {
			Debugger.debug("discord", "[MC->Discord] " + sender.getName() + " send message to '" + textChannel.getName() + "' channel. Message: '" + message + "'");

			final DiscordSRV instance = JavaPlugin.getPlugin(DiscordSRV.class);

			// Dirty: We have to temporarily set a configuration value in
			// DiscordSRV to enable the processChatMessage method to function.
			final String key = "DiscordChatChannelMinecraftToDiscord";
			final Map<String, Object> runtimeValues = ReflectionUtil.getFieldContent(DiscordSRV.config(), "runtimeValues");
			final Object oldValue = runtimeValues.get(key);

			runtimeValues.put(key, true);

			try {
				instance.processChatMessage((Player) sender, message, textChannel.getName(), false);

			} finally {
				if (oldValue == null)
					runtimeValues.remove(key);
				else
					runtimeValues.put(key, oldValue);
			}

		} else {
			Debugger.debug("discord", "[MC->Discord] " + (sender == null ? "No sender " : sender.getName() + " (generic)") + "sent message to '" + textChannel.getName() + "' channel. Message: '" + message + "'");

			DiscordUtil.sendMessage(textChannel, message);
		}

		return true;
	}
}

class AdvancedBanHook {

	boolean isMuted(final UUID uniqueId) {
		return getUnmuteTime(uniqueId) != 0;
	}

	long getUnmuteTime(final UUID uniqueId) {
		try {
			final Player player = Bukkit.getPlayer(uniqueId);

			if (player == null)
				return 0;

			// Use AdvancedBan's own UUID resolver to get the correct identifier.
			// In online mode this returns the dashless UUID, in offline mode it returns the player name.
			final Class<?> uuidManagerClass = ReflectionUtil.lookupClass("me.leoko.advancedban.manager.UUIDManager");
			final Object uuidManager = ReflectionUtil.invokeStatic(uuidManagerClass, "get");
			final Method getUUID = ReflectionUtil.getMethod(uuidManagerClass, "getUUID", String.class);
			final String abIdentifier = ReflectionUtil.invoke(getUUID, uuidManager, player.getName());

			if (abIdentifier == null)
				return 0;

			final Class<?> managerClass = ReflectionUtil.lookupClass("me.leoko.advancedban.manager.PunishmentManager");
			final Object manager = ReflectionUtil.invokeStatic(managerClass, "get");
			final Method getMute = ReflectionUtil.getMethod(managerClass, "getMute", String.class);
			final Object punishment = ReflectionUtil.invoke(getMute, manager, abIdentifier);

			if (punishment == null)
				return 0;

			final Method getEnd = ReflectionUtil.getMethod(punishment.getClass(), "getEnd");
			final long end = ReflectionUtil.invoke(getEnd, punishment);

			return end == -1 ? -1 : end;

		} catch (final Throwable t) {
			if (!t.toString().contains("Could not find class"))
				CommonCore.log("Unable to check if " + uniqueId + " is muted at AdvancedBan. Is the API hook outdated? Got: " + t);

			return 0;
		}
	}
}

class BanManagerHook {

	/*
	 * Return true if the given player is muted.
	 */
	boolean isMuted(final UUID uniqueId) {
		try {
			final Class<?> api = ReflectionUtil.lookupClass("me.confuser.banmanager.common.api.BmAPI");
			final Method isMuted = ReflectionUtil.getMethod(api, "isMuted", UUID.class);

			return ReflectionUtil.invoke(isMuted, null, uniqueId);

		} catch (final Throwable t) {
			if (!t.toString().contains("Could not find class"))
				CommonCore.log("Unable to check if " + uniqueId + " is muted at BanManager. Is the API hook outdated? Got: " + t);

			return false;
		}
	}

	boolean isBanned(final UUID uniqueId) {
		if (!Bukkit.getPluginManager().isPluginEnabled("BanManager"))
			return false;

		if (!ReflectionUtil.isClassAvailable("me.confuser.banmanager.common.api.BmAPI"))
			return false;

		final Class<?> api = ReflectionUtil.lookupClass("me.confuser.banmanager.common.api.BmAPI");

		return ReflectionUtil.invoke(ReflectionUtil.getMethod(api, "isBanned", UUID.class), null, uniqueId);
	}
}

class BentoBoxHook {

	Set<UUID> getIslandVisitors(final Player player) {
		return this.getIslandUsers(player, RanksManager.VISITOR_RANK);
	}

	Set<UUID> getIslandCoops(final Player player) {
		return this.getIslandUsers(player, RanksManager.COOP_RANK);
	}

	Set<UUID> getIslandTrustees(final Player player) {
		return this.getIslandUsers(player, RanksManager.TRUSTED_RANK);
	}

	Set<UUID> getIslandMembers(final Player player) {
		return this.getIslandUsers(player, RanksManager.MEMBER_RANK);
	}

	Set<UUID> getIslandSubOwners(final Player player) {
		return this.getIslandUsers(player, RanksManager.SUB_OWNER_RANK);
	}

	Set<UUID> getIslandOwners(final Player player) {
		return this.getIslandUsers(player, RanksManager.OWNER_RANK);
	}

	Set<UUID> getIslandMods(final Player player) {
		return this.getIslandUsers(player, RanksManager.MOD_RANK);
	}

	Set<UUID> getIslandAdmins(final Player player) {
		return this.getIslandUsers(player, RanksManager.ADMIN_RANK);
	}

	private Set<UUID> getIslandUsers(final Player player, final int rank) {
		final IslandsManager manager = BentoBox.getInstance().getIslands();
		final Optional<Island> maybeIsland = manager.getIslandAt(player.getLocation());

		if (maybeIsland.isPresent()) {
			final Island island = maybeIsland.get();

			return island.getMemberSet(rank);

		} else {
			final UUID uniqueId = player.getUniqueId();

			for (final World world : Bukkit.getWorlds())
				try {
					final Island island = manager.getIsland(world, uniqueId);

					if (island != null)
						return island.getMemberSet(rank);

				} catch (final Throwable t) {
				}
		}

		return new HashSet<>();
	}
}

class BossHook {

	/*
	 * Return the Boss name if the given player is a Boss or null
	 */
	String getBossName(final Entity entity) {
		try {
			final Class<?> api = ReflectionUtil.lookupClass("org.mineacademy.boss.api.BossAPI");
			final Method getBoss = ReflectionUtil.getMethod(api, "getBoss", Entity.class);

			final Object boss = ReflectionUtil.invoke(getBoss, null, entity);

			if (boss != null) {
				final Method getName = ReflectionUtil.getMethod(boss.getClass(), "getName");

				return ReflectionUtil.invoke(getName, boss);
			}

		} catch (final Throwable t) {
			CommonCore.log("Unable to check if " + entity + " is a Boss. Is the API hook outdated? Got: " + t);
		}

		return null;
	}
}

class MythicMobsHook {

	private Boolean legacyVersion = null;

	MythicMobsHook() {
		final Plugin mythicMobs = Bukkit.getPluginManager().getPlugin("MythicMobs");
		final String version = mythicMobs.getDescription().getVersion();

		if (version.startsWith("4."))
			this.legacyVersion = true;

		else if (version.startsWith("5."))
			this.legacyVersion = false;

		else
			CommonCore.warning("Skipping hooking into unsupported MythicMob version " + version + "! Only 4.X.X and 5.X.X are supported.");

	}

	/*
	 * Attempt to return a MythicMob name from the given entity,
	 * or null if the entity is not a MythicMob.
	 */
	String getBossName(final Entity entity) {
		if (this.legacyVersion == null)
			return null;

		if (this.legacyVersion)
			return this.getBossNameV4(entity);

		return this.getBossNameV5Direct(entity);
	}

	private String getBossNameV4(final Entity entity) {
		try {
			final Class<?> mythicMobs = ReflectionUtil.lookupClass("io.lumine.xikage.mythicmobs.MythicMobs");
			final Object instance = ReflectionUtil.invokeStatic(mythicMobs, "inst");
			final Object mobManager = ReflectionUtil.invoke("getMobManager", instance);
			final Optional<Object> activeMob = ReflectionUtil.invoke(ReflectionUtil.getMethod(mobManager.getClass(), "getActiveMob", UUID.class), mobManager, entity.getUniqueId());
			final Object mob = activeMob != null && activeMob.isPresent() ? activeMob.get() : null;

			if (mob != null) {
				final Object mythicEntity = ReflectionUtil.invoke("getEntity", mob);

				if (mythicEntity != null)
					return (String) ReflectionUtil.invoke("getName", mythicEntity);
			}

		} catch (final NoSuchElementException ex) {
		}

		return Remain.getEntityName(entity);
	}

	private String getBossNameV5Direct(final Entity entity) {
		final UUID ourUniqueId = entity.getUniqueId();
		final MobManager mobManager = MythicProvider.get().getMobManager();

		for (final ActiveMob mob : mobManager.getActiveMobs())
			if (ourUniqueId.equals(mob.getUniqueId()))
				return mob.getName();

		return Remain.getEntityName(entity);
	}
}

class LandsHook {

	private final Object landsClass;
	private final Method getArea;
	private final Method getLand;
	private final Method getName;

	LandsHook() {
		final Class<?> lands = ReflectionUtil.lookupClass("me.angeschossen.lands.api.LandsIntegration");
		final Class<?> area = ReflectionUtil.lookupClass("me.angeschossen.lands.api.land.Area");
		final Class<?> land = ReflectionUtil.lookupClass("me.angeschossen.lands.api.land.Land");

		final Method of = ReflectionUtil.getMethod(lands, "of", Plugin.class);

		this.landsClass = ReflectionUtil.invokeStatic(of, BukkitPlugin.getInstance());
		this.getArea = ReflectionUtil.getMethod(lands, "getArea", Location.class);
		this.getLand = ReflectionUtil.getMethod(area, "getLand");
		this.getName = ReflectionUtil.getMethod(land, "getName");
	}

	Collection<Player> getLandPlayers(final Player sender) {
		final List<Player> playersAtLocation = new ArrayList<>();

		final Object senderArea = ReflectionUtil.invoke(this.getArea, this.landsClass, sender.getLocation());
		final Object senderLand = senderArea != null ? ReflectionUtil.invoke(this.getLand, senderArea) : null;

		final boolean senderInWilderness = senderLand == null;
		final String senderLandName = senderInWilderness ? "" : ReflectionUtil.invoke(this.getName, senderLand);

		for (final Player recipient : Remain.getOnlinePlayers()) {

			final Object recipientArea = ReflectionUtil.invoke(this.getArea, this.landsClass, recipient.getLocation());
			final Object recipientLand = recipientArea != null ? ReflectionUtil.invoke(this.getLand, recipientArea) : null;
			final boolean recipientInWilderness = recipientLand == null;

			// Both in wilderness
			if (recipientInWilderness && senderInWilderness)
				playersAtLocation.add(recipient);

			// Other player in land
			if (senderLand == null)
				continue;

			if (recipientLand != null && ReflectionUtil.invoke(this.getName, recipientLand).equals(senderLandName))
				playersAtLocation.add(recipient);
		}

		return playersAtLocation;
	}
}

class ItemsAdderHook {

	private Method areItemsLoadedMethod;
	private Method replaceFontImagesString;
	private Method replaceFontImagesStringNoPlayer;
	private Method replaceFontImagesAdventure;
	private Method replaceFontImagesAdventureNoPlayer;
	private boolean failed = false;

	ItemsAdderHook() {
		try {
			final Class<?> wrapperClass = ReflectionUtil.lookupClass("dev.lone.itemsadder.api.FontImages.FontImageWrapper");

			this.replaceFontImagesString = ReflectionUtil.getMethod(wrapperClass, "replaceFontImages", Permissible.class, String.class);
			this.replaceFontImagesStringNoPlayer = ReflectionUtil.getMethod(wrapperClass, "replaceFontImages", String.class);

			this.replaceFontImagesAdventure = ReflectionUtil.getMethod(wrapperClass, "replaceFontImages", Permissible.class, Component.class);
			this.replaceFontImagesAdventureNoPlayer = ReflectionUtil.getMethod(wrapperClass, "replaceFontImages", Component.class);

			// ItemsAdder before the Permissible rewrite typed the sender parameter as Player
			if (this.replaceFontImagesString == null)
				this.replaceFontImagesString = ReflectionUtil.getMethod(wrapperClass, "replaceFontImages", Player.class, String.class);

			final Class<?> apiClass = ReflectionUtil.lookupClassSilently("dev.lone.itemsadder.api.ItemsAdder");

			if (apiClass != null)
				this.areItemsLoadedMethod = ReflectionUtil.getMethod(apiClass, "areItemsLoaded");

			// Do not stay silently idle if ItemsAdder ever renames the method, the same way Nexo fails early
			if (this.replaceFontImagesString == null && this.replaceFontImagesStringNoPlayer == null
					&& this.replaceFontImagesAdventure == null && this.replaceFontImagesAdventureNoPlayer == null)
				throw new FoException("Found no usable FontImageWrapper#replaceFontImages method", false);

		} catch (final Throwable t) {
			CommonCore.warning("Unable to resolve ItemsAdder API. The plugin will continue to function, but no font images will be replaced. Is the integration outdated?");

			t.printStackTrace();
			this.failed = true;
		}
	}

	SimpleComponent replaceFontImages(final Player player, final SimpleComponent component) {
		return this.doReplaceFontImages(player, component);
	}

	String replaceFontImagesLegacy(final Player player, final String message) {
		return this.doReplaceFontImages(player, message);
	}

	private <T> T doReplaceFontImages(final Player player, final T messageOrComponent) {
		if (this.failed)
			return messageOrComponent;

		try {
			if (!this.isReady())
				return messageOrComponent;

			if (player == null) {
				if (messageOrComponent instanceof SimpleComponent && this.replaceFontImagesAdventureNoPlayer != null) {
					final Component component = ((SimpleComponent) messageOrComponent).toAdventure(null);
					final Component result = (Component) ReflectionUtil.invokeStatic(this.replaceFontImagesAdventureNoPlayer, component);

					return (T) SimpleComponent.fromAdventure(result);

				} else if (messageOrComponent instanceof String && this.replaceFontImagesStringNoPlayer != null) {
					final String message = (String) messageOrComponent;
					final String result = (String) ReflectionUtil.invokeStatic(this.replaceFontImagesStringNoPlayer, message);

					return (T) result;
				}

			} else {
				if (messageOrComponent instanceof SimpleComponent && this.replaceFontImagesAdventure != null) {
					final Component component = ((SimpleComponent) messageOrComponent).toAdventure(null);
					final Component result = (Component) ReflectionUtil.invokeStatic(this.replaceFontImagesAdventure, player, component);

					return (T) SimpleComponent.fromAdventure(result);

				} else if (messageOrComponent instanceof String && this.replaceFontImagesString != null) {
					final String message = (String) messageOrComponent;
					final String result = (String) ReflectionUtil.invokeStatic(this.replaceFontImagesString, player, message);

					return (T) result;
				}
			}

		} catch (final Throwable t) {
			// Keep the message out of the throttled line, logTimed caches by the whole string
			CommonCore.logTimed(60 * 60, "Unable to replace ItemsAdder font images, is ItemsAdder up to date? Error: " + CommonCore.getRootCause(t)
					+ ". This error comes from ItemsAdder, report it there. This message only shows once per hour.");
		}

		// Fallback to original message or component if replacement fails
		return messageOrComponent;
	}

	/*
	 * ItemsAdder loads its content asynchronously after the server starts and drops it again while
	 * /iareload runs, and its API throws a raw NullPointerException when called in that window. This
	 * is the same flag ItemsAdder guards its own API methods with.
	 */
	private boolean isReady() {
		if (this.areItemsLoadedMethod == null)
			return true;

		return (boolean) ReflectionUtil.invokeStatic(this.areItemsLoadedMethod);
	}
}

class NexoHook {

	private Method instanceMethod;
	private Method fontManagerMethod;
	private Method glyphsMethod;
	private Method getIdMethod;
	private Method getPermissionMethod;
	private Method getPlaceholderConfigMethod;
	private Method getTagConfigMethod;
	private Method getPlaceholdersMethod;
	private Method getUnicodesMethod;
	private Method getBaseRegexMethod;
	private Method getGlyphConfigsMethod;
	private Method configPlayerPlaceholderMethod;
	private Method configEscapePlaceholderMethod;
	private Method configEscapeTagMethod;
	private Method configTagMethod;
	private boolean failed = false;

	NexoHook() {
		try {
			final Class<?> nexoPluginClass = ReflectionUtil.lookupClass("com.nexomc.nexo.NexoPlugin");
			final Class<?> fontManagerClass = ReflectionUtil.lookupClass("com.nexomc.nexo.fonts.FontManager");
			final Class<?> glyphClass = ReflectionUtil.lookupClass("com.nexomc.nexo.glyphs.Glyph");

			this.instanceMethod = this.resolveMethod(nexoPluginClass, "instance");
			this.fontManagerMethod = this.resolveMethod(nexoPluginClass, "fontManager");
			this.glyphsMethod = this.resolveMethod(fontManagerClass, "glyphs");
			this.getIdMethod = this.resolveMethod(glyphClass, "getId");
			this.getPermissionMethod = this.resolveMethod(glyphClass, "getPermission");
			this.getPlaceholdersMethod = this.resolveMethod(glyphClass, "getPlaceholders");
			this.getUnicodesMethod = this.resolveMethod(glyphClass, "getUnicodes");

			this.getPlaceholderConfigMethod = ReflectionUtil.getMethod(glyphClass, "getPlaceholderConfig");
			this.getTagConfigMethod = ReflectionUtil.getMethod(glyphClass, "getTagConfig");
			this.getBaseRegexMethod = ReflectionUtil.getMethod(glyphClass, "getBaseRegex");

			// Nexo 1.27.0+ moved the per-glyph replacement configs to FontManager#getGlyphConfigs()
			if (this.getPlaceholderConfigMethod == null || this.getTagConfigMethod == null) {
				final Class<?> configsClass = ReflectionUtil.lookupClass("com.nexomc.nexo.glyphs.GlyphReplacementConfigs");

				this.getGlyphConfigsMethod = this.resolveMethod(fontManagerClass, "getGlyphConfigs");
				this.configPlayerPlaceholderMethod = this.resolveMethod(configsClass, "playerPlaceholderConfig", Player.class);
				this.configEscapePlaceholderMethod = this.resolveMethod(configsClass, "escapePlaceholderConfig", Player.class);
				this.configEscapeTagMethod = this.resolveMethod(configsClass, "escapeTagConfig", Player.class);
				this.configTagMethod = this.resolveMethod(configsClass, "getTagConfig");
			}

		} catch (final Throwable t) {
			CommonCore.warning("Unable to resolve Nexo API. The plugin will continue to function, but no font images will be replaced. Is the integration outdated?");

			t.printStackTrace();
			this.failed = true;
		}
	}

	SimpleComponent replaceFontImages(final Player player, final SimpleComponent component) {
		if (this.failed)
			return component;

		final Object fontManager = this.loadFontManager();

		if (fontManager == null)
			return component;

		Component adventure = component.toAdventure(null);

		if (this.getGlyphConfigsMethod != null) {
			final Object glyphConfigs = ReflectionUtil.invoke(this.getGlyphConfigsMethod, fontManager);
			final TextReplacementConfig placeholderConfig = ReflectionUtil.invoke(this.configPlayerPlaceholderMethod, glyphConfigs, player);

			// Null when the server has no glyph placeholders at all, the player is matched glyph by glyph inside
			if (placeholderConfig != null)
				adventure = adventure.replaceText(placeholderConfig);

			// Unlike the placeholder config, the shared tag config ignores permissions, so we let Nexo escape
			// the placeholders and <glyph:id> tags the player may not use and the tag config below then skips
			// them. The escape is mandatory, not cosmetic: Nexo's packet layer renders every unescaped form
			// permission-blind on the way out, so a denied glyph left bare would still render. Never unescape
			// after: Nexo escapes disallowed forms before us and undoing that would leak them through
			if (player != null) {
				final TextReplacementConfig escapePlaceholderConfig = ReflectionUtil.invoke(this.configEscapePlaceholderMethod, glyphConfigs, player);

				if (escapePlaceholderConfig != null)
					adventure = adventure.replaceText(escapePlaceholderConfig);

				final TextReplacementConfig escapeTagConfig = ReflectionUtil.invoke(this.configEscapeTagMethod, glyphConfigs, player);

				adventure = adventure.replaceText(escapeTagConfig);
			}

			final TextReplacementConfig tagConfig = ReflectionUtil.invoke(this.configTagMethod, glyphConfigs);

			adventure = adventure.replaceText(tagConfig);

		} else
			for (final Object glyph : this.loadGlyphs(fontManager)) {
				if (!this.canSee(player, glyph)) {
					adventure = this.escapeDeniedGlyph(adventure, glyph);

					continue;
				}

				final TextReplacementConfig placeholderConfig = ReflectionUtil.invoke(this.getPlaceholderConfigMethod, glyph);
				final TextReplacementConfig tagConfig = ReflectionUtil.invoke(this.getTagConfigMethod, glyph);

				if (placeholderConfig != null)
					adventure = adventure.replaceText(placeholderConfig);

				if (tagConfig != null)
					adventure = adventure.replaceText(tagConfig);
			}

		return SimpleComponent.fromAdventure(adventure);
	}

	String replaceFontImagesLegacy(final Player player, String message) {
		if (this.failed)
			return message;

		final Object fontManager = this.loadFontManager();

		if (fontManager == null)
			return message;

		for (final Object glyph : this.loadGlyphs(fontManager)) {
			if (!this.canSee(player, glyph)) {
				final String placeholderPattern = this.compileDeniedPlaceholderPattern(glyph);

				if (placeholderPattern != null)
					message = message.replaceAll(placeholderPattern, "\\\\$0");

				message = message.replaceAll(this.compileTagPattern(glyph), "\\\\$0");

				continue;
			}

			final List<String> unicodes = ReflectionUtil.invoke(this.getUnicodesMethod, glyph);

			if (unicodes == null || unicodes.isEmpty())
				continue;

			final String unicode = unicodes.get(0);
			final List<String> placeholders = ReflectionUtil.invoke(this.getPlaceholdersMethod, glyph);

			if (placeholders == null)
				continue;

			for (final String placeholder : placeholders)
				if (placeholder != null && !placeholder.isEmpty())
					message = message.replaceAll("(?<!\\\\)" + Pattern.quote(placeholder), Matcher.quoteReplacement(unicode));
		}

		return message;
	}

	boolean canUseGlyph(final Player player, final String glyphId) {
		if (this.failed)
			return true;

		final Object fontManager = this.loadFontManager();

		if (fontManager == null)
			return true;

		for (final Object glyph : this.loadGlyphs(fontManager))
			if (glyphId.equals(ReflectionUtil.invoke(this.getIdMethod, glyph)))
				return this.canSee(player, glyph);

		return true;
	}

	/*
	 * Nexo's packet layer renders bare glyph placeholders and <glyph:id> tags permission-blind
	 * in outgoing messages, so a denied form must leave here escaped, not merely unreplaced.
	 * The render configs skip single-backslash escaped forms and Nexo unescapes them into plain
	 * text for the viewer. We build the escape ourselves: Nexo's own escape configs before 1.27
	 * corrupt the message, collapsing tags into their alias and double-escaping placeholders.
	 */
	private Component escapeDeniedGlyph(Component adventure, final Object glyph) {
		final String placeholderPattern = this.compileDeniedPlaceholderPattern(glyph);

		if (placeholderPattern != null)
			adventure = adventure.replaceText(this.buildEscapeConfig(placeholderPattern));

		return adventure.replaceText(this.buildEscapeConfig(this.compileTagPattern(glyph)));
	}

	private TextReplacementConfig buildEscapeConfig(final String pattern) {
		return TextReplacementConfig.builder()
				.match(pattern)
				.replacement((match, builder) -> builder.content("\\" + match.group()))
				.build();
	}

	private String compileDeniedPlaceholderPattern(final Object glyph) {
		final List<String> placeholders = ReflectionUtil.invoke(this.getPlaceholdersMethod, glyph);

		if (placeholders == null || placeholders.isEmpty())
			return null;

		final List<String> quoted = new ArrayList<>();

		for (final String placeholder : placeholders)
			if (placeholder != null && !placeholder.isEmpty())
				quoted.add(Pattern.quote(placeholder));

		return quoted.isEmpty() ? null : "(?<!\\\\)(?:" + String.join("|", quoted) + ")";
	}

	private String compileTagPattern(final Object glyph) {
		if (this.getBaseRegexMethod != null)
			return ReflectionUtil.invoke(this.getBaseRegexMethod, glyph).toString();

		final String glyphId = ReflectionUtil.invoke(this.getIdMethod, glyph);

		return "(?<!\\\\)<(?:glyph|g):" + Pattern.quote(glyphId) + "(?::[^>]*)?>";
	}

	private Collection<?> loadGlyphs(final Object fontManager) {
		return ReflectionUtil.invoke(this.glyphsMethod, fontManager);
	}

	/*
	 * Nexo loads its content in an async task after enabling, so until that finishes its plugin
	 * instance is either null or an unassigned Kotlin lateinit that throws when read. Both mean
	 * Nexo is not ready rather than that the replacement failed, so we return no font manager.
	 */
	private Object loadFontManager() {
		Object plugin;

		try {
			plugin = ReflectionUtil.invokeStatic(this.instanceMethod);

		} catch (final Throwable t) {
			if (!CommonCore.getRootCause(t).getClass().getName().endsWith("UninitializedPropertyAccessException"))
				throw t;

			return null;
		}

		// Nexo builds its font manager on first access and registers a listener while doing so, which the
		// server refuses until Nexo is enabled. We get here first when the load order puts us in front of
		// Nexo, typically on the legacy plugin loading strategy that breaks soft dependency cycles arbitrarily
		if (plugin == null || !((Plugin) plugin).isEnabled())
			return null;

		return ReflectionUtil.invoke(this.fontManagerMethod, plugin);
	}

	private boolean canSee(final Player player, final Object glyph) {
		if (player == null)
			return true;

		final String permission = ReflectionUtil.invoke(this.getPermissionMethod, glyph);

		return permission == null || permission.isEmpty() || player.hasPermission(permission);
	}

	private Method resolveMethod(final Class<?> clazz, final String methodName, final Class<?>... args) {
		final Method method = ReflectionUtil.getMethod(clazz, methodName, args);

		if (method == null)
			throw new FoException("Missing Nexo method " + clazz.getSimpleName() + "#" + methodName + ", your Nexo version is unsupported", false);

		return method;
	}
}

/*
 * CraftEngine ships only as a Paper plugin and shades its own adventure into
 * net.momirealms.craftengine.libraries.adventure, so we bridge over that namespace
 * gap reflectively via the String-based emoji APIs (replaceMiniMessageEmoji /
 * replaceJsonEmoji) where the boundary is plain text and safe across class loaders.
 * Without this bridge ChatControl rebuilds the broadcast component from scratch and
 * the player's typed ":smile:" reaches receivers literally - CraftEngine's own
 * AsyncChatDecorateEvent listener only rewrites the chat preview, not the broadcast.
 *
 * We bind to the 2-arg default methods (not the 3-arg abstract ones) so CraftEngine
 * applies the operator-configured emoji.max-emojis-per-parse cap from its own config.
 * Class#getMethod (not ReflectionUtil.getMethod) is used because the defaults live on
 * the FontManager interface and Foundation's helper walks only the superclass chain.
 */
class CraftEngineHook {

	private Method instanceMethod;
	private Method replaceMiniMessageEmojiMethod;
	private Method replaceJsonEmojiMethod;
	private Method adaptPlayerMethod;
	private Method emojiTextResultText;
	private Method emojiTextResultReplaced;
	private boolean failed = false;

	CraftEngineHook() {
		try {
			final Class<?> fontManagerClass = ReflectionUtil.lookupClass("net.momirealms.craftengine.bukkit.font.BukkitFontManager");
			final Class<?> cePlayerClass = ReflectionUtil.lookupClass("net.momirealms.craftengine.core.entity.player.Player");
			final Class<?> adaptorsClass = ReflectionUtil.lookupClass("net.momirealms.craftengine.bukkit.api.BukkitAdaptors");
			final Class<?> textResultClass = ReflectionUtil.lookupClass("net.momirealms.craftengine.core.font.EmojiTextProcessResult");

			this.instanceMethod = fontManagerClass.getMethod("instance");
			this.replaceMiniMessageEmojiMethod = fontManagerClass.getMethod("replaceMiniMessageEmoji", String.class, cePlayerClass);
			this.replaceJsonEmojiMethod = fontManagerClass.getMethod("replaceJsonEmoji", String.class, cePlayerClass);
			this.adaptPlayerMethod = adaptorsClass.getMethod("adapt", Player.class);
			this.emojiTextResultText = textResultClass.getMethod("text");
			this.emojiTextResultReplaced = textResultClass.getMethod("replaced");

		} catch (final Throwable t) {
			CommonCore.warning("Unable to resolve CraftEngine API. The plugin will continue to function, but no emoji replacement will be performed. Is the integration outdated?");

			t.printStackTrace();
			this.failed = true;
		}
	}

	SimpleComponent replaceFontImages(final Player player, final SimpleComponent component) {
		if (this.failed || component == null)
			return component;

		try {
			final Object fontManager = ReflectionUtil.invokeStatic(this.instanceMethod);

			if (fontManager == null)
				return component;

			final String json = GsonComponentSerializer.gson().serialize(component.toAdventure(null));
			final Object result = ReflectionUtil.invoke(this.replaceJsonEmojiMethod, fontManager, json, this.adaptPlayer(player));

			if (result == null || !(boolean) ReflectionUtil.invoke(this.emojiTextResultReplaced, result))
				return component;

			final String newJson = ReflectionUtil.invoke(this.emojiTextResultText, result);

			return SimpleComponent.fromAdventure(GsonComponentSerializer.gson().deserialize(newJson));

		} catch (final Throwable t) {
			// Keep the message out of the throttled line, logTimed caches by the whole string
			CommonCore.logTimed(60 * 60, "Unable to replace CraftEngine emojis, is CraftEngine up to date? Error: " + CommonCore.getRootCause(t)
					+ ". This error comes from CraftEngine, report it there. This message only shows once per hour.");

			return component;
		}
	}

	String replaceFontImagesLegacy(final Player player, final String message) {
		if (this.failed || message == null || message.isEmpty())
			return message;

		try {
			final Object fontManager = ReflectionUtil.invokeStatic(this.instanceMethod);

			if (fontManager == null)
				return message;

			final Object result = ReflectionUtil.invoke(this.replaceMiniMessageEmojiMethod, fontManager, message, this.adaptPlayer(player));

			if (result == null || !(boolean) ReflectionUtil.invoke(this.emojiTextResultReplaced, result))
				return message;

			return ReflectionUtil.invoke(this.emojiTextResultText, result);

		} catch (final Throwable t) {
			// Keep the message out of the throttled line, logTimed caches by the whole string
			CommonCore.logTimed(60 * 60, "Unable to replace CraftEngine legacy emojis, is CraftEngine up to date? Error: " + CommonCore.getRootCause(t)
					+ ". This error comes from CraftEngine, report it there. This message only shows once per hour.");

			return message;
		}
	}

	private Object adaptPlayer(final Player player) {
		return player == null ? null : ReflectionUtil.invokeStatic(this.adaptPlayerMethod, player);
	}
}

class PartiesHook {

	boolean isInSameParty(final Player player1, final Player player2) {
		try {
			return Parties.getApi().areInTheSameParty(player1.getUniqueId(), player2.getUniqueId());

		} catch (final Throwable t) {
			return false;
		}
	}
}

class PAFHook {

	boolean isInSameParty(final Player player1, final Player player2) {
		try {
			final PAFPlayerManager playerManager = PAFPlayerManager.getInstance();

			if (playerManager == null)
				return false;

			final PAFPlayer pafPlayer1 = playerManager.getPlayer(player1.getUniqueId());
			final PAFPlayer pafPlayer2 = playerManager.getPlayer(player2.getUniqueId());

			if (pafPlayer1 == null || pafPlayer2 == null)
				return false;

			final PartyManager partyManager = PartyManager.getInstance();

			if (partyManager == null)
				return false;

			final PlayerParty party = partyManager.getParty(pafPlayer1);

			return party != null && party.isInParty(pafPlayer2);

		} catch (final Throwable t) {
			return false;
		}
	}
}