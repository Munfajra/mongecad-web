package monge.input.segments

import model.ProjectionMode
import model.classes.AidPointLogical
import model.classes.HelpSegmentNarys
import model.classes.HelpSegmentPudorys
import model.classes.PlanePolygon2D
import model.classes.Point3DPudorys
import state.MongeState
import utils.allocIndex
import utils.replaceAll
import kotlin.math.abs

private const val PLANE_POINT_EPS = 1e-4f

/**
 * Jednotné místo pro dokončení pomocné půdorysné úsečky. Po přidání zkontroluje, zda nová hrana neuzavřela
 * jednoduchý 2D (pomocný) mnohoúhelník – v režimu Rovina i v Mongeově a kótovaném promítání.
 */
fun addHelpSegmentPudorysAndDetectPlanePolygon(
    state: MongeState,
    segment: HelpSegmentPudorys,
    allowedSegmentIds: Set<String>? = null
): PlanePolygon2D? {
    state.helpSegmentsPudorys.add(segment)
    return if (state.projectionMode != ProjectionMode.AXO) {
        detectPlanePolygonAfterAdd(state, segment, allowedSegmentIds = allowedSegmentIds)
    } else {
        null
    }
}

/** Nárysná obdoba [addHelpSegmentPudorysAndDetectPlanePolygon] (Mongeovo promítání). */
fun addHelpSegmentNarysAndDetectPlanePolygon(state: MongeState, segment: HelpSegmentNarys): PlanePolygon2D? {
    state.helpSegmentsNarys.add(segment)
    if (state.projectionMode == ProjectionMode.AXO) return null
    return detectPlanePolygonAfterAdd(state, segment.asPlaneProxy(), narys = true)
}

/**
 * Nárysná pomocná úsečka v logických souřadnicích plátna (x, −z) jako půdorysná – detekce mnohoúhelníků pracuje
 * s jedním typem úseček. Id úsečky i koncových bodů zůstávají, takže polygon odkazuje na skutečné nárysné objekty.
 */
private fun HelpSegmentNarys.asPlaneProxy() = HelpSegmentPudorys(
    start = Point3DPudorys(start.x, -start.z, id = start.id, isSegmentEndpoint = true),
    end = Point3DPudorys(end.x, -end.z, id = end.id, isSegmentEndpoint = true),
    name = name,
    localColor = color,
    localLineStyle = lineStyle,
    localStrokeWidth = strokeWidth,
    id = id,
    creationIndex = creationIndex
)

/** Úsečky, ze kterých se skládají půdorysné (nebo nárysné) pomocné mnohoúhelníky. */
private fun planePolygonSegments(state: MongeState, narys: Boolean): List<HelpSegmentPudorys> =
    if (narys) state.helpSegmentsNarys.map { it.asPlaneProxy() } else state.helpSegmentsPudorys

