package com.Bikciku4.Vassax.domain.usecase

import com.Bikciku4.Vassax.core.config.GameConfig
import com.Bikciku4.Vassax.domain.model.GateSlot
import com.Bikciku4.Vassax.domain.model.MapEdge
import com.Bikciku4.Vassax.domain.model.MapNode
import com.Bikciku4.Vassax.domain.model.SiteLayout
import com.Bikciku4.Vassax.domain.model.SiteSpec
import com.Bikciku4.Vassax.domain.model.Station
import kotlin.random.Random

class GenerateSiteUseCase {

    operator fun invoke(spec: SiteSpec, attempt: Int): SiteLayout {
        val base = (spec.index + 1L) * 7919L xor ((attempt + 1L) * 104729L)
        for (t in 0 until GameConfig.MAX_GENERATION_TRIES) {
            build(spec, base + t * 7717L)?.let { return it }
        }
        for (t in 0 until 400) {
            build(spec, (spec.index + 1L) * 1009L + t * 37L)?.let { return it }
        }
        var gates = spec.gateCount - 1
        while (gates >= 1) {
            val reduced = spec.copy(gateCount = gates)
            for (t in 0 until 120) {
                build(reduced, (t + 1L) * 131L)?.let { return it }
            }
            gates -= 1
        }
        return fallbackChain(spec)
    }

