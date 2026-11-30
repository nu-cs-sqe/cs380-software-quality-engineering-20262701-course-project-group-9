# English and Spanish CLI boundaries

Issue #28 covers language selection before player setup, all shared-screen text, and the command vocabulary. A display label never replaces a card's domain identifier. A player name entered by the user stays as entered (subject to the existing trim rule).

| Boundary | Inputs | Observable result |
| --- | --- | --- |
| Language menu | No input, blank line, first and last choices (1 and 2), en and ES with spaces | EOF exits before setup. Blank selects English. Numbers and tags choose their advertised language. |
| Invalid language | 0, 3 in the shipped catalog, unknown text, then a valid choice | Show the choices again. No player setup or game starts before a valid selection. |
| Setup | Bad count, blank name, José, invalid seat | The selected language is used for retries, default names, and first turn. José stays José. |
| Same rules | Identical fixed deck; English and Spanish scripts for drawing, skipping, reinsertion and victory | Same hands, turn, draw pile and winner. Messages and command labels use the selected language. |
| Cards and private choices | Hand, Future, Favor, Cat Pair, Attack and both original cards | Display translated card names and messages. Preserve the private handoff and screen clearing. |
| Errors | Unknown command, missing action card, exhausted pile | Show an error in the selected language and keep the game state for retry. |
| Resource completeness and extension | Compare actual English/Spanish key sets and placeholders; load another locale supplied by test resources | No blank or missing Spanish entries. Add a locale by registering its language tag and adding its bundle. No Java edit is required. |
