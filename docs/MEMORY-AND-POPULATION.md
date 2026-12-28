# Memory and population limits

[Back to the README](../README.md) · [Installation](INSTALLATION.md) · [Known issues](TESTING-AND-KNOWN-ISSUES.md)

Measured on December 27, 2026 with the unmodified V12.9 server (`server.jar` SHA-256 `81281c4e…`), Client V4 R3 and Bots 1.6. Results apply to this version only.

## In short

- **Total residents decide how much memory a world needs.** Every resident who has ever joined stays in the save, including those who have stopped playing.
- **The launcher 0.2.9 default of 4,096 MB is enough for about 11,000 residents.** At about 14,300 it runs out of memory.
- **A world that runs out of memory can stop saving while it still looks open.** In that test, about six minutes of play saved only 6 seconds of world progress. Raise the memory before you open a large world.
- **Large worlds pause briefly but often, whatever the hardware.** From about 5,500 residents, expect a pause of a second or more every 8 to 20 seconds. See [Short pauses](#short-pauses-in-large-worlds).
- **Active bots mostly cost processor time.** On average, 500 active bots ran 3 to 11% slower than full speed on 2, 4 and 8 processor threads.

## What to set

Find your RAM, then check that your world fits. The launcher picks a server limit by itself while **Settings → This PC → Automatic memory** is on. To set your own, turn it off, choose **Advanced** and change **Server memory (MiB)**. The change applies at the next start.

| PC memory | Highest server heap we suggest | Largest world at that setting |
| --- | --- | --- |
| 8 GB | 3,072 MB | About 4,700 residents |
| 12 GB | 6,144 MB | About 11,500 residents |
| 16 GB | 8,192 MB | About 15,000 residents |
| 24 GB or more | 12,288 MB | About 20,000 residents, the most the fast-forward tool creates (estimate) |

We don't recommend a 4 GB PC. A new world starts with 1,024 MB, but one with about 900 residents already runs out at that setting.

The server uses up to about 2 GB more than the heap you set. These suggestions leave room for that, Windows and the game window. They come from the memory measurements below, not from tests on 8, 12, 16 or 24 GB PCs.

A bigger number than your world needs does not make the game faster.

### How many residents do I have?

An untouched fast-forwarded world gains about 15 residents a day: roughly 5,500 after one year, 11,000 after two and 14,300 after three. Growth slows after about two and a half years. As a rough guide, look at `data\eco\grandexchange.db` in the world folder. The file can keep empty space, so it may overstate the size but does not understate it.

| Residents | World data |
| --- | --- |
| 900 | 6 MB |
| 2,700 | 32 MB |
| 5,500 | 83 MB |
| 11,000 | 193 MB |
| 14,300 | 278 MB (494 MB file) |

## Memory results

Each run lasted six minutes at normal game speed with up to 500 active bots allowed. "Failed" means out-of-memory errors. "Struggled" means no errors but constant pauses.

| Residents | 1 GB | 2 GB | 3 GB | 4 GB | 6 GB | 8 GB | 10 GB or more |
| --- | --- | --- | --- | --- | --- | --- | --- |
| New world | Ran | Ran | | Ran | | | |
| 900 | Failed | Ran | | Ran | | | |
| 2,700 | Failed | Ran | Ran | Ran | | | |
| 5,500 | | Struggled | Ran | Ran | Ran | | |
| 11,000 | | | Failed | Ran | Ran | Ran | |
| 14,300 | | | | Failed | Ran | Ran | Ran |

A new world also failed to start with 512 MB. A blank cell was not tested.

The 14,300 resident results were repeated on a second PC (Ryzen 5 7235HS, 48 GB RAM, Windows) with a copy of a real world:

| Server heap | Result | Memory the server used | Longest memory pause |
| --- | --- | --- | --- |
| 4,096 MB | 23 out-of-memory errors | 5.1 GB | 1.6 seconds, 38% of the time paused |
| 6,144 MB | Ran | 7.6 GB | 1.5 seconds, once |
| 8,192 MB | Ran | 8.2 GB | 0.3 seconds |
| 12,288 MB | Ran | 8.4 GB | 0.5 seconds |

Large worlds also freeze once for about 20 seconds shortly after they start. More memory does not remove this.

## Short pauses in large worlds

V12.9 writes the whole world to disk each time it saves, often several times a minute, and the game waits while it does. The bigger the world, the longer each pause. More memory, or fewer active bots, does not fix it.

| Residents | Typical pause | How often |
| --- | --- | --- |
| 900 | Under 0.6 seconds | |
| 2,700 | About 0.5 to 0.7 seconds | About every 8 seconds |
| 5,500 | 1.1 to 1.5 seconds | About every 12 seconds |
| 11,000 | 1.7 to 2.6 seconds | About every 14 seconds |
| 14,300 | 1.7 seconds on the Windows PC, 2.1 to 2.4 seconds in the cloud | About every 10 to 20 seconds |

If these pauses bother you, keep the world below about 2,700 residents, roughly six months of fast-forward.

## Active bot results

The game aims for one tick every 600 ms. Higher numbers mean the world runs slower. These are averages, so they hide the short pauses described above.

Second PC: Ryzen 5 7235HS, copy of a real world with 14,300 residents, 8,192 MB server heap.

| Active bots allowed | Most online | Average tick, all 8 threads | Average tick, limited to 4 threads |
| --- | --- | --- | --- |
| 100 | 100 | 648 ms | |
| 500 | 500 | 665 ms | 661 ms |
| 1,000 | 1,000 | 678 ms | |
| 1,800 | 1,295 | 667 ms | 675 ms |

Cloud test machine: 5,500 residents, 6,144 MB server heap.

| Active bots allowed | Most online | Average tick, 4 threads | Average tick, 2 threads |
| --- | --- | --- | --- |
| 100 | 100 | | 618 to 626 ms |
| 250 | 250 | | 653 ms |
| 500 | 500 | 620 ms | 651 ms |
| 1,000 | 629 | 623 ms | 630 ms |
| 1,800 | 629 | 623 ms | 625 ms |

Each figure averages the last two minutes or so of one five-minute run. World size slowed the game as much as active bots did: with only 100 bots, the 14,300 resident world was already about 8% behind. No run reached 1,800 online. The most we measured was 1,324, in a 14,300 resident world on 4 cloud threads, at an average of 693 ms.


- `::worldbots` sets a target, not a guarantee. Residents follow schedules, so a world with 5,500 residents never had more than 629 online during these tests, even with 1,800 allowed.
- The lower of the target and the launcher's **Legacy adventure bot cap** applies. The launcher accepts up to 500.
- New worlds start at 100. Raise the number in steps and lower it if the game falls behind.

## What we did not test

- The game window was closed. Many bots on screen, or several players, can slow the game more than these numbers show. An earlier [two-client run with 500 residents](TESTING-AND-KNOWN-ISSUES.md#v129-release-checks) was slower.
- Sessions longer than six minutes. Each setting ran once or twice.
- 1,800 active bots online, or slower processors than the two used here. Thread limits only imitate a smaller PC.
- PCs with 8, 12, 16 or 24 GB of RAM.