fun detectPlanePolygonAfterAdd(
    state: MongeState,
    addedSegment: HelpSegmentPudorys,
    allowedSegmentIds: Set<String>? = null,
    updateConsInfo: Boolean = true,
    narys: Boolean = false
): PlanePolygon2D? {
    // Polygony druhého průmětu se neovlivňují (jiné úsečky, jiná soustava).
    val samePolygons = state.planePolygons2D.filter { it.narys == narys }
    val graph = buildPlaneSegmentGraph(
        planePolygonSegments(state, narys).filter {
            allowedSegmentIds == null || it.id in allowedSegmentIds
        }
    )
    val addedEdgeIndex = graph.edges.indexOfFirst { it.segment.id == addedSegment.id }
    if (addedEdgeIndex < 0) return null

    val addedEdge = graph.edges[addedEdgeIndex]
    // Hrany, které už tvoří jiný mnohoúhelník, se při hledání nejkratšího obvodu obcházejí:
    // body a hrany se v grafu slučují podle souřadnic, takže jinak by druhé řešení se společnými
    // vrcholy (např. dva obdélníky nad jednou úhlopříčkou) mohlo zvolit hrany prvního polygonu.
    val ownedSegmentIds = samePolygons.flatMapTo(mutableSetOf()) { it.segmentIdsPudorys }
    val shortest = findPathExcludingEdge(
        graph = graph,
        start = addedEdge.start,
        end = addedEdge.end,
        excludedEdgeIndex = addedEdgeIndex,
        penalizedEdges = graph.edges.indices.filterTo(mutableSetOf()) { graph.edges[it].segment.id in ownedSegmentIds }
    )

    // Kandidáti od největší plochy: vnější obrys má přednost před „polovinami“ uzavřenými přes vnitřní
    // úhlopříčku či průměr (osmiúhelník z osového kříže nesmí skončit jako dva pětiúhelníky). Polygony
    // uvnitř vybraného obrysu se pohltí, kandidát ležící uvnitř hotového polygonu se zamítne.
    val (cycle, absorbedPolygonIds) = closingCycleCandidates(graph, addedEdgeIndex, shortest)
        .firstNotNullOfOrNull { resolveCycleAgainstExisting(graph, it, samePolygons) }
        ?: return null
    val segmentIds = cycle.segmentIds(graph).toList()

    val absorbedSelection = state.selectedPlanePolygons2D.any { it.id in absorbedPolygonIds }
    if (absorbedPolygonIds.isNotEmpty()) {
        state.planePolygons2D.removeAll { it.id in absorbedPolygonIds }
        state.selectedPlanePolygons2D.removeAll { it.id in absorbedPolygonIds }
    }

    val vertices = cycle.vertices(graph)
    val boundarySegments = cycle.edgeIndices.map { graph.edges[it].segment }

    val polygon = PlanePolygon2D(
        // Graf slučuje vrcholy podle souřadnic, takže jeho reprezentativní bod může pocházet
        // z vyřazené vnitřní úhlopříčky. Vazby polygonu musí vždy mířit na endpointy obvodu.
        vertexPointIdsPudorys = cycle.boundaryPointIds(graph),
        segmentIdsPudorys = segmentIds,
        color = boundarySegments.firstOrNull()?.color ?: addedSegment.color,
        width = boundarySegments.firstOrNull()?.strokeWidth ?: addedSegment.strokeWidth,
        style = boundarySegments.firstOrNull()?.lineStyle ?: addedSegment.lineStyle,
        creationIndex = allocIndex(state),
        narys = narys
    )
    state.planePolygons2D.add(polygon)
    var withVertices = ensurePlanePolygonVertexAidPoints(state, polygon)
    if (absorbedPolygonIds.isNotEmpty()) {
        withVertices = normalizeMergedPolygonVertexNames(state, withVertices)
    }
    if (absorbedSelection) state.selectedPlanePolygons2D.add(withVertices)
    if (updateConsInfo) {
        state.consInfo.value = "Detekován 2D mnohoúhelník z navazujících úseček."
    }
    return withVertices
}

/**
 * Zajistí, aby měl každý vrchol mnohoúhelníku v PLANE vlastní viditelný a editovatelný
 * [AidPointLogical] (stejně jako u pravidelného n-úhelníku). Koncové body úseček
 * ([Point3DPudorys] s isSegmentEndpoint) se nekreslí a nejdou vybrat ani přejmenovat.
 *
 * Bod ležící přesně ve vrcholu, který nepatří jinému mnohoúhelníku, se znovu použije;
 * jinak se vytvoří nový (pojmenovaný podle nastavení pojmenování mnohoúhelníků).
 * Opravuje i mnohoúhelníky uložené před touto změnou. Vrací aktuální podobu polygonu.
 */