    private fun build(spec: SiteSpec, seed: Long): SiteLayout? {
        val rnd = Random(seed)
        val cols = spec.cols
        val rows = spec.rows
        val count = cols * rows
        val nodes = ArrayList<MapNode>(count)
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                nodes.add(MapNode(r * cols + c, c, r))
            }
        }

        val candidates = ArrayList<IntArray>()
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val id = r * cols + c
                if (c + 1 < cols) candidates.add(intArrayOf(id, id + 1))
                if (r + 1 < rows) candidates.add(intArrayOf(id, id + cols))
            }
        }

        val shuffled = candidates.shuffled(rnd)
        val parent = IntArray(count) { it }
        val chosen = ArrayList<IntArray>()
        val leftover = ArrayList<IntArray>()
        for (pair in shuffled) {
            val ra = findRoot(parent, pair[0])
            val rb = findRoot(parent, pair[1])
            if (ra != rb) {
                parent[ra] = rb
                chosen.add(pair)
            } else {
                leftover.add(pair)
            }
        }
        val extras = minOf(leftover.size, 1 + spec.gateCount / 2)
        for (i in 0 until extras) chosen.add(leftover[i])

        val rawEdges = chosen.mapIndexed { i, pair -> MapEdge(i, pair[0], pair[1], -1) }
        val adjacency = Array(count) { ArrayList<IntArray>() }
        for (e in rawEdges) {
            adjacency[e.from].add(intArrayOf(e.to, e.id))
            adjacency[e.to].add(intArrayOf(e.from, e.id))
        }

        val shrineA = rnd.nextInt(cols)
        val shrineB = (rows - 1) * cols + rnd.nextInt(cols)
        if (shrineA == shrineB) return null

        val parentNode = IntArray(count) { -1 }
        val parentEdge = IntArray(count) { -1 }
        val distance = IntArray(count) { -1 }
        distance[shrineA] = 0
        val queue = ArrayDeque<Int>()
        queue.add(shrineA)
        while (queue.isNotEmpty()) {
            val cur = queue.removeFirst()
            for (link in adjacency[cur]) {
                if (distance[link[0]] == -1) {
                    distance[link[0]] = distance[cur] + 1
                    parentNode[link[0]] = cur
                    parentEdge[link[0]] = link[1]
                    queue.add(link[0])
                }
            }
        }
        if (distance[shrineB] < 2) return null

        val pool = (0 until count).filter {
            it != shrineA && it != shrineB && distance[it] >= 2
        }.shuffled(rnd)
        if (pool.size < spec.stationCount) return null
        val stationNodes = pool.take(spec.stationCount)

        val routeEdges = ArrayList<List<Int>>()
        val routeNodes = ArrayList<List<Int>>()
        for (node in stationNodes) {
            val edgePath = ArrayList<Int>()
            val nodePath = ArrayList<Int>()
            var cur = node
            nodePath.add(cur)
            while (cur != shrineA) {
                edgePath.add(parentEdge[cur])
                cur = parentNode[cur]
                nodePath.add(cur)
            }
            routeEdges.add(edgePath)
            routeNodes.add(nodePath)
        }

        val union = routeEdges.flatten().distinct()
        if (union.size < spec.gateCount) return null
        val gateEdgeIds = union.shuffled(rnd).take(spec.gateCount)
        val gateCount = gateEdgeIds.size
        val gateOfEdge = HashMap<Int, Int>()
        gateEdgeIds.forEachIndexed { index, edgeId -> gateOfEdge[edgeId] = index }

        val stationMask = IntArray(spec.stationCount)
        for (i in 0 until spec.stationCount) {
            var mask = 0
            for (edgeId in routeEdges[i]) {
                val g = gateOfEdge[edgeId]
                if (g != null) mask = mask or (1 shl g)
            }
            stationMask[i] = mask
        }

        val combinations = 1 shl gateCount
        for (trial in 0 until 32) {
            val weights = IntArray(gateCount) {
                GameConfig.GATE_WEIGHTS[rnd.nextInt(GameConfig.GATE_WEIGHTS.size)]
            }
            val openMask = rnd.nextInt(combinations)
            if (openMask == 0) continue
            val truth = IntArray(spec.stationCount) { weightSum(stationMask[it] and openMask, weights) }
            var matches = 0
            var m = 0
            while (m < combinations) {
                var ok = true
                var i = 0
                while (i < spec.stationCount) {
                    if (weightSum(stationMask[i] and m, weights) != truth[i]) {
                        ok = false
                        break
                    }
                    i += 1
                }
                if (ok) {
                    matches += 1
                    if (matches > 1) break
                }
                m += 1
            }
            if (matches != 1) continue

            val walk = walkable(count, rawEdges, gateOfEdge, openMask, shrineA, shrineB) ?: continue

            val edges = rawEdges.map { MapEdge(it.id, it.from, it.to, gateOfEdge[it.id] ?: -1) }
            val gates = (0 until gateCount).map {
                GateSlot(it, gateEdgeIds[it], weights[it], (openMask shr it) and 1 == 1)
            }
            val stations = (0 until spec.stationCount).map { i ->
                Station(
                    index = i,
                    nodeId = stationNodes[i],
                    routeEdges = routeEdges[i],
                    routeNodes = routeNodes[i],
                    gateIndices = routeEdges[i].mapNotNull { gateOfEdge[it] }
                )
            }
            return SiteLayout(cols, rows, nodes, edges, gates, stations, shrineA, shrineB, walk, seed)
        }
        return null
    }

    private fun fallbackChain(spec: SiteSpec): SiteLayout {
        val cols = spec.cols
        val rows = spec.rows
        val count = cols * rows
        val nodes = ArrayList<MapNode>(count)
        for (r in 0 until rows) {
            for (c in 0 until cols) nodes.add(MapNode(r * cols + c, c, r))
        }
        val pairs = ArrayList<IntArray>()
        for (r in 0 until rows - 1) pairs.add(intArrayOf(r * cols, (r + 1) * cols))
        for (r in 0 until rows) {
            for (c in 0 until cols - 1) pairs.add(intArrayOf(r * cols + c, r * cols + c + 1))
        }
        val edges = pairs.mapIndexed { i, p -> MapEdge(i, p[0], p[1], if (i == 0) 0 else -1) }
        val gates = listOf(GateSlot(0, 0, GameConfig.GATE_WEIGHTS.last(), true))
        val stationRows = (1..minOf(spec.stationCount, rows - 1)).toList()
        val stations = stationRows.mapIndexed { i, r ->
            val edgeIds = (0 until r).toList()
            val nodePath = (0..r).map { (r - it) * cols }
            Station(i, r * cols, edgeIds, nodePath, listOf(0))
        }
        val walk = (0 until rows).map { it * cols } + (1 until cols).map { (rows - 1) * cols + it }
        return SiteLayout(cols, rows, nodes, edges, gates, stations, 0, count - 1, walk, 1L)
    }

    private fun findRoot(parent: IntArray, node: Int): Int {
        var a = node
        while (parent[a] != a) {
            parent[a] = parent[parent[a]]
            a = parent[a]
        }
        return a
    }

    private fun weightSum(mask: Int, weights: IntArray): Int {
        var sum = 0
        var i = 0
        while (i < weights.size) {
            if ((mask shr i) and 1 == 1) sum += weights[i]
            i += 1
        }
        return sum
    }

    private fun walkable(
        count: Int,
        edges: List<MapEdge>,
        gateOfEdge: Map<Int, Int>,
        openMask: Int,
        from: Int,
        to: Int
    ): List<Int>? {
        val adjacency = Array(count) { ArrayList<Int>() }
        for (e in edges) {
            val g = gateOfEdge[e.id]
            val passable = g == null || ((openMask shr g) and 1 == 1)
            if (passable) {
                adjacency[e.from].add(e.to)
                adjacency[e.to].add(e.from)
            }
        }
        val prev = IntArray(count) { -1 }
        val seen = BooleanArray(count)
        seen[from] = true
        val queue = ArrayDeque<Int>()
        queue.add(from)
        while (queue.isNotEmpty()) {
            val cur = queue.removeFirst()
            if (cur == to) break
            for (next in adjacency[cur]) {
                if (!seen[next]) {
                    seen[next] = true
                    prev[next] = cur
                    queue.add(next)
                }
            }
        }
        if (!seen[to]) return null
        val path = ArrayList<Int>()
        var cur = to
        while (cur != -1) {
            path.add(cur)
            if (cur == from) break
            cur = prev[cur]
        }
        return path.reversed()
    }
}
