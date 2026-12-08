package com.example.workout

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.input.rotary.onRotaryScrollEvent
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.material.Button
import androidx.wear.compose.material.ButtonDefaults
import androidx.wear.compose.material.Chip
import androidx.wear.compose.material.ChipDefaults
import androidx.wear.compose.material.Icon
import androidx.wear.compose.material.ListHeader
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Scaffold
import androidx.wear.compose.material.SplitToggleChip
import androidx.wear.compose.material.Text
import androidx.wear.compose.material.TimeText
import androidx.wear.compose.material.ToggleChip
import androidx.wear.compose.material.ToggleChipDefaults
import androidx.wear.compose.navigation.SwipeDismissableNavHost
import androidx.wear.compose.navigation.composable
import androidx.wear.compose.navigation.rememberSwipeDismissableNavController
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.Locale
import kotlin.math.max

data class Ex(val name: String, val reps: String, val a: Int, val b: Int)
data class Workout(val title: String, val ex: List<Ex>)

private val upperA = listOf(
    Ex("Incline Smith Press", "6–10", R.drawable.ex_smith_machine_incline_bench_press_0, R.drawable.ex_smith_machine_incline_bench_press_1), Ex("Machine Row", "6–10", R.drawable.ex_leverage_iso_row_0, R.drawable.ex_leverage_iso_row_1),
    Ex("Unilateral Pulldown Machine", "8–12", R.drawable.ex_one_arm_lat_pulldown_0, R.drawable.ex_one_arm_lat_pulldown_1), Ex("Unilateral Machine Lateral Raise", "10–20", R.drawable.ex_side_lateral_raise_0, R.drawable.ex_side_lateral_raise_1),
    Ex("Pec Dec Fly", "10–15", R.drawable.ex_butterfly_0, R.drawable.ex_butterfly_1), Ex("Dumbbell Curl", "8–12", R.drawable.ex_dumbbell_bicep_curl_0, R.drawable.ex_dumbbell_bicep_curl_1), Ex("Cable Triceps Extension", "8–15", R.drawable.ex_triceps_pushdown_0, R.drawable.ex_triceps_pushdown_1)
)
private val lowerA = listOf(
    Ex("Unilateral Leg Curl", "10–15", R.drawable.ex_lying_leg_curls_0, R.drawable.ex_lying_leg_curls_1), Ex("Romanian Deadlift (RDL)", "6–10", R.drawable.ex_romanian_deadlift_0, R.drawable.ex_romanian_deadlift_1),
    Ex("45° Leg Press", "8–12", R.drawable.ex_leg_press_0, R.drawable.ex_leg_press_1), Ex("Unilateral Leg Extension", "10–15", R.drawable.ex_single_leg_leg_extension_0, R.drawable.ex_single_leg_leg_extension_1),
    Ex("Abductor Machine", "10–15", R.drawable.ex_thigh_abductor_0, R.drawable.ex_thigh_abductor_1), Ex("Cable Crunch", "10–15", R.drawable.ex_cable_crunch_0, R.drawable.ex_cable_crunch_1)
)
private val upperB = listOf(
    Ex("Bent Over Row or T-Bar Row", "6–10", R.drawable.ex_t_bar_row_with_handle_0, R.drawable.ex_t_bar_row_with_handle_1), Ex("Unilateral Chest Supported Row", "8–12", R.drawable.ex_dumbbell_incline_row_0, R.drawable.ex_dumbbell_incline_row_1),
    Ex("Lat Pulldown (Upper Back Focus)", "8–12", R.drawable.ex_wide_grip_lat_pulldown_0, R.drawable.ex_wide_grip_lat_pulldown_1), Ex("Rear Delt Cable Fly", "12–20", R.drawable.ex_cable_rear_delt_fly_0, R.drawable.ex_cable_rear_delt_fly_1),
    Ex("Cable Lateral Raise", "10–20", R.drawable.ex_cable_seated_lateral_raise_0, R.drawable.ex_cable_seated_lateral_raise_1), Ex("Unilateral Pec Dec", "10–15", R.drawable.ex_butterfly_0, R.drawable.ex_butterfly_1),
    Ex("Preacher Curl", "8–12", R.drawable.ex_preacher_curl_0, R.drawable.ex_preacher_curl_1), Ex("JM Press", "6–10", R.drawable.ex_jm_press_0, R.drawable.ex_jm_press_1)
)
private val lowerB = listOf(
    Ex("Romanian Deadlift (RDL)", "6–10", R.drawable.ex_romanian_deadlift_0, R.drawable.ex_romanian_deadlift_1), Ex("Unilateral Leg Curl", "10–15", R.drawable.ex_lying_leg_curls_0, R.drawable.ex_lying_leg_curls_1),
    Ex("45° Leg Press", "8–12", R.drawable.ex_leg_press_0, R.drawable.ex_leg_press_1), Ex("Unilateral Leg Extension", "10–15", R.drawable.ex_single_leg_leg_extension_0, R.drawable.ex_single_leg_leg_extension_1),
    Ex("Abductor Machine", "10–15", R.drawable.ex_thigh_abductor_0, R.drawable.ex_thigh_abductor_1), Ex("Cable Crunch", "10–15", R.drawable.ex_cable_crunch_0, R.drawable.ex_cable_crunch_1)
)

