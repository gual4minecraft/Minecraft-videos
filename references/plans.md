# Steps 6-7: Scene plans and recording

One plan = one scene: a fresh world (flat, or real terrain), a set, a player who acts, mobs, props and effects,
recorded with Flashback; each camera is exported as an MP4 into `engine/out/<name>/` with `log.json` (where everyone
was, tick by tick, and every named moment). Full field list: `engine/README.md`. Test plans in `engine/plans/` show every feature.

## Coordinates and time
- Positions are `[x, y, z]` **relative to the stage origin** (centre of block 0,0); `y = 0` is standing on the ground,
  so `~ ~-1 ~` in a command is the block under the origin.
- Time is in **scene ticks**: 20 = 1 second, from `t = 0`.

## The parts of a plan
```json
{
  "name": "line03",
  "length": 160,
  "stage": {"type": "natural", "seed": "scene"},
  "player": {"pos": [0, 0, -4], "face": [0, 1, 0]},
  "looks": {"skin": "skins/player.png", "model": "wide"},
  "setup": ["gamerule mob_griefing false", "summon creeper ~ ~ ~4 {PersistenceRequired:1b}"],
  "events": [{"after": "creeper.swell_start", "delay": 5, "cmd": "!ring 0 0 0 3 40"}],
  "actions": [{"t": 10, "do": "walk", "to": [0, 0, -0.5], "id": "step_in"},
              {"after": "creeper.swell_start", "delay": 1, "do": "sprint", "to": [3, 0, -12]}],
  "props": [{"id": "num", "text": "3", "color": "red", "at": [0, 2.5, 4], "in": {"after": "creeper.swell_start", "anim": "pop"}}],
  "watch": ["creeper"],
  "cameras": [
    {"name": "hook", "from": 0, "to": 60, "frame": {"subjects": ["player", "creeper"], "size": "wide", "angle": [35, 60], "height": [25, 14]}},
    {"name": "face", "from": 0, "to": 50, "frame": {"subjects": ["player"], "size": "close", "angle": 0, "height": 5}}
  ]
}
```
- **stage**: superflat by default, or `"natural"` real terrain (the engine finds a flat plains spot, or give `"at"`).
  `"dimension": "nether"` or `"end"` films there: give `"at": [x, y, z]` with y under the Nether's roof, found first
  with `/locate biome` in a world with the same seed. No structures, no grass platform: the real terrain is the set.
- **slow**: `[{"from": 18, "to": 58, "rate": 4}]` records those ticks at 4 game ticks a second so a heavy burst (a
  build popping in, thousands of blocks or dozens of mobs in one tick) lands one tick per frame instead of jumping.
  The video still plays at normal speed; only the recording takes longer. Use it for every big pop-in.
- **setup**: commands run once while staging (no leading slash). Build the set; summon every mob here so nothing pops in.
- **events**: timed commands `{"t": N}` or triggered `{"after": "<event>", "delay": N}`; repeat with `"every"`/`"until"`.
  Commands starting with `!` are scene specials: crack stages, mobs walking/facing/posing/aiming/following paths, health,
  sleep, timelapse, particle rings, outlines, ghost shapes, bumps (list in `engine/README.md`).
- **actions**: the player moves like a real player (an analog stick, never teleports): `walk`, `sprint`, `stop`, `look`,
  `jump`, `sneak`, `attack`, `use`, `mine` (breaks a block the real way), `dig`, `swing`, `slot`, `gamemode`.
- **props**: items, any block with its real model, or text in the game font that pop in, drop and squash, rise, grow,
  bob, spin, tilt on a pivot, move on keyframes, pop out, or land and become the real block. Each logs `<id>.landed` etc.
- **visuals**: 44 ready-made devices: towers with counters, bar charts, balance scales, gauges, loot walls, dice,
  wheels, timers, heatmaps, chunk outlines, paths, x-ray cutaways, pours, cranes, showcases, versus arenas... One line
  each in a plan; the list is in `engine/README.md` (Visuals). They're shortcuts, not limits: pick one only when it's
  the best way to show the idea, tweak it freely, combine them, or build something new. Every number should still
  be a physical thing that moves.