fun ensurePlanePolygonVertexAidPoints(state: MongeState, polygon: PlanePolygon2D): PlanePolygon2D {
    if (polygon.vertexAidPointIds.isNotEmpty()) return polygon

    val segmentPoints = planePolygonSegments(state, polygon.narys).asSequence()
        .filter { it.id in polygon.segmentIdsPudorys }
        .flatMap { sequenceOf(it.start, it.end) }
        .associateBy { it.id }
    val positions = polygon.vertexPointIdsPudorys.map { id ->
        val point = (if (polygon.narys) null else state.pointsPudorys.firstOrNull { it.id == id }) ?: segmentPoints[id]
            ?: return polygon
        point.x to point.y
    }

    val ownedByOthers = state.planePolygons2D
        .filter { it.id != polygon.id }
        .flatMapTo(mutableSetOf()) { it.vertexAidPointIds }
    val usedNow = mutableSetOf<String>()

    // 1) znovu použij existující body (např. zadané A, B v úloze)
    val reused: List<AidPointLogical?> = positions.map { (x, y) ->
        state.aidPointsLogical.firstOrNull {
            it.id != "origin" && it.id !in ownedByOthers && it.id !in usedNow &&
                abs(it.x - x) <= PLANE_POINT_EPS && abs(it.y - y) <= PLANE_POINT_EPS
        }?.also { usedNow += it.id }
    }

    // 2) nové body dostanou první písmeno, které ještě nepoužívá žádný jiný bod
    val takenNames = mutableSetOf<String>().apply {
        state.aidPointsLogical.mapNotNullTo(this) { it.name?.trim()?.takeIf(String::isNotEmpty) }
        state.pointsPudorys.mapNotNullTo(this) { it.name?.trim()?.takeIf(String::isNotEmpty) }
    }
    fun nextFreeLetter(): String {
        if (!state.namingPolygon) return ""
        val start = state.namingPolygonStartLetter.uppercaseChar().code - 'A'.code
        for (k in 0 until 26) {
            val letter = ('A'.code + (start + k) % 26).toChar().toString()
            if (letter !in takenNames) return letter.also { takenNames += it }
        }
        return ""
    }

    val points = positions.mapIndexed { index, (x, y) ->
        reused[index] ?: AidPointLogical(
            x = x,
            y = y,
            name = nextFreeLetter(),
            color = polygon.color,
            width = polygon.width,
            creationIndex = allocIndex(state)
        ).also { state.aidPointsLogical.add(it) }
    }

    // 3) pořadí vrcholů od nejmenšího názvu, ať je z "CAB" přirozené "ABC"
    val startAt = points.indices
        .filter { !points[it].name.isNullOrBlank() }
        .minByOrNull { points[it].name!!.trim() } ?: 0
    val ids = points.indices.map { points[(startAt + it) % points.size].id }

    val updated = polygon.copy(vertexAidPointIds = ids)
    state.planePolygons2D.replaceAll { if (it.id == updated.id) updated else it }
    state.selectedPlanePolygons2D.replaceAll { if (it.id == updated.id) updated else it }
    return updated
}

/** Přejmenuje vrcholy mnohoúhelníku podle pořadí; [labels] musí mít stejný počet jako vrcholů. */
fun renamePlanePolygonVertices(state: MongeState, polygonId: String, labels: List<String>): Boolean {
    val current = state.planePolygons2D.firstOrNull { it.id == polygonId } ?: return false
    val polygon = ensurePlanePolygonVertexAidPoints(state, current)
    if (labels.size != polygon.vertexAidPointIds.size) return false

    val byId = polygon.vertexAidPointIds.zip(labels).toMap()
    state.aidPointsLogical.replaceAll { p -> byId[p.id]?.let { p.copy(name = it) } ?: p }
    return true
}

/**
 * Sloučený obrys nesmí zdědit pořadí názvů z prvního dočasného trojúhelníku. Z obou orientací
 * a všech počátků vybere tu, která zachová nejvíc existujících popisků, a zbytek znovu očísluje.
 */
private fun normalizeMergedPolygonVertexNames(state: MongeState, polygon: PlanePolygon2D): PlanePolygon2D {
    if (!state.namingPolygon || polygon.vertexAidPointIds.isEmpty()) return polygon

    val labels = polygon.vertexAidPointIds.indices.map { index ->
        val start = state.namingPolygonStartLetter.uppercaseChar().code - 'A'.code
        ('A'.code + (start + index) % 26).toChar().toString()
    }
    val currentNames = state.aidPointsLogical.associate { it.id to it.name?.trim().orEmpty() }
    val ids = polygon.vertexAidPointIds
    val candidates = buildList {
        ids.indices.forEach { start ->
            add(ids.indices.map { offset -> ids[(start + offset) % ids.size] })
            add(ids.indices.map { offset -> ids[(start - offset).mod(ids.size)] })
        }
    }
    val orderedIds = candidates.maxByOrNull { candidate ->
        candidate.indices.count { currentNames[candidate[it]] == labels[it] }
    } ?: ids
    val namesById = orderedIds.zip(labels).toMap()
    state.aidPointsLogical.replaceAll { point ->
        namesById[point.id]?.let { point.copy(name = it) } ?: point
    }

    val updated = polygon.copy(
        name = labels.joinToString(""),
        vertexAidPointIds = orderedIds,
    )
    state.planePolygons2D.replaceAll { if (it.id == updated.id) updated else it }
    state.selectedPlanePolygons2D.replaceAll { if (it.id == updated.id) updated else it }
    return updated
}

