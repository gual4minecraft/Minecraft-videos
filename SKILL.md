---
name: minecraft-videos
description: Makes finished Minecraft explainer Shorts (30-70 s, real gameplay, a narrator) end to end in a Linux cloud session (no screen or GPU needed). Picks a topic players want, checks every fact (and proves the numbers in the game), writes and proofreads the script, then stages, acts and films every scene in Minecraft by itself with the Scene Engine mod and Flashback, places the cameras, and cuts the Short with Minecraft-font captions, whip pans, the real HUD and game sound. Use whenever the user wants a Minecraft Short, an explainer, a "perfect way to", "rarest", "with nothing", trap or escape video, says "/minecraft-videos", or asks for topic ideas, a script, a shot list or an edit for a Minecraft video, even if they don't say "skill".
---

# Minecraft explainer Shorts, made by Claude

You make the whole Short: the user tells you what they want and watches; you write, film and edit. Every scene is
real Minecraft: the Scene Engine mod builds the set, acts the player and the mobs from a plan you write, records it
with Flashback and exports the cameras; the editor cuts it on the words of the voice.

The method comes from measuring Shorts that got millions of views and from many rounds of review notes on Shorts
that didn't work. Follow it in order. Read the reference file for a step before doing that step:
- `references/topics.md`: step 1 (topic and format)
- `references/script.md`: steps 2-4 (facts, script, proofread)
- `references/shots.md`: step 5 (what each shot shows; motion; graphics)
- `references/plans.md`: steps 6-7 (writing scene plans, recording)
- `references/edit.md`: step 8 (the edit)
- `references/review.md`: step 9 (the check before anything is shown)
- `engine/README.md`: every plan field, when you need the details

This is the **Linux / cloud version**: it runs in a Claude Code cloud session (or any Linux PC), with no screen, no GPU and
no sound card. The game draws on a virtual screen (Xvfb) with the CPU (Mesa llvmpipe).

All paths below are inside the **working copy**, `~/mc-explainer` (made in step 1 of the setup); the user's Short lives
in its own folder, inside the session's working directory so the user can open it.
Folders: `engine/` is the Scene Engine project (mod source, `tools/scene.py`, `tools/edit.py`); `scripts/` has the
script checker. Work in a folder named after the topic.

