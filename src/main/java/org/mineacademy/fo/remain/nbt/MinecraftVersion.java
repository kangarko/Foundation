package org.mineacademy.fo.remain.nbt;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

import org.bukkit.Bukkit;

/**
 * This class acts as the "Brain" of the NBTApi. It contains the main logger for
 * other classes,registers bStats and checks rather Maven shading was done
 * correctly.
 *
 * @author tr7zw
 *
 */

public enum MinecraftVersion {
	UNKNOWN(Integer.MAX_VALUE), // Use the newest known mappings
	MC1_7_R4(174),
	MC1_8_R3(183),
	MC1_9_R1(191),
	MC1_9_R2(192),
	MC1_10_R1(1101),
	MC1_11_R1(1111),
	MC1_12_R1(1121),
	MC1_13_R1(1131),
	MC1_13_R2(1132),
	MC1_14_R1(1141),
	MC1_15_R1(1151),
	MC1_16_R1(1161),
	MC1_16_R2(1162),
	MC1_16_R3(1163),
	MC1_17_R1(1171),
	MC1_18_R1(1181, true),
	MC1_18_R2(1182, true),
	MC1_19_R1(1191, true),
	MC1_19_R2(1192, true),
	MC1_19_R3(1193, true),
	MC1_20_R1(1201, true),
	MC1_20_R2(1202, true),
	MC1_20_R3(1203, true),
	MC1_20_R4(1204, true),
	MC1_21_R1(1211, true),
	MC1_21_R2(1212, true),
	MC1_21_R3(1213, true),
	MC1_21_R4(1214, true),
	MC1_21_R5(1215, true),
	MC1_21_R6(1216, true),
	MC1_21_R7(1217, true),
	MC26_1(260100, true),
	MC26_2(260200, true),
	MC26_3(260300, true),
	MC26_4(260400, true);

	private static MinecraftVersion version;

	private static Boolean isForgePresent;
	private static Boolean isNeoForgePresent;
	private static Boolean isFabricPresent;
	private static Boolean isFoliaPresent;

	private final int versionId;
	private final boolean mojangMapping;

	private static final Map<String, MinecraftVersion> VERSION_TO_REVISION = new HashMap<String, MinecraftVersion>() {
		{
			this.put("1.20", MC1_20_R1);
			this.put("1.20.1", MC1_20_R1);
			this.put("1.20.2", MC1_20_R2);
			this.put("1.20.3", MC1_20_R3);
			this.put("1.20.4", MC1_20_R3);
			this.put("1.20.5", MC1_20_R4);
			this.put("1.20.6", MC1_20_R4);
			this.put("1.21", MC1_21_R1);
			this.put("1.21.1", MC1_21_R1);
			this.put("1.21.2", MC1_21_R2);
			this.put("1.21.3", MC1_21_R2);
			this.put("1.21.4", MC1_21_R3);
			this.put("1.21.5", MC1_21_R4);
			this.put("1.21.6", MC1_21_R5);
			this.put("1.21.7", MC1_21_R5);
			this.put("1.21.8", MC1_21_R5);
			this.put("1.21.9", MC1_21_R6);
			this.put("1.21.10", MC1_21_R6);
			this.put("1.21.11", MC1_21_R7);
			this.put("26.1", MC26_1);
			this.put("26.2", MC26_2);
			this.put("26.3", MC26_3);
			this.put("26.4", MC26_4);
		}
	};

	MinecraftVersion(int versionId) {
		this(versionId, false);
	}

	MinecraftVersion(int versionId, boolean mojangMapping) {
		this.versionId = versionId;
		this.mojangMapping = mojangMapping;
	}

	/**
	 * @return A simple comparable Integer, representing the version.
	 */
	public int getVersionId() {
		return this.versionId;
	}

	/**
	 * @return True if method names are in Mojang format and need to be remapped
	 *         internally
	 */
	public boolean isMojangMapping() {
		return this.mojangMapping;
	}

