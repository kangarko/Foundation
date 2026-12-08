package org.mineacademy.fo.settings;

import java.io.File;
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

import org.mineacademy.fo.ChatUtil;
import org.mineacademy.fo.CommonCore;
import org.mineacademy.fo.FileUtil;
import org.mineacademy.fo.ValidCore;
import org.mineacademy.fo.exception.FoException;

import lombok.NonNull;

/**
 * A special class that can store loaded {@link YamlConfig} files
 * <p>
 * DOES NOT INVOKE {@link YamlConfig#loadAndExtract(String, String)}
 * for you, you must invoke it by yourself as you otherwise normally would!
 *
 * @param <T>
 */
public final class ConfigItems<T extends YamlConfig> {

	private static final String OLD_NAMES_PATH = "Old_Names";

	/**
	 * A map and a list of all loaded items for performance. Concurrent because on Folia
	 * items are read and mutated from different region threads, such as RegionTracker
	 * iterating disk regions every second while a command thread creates one.
	 */
	private final Map<String, T> loadedItemsMap = new ConcurrentHashMap<>();
	private final Map<String, T> oldNamesMap    = new ConcurrentHashMap<>();
	private List<T> items                       = new CopyOnWriteArrayList<>(); // non final, can be sorted later
	private final List<String> itemNames        = new CopyOnWriteArrayList<>();

	/**
	 * The item type this class stores, such as "variable, "format", or "arena class"
	 */
	private final String type;

	/**
	 * The folder name where the items are stored, this must be the same
	 * on both your JAR file and in your plugin folder, for example
	 * "classes/" in your JAR file and "classes/" in your plugin folder
	 */
	private final String folder;

	/**
	 * How we are going to instantiate a single class from file?
	 *
	 * This is for advanced use only, by default, each config item is the same class
	 * for example in Boss plugin, each boss in bosses/ folder will make a Boss class.
	 *
	 * Examples where this can be useful: If you have a minigame plugin and want to store
	 * different minigames in one folder such as MobArena and BedWars both in games/ folder,
	 * then you will read the "Type" key in each arena file by opening the file name provided
	 * in the function as config and returning the specific arena class from a key in that file.
	 */
	private final Function<String, Class<T>> prototypeCreator;

	/**
	 * Are all items stored in a single file?
	 */
	private final boolean singleFile;

	/**
	 * The custom function to sort items, null for A-B sorting.
	 */
	private final Function<List<T>, List<T>> listComparator;

	/**
	 * Create a new config items instance
	 *
	 * @param type
	 * @param folder
	 * @param prototypeCreator
	 * @param singleFile
	 * @param listComparator
	 */
	private ConfigItems(final String type, final String folder, final Function<String, Class<T>> prototypeCreator, final boolean singleFile, final Function<List<T>, List<T>> listComparator) {
		this.type = type;
		this.folder = folder;
		this.prototypeCreator = prototypeCreator;
		this.singleFile = singleFile;
		this.listComparator = listComparator;
	}

	/**
	 * Load items from the given folder
	 *
	 * @param <P>
	 * @param folder
	 * @param prototypeClass
	 * @return
	 */
	public static <P extends YamlConfig> ConfigItems<P> fromFolder(final String folder, final Class<P> prototypeClass) {
		return fromFolder(folder, prototypeClass, null);
	}

	/**
	 * Load items from the given folder
	 *
	 * @param <P>
	 * @param folder
	 * @param prototypeClass
	 * @param listComparator
	 * @return
	 */
	public static <P extends YamlConfig> ConfigItems<P> fromFolder(final String folder, final Class<P> prototypeClass, final Function<List<P>, List<P>> listComparator) {
		return fromFolder(folder, fileName -> prototypeClass, listComparator);
	}

	/**
	 * Load items from the given folder
	 *
	 * @param <P>
	 * @param folder
	 * @param prototypeCreator
	 * @return
	 */
	public static <P extends YamlConfig> ConfigItems<P> fromFolder(final String folder, final Function<String, Class<P>> prototypeCreator) {
		return fromFolder(folder, prototypeCreator, null);
	}