- **rules**: `freezeFluids`, `deadPlayerStays`, `orbsMerge`, ... for scenes the normal game would spoil.
- **looks / people**: the user's skin, extra characters with their own skins, your own textures for any block or item.
- **watch**: entity types logged every tick, so frame cameras can follow them and the edit can find their moments.
- **cameras**: `frame` cameras (preferred), moving `keys` cameras, fixed `pos`/`look`, or `pov` (first person with the
  real HUD: hearts, XP, hotbar). `"fps": 60` for slow motion. `"export": {"shaders": true}` for a shader look.

## Rules learned from real runs
- **Trigger on events, not guessed times** (`after`), so the picture happens on cue. Every named moment is in the log.
- **Hook shot**: the subject big and already moving by 0.5 s. For a mob that must move at t = 0, use `"freeze": false`,
  speed 0 in setup and back at t = 0.
- Never put the player between the camera and what the line is about. Leave room for motion.
- **Camera moves are short**: give a `move` a `from`/`to` of about 9 ticks (0.45 s), then hold the camera still. A move
  stretched over the whole plan reads as a slow drift, which the edit rules ban. Frame the subject at ~30-40 % of the
  frame height with room above its head for the line's graphic (see `shots.md`).
- Give each line's moment 2-3 cameras (wide, side, close) so the edit has choice.
- Mobs burn in daylight: record at night (`time set 18000`) and draw it as day at export (`"export": {"timeOfDay": 1000}`).
- Sleeping only works at night. Zombie loot and grass seeds fill the frame: `kill @e[type=item]` every few ticks.
- Mobs on one team with the player ignore them; use two teams with `collisionRule never` to stop pushing.
- Advancements pay XP: grant them in setup if XP matters. XP orbs only pull hard well inside 8 blocks.
- Props: things that exist when recording starts freeze in the replay, so props appear only from t = 0 on (the engine
  does this). Two subjects far apart look small in a tall frame: give each its own shot.
- Frame cameras don't see walls: on a cluttered set, pick an angle with a clear view and check the frames.

## Recording
```
python3 engine/tools/scene.py run plans/line03.json plans/line04.json
```
- Runs every plan: record, timing check (retakes if the machine was too busy), camera export, frames. A few minutes per scene.
- `--preview` = the framing check before any real export: no shaders, quarter size, 10 fps, into `out/<name>/preview/`
  with `<camera>_sheet.jpg` contact sheets; reuses the recording if there is one. Preview until every sheet is right,
  then `--export` once.
- `--record` records only (for fact tests), `--export` re-exports the cameras from the saved replay (after changing
  cameras or `out/<name>/cameras.json`), `--keep-open` keeps the game for the next run, `stop` closes it.
- It stops by itself with a reason if anything goes wrong; read the end of `engine/run/scene-engine/game.log` for more.
- **Check the frames** (`out/<name>/frames/` and each MP4) before editing. Re-run only what's wrong.

## More rules learned from real runs (mobs, triggers, first person)
- **Check framing before any shader render** with `--preview` (contact sheets, no shaders). Placing cameras and props by working out angles cost a dozen
  re-renders: props above the frame, a lantern or tree in the lens, particles flying into a low camera.
- **Every re-record is a new take**: mob AI never repeats exactly. Anchor every cut to a logged event, not a tick:
  `"start": "marker#1.appear-0.66"`.
- **Trigger on real game state**: an `every: 1` event runs `execute ... unless entity @e[type=marker] run summon marker ~ ~ ~`
  when the condition is true (e.g. a Warden standing on a boat: `if block ~ ~-0.2 ~ air if entity @e[type=oak_boat,distance=..1.6]`;
  a mob seated: `execute as @e[type=zombie] on vehicle ...` summoning an `interaction`; a death: a `health` scoreboard
  objective and `@a[scores={hpw=..0}]`). Watch `marker` / `interaction`: the engine logs `marker#1.appear` and props
  pop on it with `"after": "marker#1.appear"`. A second marker with a tag gives a second event.
- **Live labels**: a `stat` visual's text can hold `{hp}` (also `{x}` `{y}` `{z}`): "{hp} HP" over a mob, read from the
  game. Size about 0.5 riding a mob; tick/cross verdicts about 1.0-1.2.