/**
 * Rozdělí zadaný název na popisky vrcholů: písmeno + případné čárky/čísla ("ABC", "A'B'C'", "A1B1C1").
 * Mezery a čárky mezi popisky se ignorují.
 */
/**
 * Rozdělí zápis vrcholů na jednotlivé popisky: písmeno s čárkami / číslicemi (A, B′, C1), případně celé
 * v závorkách – (A), [B], {C} nebo |D| (obrazy v zobrazeních, sklopené body). Závorky musí být párové.
 */
fun splitVertexLabels(text: String): List<String> = VERTEX_LABEL_REGEX.findAll(text).map { it.value }.toList()

// Kotlin/Wasm regex nezná \p{L} – písmena jsou vyjmenovaná (latinka s diakritikou, řečtina, cyrilice).
private const val VERTEX_LABEL = """[A-Za-zªºÀ-ÖØ-öø-ɏͰ-ϿЀ-ӿ][′'’″"0-9₀-₉]*"""
private val VERTEX_LABEL_REGEX =
    Regex("""\($VERTEX_LABEL\)|\[$VERTEX_LABEL]|\{$VERTEX_LABEL}|\|$VERTEX_LABEL\||$VERTEX_LABEL""")

fun removePlanePolygonsContainingSegments(state: MongeState, segmentIds: Set<String>) {
    if (segmentIds.isEmpty()) return
    val removedIds = state.planePolygons2D
        .filter { polygon -> polygon.segmentIdsPudorys.any { it in segmentIds } }
        .mapTo(mutableSetOf()) { it.id }
    if (removedIds.isEmpty()) return

    state.planePolygons2D.removeAll { it.id in removedIds }
    state.selectedPlanePolygons2D.removeAll { it.id in removedIds }
}

fun removePlanePolygonsContainingAidPoints(state: MongeState, pointIds: Set<String>) {
    if (pointIds.isEmpty()) return
    val removedIds = state.planePolygons2D
        .filter { polygon -> polygon.vertexAidPointIds.any { it in pointIds } }
        .mapTo(mutableSetOf()) { it.id }
    if (removedIds.isEmpty()) return

    state.planePolygons2D.removeAll { it.id in removedIds }
    state.selectedPlanePolygons2D.removeAll { it.id in removedIds }
}

fun deletePlanePolygon2D(state: MongeState, polygonId: String): Boolean {
    val polygon = state.planePolygons2D.firstOrNull { it.id == polygonId } ?: return false
    val segmentIds = polygon.segmentIdsPudorys.toSet()
    val pointIds = polygon.vertexPointIdsPudorys.toSet()

    // Sdílená hrana může patřit více detekovaným cyklům. Po jejím smazání proto
    // nesmí v seznamu zůstat žádný polygon s neplatnou vazbou.
    removePlanePolygonsContainingSegments(state, segmentIds)
    // Vrcholy, které používá jiný (zbývající) mnohoúhelník, se nemažou.
    val stillUsedAidIds = state.planePolygons2D.flatMapTo(mutableSetOf()) { it.vertexAidPointIds }
    val aidPointIds = polygon.vertexAidPointIds.toSet() - stillUsedAidIds
    state.selectedSegmentsPudorys.removeAll { it.id in segmentIds }
    state.selectedSegmentsNarys.removeAll { it.id in segmentIds }
    state.selectedPointsPudorys.removeAll { it.id in pointIds }
    state.selectedPointsNarys.removeAll { it.id in pointIds }
    state.selectedAidPointIds.removeAll { it in aidPointIds }
    state.helpSegmentsPudorys.removeAll { it.id in segmentIds }
    state.helpSegmentsNarys.removeAll { it.id in segmentIds }
    state.pointsPudorys.removeAll { it.id in pointIds }
    state.pointsNarys.removeAll { it.id in pointIds }
    state.aidPointsLogical.removeAll { it.id in aidPointIds }
    return true
}