	/**
	 * Load items from the given folder
	 *
	 * @param <P>
	 * @param folder
	 * @param prototypeCreator
	 * @param listComparator
	 * @return
	 */
	public static <P extends YamlConfig> ConfigItems<P> fromFolder(final String folder, final Function<String, Class<P>> prototypeCreator, final Function<List<P>, List<P>> listComparator) {
		return new ConfigItems<>(folder.substring(0, folder.length() - (folder.endsWith("es") && !folder.contains("rule") && !folder.contains("variable") ? 2 : folder.endsWith("s") ? 1 : 0)), folder, prototypeCreator, false, listComparator);
	}

	/**
	 * Load items from the given YAML file path
	 *
	 * @param <P>
	 * @param path
	 * @param file
	 * @param prototypeClass
	 * @return
	 */
	public static <P extends YamlConfig> ConfigItems<P> fromFile(final String path, final String file, final Class<P> prototypeClass) {
		return fromFile(path, file, fileName -> prototypeClass);
	}

	/**
	 * Load items from the given YAML file path
	 *
	 * @param <P>
	 * @param path
	 * @param file
	 * @param prototypeClass
	 * @param listComparator
	 * @return
	 */
	public static <P extends YamlConfig> ConfigItems<P> fromFile(final String path, final String file, final Class<P> prototypeClass, final Function<List<P>, List<P>> listComparator) {
		return fromFile(path, file, fileName -> prototypeClass, listComparator);
	}

	/**
	 * Load items from the given YAML file path
	 *
	 * @param <P>
	 * @param path
	 * @param file
	 * @param prototypeCreator
	 * @return
	 */
	public static <P extends YamlConfig> ConfigItems<P> fromFile(final String path, final String file, final Function<String, Class<P>> prototypeCreator) {
		return fromFile(path, file, prototypeCreator, null);
	}

	/**
	 * Load items from the given YAML file path
	 *
	 * @param <P>
	 * @param path
	 * @param file
	 * @param prototypeCreator
	 * @param listComparator
	 * @return
	 */
	public static <P extends YamlConfig> ConfigItems<P> fromFile(final String path, final String file, final Function<String, Class<P>> prototypeCreator, final Function<List<P>, List<P>> listComparator) {
		return new ConfigItems<>(path, file, prototypeCreator, true, listComparator);
	}

	/**
	 * Load all item classes by creating a new instance of them and copying their folder from JAR to disk
	 */
	public void loadItems() {
		this.loadItems(null);
	}

	/**
	 * Load all item classes by creating a new instance of them and copying their folder from JAR to disk
	 *
	 * @param loader for advanced loading mechanisms, most people wont use this
	 */
	public void loadItems(final Consumer<File> loader) {

		// Clear old items
		this.loadedItemsMap.clear();
		this.oldNamesMap.clear();
		this.items.clear();
		this.itemNames.clear();

		if (this.singleFile) {
			final File file = FileUtil.extract(this.folder);
			final YamlConfig config = YamlConfig.fromFile(file);

			if (config.isSet(this.type))
				for (final String name : config.getMap(this.type).keySet())
					this.loadOrCreateItem(name);
		} else {
			// Try copy items from our JAR
			if (!FileUtil.getFile(this.folder).exists())
				FileUtil.extractFolderFromJar(this.folder + "/", this.folder);

			// Load items on our disk
			final File[] files = FileUtil.getFiles(this.folder, "yml");

			for (final File file : files) {
				final String name = FileUtil.getFileName(file);
				final T existing  = this.findLoadedItem(name);

				if (existing != null)
					CommonCore.warning("Skipping " + file + " because " + existing.getFile() + " has the same name in another letter case. Merge the two files or rename one of them.");

				else if (loader != null)
					loader.accept(file);

				else {
					try {
						this.loadOrCreateItem(name);

					} catch (final Throwable t) {
						CommonCore.error(t, "Error loading " + file);
					}
				}
			}
		}
	}

	/**
	 * Create the class (make new instance of) by the given name,
	 * the class must have a private constructor taking in the String (name) or nothing
	 *
	 * @param name
	 * @return
	 */
	public T loadOrCreateItem(@NonNull final String name) {
		return this.loadOrCreateItem(name, null);
	}

