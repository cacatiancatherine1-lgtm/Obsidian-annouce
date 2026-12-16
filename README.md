# ObsidianAnnounce

Java plugin for Leaf/Paper-compatible servers. Sends a compact purple-gradient announcement to chat and the action bar. This avoids the oversized, fixed-font Minecraft title overlay. Bedrock players joining through Geyser receive the server-sent messages through Geyser translation.

## Command
`/announce <message>`

Permission: `obsidian.announce` (operators by default).

## Build
Requires a compatible JDK and Maven. Run `mvn clean package`; the jar is written to `target/`.

See `config.yml` for the announcement brand text and gradient colors.

**Compatibility note:** The target server API version must match the API dependency configured in `pom.xml`. Verify the build and test on your exact Leaf build before production use. Geyser is required for Bedrock clients to join; Floodgate is optional unless your server uses Floodgate authentication.