/**
 * Porovná obrys s hotovými polygony stejného průmětu: polygony uvnitř obrysu pohltí, se sousedním (jedna společná
 * hrana) se sloučí do vnějšího obrysu. Vrací výsledný obrys a pohlcené polygony, nebo null, pokud obrys jen dělí
 * či překrývá hotový polygon nebo už existuje.
 */
private fun resolveCycleAgainstExisting(
    graph: PlaneSegmentGraph,
    initial: PlaneCycle,
    samePolygons: List<PlanePolygon2D>,
): Pair<PlaneCycle, Set<String>>? {
    var cycle = initial
    val absorbedPolygonIds = mutableSetOf<String>()
    while (true) {
        val cycleSegments = cycle.segmentIds(graph)
        val cycleVertices = cycle.vertices(graph)
        val existingCycles = samePolygons
            .filterNot { it.id in absorbedPolygonIds }
            .mapNotNull { polygon ->
                cycleFromSegmentIds(graph, polygon.segmentIdsPudorys.toSet())?.let { polygon to it }
            }

        if (existingCycles.any { (polygon, existing) ->
                polygon.segmentIdsPudorys.any { it in cycleSegments } &&
                    polygonContains(existing.vertices(graph), cycleVertices)
            }
        ) {
            // Vnitřní úhlopříčka ani další dělicí hrana už hotový vnější polygon nerozděluje.
            return null
        }

        val contained = existingCycles.filter { (polygon, existing) ->
            polygon.segmentIdsPudorys.any { it in cycleSegments } &&
                polygonContains(cycleVertices, existing.vertices(graph))
        }
        if (contained.isNotEmpty()) {
            absorbedPolygonIds += contained.map { it.first.id }
            continue
        }

        // Nový obvod, který by se opíral o dvě a více hran jiného (nepohlceného) polygonu, jen překrývá
        // jeho vnitřek (např. A‑B₂‑C‑B₁ složený z poloviny hran hotového obdélníku). Sousední polygon
        // sdílí nejvýše jednu hranu.
        if (existingCycles.any { (polygon, _) ->
                polygon.segmentIdsPudorys.count { it in cycleSegments } >= 2
            }
        ) return null

        val adjacentMerge = existingCycles.firstNotNullOfOrNull { (polygon, _) ->
            val existingSegments = polygon.segmentIdsPudorys.toSet()
            if (cycleSegments.intersect(existingSegments).isEmpty()) return@firstNotNullOfOrNull null
            val outerBoundary = (cycleSegments union existingSegments) - (cycleSegments intersect existingSegments)
            cycleFromSegmentIds(graph, outerBoundary)?.let { polygon.id to it }
        }
        if (adjacentMerge != null) {
            absorbedPolygonIds += adjacentMerge.first
            cycle = adjacentMerge.second
            continue
        }
        break
    }
    val segmentIds = cycle.segmentIds(graph)
    if (samePolygons.any { it.id !in absorbedPolygonIds && it.segmentIdsPudorys.toSet() == segmentIds }) return null
    return cycle to absorbedPolygonIds
}

/** Strop prohledávání obrysů (husté sítě pomocných úseček); po jeho dosažení se přidá aspoň nejkratší obrys. */
private const val MAX_CYCLE_SEARCH_STEPS = 20_000
private const val MAX_CYCLE_CANDIDATES = 400

/**
 * Jednoduché (neprotínající se) obrysy uzavřené přidanou hranou, seřazené od největší plochy; při shodě kratší
 * a nakonec podle indexů hran (deterministicky). [shortest] je záloha pro případ, že se prohledávání zastaví.
 */