	/**
	 * This method is required to hot-wire the plugin during mappings generation for
	 * newer mc versions thanks to md_5 not used mojmap.
	 *
	 * @return
	 */
	public String getPackageName() {
		if (this == UNKNOWN)
			try {
				return Bukkit.getServer().getClass().getPackage().getName().split("\\.")[3];
			} catch (final Exception ex) {
				// ignore, paper without remap, will fail
			}
		return this.name().replace("MC", "v");
	}

	/**
	 * Returns true if the current versions is at least the given Version
	 *
	 * @param version The minimum version
	 * @return
	 */
	public static boolean isAtLeastVersion(MinecraftVersion version) {
		return getVersion().getVersionId() >= version.getVersionId();
	}

	/**
	 * Returns true if the current versions newer (not equal) than the given version
	 *
	 * @param version The minimum version
	 * @return
	 */
	public static boolean isNewerThan(MinecraftVersion version) {
		return getVersion().getVersionId() > version.getVersionId();
	}

	/**
	 * Getter for this servers MinecraftVersion. Also init's bStats and checks the
	 * shading.
	 *
	 * @return The enum for the MinecraftVersion this server is running
	 */
	public static MinecraftVersion getVersion() {
		if (version != null)
			return version;
		try {
			final String ver = Bukkit.getServer().getClass().getPackage().getName().split("\\.")[3];

			version = MinecraftVersion.valueOf(ver.replace("v", "MC"));

		} catch (final Exception ex) {
			version = VERSION_TO_REVISION.get(Bukkit.getServer().getBukkitVersion().split("-")[0]);

			if (version == null) {
				// check for modern versions with the new versioning scheme, also the new paper version format
				final String versionString = Bukkit.getServer().getBukkitVersion().split("-")[0].split(".build")[0];
				for (final Entry<String, MinecraftVersion> entry : VERSION_TO_REVISION.entrySet())
					if (versionString.startsWith(entry.getKey()) && version == null)
						version = entry.getValue();
					// pick the highest revision that matches the version string, in case 26.1.3 is somehow different to 26.1
					else if (versionString.startsWith(entry.getKey()) && entry.getValue().getVersionId() > version.getVersionId())
						version = entry.getValue();
			}
			if (version == null)
				version = UNKNOWN;
		}

		return version;
	}

	/**
	 * @return True, if Fabric is present
	 */
	public static boolean isFabricPresent() {
		if (isFabricPresent != null)
			return isFabricPresent;

		try {
			Class.forName("net.fabricmc.api.ModInitializer");

			isFabricPresent = true;

		} catch (final Exception ex) {
			isFabricPresent = false;
		}

		return isFabricPresent;
	}

	/**
	 * @return True, if Forge is present
	 */
	public static boolean isForgePresent() {
		if (isForgePresent != null)
			return isForgePresent;

		try {
			if (getVersion() == MinecraftVersion.MC1_7_R4)
				Class.forName("cpw.mods.fml.common.Loader");
			else
				Class.forName("net.minecraftforge.fml.common.Loader");

			isForgePresent = true;

		} catch (final Exception ex) {
			isForgePresent = false;
		}

		return isForgePresent;
	}

	/**
	 * @return True, if NeoForge is present
	 */
	public static boolean isNeoForgePresent() {
		if (isNeoForgePresent != null)
			return isNeoForgePresent;

		try {
			Class.forName("net.neoforged.neoforge.common.NeoForge");

			isNeoForgePresent = true;
		} catch (final Exception ex) {
			isNeoForgePresent = false;
		}

		return isNeoForgePresent;
	}

	/**
	 * @return True, if Folia is present
	 */
	public static boolean isFoliaPresent() {
		if (isFoliaPresent != null)
			return isFoliaPresent;

		try {
			Class.forName("io.papermc.paper.threadedregions.RegionizedServer");

			isFoliaPresent = true;
		} catch (final Exception ex) {
			isFoliaPresent = false;
		}

		return isFoliaPresent;
	}
}