	/**
	 * Create the class (make new instance of) by the given name,
	 * the class must have a private constructor taking in the String (name) or nothing
	 *
	 * @param name
	 * @param instantiator by default we create new instances of your item by calling its constructor,
	 *                     which either can be a no args one or one taking a single argument, the name. If that is not
	 *                     sufficient, you can supply your custom instantiator here.
	 * @return
	 */
	public T loadOrCreateItem(@NonNull final String name, final Supplier<T> instantiator) {
		ValidCore.checkBoolean(this.findLoadedItem(name) == null, "Item " + (this.type == null ? "" : this.type + " ") + "named " + name + " already exists! Available: " + this.getItemNames());

		// Create a new instance of our item
		T item = null;
		boolean errorHandled = false;

		try {

			if (instantiator != null)
				item = instantiator.get();

			else {
				Constructor<T> constructor = null;
				boolean nameConstructor = true;

				final Class<T> prototypeClass = this.prototypeCreator.apply(name);
				ValidCore.checkNotNull(prototypeClass);

				try {
					constructor = prototypeClass.getDeclaredConstructor(String.class);

				} catch (final Throwable t) {
					try {
						constructor = prototypeClass.getDeclaredConstructor();

						nameConstructor = false;
					} catch (final Throwable tt) {
						// User forgot his constructor
					}
				}

				ValidCore.checkBoolean(constructor != null && (Modifier.isPrivate(constructor.getModifiers()) || Modifier.isProtected(constructor.getModifiers())),
						"Your class " + prototypeClass + " must also have a private or a protected constructor taking a String or nothing! Found: " + constructor);

				constructor.setAccessible(true);

				try {
					if (nameConstructor)
						item = constructor.newInstance(name);
					else
						item = constructor.newInstance();

				} catch (final Throwable t) {
					final Throwable mistake = CommonCore.findUserMistake(t);

					if (mistake == null)
						throw new FoException(t, "Failed to load " + (this.type == null ? prototypeClass.getSimpleName() : this.type) + " " + name + " from " + constructor, false);

					CommonCore.warning("Failed to load " + (this.type == null ? prototypeClass.getSimpleName() : this.type) + " " + name + ": " + mistake.getMessage());

					errorHandled = true;
				}
			}

			// Register
			if (item != null) {
				this.loadedItemsMap.put(name, item);
				this.items.add(item);
				this.itemNames.add(name);

				for (final String oldName : this.getOldNames(item))
					this.oldNamesMap.put(oldName.toLowerCase(Locale.ROOT), item);

				// Custom reordering
				if (this.listComparator != null)
					this.items = this.listComparator.apply(this.items);

				Collections.sort(this.itemNames, String.CASE_INSENSITIVE_ORDER);
			}

		} catch (final Throwable t) {
			CommonCore.throwError(t, "Failed to load " + name + (this.singleFile ? "" : " from " + this.folder));
		}

		if (!errorHandled)
			ValidCore.checkNotNull(item, "Failed to initialize " + name + " from " + this.folder);

		return item;
	}

	/**
	 * Remove the given item by instance
	 *
	 * @param item
	 */
	public void removeItem(@NonNull final T item) {
		this.removeItemByName(item.getFileName());
	}

	/**
	 * Remove the given item by instance
	 *
	 * @param name
	 */
	public void removeItemByName(@NonNull final String name) {
		final T item = this.findItem(name);
		ValidCore.checkNotNull(item, ChatUtil.capitalize(this.type) + " " + name + " not loaded. Available: " + this.getItemNames());

		final String fileName = item.getFileName();

		if (this.singleFile)
			item.save("", null);
		else
			item.getFile().delete();

		this.loadedItemsMap.remove(fileName);
		this.oldNamesMap.values().removeIf(value -> value == item);
		this.items.remove(item);
		this.itemNames.remove(fileName);
	}