private fun closingCycleCandidates(
    graph: PlaneSegmentGraph,
    addedEdgeIndex: Int,
    shortest: PlanePath?,
): List<PlaneCycle> {
    val added = graph.edges[addedEdgeIndex]
    if (added.start == added.end) return emptyList()
    val found = mutableListOf<PlaneCycle>()
    val seen = mutableSetOf<Set<Int>>()
    fun offer(vertexIndices: List<Int>, edgeIndices: List<Int>) {
        if (edgeIndices.size < 2) return
        val cycle = PlaneCycle(vertexIndices, edgeIndices + addedEdgeIndex)
        if (!seen.add(cycle.edgeIndices.toSet())) return
        if (isSimplePlanePolygon(cycle.vertices(graph))) found += cycle
    }

    val visited = BooleanArray(graph.vertices.size)
    val pathVertices = mutableListOf(added.start)
    val pathEdges = mutableListOf<Int>()
    var steps = 0
    fun dfs(vertex: Int) {
        if (steps++ > MAX_CYCLE_SEARCH_STEPS || found.size >= MAX_CYCLE_CANDIDATES) return
        if (vertex == added.end) {
            offer(pathVertices.toList(), pathEdges.toList())
            return
        }
        visited[vertex] = true
        for (edgeIndex in graph.adjacency[vertex]) {
            if (edgeIndex == addedEdgeIndex) continue
            val edge = graph.edges[edgeIndex]
            val next = if (edge.start == vertex) edge.end else edge.start
            if (visited[next]) continue
            pathVertices += next
            pathEdges += edgeIndex
            dfs(next)
            pathVertices.removeAt(pathVertices.lastIndex)
            pathEdges.removeAt(pathEdges.lastIndex)
        }
        visited[vertex] = false
    }
    dfs(added.start)
    shortest?.let { offer(it.vertexIndices, it.edgeIndices) }

    fun twiceArea(cycle: PlaneCycle): Double {
        val vertices = cycle.vertices(graph)
        var sum = 0.0
        for (i in vertices.indices) {
            val a = vertices[i]
            val b = vertices[(i + 1) % vertices.size]
            sum += a.x.toDouble() * b.y - b.x.toDouble() * a.y
        }
        return abs(sum)
    }
    return found.sortedWith(
        compareByDescending<PlaneCycle> { twiceArea(it) }
            .thenBy { it.edgeIndices.size }
            .thenBy { it.edgeIndices.sorted().joinToString(",") }
    )
}

private data class PlaneVertex(
    val x: Float,
    val y: Float,
    val point: Point3DPudorys
)

private data class PlaneEdge(
    val segment: HelpSegmentPudorys,
    val start: Int,
    val end: Int
)

private data class PlaneSegmentGraph(
    val vertices: List<PlaneVertex>,
    val edges: List<PlaneEdge>,
    val adjacency: List<List<Int>>
)

private data class PlanePath(
    val vertexIndices: List<Int>,
    val edgeIndices: List<Int>
)

private data class PlaneCycle(
    val vertexIndices: List<Int>,
    val edgeIndices: List<Int>,
) {
    fun vertices(graph: PlaneSegmentGraph): List<PlaneVertex> = vertexIndices.map { graph.vertices[it] }
    fun segmentIds(graph: PlaneSegmentGraph): Set<String> = edgeIndices.mapTo(linkedSetOf()) { graph.edges[it].segment.id }
    fun boundaryPointIds(graph: PlaneSegmentGraph): List<String> = vertexIndices.map { vertexIndex ->
        val edge = edgeIndices.asSequence()
            .map { graph.edges[it] }
            .first { it.start == vertexIndex || it.end == vertexIndex }
        if (edge.start == vertexIndex) edge.segment.start.id else edge.segment.end.id
    }
}

private fun buildPlaneSegmentGraph(segments: List<HelpSegmentPudorys>): PlaneSegmentGraph {
    val vertices = mutableListOf<PlaneVertex>()

    fun vertexIndex(point: Point3DPudorys): Int {
        val existing = vertices.indexOfFirst {
            abs(it.x - point.x) <= PLANE_POINT_EPS &&
                abs(it.y - point.y) <= PLANE_POINT_EPS
        }
        if (existing >= 0) return existing
        vertices += PlaneVertex(point.x, point.y, point)
        return vertices.lastIndex
    }

    val edges = segments.map { segment ->
        PlaneEdge(
            segment = segment,
            start = vertexIndex(segment.start),
            end = vertexIndex(segment.end)
        )
    }
    val adjacency = List(vertices.size) { mutableListOf<Int>() }
    // Splývající úsečky (stejné dva vrcholy, např. úhlopříčka nakreslená podruhé) jsou v grafu jedna
    // hrana – zastupuje je nejstarší; jinak by se každý polygon mohl opřít o jinou kopii.
    val seenVertexPairs = mutableSetOf<Pair<Int, Int>>()
    edges.forEachIndexed { index, edge ->
        if (!seenVertexPairs.add(minOf(edge.start, edge.end) to maxOf(edge.start, edge.end))) return@forEachIndexed
        adjacency[edge.start] += index
        if (edge.end != edge.start) adjacency[edge.end] += index
    }
    return PlaneSegmentGraph(vertices, edges, adjacency)
}

