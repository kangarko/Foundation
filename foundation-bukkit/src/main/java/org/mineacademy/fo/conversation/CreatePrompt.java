package org.mineacademy.fo.conversation;

import java.util.regex.Pattern;

import org.bukkit.conversations.ConversationAbandonedEvent;
import org.bukkit.conversations.ConversationContext;
import org.bukkit.conversations.Prompt;
import org.bukkit.entity.Player;
import org.mineacademy.fo.ChatUtil;
import org.mineacademy.fo.ValidCore;
import org.mineacademy.fo.settings.Lang;

/**
 * Represents a simple prompt used in menus to create new objects.
 *
 * @param <T>
 */
public abstract class CreatePrompt<T> extends SimplePrompt {

	/**
	 * A valid name pattern.
	 */
	private static final Pattern ENGLISH_ONLY_PATTERN = Pattern.compile("^[a-zA-Z0-9 ]+$");

	/**
	 * What type of object are we creating? Such as "region, "Boss" etc. This is NOT the actual name.
	 */
	private final String objectName;

	/**
	 * The name of the Boss, the name of the region etc.
	 */
	private String name;

	/**
	 * Create a new prompt
	 *
	 * @param objectName
	 */
	protected CreatePrompt(final String objectName) {
		super(false);

		this.objectName = objectName;
	}

	// ------------------------------------------------------------------------------------------------------------
	// Core methods
	// ------------------------------------------------------------------------------------------------------------

	/**
	 * Create object from the given name.
	 *
	 * @param name
	 * @return
	 */
	protected abstract T create(String name);

	/**
	 * Return the existing objects name by name, used to prevent duplicate objects
	 *
	 * @param name
	 * @return
	 */
	protected abstract String findByName(String name);

	/**
	 * Display menu to player
	 *
	 * @param player
	 * @param createdItem
	 */
	protected abstract void onCreateFinish(Player player, T createdItem);

	/**
	 * Allow spaces in names?
	 *
	 * @return
	 */
	protected boolean allowSpaces() {
		return false;
	}

	// ------------------------------------------------------------------------------------------------------------
	// Final methods
	// ------------------------------------------------------------------------------------------------------------

	/**
	 * @see org.mineacademy.fo.conversation.SimplePrompt#getPrompt(org.bukkit.conversations.ConversationContext)
	 */
	@Override
	protected String getPrompt(final ConversationContext context) {
		return Lang.legacy("conversation-create-prompt", "object", this.objectName);
	}

	/**
	 * @see org.mineacademy.fo.conversation.SimplePrompt#isInputValid(org.bukkit.conversations.ConversationContext, java.lang.String)
	 */
	@Override
	protected final boolean isInputValid(final ConversationContext context, final String input) {
		return isValidName(input, this.allowSpaces()) && this.findByName(input) == null;
	}

	/**
	 * @see org.mineacademy.fo.conversation.SimplePrompt#getFailedValidationText(org.bukkit.conversations.ConversationContext, java.lang.String)
	 */
	@Override
	protected final String getFailedValidationText(final ConversationContext context, final String invalidInput) {

		final String existing = this.findByName(invalidInput);
		final String name = ChatUtil.capitalize(this.objectName);

		if (existing != null)
			return name + " named '" + existing + "' already exists!";

		if (invalidInput.length() < 3)
			return name + " name must be at least 3 letters long!";

		if (invalidInput.length() > 24)
			return name + " name cannot be longer than 24 letters!";

		return name + " name contains invalid letters! Use English only alphabet without spaces or underscores.";
	}

	/**
	 * @see org.bukkit.conversations.ValidatingPrompt#acceptValidatedInput(org.bukkit.conversations.ConversationContext, java.lang.String)
	 */
	@Override
	protected final Prompt acceptValidatedInput(final ConversationContext context, final String input) {
		this.name = input;

		return END_OF_CONVERSATION;
	}

	/**
	 * @see org.mineacademy.fo.conversation.SimplePrompt#onConversationEnd(org.mineacademy.fo.conversation.SimpleConversation, org.bukkit.conversations.ConversationAbandonedEvent)
	 */
	@Override
	public final void onConversationEnd(final SimpleConversation conversation, final ConversationAbandonedEvent event) {
		if (event.gracefulExit()) {
			ValidCore.checkNotNull(this.name, "Prompt failed to carry " + this.objectName + " name");

			this.onCreateFinish(this.getPlayer(event.getContext()), this.create(this.name));
		}
	}

	public static boolean isValidName(final String name, final boolean allowSpaces) {
		return (allowSpaces || !name.contains(" ")) && ENGLISH_ONLY_PATTERN.matcher(name).matches() && name.length() >= 3 && name.length() <= 24;
	}
}
