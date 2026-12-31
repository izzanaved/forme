package io.github.izzanaved.forme.pilots

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

// World units: body height is 300 and y points up. Only this file turns that into screen direction.

/** One drawn piece. Paths use screen direction: y grows downwards. */
class Part(val path: Path, val fill: Color?, val stroke: Color, val width: Float)

internal object Ink {
    val skin = Color(0xFF9C8CC4)
    val skinFar = Color(0xFFC3B8DC)
    val skinLine = Color(0xFF6F5F9C)
    val top = Color(0xFFF2A98C)
    val legs = Color(0xFF40355F)
    val legsFar = Color(0xFF75699A)
    val shoe = Color(0xFFFFFFFF)
    val shoeFar = Color(0xFFE9E4F3)
    val outline = Color(0xFF2B2440)
    val pad = Color(0xFF5C5470)
    val frame = Color(0xFFA9A3B5)
    val frameDark = Color(0xFF7E778D)
    val weight = Color(0xFF3A3447)
    val weightFar = Color(0xFFBDB8C7)
    val stop = Color(0xFFE0703F)
    val floor = Color(0xFFD8D0E6)
    val footplate = Color(0xFF2F2A3D)
    val contact = Color(0xFF12805F)
}

internal fun mix(a: Float, b: Float, t: Float) = a + (b - a) * t
internal fun direction(degrees: Float) = (degrees * PI / 180).let { Offset(cos(it).toFloat(), sin(it).toFloat()) }
internal fun Offset.unit() = this / getDistance()
internal fun Offset.left() = Offset(-y, x)
internal fun along(a: Offset, b: Offset, t: Float, side: Float = 0f) = a + (b - a) * t + (b - a).unit().left() * side

private fun Path.move(p: Offset) = moveTo(p.x, -p.y)
private fun Path.line(p: Offset) = lineTo(p.x, -p.y)
private fun Path.curve(a: Offset, b: Offset, c: Offset) = cubicTo(a.x, -a.y, b.x, -b.y, c.x, -c.y)
private fun Path.disc(centre: Offset, radius: Float) =
    addOval(Rect(Offset(centre.x, -centre.y), radius), Path.Direction.Clockwise)
private fun Path.polygon(points: List<Offset>) {
    move(points.first())
    points.drop(1).forEach { line(it) }
    close()
}

/** The hairline stroke hides seams where parts of one shape meet. */
internal fun filled(fill: Color, stroke: Color = fill, width: Float = .5f, draw: Path.() -> Unit) =
    Part(Path().apply(draw), fill, stroke, width)

internal fun line(a: Offset, b: Offset, colour: Color, width: Float) =
    Part(Path().apply { move(a); line(b) }, null, colour, width)

internal fun polygon(fill: Color, points: List<Offset>, rounding: Float = .5f) =
    filled(fill, width = rounding) { polygon(points) }

internal fun bar(a: Offset, b: Offset, width: Float, fill: Color): Part {
    val side = (b - a).unit().left() * (width / 2)
    return polygon(fill, listOf(a + side, b + side, b - side, a - side))
}

internal fun disc(centre: Offset, radius: Float, fill: Color) = filled(fill) { disc(centre, radius) }

/** Closed smooth curve through the points. */
internal fun Path.smooth(points: List<Offset>) {
    fun at(i: Int) = points[(i + points.size) % points.size]
    move(points.first())
    points.indices.forEach { i ->
        curve(at(i) + (at(i + 1) - at(i - 1)) / 6f, at(i + 1) - (at(i + 2) - at(i)) / 6f, at(i + 1))
    }
    close()
}

/** Tapered chain through circles. Bones share a radius at each joint, so joints stay smooth. */
internal fun chain(fill: Color, vararg circles: Pair<Offset, Float>) = filled(fill) {
    circles.forEach { (centre, radius) -> disc(centre, radius) }
    circles.toList().zipWithNext().forEach { (from, to) ->
        val (a, ra) = from
        val (b, rb) = to
        val u = (b - a).unit()
        val s = (ra - rb) / (b - a).getDistance()
        val c = sqrt(1 - s * s)
        fun edge(p: Offset, r: Float, side: Int) = p + u * (r * s) + u.left() * (side * r * c)
        polygon(listOf(edge(a, ra, 1), edge(b, rb, 1), edge(b, rb, -1), edge(a, ra, -1)))
    }
}

/** Half-widths on each side of a bone at a position along it. */
internal class Row(val at: Float, val left: Float, val right: Float)

internal fun outline(a: Offset, b: Offset, rows: List<Row>, capA: Float, capB: Float, fill: Color): Part {
    val u = (b - a).unit()
    fun edge(at: Float, side: Float) = a + (b - a) * at + u.left() * side
    return filled(fill) {
        smooth(
            rows.map { edge(it.at, it.left) } + (b + u * capB) +
                rows.map { edge(it.at, -it.right) }.reversed() + (a - u * capA),
        )
    }
}

internal inline fun ring(point: (cos: Float, sin: Float) -> Offset) =
    List(12) { val a = it * PI / 6; point(cos(a).toFloat(), sin(a).toFloat()) }