	public void renameItem(@NonNull final T item, @NonNull final String newName) {
		final File newFile   = this.getItemFile(newName);
		final String oldName = item.getFileName();
		final T existing     = this.findItem(newName);

		ValidCore.checkBoolean(this.loadedItemsMap.get(oldName) == item, "Cannot rename " + oldName + " because it is not loaded. Available: " + this.getItemNames());
		ValidCore.checkBoolean(existing == null || existing == item, ChatUtil.capitalize(this.type) + " named " + newName + " already exists");

		if (oldName.equals(newName))
			return;

		final boolean caseOnly = oldName.equalsIgnoreCase(newName);
		final File oldFile     = item.getFile();

		if (newFile.exists() && !caseOnly)
			throw new FoException("Cannot rename " + oldFile + " because " + newFile + " already exists", false);

		final List<String> oldNames = new ArrayList<>();

		for (final String previousName : this.getOldNames(item))
			if (!previousName.equalsIgnoreCase(newName) && !previousName.equalsIgnoreCase(oldName))
				oldNames.add(previousName);

		if (!caseOnly)
			oldNames.add(oldName);

		if (!oldFile.renameTo(newFile))
			throw new FoException("Unable to rename " + oldFile + " to " + newFile.getName() + ", check that the server can write to " + oldFile.getParentFile(), false);

		item.setFile(newFile);

		this.loadedItemsMap.remove(oldName);
		this.loadedItemsMap.put(newName, item);
		this.oldNamesMap.values().removeIf(value -> value == item);

		for (final String previousName : oldNames)
			this.oldNamesMap.put(previousName.toLowerCase(Locale.ROOT), item);

		this.itemNames.remove(oldName);
		this.itemNames.add(newName);

		if (this.listComparator != null)
			this.items = this.listComparator.apply(this.items);

		Collections.sort(this.itemNames, String.CASE_INSENSITIVE_ORDER);

		item.set(OLD_NAMES_PATH, oldNames.isEmpty() ? null : oldNames);
		item.save();
	}

	public T duplicateItem(@NonNull final T item, @NonNull final String newName) {
		final File newFile = this.getItemFile(newName);

		ValidCore.checkBoolean(this.findItem(newName) == null, ChatUtil.capitalize(this.type) + " named " + newName + " already exists");

		if (newFile.exists())
			throw new FoException("Cannot duplicate " + item.getFile() + " because " + newFile + " already exists", false);

		final YamlConfig copy = YamlConfig.fromFile(item.getFile());

		copy.setFile(newFile);
		copy.set(OLD_NAMES_PATH, null);
		copy.save();

		return this.loadOrCreateItem(newName);
	}

	public List<String> getOldNames(@NonNull final T item) {
		if (!item.isSet(OLD_NAMES_PATH))
			return new ArrayList<>();

		return item.getStringList(OLD_NAMES_PATH);
	}

	public String findFreeName(@NonNull final String name) {
		String freeName = name;

		for (int number = 1; this.isItemLoaded(freeName) || this.getItemFile(freeName).exists(); number++)
			freeName = name + number;

		return freeName;
	}

	private File getItemFile(final String name) {
		ValidCore.checkBoolean(!this.singleFile, "All items in " + this.folder + " share one file, so " + name + " has no file of its own");
		ValidCore.checkBoolean(new File(name).getName().equals(name), ChatUtil.capitalize(this.type) + " name cannot be a path: " + name);

		return FileUtil.getFile(this.folder + "/" + name + ".yml");
	}

	/**
	 * Check if the given name belongs to a loaded item, or was its name before a rename
	 *
	 * @param name
	 * @return
	 */
	public boolean isItemLoaded(final String name) {
		return this.findItem(name) != null;
	}

	/**
	 * Return the item instance by name, or by its name before a rename, or null if not loaded
	 *
	 * @param name
	 * @return
	 */
	public T findItem(@NonNull final String name) {
		final T item = this.findLoadedItem(name);

		return item != null ? item : this.oldNamesMap.get(name.toLowerCase(Locale.ROOT));
	}

	private T findLoadedItem(final String name) {
		final T item = this.loadedItemsMap.get(name);

		// Fallback to case insensitive
		if (item == null)
			for (final Map.Entry<String, T> entry : this.loadedItemsMap.entrySet())
				if (entry.getKey().equalsIgnoreCase(name))
					return entry.getValue();

		return item;
	}

	/**
	 * Return all loaded items, any modifications will be lost on reload
	 * Sorted using the list comparator in the static methods if set
	 *
	 * @return
	 */
	public List<T> getItems() {
		return this.items;
	}

	/**
	 * Return all loaded item names, any modifications will be lost on reload
	 *
	 * @return
	 */
	public List<String> getItemNames() {
		return this.itemNames;
	}
}