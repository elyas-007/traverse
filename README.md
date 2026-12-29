<p align="center">
  <img src="assets/traverse.png" width="112" alt="Traverse logo">
</p>

<h1 align="center">Traverse</h1>

<p align="center">
  Offline shortest-path routing for Iran’s road network<br>
  <sub>Java 26 &nbsp;·&nbsp; Bidirectional Dijkstra &nbsp;·&nbsp; Design phase</sub>
</p>

## One trip, two distances

On the Tehran practice map, the shortest drive back from Enghelab Square is **277.6 m longer** than the trip from Azadi Square. A one-way street can make the reverse of a valid route impossible.

| From | To | Shortest distance |
| --- | --- | ---: |
| Azadi Square · `10888` | Enghelab Square · `11151` | 5,441.6 m |
| Enghelab Square · `11151` | Azadi Square · `10888` | 5,719.2 m |

These are reference distances from the dataset. The engine is still in development.

## Routing engine

Traverse will load a map once and answer repeated queries by vertex ID. Each query will return an ordered path and its length in meters, or report that the destination is unreachable.

The full Iran map contains **13,451,511 vertices** and **26,384,857 directed edges**. The design uses three techniques to handle that scale.

- **Compressed sparse row (CSR)** stores outgoing and incoming roads in flat primitive arrays.
- **Bidirectional Dijkstra** searches forward from the origin and backward from the destination along incoming roads. Each search uses an indexed binary min-heap.
- **Integer distances** preserve the map’s 0.1 m precision. Path lengths accumulate in a 64-bit integer, including zero-length edges.

## Map format

A map starts with the vertex count and one latitude–longitude pair per vertex. Row order assigns IDs starting at zero. The edge count follows, then one directed road per line in the form `from to meters`.

```text
4
36.4630044 52.8572068
36.4633183 52.8565292
36.4626213 52.8569462
36.4629599 52.8562378
4
0 1 70.0
0 2 48.5
1 3 47.6
2 3 73.8
```

The shortest route from `0` to `3` is **0 → 1 → 3** at **117.6 m**. There is no route from `3` to `0`.

Keep local map files in `data/`. The repository excludes this directory from version control.