- **Wardens**: a summoned Warden digs back down within seconds unless it spawns with
  `Brain:{memories:{"minecraft:dig_cooldown":{value:{},ttl:24000L}}}`. Setting its anger NBT did nothing; it targets the
  player only after hearing footsteps within ~16 blocks, and attacks only while the footsteps keep coming (normal
  walking legs; tiny shuffles make no step sounds).
- **`!walkmob` sets positions on the ground**, so a mob walks through entities (boats). Use real AI when an entity
  interaction is the point.
- **Mobs walk around a boat on open ground**: funnel them (a 2-wide lane, boat in the middle) to make them meet it.
- **First person**: a `pov` export plus `band` shows the HUD twice (small original under the big band). Use a
  log-keyed camera instead (`keys` from the player's logged position, looking at the target) + `band` from the pov.
  At eye height a mob 1-2 blocks away is just a dark slab; offset it over the shoulder (1 back, 0.55 right, +0.25 up).
- **A burst of props + particles in one tick hitches the recording** (frozen frames): put a `slow` window over it.
- **Particles near a low camera fill the lens with big squares**: keep `poof` and wide spreads away from cameras.

## Fights (PvP and mobs): hits that really push
- **The player hits:** action `{"t": 50, "do": "attack", "entity": "mannequin", "id": "hit1"}` (`"entity"` is a type; the
  nearest one in range is hit). Coming in with a `sprint` action that is still running makes it a sprint hit: more push.
- **Anyone else hits:** `"cmd": "!hit <attacker> <target> [damage] [sprint]"`, with `player`, `tag:bob`, `husk` or `husk#2`
  for either side: `!hit tag:bob player 1 sprint`. The attacker turns, swings, and lands a real hit (red flash, sound, push).
  It has no range check: bring them within about 3 blocks first (`!walkmob`), the log's `dist` shows how far it was.
- **How far they fly** (flat ground): normal hit about 2 blocks, sprint hit 3 to 3.5, with a hop of about a block. Leave that
  room in the set and in the frame. An enchanted `knockback` weapon or `knockback_resistance` works as in the game, but only
  the player's own `attack` uses enchantments; `!hit` doesn't.
- **Combos:** leave at least 10 ticks between hits on the same target (the game ignores faster ones); 12 looks good. The
  attacker has to follow: after each hit send them on with `!walkmob`.
- Every flight is logged as `<label>.landed` with `pushed` (blocks), e.g. `{"after": "mannequin#1.landed", ...}` to time the answer.
- `!walkmob` lets go while its walker flies and goes on after landing. A hit takes someone off a `!path` or `!loop` for good.
- `people` have 20 health: keep `damage` at 1 for long fights, or give them more. To keep someone standing on purpose, give
  them `attribute ... knockback_resistance base set 1`.
- A first-person (`pov`) camera is thrown about with the player, so the smoothness check can report "lurch" at a hit or a
  fast turn: look at that second yourself. Tested example: `engine/plans/pvp_test.json`.

## Explosions (TNT, creepers)
- `"cmd": "summon tnt ~ ~ ~8 {fuse:20}"` (fuse in ticks), or a creeper: `data merge entity @e[tag=boom,limit=1] {ignited:1b}`
  blows it up 30 ticks later. The moment of the blast is the event `tnt#1.gone` / `creeper#1.gone` (put `tnt` / `creeper`
  in `"watch"`); then `<label>.landed` with `pushed` for everyone who was thrown.
- Everyone is thrown the way the game does: the player, `people` (also in the middle of a `!walkmob`), normal and `NoAI` mobs.
  Measured on flat ground: TNT 3 blocks away throws them 2.3 to 2.6 blocks, 1.5 blocks away about 3 blocks and 2 high;
  a creeper 3 blocks away throws the player 1.8.
- **To survive it:** people and mobs near TNT die otherwise. `effect give @e[type=mannequin] resistance infinite 4 true`
  (an event at t=2, since people appear with the scene) keeps the red flash and the push, without the damage.
- **The crater:** `gamerule mob_griefing false` stops a creeper's crater, not TNT's. For a blast without a crater, lay
  a floor of obsidian. The set needs at least 4 blocks of depth where a crater is wanted.
- The smoke hides everything for about a second: keep the camera 8 or more blocks away, to the side of the throw.
  Tested example: `engine/plans/explosion_test.json`.