private val UA = Workout("Upper A", upperA)
private val LA = Workout("Lower A", lowerA)
private val UB = Workout("Upper B", upperB)
private val LB = Workout("Lower B", lowerB)
/** Workouts are handed out in this order to the training days of the week. */
private val SEQ = listOf(UA, LA, UB, LB, UA, LA, UB)
private val DAY_NAMES = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
private val DEFAULT_REST = setOf(2, 5, 6) // Wed, Sat, Sun
private const val REST_PER_WEEK = 3

private val android.content.Context.store by preferencesDataStore("ticks")
private val TICKED = stringSetPreferencesKey("ticked")
private val REST = stringSetPreferencesKey("rest")

class WeekInfo(
    val rest: Set<Int>,
    val plan: List<Workout?>,
    val missed: Int,
    val allowance: Int,
    val todayIdx: Int,
    val weekStart: LocalDate
)

private fun tickCount(w: Workout, date: LocalDate, ticked: Set<String>) =
    w.ex.indices.count { "$date:$it" in ticked }

private fun assign(rest: Set<Int>): List<Workout?> {
    var n = 0
    return (0..6).map { if (it in rest) null else SEQ[n++] }
}

private fun buildWeek(today: LocalDate, template: Set<Int>, ticked: Set<String>): WeekInfo {
    val ti = today.dayOfWeek.ordinal // Monday = 0
    val start = today.minusDays(ti.toLong())
    val tplPlan = assign(template)
    var missed = 0
    for (i in 0 until ti) {
        val w = tplPlan[i] ?: continue
        if (tickCount(w, start.plusDays(i.toLong()), ticked) < w.ex.size) missed++
    }
    val allowance = max(0, REST_PER_WEEK - missed)
    val pastRest = template.count { it < ti }
    val upcomingAllowed = max(0, allowance - pastRest)
    val upcoming = template.filter { it >= ti }.sorted().take(upcomingAllowed)
    val rest = template.filter { it < ti }.toSet() + upcoming
    return WeekInfo(rest, assign(rest), missed, allowance, ti, start)
}

private fun slug(s: String) = s.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')

private fun parseHist(s: String?): List<Pair<String, Float>> =
    (s ?: "").split(";").mapNotNull {
        val p = it.split("=")
        if (p.size == 2) p[1].toFloatOrNull()?.let { w -> p[0] to w } else null
    }

private fun fmt(w: Float) = if (w % 1f == 0f) "${w.toInt()}" else "%.1f".format(Locale.US, w)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { App() } }
    }
}

