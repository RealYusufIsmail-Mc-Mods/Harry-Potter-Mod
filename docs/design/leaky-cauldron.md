# The Leaky Cauldron

A shabby London pub in a village (#66). One design for every kind of village. Tom the barman runs it, and the brick wall at the back of its yard is the way to Diagon Alley (#67).

## The building

13 wide, 18 deep and 12 high, counted with the eaves and the chimney.

- A jettied upper floor over the front step, a bay window, and a cauldron and a sign over the door.
- Two roofs that don't match: a tall gable facing the street and a lower ridge running across. The chimney on the side leans one block.
- Old brick and mud brick below, dirty plaster and dark oak above, a stone floor.
- Inside: the bar with casks behind it, a fireplace with a cauldron over it, four tables, candles and a few lanterns.
- Stairs at the back to two bed nooks.
- A walled, bare yard with a bin. Its far wall is brick, 11 wide and 4 high, with nothing behind it, and it folds open into an arch.

The casks are logs, not barrels, because a barrel is a job site.

### What a village can take from it

| Block | Where | Who can use it |
|---|---|---|
| Cauldron | Over the fire | A leatherworker |
| Cauldron | Over the door | Nobody. It hangs too high to reach |
| Composter | The bin in the yard | A farmer |
| 2 beds | Upstairs | Two villagers, so the village can grow by two |

There are no chests.

## Tom

Bald, lined and toothless, in a dirty white shirt, brown waistcoat and apron. His skin is `textures/entity/tom.png`, made for the villager model. `TomRenderer` lowers and tilts his head, which is all the stoop he has.

The template saves him as `harrypottermod:tom` behind the bar, with no home. The game calls `finalizeSpawn` once it has put him in place, and that block becomes his home.

- He stays within a few blocks of home, looks at players and can't be traded with, led, put in a boat or taken through a portal.
- He stays on his floor. He doesn't jump once he is level with it, and doesn't stroll to anywhere higher, so he keeps off the stairs.
- More than 24 blocks from home, or in another dimension, he goes back.
- When he is removed for good (death, `/kill`, discarded), `TomReturns` saves his home and a time. He is back a minute later, once that chunk is loaded and ticking. Unloading a chunk or saving doesn't count.
- One pub has one Tom. A second one whose home is within 8 blocks leaves.
- Zombies and raiders go for him as they do for any villager.

Right click and he welcomes you, tells you about the yard wall, and gives a hint: how to get a wand, how to learn a spell past Lumos and Nox, or how to switch spells. About the wall he says one of three things:

| | He says | Then |
|---|---|---|
| You have a wand | Which brick to tap: three up and two across from the bin | Nothing |
| You have no wand anywhere in your inventory | To come out to the yard | He goes out of the back door, opens the wall and walks back to the bar |
| The arch or the right brick has been broken | That the wall won't open any more | Nothing |

If he isn't in front of the wall after 10 seconds, it opens anyway. If he isn't back 10 seconds after that, he is put back. If the world is closed or the pub unloads in the middle of it, he forgets the wall and is back at the bar when it loads again. He finds the wall from his home, so it works whichever way the pub was turned.

## The arch

The arch and the right brick are `harrypottermod:arch_bricks`. It looks, sounds and breaks like `bricks` and drops them. It has no item, so a broken one can't be put back. The other bricks in the wall are vanilla.

| Property | Values | Meaning |
|---|---|---|
| `facing` | 4 directions | The side people tap and walk in from |
| `cell` | 9 places in the arch, 3 wide and 3 high, and `key_left` or `key_right` | Which brick this is. The pub uses `key_right`, the right brick on your right as you face the wall |
| `folded` | 0 to 3 | An arch brick goes from closed (0) to open (3). The right brick never folds: 1 and 2 are its timer |

- Tap the right brick with a wand in either hand. The nine cells fold away one after another, starting nearest that brick, with a stone sound and brick dust.
- It stays open for 10 seconds, then closes the same way. A tap while it is open gives at least 10 seconds more. It never closes on a player.
- Only the right brick keeps time, with scheduled block ticks, so it carries on after a restart.
- Sneaking and using a wand opens the spell selector instead.
- An open cell shows a warm haze and gives light. Only players can walk into it. Everything else finds it solid. Its back is solid for players too, so nobody walks out behind the pub while the street is built for the first time.
- A player who walks in from the pub side goes to Diagon Alley, with the spot in front of this arch saved as the way back. In the Alley the arch is always open and leads back.

The block is `blocks/ArchBricksBlock`. `tools/items/arch.py` draws the haze and the models (`docs/items.md`).

## Template coordinates

x runs across the front, y up, and z from the street to the back. The front faces north.

| What | Where |
|---|---|
| Door jigsaw, facing north | 8, 1, 0 |
| Front door, lower half | 8, 2, 1 |
| Back door, lower half | 6, 2, 10 |
| Tom's feet, facing east | 3, 2, 6 |
| Yard floor blocks | x 2 to 10, y 1, z 11 to 15 |
| Yard wall | x 1 to 11, y 2 to 5, z 16 |
| Arch | x 5 to 7, y 2 to 4, z 16 |
| Right brick | 4, 5, 16 |
| Bin | 2, 2, 15 |
| Middle of the yard wall at floor level | 6, 2, 16 |

## How it joins a village

The front door jigsaw has `minecraft:street` as name and target, `minecraft:empty` as pool and an `aligned` joint, at y 1, like the jigsaw of a vanilla street end. So it joins the end of a village street, with the door in the middle of the path. It turns into a stone brick step. With the jigsaw at y 1, the floor is one block above the street, the bottom layer of the template takes the place of the ground, and the village's terrain fill works up to it.

Use it as a `single` pool element with `rigid` projection and no processors. The template lists air inside, over the yard and under the jetty, so those are cleared. Places it leaves out keep what was there.

## Changing it

The pub is code in `tools/structures/pub.py`. Change that, not the `.nbt`.

```bash
uv run tools/structures/generate.py
python3 -m unittest discover -s tools/structures
```

The first command writes the template and draws pictures in `build/structures`: a plan of each layer, and views from outside, inside and cut open. The pictures read block textures from the vanilla client jar, so run a Gradle build once first, or add `--no-preview`. They are a guide. Check the real thing in a client.

A block the pub hasn't used before needs its properties in `block_states.json`. Make the data report of Minecraft 1.21.1 (`net.minecraft.data.Main --reports`) and run `generate.py --states <report>/reports/blocks.json`.

The tests check the size, the jigsaw, Tom, the yard wall, the arch and the right brick, the block states, that nothing floats, that the walls and roof have no holes, that no place inside is dark, that no fire is next to wood, the job sites and beds, and that a player can walk from the street to the yard and up to both beds.

## In villages

The pub stands at the end of a street. As each server starts, `VillagePubs` adds it once, with weight 1, to `minecraft:village/{plains,desert,savanna,snowy,taiga}/terminators`, the pieces a street ends with. No vanilla file is replaced. A pub that doesn't fit is passed over and the street gets a normal end.

`JigsawPlacerMixin` takes the pub off the list once a village has one. Zombie plains, snowy and taiga villages end their streets from the same pools, so it also takes it off when the town centre is a zombie one. If another mod stops the mixin from applying, the game still runs, but a village can get more than one pub.

### Why a street end

A house jigsaw faces into its own street template, so a house has to fit inside that template. There are at most 17 blocks in front of a house jigsaw in plains, savanna and taiga, and 13 in desert and snowy. The pub is 18 deep, so as a house it never appears. The jigsaw at the end of a street faces outward, and a piece there only has to fit in the free space of the village, up to 80 blocks from the centre.

### How often

Measured on 200 villages of each kind, laid out without placing blocks. Real terrain is the overworld's noise settings at places where that village can generate. Flat is the flat test world.

| Kind | Pub, real | Pub, flat | Houses without the pub, real | Houses with it, real |
|---|---|---|---|---|
| Plains | 65% | 59% | 14.8 | 14.6 |
| Desert | 63% | 63% | 14.3 | 14.6 |
| Savanna | 56% | 51% | 12.1 | 12.1 |
| Snowy | 46% | 46% | 16.1 | 15.7 |
| Taiga | 53% | 44% | 12.4 | 12.6 |

No village had two. Weight 2 gave 66% to 78% on real terrain, so it stays at 1, the lowest there is.

The GameTest `villagesGetAtMostOnePub` lays out 100 flat villages of each kind and asks for 30% to 75% with a pub and never two. `pubEndsAStreet` checks that a street still ends when no pub fits, that zombie villages of every kind get none, and that a pub survives saving.
