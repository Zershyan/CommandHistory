Ported the command history from version 1.21 to 1.20.1.

You can press '↑' in the chat screen to get the last output, even if you rejoin the world or restart the game.

New installations save only commands. Existing `onlyCommand` settings are preserved.
History is checked every 100 client ticks and on logout. Only changes are written.
Repeated entries keep their newest position. `historyLimit` defaults to 50; zero clears the active file.

`excludedCommands` lists comma-separated command names without slashes. Matching ignores
case and namespaces. Add your server's aliases: this does not detect secrets in arbitrary text
or remove entries from vanilla's in-memory history. Files are plain text.

Set `separateHistories` to true to use per-account and per-world/server files under
`command_history/` on next login. The global `command_history.txt` is not migrated.
Only the active file is filtered; review old files separately.