@Composable
fun App() {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs by ctx.store.data.collectAsState(initial = emptyPreferences())
    val ticked = prefs[TICKED] ?: emptySet()
    val template = prefs[REST]?.mapNotNull { it.toIntOrNull() }?.toSet() ?: DEFAULT_REST
    val today = LocalDate.now()
    val week = buildWeek(today, template, ticked)
    val nav = rememberSwipeDismissableNavController()

    SwipeDismissableNavHost(navController = nav, startDestination = "days") {

        composable("days") {
            Scaffold(timeText = { TimeText() }) {
                ScalingLazyColumn(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                    item { ListHeader { Text("This week") } }
                    items(7) { i ->
                        val w = week.plan[i]
                        val date = week.weekStart.plusDays(i.toLong())
                        val sub = if (w == null) "Rest" else {
                            val done = tickCount(w, date, ticked)
                            if (i < week.todayIdx && done < w.ex.size) "Missed · ${w.title}"
                            else "${w.title} · $done/${w.ex.size}"
                        }
                        Chip(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 2.dp),
                            label = { Text(DAY_NAMES[i] + if (i == week.todayIdx) " · Today" else "") },
                            secondaryLabel = { Text(sub) },
                            colors = if (i == week.todayIdx) ChipDefaults.primaryChipColors()
                            else ChipDefaults.secondaryChipColors(),
                            onClick = { nav.navigate("day/$i") }
                        )
                    }
                    item {
                        Chip(
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Rest days") },
                            secondaryLabel = { Text("${week.rest.size} of ${week.allowance} claimed") },
                            colors = ChipDefaults.secondaryChipColors(),
                            onClick = { nav.navigate("rest") }
                        )
                    }
                }
            }
        }

        composable("day/{i}") { e ->
            val i = e.arguments?.getString("i")?.toIntOrNull() ?: 0
            val w = week.plan[i]
            val date = week.weekStart.plusDays(i.toLong())
            Scaffold(timeText = { TimeText() }) {
                ScalingLazyColumn(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                    if (w == null) {
                        item { ListHeader { Text("${DAY_NAMES[i]}: rest") } }
                        item { Text("Rest day. Recover and eat well.", textAlign = TextAlign.Center) }
                        item {
                            Chip(
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("Change rest days") },
                                colors = ChipDefaults.secondaryChipColors(),
                                onClick = { nav.navigate("rest") }
                            )
                        }
                    } else {
                        val done = tickCount(w, date, ticked)
                        item { ListHeader { Text(w.title) } }
                        item {
                            Text(
                                if (date == today) "$done of ${w.ex.size} done" else "$done of ${w.ex.size} · view only",
                                style = MaterialTheme.typography.caption2
                            )
                        }
                        items(w.ex.size) { j ->
                            val key = "$date:$j"
                            val on = key in ticked
                            SplitToggleChip(
                                modifier = Modifier.fillMaxWidth().padding(bottom = 2.dp),
                                checked = on,
                                onCheckedChange = { checked ->
                                    if (date == today) scope.launch {
                                        ctx.store.edit { p ->
                                            val cur = p[TICKED] ?: emptySet()
                                            p[TICKED] = if (checked) cur + key else cur - key
                                        }
                                    }
                                },
                                label = { Text(w.ex[j].name, maxLines = 2) },
                                secondaryLabel = { Text("${w.ex[j].reps} reps") },
                                onClick = { nav.navigate("ex/$i/$j") },
                                toggleControl = {
                                    Icon(
                                        imageVector = ToggleChipDefaults.checkboxIcon(checked = on),
                                        contentDescription = null
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }

        composable("ex/{i}/{j}") { e ->
            val i = e.arguments?.getString("i")?.toIntOrNull() ?: 0
            val j = e.arguments?.getString("j")?.toIntOrNull() ?: 0
            val ex = week.plan.getOrNull(i)?.ex?.getOrNull(j)
            if (ex != null) {
                val date = week.weekStart.plusDays(i.toLong())
                val tickKey = "$date:$j"
                val wKey = stringPreferencesKey("w_" + slug(ex.name))
                ExerciseScreen(
                    ex = ex,
                    editable = date == today,
                    done = tickKey in ticked,
                    hist = parseHist(prefs[wKey]),
                    onToggle = { checked ->
                        scope.launch {
                            ctx.store.edit { p ->
                                val cur = p[TICKED] ?: emptySet()
                                p[TICKED] = if (checked) cur + tickKey else cur - tickKey
                            }
                        }
                    },
                    onSave = { w ->
                        scope.launch {
                            ctx.store.edit { p ->
                                val old = (p[wKey] ?: "").split(";")
                                    .filter { it.isNotBlank() && !it.startsWith("$today=") }
                                p[wKey] = (listOf("$today=$w") + old).take(8).joinToString(";")
                            }
                        }
                    },
                    onZoom = { nav.navigate("img/${ex.a}/${ex.b}") }
                )
            }
        }

        composable("img/{a}/{b}") { e ->
            val a = e.arguments?.getString("a")?.toIntOrNull() ?: 0
            val b = e.arguments?.getString("b")?.toIntOrNull() ?: 0
            if (a != 0 && b != 0) ZoomViewer(a, b)
        }

        composable("rest") {
            Scaffold(timeText = { TimeText() }) {
                ScalingLazyColumn(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                    item { ListHeader { Text("Rest days") } }
                    item {
                        Text(
                            "${week.rest.size} of ${week.allowance} claimed",
                            style = MaterialTheme.typography.title3
                        )
                    }
                    if (week.missed > 0) {
                        item {
                            Text(
                                "Missed ${week.missed} workout" + (if (week.missed > 1) "s" else "") +
                                    ": -${week.missed} rest day" + (if (week.missed > 1) "s" else ""),
                                style = MaterialTheme.typography.caption2,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    items(7) { i ->
                        val on = i in week.rest
                        val past = i < week.todayIdx
                        ToggleChip(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 2.dp),
                            checked = on,
                            enabled = !past && (on || week.rest.size < week.allowance),
                            onCheckedChange = { want ->
                                val next = if (want) week.rest + i else week.rest - i
                                scope.launch {
                                    ctx.store.edit { p -> p[REST] = next.map { it.toString() }.toSet() }
                                }
                            },
                            label = { Text(DAY_NAMES[i]) },
                            secondaryLabel = {
                                Text(
                                    when {
                                        past && on -> "Rest (used)"
                                        past -> "Training (locked)"
                                        on -> "Rest day"
                                        else -> "Training"
                                    }
                                )
                            },
                            toggleControl = {
                                Icon(
                                    imageVector = ToggleChipDefaults.checkboxIcon(checked = on),
                                    contentDescription = null
                                )
                            }
                        )
                    }
                    item {
                        Text(
                            "You get 3 per week. Default: Wed, Sat, Sun. Skip a workout and you lose a rest day.",
                            style = MaterialTheme.typography.caption2,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ExerciseScreen(
    ex: Ex,
    editable: Boolean,
    done: Boolean,
    hist: List<Pair<String, Float>>,
    onToggle: (Boolean) -> Unit,
    onSave: (Float) -> Unit,
    onZoom: () -> Unit
) {
    var frame by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(900)
            frame = 1 - frame
        }
    }
    var w by remember(hist.firstOrNull()?.second) { mutableFloatStateOf(hist.firstOrNull()?.second ?: 20f) }
    var saved by remember { mutableStateOf(false) }
    val sec: (@Composable RowScope.() -> Unit)? = if (!editable) ({ Text("Today only") }) else null

    Scaffold(timeText = { TimeText() }) {
        ScalingLazyColumn(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            item {
                Image(
                    painter = painterResource(if (frame == 0) ex.a else ex.b),
                    contentDescription = ex.name,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth(0.85f)
                        .height(110.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White)
                        .clickable(onClick = onZoom)
                )
            }
            item { Text("Tap image to zoom", style = MaterialTheme.typography.caption2) }
            item { Text(ex.name, textAlign = TextAlign.Center, style = MaterialTheme.typography.title3) }
            item { Text("${ex.reps} reps", style = MaterialTheme.typography.title2) }
            item {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = { w = max(0f, w - 2.5f); saved = false },
                        colors = ButtonDefaults.secondaryButtonColors()
                    ) { Text("−") }
                    Text("${fmt(w)} kg", style = MaterialTheme.typography.title2)
                    Button(
                        onClick = { w += 2.5f; saved = false },
                        colors = ButtonDefaults.secondaryButtonColors()
                    ) { Text("+") }
                }
            }
            item {
                Chip(
                    modifier = Modifier.fillMaxWidth(0.9f),
                    label = { Text(if (saved) "Saved" else "Log weight") },
                    onClick = { onSave(w); saved = true }
                )
            }
            if (hist.isNotEmpty()) {
                item {
                    Text(
                        "Recent: " + hist.take(3).joinToString(" · ") { fmt(it.second) } + " kg",
                        style = MaterialTheme.typography.caption2
                    )
                }
            }
            item {
                ToggleChip(
                    modifier = Modifier.fillMaxWidth(0.9f),
                    checked = done,
                    enabled = editable,
                    onCheckedChange = onToggle,
                    label = { Text("Done") },
                    secondaryLabel = sec,
                    toggleControl = {
                        Icon(
                            imageVector = ToggleChipDefaults.checkboxIcon(checked = done),
                            contentDescription = null
                        )
                    }
                )
            }
        }
    }
}

private fun clampOffset(off: Offset, scale: Float, sz: IntSize): Offset {
    val mx = sz.width * (scale - 1f) / 2f
    val my = sz.height * (scale - 1f) / 2f
    return Offset(off.x.coerceIn(-mx, mx), off.y.coerceIn(-my, my))
}

/** Full screen image: pinch or rotate the crown/bezel to zoom, drag to pan, tap to flip frame, double-tap to reset. */
@Composable
fun ZoomViewer(a: Int, b: Int) {
    var scale by remember { mutableFloatStateOf(1f) }
    var off by remember { mutableStateOf(Offset.Zero) }
    var frame by remember { mutableIntStateOf(0) }
    var sz by remember { mutableStateOf(IntSize.Zero) }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }

    Box(
        Modifier
            .fillMaxSize()
            .background(Color.White)
            .onSizeChanged { sz = it }
            .onRotaryScrollEvent { e ->
                scale = (scale + e.verticalScrollPixels / 400f).coerceIn(1f, 5f)
                off = clampOffset(off, scale, sz)
                true
            }
            .focusRequester(focus)
            .focusable()
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { frame = 1 - frame },
                    onDoubleTap = {
                        if (scale > 1f) { scale = 1f; off = Offset.Zero } else scale = 2.5f
                    }
                )
            }
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    do {
                        val ev = awaitPointerEvent()
                        if (ev.changes.size >= 2 || scale > 1f) {
                            scale = (scale * ev.calculateZoom()).coerceIn(1f, 5f)
                            off = clampOffset(off + ev.calculatePan(), scale, sz)
                            ev.changes.forEach { if (it.positionChanged()) it.consume() }
                        }
                    } while (ev.changes.any { it.pressed })
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(if (frame == 0) a else b),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(scaleX = scale, scaleY = scale, translationX = off.x, translationY = off.y)
        )
    }
}
