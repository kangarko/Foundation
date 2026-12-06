package org.mineacademy.fo.command;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import org.mineacademy.fo.CommonCore;
import org.mineacademy.fo.exception.FoException;
import org.mineacademy.fo.exception.YamlSyntaxError;
import org.mineacademy.fo.platform.Platform;
import org.mineacademy.fo.settings.Lang;
import org.mineacademy.fo.settings.YamlConfig;

/**
 * A simple predefined sub-command for quickly reloading the plugin
 * using /{label} reload|rl
 */
public final class ReloadCommand extends SimpleCommandCore {

	/**
	 * Create a new sub-command with the given label registered in the given command group.
	 *
	 * @param label
	 */
	public ReloadCommand(final String label) {
		this(label, null);
	}

	/**
	 * Create a new sub-command with the given label registered in the given command group.
	 *
	 * @param label
	 * @param permission
	 */
	public ReloadCommand(final String label, final String permission) {
		super(label);

		if (permission != null)
			this.setPermission(permission);

		this.setMaxArguments(0);
		this.setDescription(Lang.component("command-reload-description"));
	}

	@Override
	protected void onCommand() {
		handleCommand(this);
	}

	static void handleCommand(final SimpleCommandCore command) {
		try {
			command.tellInfo(Lang.component("command-reload-started"));
			final List<String> erroredFiles = new ArrayList<>();

			final List<File> yamlFiles = new ArrayList<>();

			collectYamlFiles(Platform.getPlugin().getDataFolder(), yamlFiles);

			for (final File file : yamlFiles) {
				if (!Platform.getPlugin().isCheckedBeforeReload(file))
					continue;

				try {
					YamlConfig.fromFile(file);

				} catch (final YamlSyntaxError err) {
					CommonCore.warning(err.getMessage());

					erroredFiles.add(file.getName());

				} catch (final FoException ex) {
					// Well formed YAML that is not a configuration, such as a word list an admin keeps in
					// the plugin folder. Only the code loading it as a configuration can tell whether that
					// is a problem, and it reports it then.
				}
			}

			if (!erroredFiles.isEmpty()) {
				command.tellError(Lang.component("command-reload-file-load-error", "files", String.join(", ", erroredFiles)));

				return;
			}

			Platform.getPlugin().reload();

			command.tellSuccess(Lang.component("command-reload-success"));

		} catch (final Throwable t) {
			final Throwable mistake = CommonCore.findUserMistake(t);

			command.tellError(Lang.component("command-reload-fail", "error", t.getMessage() != null ? t.getMessage() : "unknown"));

			if (mistake == null)
				t.printStackTrace();
			else if (!command.audience.isConsole())
				CommonCore.warning(mistake.getMessage());
		}
	}

	/*
	 * Get a list of all files ending with "yml" in the given directory
	 * and its subdirectories
	 */
	static List<File> collectYamlFiles(final File directory, final List<File> list) {
		final File[] files = directory.listFiles();

		// Null when the path is not a folder or cannot be read, both meaning no files to collect
		if (files != null)
			for (final File file : files) {
				if (file.getName().endsWith("yml"))
					list.add(file);

				if (file.isDirectory())
					collectYamlFiles(file, list);
			}

		return list;
	}

	/**
	 * @see org.mineacademy.fo.command.SimpleCommandCore#tabComplete()
	 */
	@Override
	protected List<String> tabComplete() {
		return NO_COMPLETE;
	}
}