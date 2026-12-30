# minecraft-videos

A Linux / cloud version of [tenaxtime/claude-mc-shorts](https://github.com/tenaxtime/claude-mc-shorts) (commit 9cf43e7),
changed for personal use. Same method and engine; see `LICENSE`: don't sell it, and don't republish it outside GitHub.

What's different from the original:
- `engine/tools/scene.py`: installs its packages with apt, draws on a virtual screen (Xvfb) with the CPU, uses a silent
  sound device, lighter picture settings, longer waits.
- `engine/tools/edit.py`: word timings with Parakeet v3 (English, Portuguese and other European languages) instead of
  whisper.cpp; accented letters in captions; Linux font and game folders.
- `engine/build.gradle`: the window size can be set. `FlashbackBridge.java`: never picks a GPU video encoder on Linux.
- Knockback: `Knockback.java` and three mixins make every hit and explosion push its target (also `NoAI` mobs and people who are being
  walked), and `!hit` lets anyone hit anyone. `PovHudScale.java`: the HUD size no longer depends on the game's window.
- `engine/mirror.init.gradle`: downloads libraries from Google's mirror of Maven Central (which limits cloud addresses).
- `scripts/unpack.sh`: makes the working copy in `~/mc-explainer`.

## Install
In a Claude Code cloud session (or on a Linux PC):
```bash
git clone https://github.com/gual4minecraft/Minecraft-videos ~/.claude/skills/minecraft-videos
```
Then ask for a Minecraft Short, or type `/minecraft-videos`. The first time, Claude makes a working copy in
`~/mc-explainer` and downloads the rest (Minecraft, Fabric, Flashback, a speech model). You need to own Minecraft Java Edition.