private fun findPathExcludingEdge(
    graph: PlaneSegmentGraph,
    start: Int,
    end: Int,
    excludedEdgeIndex: Int,
    penalizedEdges: Set<Int> = emptySet()
): PlanePath? {
    if (start == end) return null

    // Dijkstra: každá hrana stojí 1, hrana patřící už existujícímu polygonu navíc velkou penalizaci.
    // Index hrany je jen deterministický tie-break (splývající úsečky => vždy ta starší).
    val dist = LongArray(graph.vertices.size) { Long.MAX_VALUE }
    val parentVertex = IntArray(graph.vertices.size) { -1 }
    val parentEdge = IntArray(graph.vertices.size) { -1 }
    val done = BooleanArray(graph.vertices.size)
    dist[start] = 0

    while (true) {
        var vertex = -1
        for (i in dist.indices) {
            if (!done[i] && dist[i] != Long.MAX_VALUE && (vertex < 0 || dist[i] < dist[vertex])) vertex = i
        }
        if (vertex < 0 || vertex == end) break
        done[vertex] = true
        for (edgeIndex in graph.adjacency[vertex]) {
            if (edgeIndex == excludedEdgeIndex) continue
            val edge = graph.edges[edgeIndex]
            val next = if (edge.start == vertex) edge.end else edge.start
            if (done[next]) continue
            val cost = dist[vertex] + 1_000_000L + edgeIndex + if (edgeIndex in penalizedEdges) 1_000_000_000L else 0L
            if (cost < dist[next]) {
                dist[next] = cost
                parentVertex[next] = vertex
                parentEdge[next] = edgeIndex
            }
        }
    }
    if (dist[end] == Long.MAX_VALUE) return null

    val reversedVertices = mutableListOf(end)
    val reversedEdges = mutableListOf<Int>()
    var current = end
    while (current != start) {
        val edge = parentEdge[current]
        val parent = parentVertex[current]
        if (edge < 0 || parent < 0) return null
        reversedEdges += edge
        reversedVertices += parent
        current = parent
    }
    return PlanePath(
        vertexIndices = reversedVertices.asReversed(),
        edgeIndices = reversedEdges.asReversed()
    )
}

/** Vrátí jedinou jednoduchou uzavřenou smyčku tvořenou přesně zadanými hranami. */
private fun cycleFromSegmentIds(graph: PlaneSegmentGraph, segmentIds: Set<String>): PlaneCycle? {
    if (segmentIds.size < 3) return null
    val edgeIndices = graph.edges.indices.filter { graph.edges[it].segment.id in segmentIds }
    if (edgeIndices.size != segmentIds.size) return null

    val edgeSet = edgeIndices.toSet()
    val usedEdges = mutableSetOf<Int>()
    val vertices = mutableListOf<Int>()
    val start = graph.edges[edgeIndices.first()].start
    var current = start

    while (true) {
        if (current in vertices) return null
        vertices += current
        val nextEdge = graph.adjacency[current].firstOrNull { it in edgeSet && it !in usedEdges } ?: return null
        usedEdges += nextEdge
        val edge = graph.edges[nextEdge]
        current = if (edge.start == current) edge.end else edge.start
        if (current == start) break
    }

    if (usedEdges.size != edgeSet.size || vertices.size < 3) return null
    val polygonVertices = vertices.map { graph.vertices[it] }
    if (!isSimplePlanePolygon(polygonVertices)) return null
    return PlaneCycle(vertices, usedEdges.toList())
}

