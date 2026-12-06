package org.mineacademy.fo.exception;

import java.io.File;
import java.util.Locale;
import java.util.Optional;

import org.snakeyaml.engine.v2.exceptions.Mark;
import org.snakeyaml.engine.v2.exceptions.MarkedYamlEngineException;
import org.snakeyaml.engine.v2.exceptions.ReaderException;

/**
 * Thrown when we load data from yaml and the syntax is invalid.
 */
public final class YamlSyntaxError extends RuntimeException {

	private static final long serialVersionUID = 1L;

	/**
	 * The file that has the syntax error, if any.
	 */
	private final File file;

	public YamlSyntaxError(final Throwable parent, final File file) {
		super(parent);

		this.file = file;
	}

	public String getProblem() {
		final Throwable cause = this.getCause();

		if (cause instanceof MarkedYamlEngineException) {
			final MarkedYamlEngineException marked = (MarkedYamlEngineException) cause;
			final Optional<Mark> mark              = marked.getProblemMark();

			return marked.getProblem() + (mark.isPresent() ? " (line " + (mark.get().getLine() + 1) + ", column " + (mark.get().getColumn() + 1) + ")" : "");
		}

		if (cause instanceof ReaderException) {
			final ReaderException reader = (ReaderException) cause;

			return reader.getMessage() + " (character 0x" + Integer.toHexString(reader.getCodePoint()).toUpperCase(Locale.ROOT) + " at position " + reader.getPosition() + ")";
		}

		if (cause.getMessage() == null)
			return cause.toString();

		return cause.getMessage().split("\n")[0];
	}

	@Override
	public String getMessage() {
		return "Failed to read yaml file" + (this.file != null ? " " + this.file : "") + " due to bad syntax! Copy and paste its content to yaml-online-parser.appspot.com and fix it. Please note emojis in itemstacks might be unsupported on some systems. Got: " + super.getMessage();
	}
}