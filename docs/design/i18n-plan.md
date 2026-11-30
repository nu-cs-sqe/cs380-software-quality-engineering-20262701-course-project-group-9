# English and Spanish in the command-line game

Players choose a language before entering the player count. Press Enter for English, enter a displayed number, or type a language tag such as `es`. The game repeats an invalid choice and exits on end of input. The selection lasts for the game. Player names keep their spelling and accents. A blank name becomes *Player 1* or *Jugador 1*, depending on the selection.

## Where translations live

The UTF-8 files in `src/main/resources/i18n/` contain the language menu, setup and turn prompts, errors, commands, private card handoffs, winner text, and card names. `Messages.properties` supplies English. `Messages_es.properties` supplies Spanish. `Messages` formats complete messages with Java’s `MessageFormat`. The console translates command words to the same actions and translates card identifiers only for display. A rejected game action supplies a stable reason that the console uses to choose a translated error.

## Add a language

1. Copy `Messages.properties` to a bundle such as `Messages_fr.properties`. Translate the values, including `language.name` in its own language and every `command.*` value. Use a distinct word for each command in that language.
2. Keep the keys and numbered placeholders. Reorder placeholders when the language calls for it. In formatted messages, write a literal apostrophe as two apostrophes. Command and card labels are plain strings.
3. Append the tag to `available` in `languages.properties`, for example `available=en,es,fr`. Java reads the list at startup and builds the menu in that order.
4. Launch the game, select the new language by number and tag, and try an invalid move, a private card reveal, and a win. Have a speaker review the wording in context.

## Evidence

[LanguageSelectionTest](../../src/test/java/ui/LanguageSelectionTest.java) compares the shipped Spanish and English keys and placeholders, checks the language menu, preserves names such as José and 美咲, and runs the same fixed game through a win in both languages. Additional cases exercise Spanish card actions and private reveals. A French test bundle checks translation lookup and command mapping. A separate launcher check registered French using only temporary resource files and reached its player-count prompt through option 3.

[Boundary cases](../bva/LanguageSelection.md) · [Issue #28](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/issues/28)