/** Včetně hranice: dělicí úsečka uvnitř polygonu jej nesmí rozdělit na menší položky seznamu. */
private fun polygonContains(outer: List<PlaneVertex>, inner: List<PlaneVertex>): Boolean =
    inner.all { pointInOrOnPolygon(it, outer) }

private fun pointInOrOnPolygon(point: PlaneVertex, polygon: List<PlaneVertex>): Boolean {
    fun cross(a: PlaneVertex, b: PlaneVertex, p: PlaneVertex): Float =
        (b.x - a.x) * (p.y - a.y) - (b.y - a.y) * (p.x - a.x)

    fun onSegment(a: PlaneVertex, b: PlaneVertex): Boolean =
        abs(cross(a, b, point)) <= PLANE_POINT_EPS &&
            point.x >= minOf(a.x, b.x) - PLANE_POINT_EPS &&
            point.x <= maxOf(a.x, b.x) + PLANE_POINT_EPS &&
            point.y >= minOf(a.y, b.y) - PLANE_POINT_EPS &&
            point.y <= maxOf(a.y, b.y) + PLANE_POINT_EPS

    var inside = false
    polygon.indices.forEach { index ->
        val a = polygon[index]
        val b = polygon[(index + 1) % polygon.size]
        if (onSegment(a, b)) return true
        if ((a.y > point.y) != (b.y > point.y)) {
            val crossingX = a.x + (point.y - a.y) * (b.x - a.x) / (b.y - a.y)
            if (point.x < crossingX) inside = !inside
        }
    }
    return inside
}

private fun isSimplePlanePolygon(vertices: List<PlaneVertex>): Boolean {
    if (vertices.size < 3) return false

    var twiceArea = 0f
    for (i in vertices.indices) {
        val a = vertices[i]
        val b = vertices[(i + 1) % vertices.size]
        twiceArea += a.x * b.y - b.x * a.y
    }
    if (abs(twiceArea) <= PLANE_POINT_EPS * PLANE_POINT_EPS) return false

    for (i in vertices.indices) {
        val a1 = vertices[i]
        val a2 = vertices[(i + 1) % vertices.size]
        for (j in i + 1 until vertices.size) {
            val adjacent = j == i ||
                j == (i + 1) % vertices.size ||
                i == (j + 1) % vertices.size
            if (adjacent) continue
            val b1 = vertices[j]
            val b2 = vertices[(j + 1) % vertices.size]
            if (segmentsIntersect(a1, a2, b1, b2)) return false
        }
    }
    return true
}

private fun segmentsIntersect(a: PlaneVertex, b: PlaneVertex, c: PlaneVertex, d: PlaneVertex): Boolean {
    fun cross(p: PlaneVertex, q: PlaneVertex, r: PlaneVertex): Float =
        (q.x - p.x) * (r.y - p.y) - (q.y - p.y) * (r.x - p.x)

    val abC = cross(a, b, c)
    val abD = cross(a, b, d)
    val cdA = cross(c, d, a)
    val cdB = cross(c, d, b)

    val properIntersection =
        ((abC > PLANE_POINT_EPS && abD < -PLANE_POINT_EPS) ||
            (abC < -PLANE_POINT_EPS && abD > PLANE_POINT_EPS)) &&
            ((cdA > PLANE_POINT_EPS && cdB < -PLANE_POINT_EPS) ||
                (cdA < -PLANE_POINT_EPS && cdB > PLANE_POINT_EPS))
    if (properIntersection) return true

    fun onSegment(p: PlaneVertex, q: PlaneVertex, r: PlaneVertex): Boolean =
        r.x >= minOf(p.x, q.x) - PLANE_POINT_EPS &&
            r.x <= maxOf(p.x, q.x) + PLANE_POINT_EPS &&
            r.y >= minOf(p.y, q.y) - PLANE_POINT_EPS &&
            r.y <= maxOf(p.y, q.y) + PLANE_POINT_EPS

    return (abs(abC) <= PLANE_POINT_EPS && onSegment(a, b, c)) ||
        (abs(abD) <= PLANE_POINT_EPS && onSegment(a, b, d)) ||
        (abs(cdA) <= PLANE_POINT_EPS && onSegment(c, d, a)) ||
        (abs(cdB) <= PLANE_POINT_EPS && onSegment(c, d, b))
}