## First time in this session: set up (do it yourself, tell the user what you're doing)
Meant for people who own Minecraft Java Edition. A cloud session starts empty, so this runs once per new session.
1. `bash <this skill's folder>/scripts/unpack.sh` makes the working copy in `~/mc-explainer` (does nothing if it's there).
2. **Network.** The session must be allowed to reach these sites; a cloud session blocks most of them by default:
   `piston-meta.mojang.com`, `piston-data.mojang.com`, `libraries.minecraft.net`, `resources.download.minecraft.net`,
   `maven.fabricmc.net`, `api.modrinth.com`, `cdn.modrinth.com`
   If one is blocked, ask for all the missing ones in one go with the `update_environment` tool (`add_allowed_hosts`),
   which shows the user a card. Without that tool, tell the user to add them under Network access in the environment's
   settings. Java, ffmpeg, Xvfb, Gradle and the speech model come from hosts that are allowed by default.
3. `python3 engine/tools/scene.py setup --whisper` installs what's missing with apt (Java 25, Xvfb, ffmpeg), and downloads
   Flashback, the speech model for word timings (Parakeet v3, about 490 MB, English and Portuguese) and the engine's own
   Python environment (`engine/pyenv/`). Run it in the background: unpacking the model alone takes about a minute.
   `--shaders` also gets Iris, Sodium and a shader pack, but see "Slower than a PC".
4. `python3 engine/tools/scene.py doctor`: everything required must say OK.
The first scene run downloads Minecraft itself (about 1 GB).

### Slower than a PC
Measured on a 4-core cloud session, 1080x1920 at 30 fps: the game opens in about 15 s (a minute the first time), a scene
records in real time, a preview takes about 10 s per camera, a full export about 2.5 s per second of video per camera.
**With shaders** it's about 45 s per second of video per camera: they work, so keep them for the hook or the payoff.
- Always run `scene.py run ...` in the background and wait for it; an export easily outlasts a normal command's time limit.
- `--preview` first, every time. Fewer, shorter cameras (`"from"` / `"to"`) save the most time.
- One `scene.py run` at a time per engine folder.
- If a recording drifts (`DRIFT`), stop other heavy work and retake; then lower the scene's load or use a `"slow"` window.
- `SCENE_SLOW` (default 6 on Linux) multiplies how long `scene.py` waits before it calls a step stuck.

### Other languages than English
Word timings and captions work in Portuguese too (accented letters are drawn in the game's font). Give `edit.py` the
script (`"script"`), so names the speech model mishears ("creeper") are spelled right. `scripts/check_script.py` knows only
English: in another language use its pace numbers, and check hedging, repeated openers and the hook yourself.

### Fights, PvP and explosions
Hits push people the way the game does, for everyone: the player, `people`, normal mobs and `NoAI` mobs. Read "Fights" and
"Explosions" in `references/plans.md` before writing such a scene. Never fake a hit with a plain `damage` command: without an attacker the game
gives no knockback.

## Before you start: ask three things (once, in one message)
1. **"Do you have a skin you'd like to use?"** A skin PNG file (and whether it has slim or wide arms). If they say no,
   use the game's default skin. Never pick a skin for them silently. Same for any other characters in the Short.
2. **The voice:** "You can record it yourself or use ElevenLabs, up to you." Either way you need a WAV or MP3 of the
   final script: the user uploads it here, or, if an ElevenLabs connector is on, you make it once they agree to the cost.
3. **Their channel so far**, if any (3-5 Shorts with views, or "new channel"), and any topic they already want.
Don't ask for anything else up front. If they already answered something, don't ask it again.

## The workflow

### Step 1: Topic and format (`references/topics.md`)
Pitch **5 topics**, one line each: title, format, hook sentence, why a normal player wants it. Invent them first,
then check (search YouTube for the topic; if a big Short told it the same way, say so and offer a twist).
Let the user pick. Don't write a script until they have.

### Step 2: Facts, proved in the game (`references/script.md`, part 1)
List every claim and number with its source and version. **Prove every number you can in the game**: write a small
test plan that makes it happen and logs it (XP levels, durability, health, distances, fuse timing are all in the log),
run it with `scene.py run test.json --record`, and read `out/<name>/log.json`. A number the game didn't confirm
doesn't go in the script.

### Step 3: Script (`references/script.md`, part 2)
Hook in sentence one, ~3.8-4.0 words a second, one idea per sentence, an ending with a twist or a joke. Write for the
ear: plain spoken sentences, no colons, semicolons or brackets.

### Step 4: Proofread
Save the script as `script.txt` (one sentence per line) and run `python3 scripts/check_script.py script.txt --wps 4.0`.
Fix every FAIL, think about every WARN, then the manual checks in `references/script.md` part 3. The user should
never be the one to find a repeated opener or a wrong number. Show the script; wait for their OK before filming.

### Step 5: Shot plan (`references/shots.md`)
One row per sentence: the words, what's on screen, **what gets built or added (props, graphics, effects)**, the camera,
the scene it comes from. Every claim gets a picture that **shows** it, and every line that describes an action shows
that action happening. If the user asked for a style (props, graphics, animations), their ask beats every default
in the references. Mark the 2-3 moments that get the most effort (hook, payoff, ending). Show the user the list.

### Step 6: Scene plans (`references/plans.md`)
**The visuals library is a toolbox, not a menu.** Don't use a device because it exists, and don't take the easiest path.
For every line, first imagine what would look best and show the idea most clearly, then build that: use a library
device only if it's the right one, change it as much as you like (sizes, colours, blocks, timing, motion), combine
devices, or build something new from props, cameras, mobs and commands. If a device looks wrong or cheap, improve it.
Write one plan JSON per scene (a place and an action that several lines can share): the set, the player's actions,
the mobs, props and effects, triggered by real game events so things happen on cue, and the cameras, mostly
`"frame"` cameras that say what to film (who, how close, which side) instead of where the camera goes. Put the
user's skin and characters in `"looks"` / `"people"`.

### Step 7: Record and check
**Preview first, export once.** A full export (especially with shaders) takes minutes per scene; a camera in a tree
or behind the player found after that costs the whole export again. So:
1. `python3 engine/tools/scene.py run plans/<scene>.json --preview` records the scene (no shaders) and exports every
   camera at quarter size, 10 fps, without shaders, into `out/<name>/preview/` with a contact sheet per camera
   (`<camera>_sheet.jpg`, 8 frames across the shot). Seconds per camera.
2. **Open every sheet** and check: the subject in frame the whole shot, nothing between the camera and the subject
   (trees, walls, the player's back), props and labels where they should be and fully in frame.
3. Fix cameras in `out/<name>/cameras.json` and run `--preview` again (it reuses the recording). A prop or action
   fix needs a new recording: fix the plan, delete `out/<name>/replay.zip`, `--preview` again.
4. Only when every sheet is right: `python3 engine/tools/scene.py run plans/<scene>.json --export` for the real
   videos (with shaders if the plan asks for them). Never use a full export to find out whether a camera works.

Then **look at the frames** in `out/<name>/frames/` and at each camera video
before going on: the subject in frame, nothing popping in, the action on cue. Every export is also scanned for
jumpy motion (`out/<name>/smooth.json`, printed as `smooth:` lines): a **FAIL** there (frames that freeze, a frame that
steps backwards, a camera that lurches fast-slow) is something the viewer will see as lag, so fix it before editing,
even if the frames look fine; a WARN means look at that second yourself. Fix the plan and re-run only what's
wrong (`--export` re-exports cameras without re-recording).

**Fix every flaw you already know about before you show the user anything.** Don't render for their review while a
known problem is still in it.

### Step 8: Voice and edit (`references/edit.md`)
Put the user's voice file next to the script. Write `edit.json`: each shot starts on a phrase of the script and shows a
named moment from a recording; captions in the Minecraft font with one coloured key word; about 3 whip pans at section
changes; graphics only where they show something the words can't. Run `python3 engine/tools/edit.py edit.json`.

### Step 9: Check before showing (`references/review.md`)
Look at `<out>_cuts.png` (a frame at every cut) and watch the first second frame by frame. Run `python3 engine/tools/check_smooth.py <out>.mp4`: it must pass (no frozen frames, no frame stepping backwards, no camera lurching fast-slow), and say any WARN seconds you looked at. Run the checklist and fix
every problem it finds (camera fixes with `--export`, timing with a re-cut, a re-record only when nothing else
works), then re-check. Only then show the user, with what you checked. Never deliver a Short with a flaw you
already listed; if one truly can't be fixed, say which and why. Deliver the MP4 plus a title, a
description and tags. A cloud session's files disappear with it: send the MP4 to the user (`SendUserFile` if you have it).

## Ground rules
- **No made-up facts.** If you haven't checked it, it doesn't get said.
- **Never promise views or money**, and never write titles that promise viewers money.
- **Experimental features** (marked in `engine/README.md`) are in the code but haven't been filmed in a test. Prefer a
  tested way to show the same thing; if you do use one, check its frames closely before cutting it in, and tell the
  user you used an experimental feature.
- **Never copy another creator's video**: not their script, characters, skins, set or title wording. Never clone a
  real creator's voice.
- **Show, don't describe.** When the user is unsure between options, film a 3-second test of each and let them pick.
- **The user's notes are instructions.** Make the plain change they asked for.
- **Nothing hangs.** If a run fails, read the reason `scene.py` gives and the end of `engine/run/scene-engine/game.log`,
  fix it, and say what happened. Never leave the game running after you're done (`scene.py stop`).
