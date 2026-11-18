@file:OptIn(ExperimentalMaterial3Api::class)

package language.learning.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import kotlinx.coroutines.launch
import language.learning.LessonViewModel
import language.learning.data.Catalog
import language.learning.data.IdiomRecord
import language.learning.data.Languages
import language.learning.data.Lesson
import language.learning.data.Level
import language.learning.data.Pronunciation
import language.learning.data.PronunciationResult
import language.learning.data.Register
import language.learning.speech.ListenState
import language.learning.speech.SpeechEngine
import language.learning.speech.SpeechListener
import language.learning.speech.Step
import language.learning.ui.theme.Gold
import language.learning.ui.theme.GradientBackground
import language.learning.ui.theme.Mint
import language.learning.ui.theme.Pink
import language.learning.ui.theme.Violet

private enum class Tab(val label: String, val icon: String) {
    Today("Today", "🌟"), Idiom("Idiom", "💬"), Speak("Speak", "🎤"), More("More", "📚"), History("History", "🕘")
}

@Composable
fun AppRoot(vm: LessonViewModel) {
    val context = LocalContext.current

    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) permission.launch(Manifest.permission.POST_NOTIFICATIONS)
    }

    var playing by remember { mutableStateOf(false) }
    val speech = remember {
        SpeechEngine(
            context,
            onMissingVoice = { lang ->
                val name = Languages.nameOf(lang).takeIf { it != lang } ?: lang
                Toast.makeText(context, "No $name voice installed on this device - skipped.", Toast.LENGTH_SHORT).show()
            },
        ) { playing = it }
    }
    DisposableEffect(Unit) { onDispose { speech.shutdown() } }
    SideEffect { speech.female = vm.female }

    var tab by rememberSaveable { mutableIntStateOf(0) }
    LaunchedEffect(tab, vm.lesson, vm.languageCode) { speech.stop() }

    GradientBackground {
        if (vm.languageCode == null) {
            LanguageScreen(
                initialLevel = vm.level,
                initialRegister = vm.register,
                onSubmit = { code, level, register -> vm.submitProfile(code, level, register) },
            )
        } else {
            Scaffold(
                containerColor = Color.Transparent,
                bottomBar = {
                    NavigationBar(containerColor = Color(0x55000000)) {
                        Tab.entries.forEachIndexed { i, t ->
                            NavigationBarItem(
                                selected = tab == i,
                                onClick = { tab = i },
                                icon = { Text(t.icon, fontSize = 22.sp, modifier = Modifier.clearAndSetSemantics {}) },
                                label = { Text(t.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedTextColor = Color.White,
                                    unselectedTextColor = Color.White.copy(0.6f),
                                    indicatorColor = Violet.copy(alpha = 0.55f),
                                ),
                            )
                        }
                    }
                },
            ) { pad ->
                Box(Modifier.padding(pad).fillMaxSize()) {
                    when (Tab.entries[tab]) {
                        Tab.Today -> LessonScreen(vm, speech, playing, onMore = { tab = Tab.More.ordinal })
                        Tab.Idiom -> IdiomScreen(vm, speech, playing)
                        Tab.Speak -> SpeakScreen(vm, speech, playing)
                        Tab.More -> MoreScreen(vm, speech)
                        Tab.History -> HistoryScreen(vm, onOpen = { vm.open(it); tab = 0 })
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------- shared bits

@Composable
private fun GlassCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(24.dp)
    Column(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color.White.copy(alpha = 0.09f))
            .border(1.dp, Color.White.copy(alpha = 0.14f), shape)
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
            .padding(18.dp),
        content = content,
    )
}

@Composable
private fun Title(text: String, sub: String? = null) {
    Column(Modifier.padding(bottom = 12.dp)) {
        Text(text, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color.White)
        if (sub != null) Text(sub, fontSize = 14.sp, color = Color.White.copy(0.65f))
    }
}

// ---------------------------------------------------------------- language selection

@Composable
private fun LanguageScreen(
    initialLevel: Level,
    initialRegister: Register,
    onSubmit: (String, Level, Register) -> Unit,
) {
    var selected by rememberSaveable { mutableStateOf<String?>(null) }
    var level by rememberSaveable { mutableStateOf(initialLevel) }
    var register by rememberSaveable { mutableStateOf(initialRegister) }
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = Color.White, unfocusedTextColor = Color.White,
        focusedBorderColor = Mint, unfocusedBorderColor = Color.White.copy(0.4f),
        focusedLabelColor = Mint, unfocusedLabelColor = Color.White.copy(0.7f),
        focusedTrailingIconColor = Color.White, unfocusedTrailingIconColor = Color.White,
    )

    Column(
        Modifier.fillMaxSize().statusBarsPadding().padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            Modifier.size(110.dp).clip(CircleShape)
                .background(Brush.linearGradient(listOf(Violet, Pink))),
            contentAlignment = Alignment.Center,
        ) { Text("🌍", fontSize = 54.sp) }
        Spacer(Modifier.height(28.dp))
        Text("LinguaDaily", fontSize = 34.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
        Spacer(Modifier.height(8.dp))
        Text(
            "Learn a new word and sentence every morning and evening. Choose your language to begin.",
            textAlign = TextAlign.Center, color = Color.White.copy(0.75f), fontSize = 15.sp,
        )
        Spacer(Modifier.height(32.dp))

        Dropdown(
            label = "Language",
            value = selected?.let { Languages.nameOf(it) } ?: "",
            options = Languages.all.map { it.code to it.name },
            colors = fieldColors,
            onSelect = { selected = it },
        )
        Spacer(Modifier.height(14.dp))
        Dropdown(
            label = "Your language level",
            value = level.label,
            options = Level.entries.map { it.name to it.label },
            colors = fieldColors,
            onSelect = { level = Level.of(it) },
        )
        Spacer(Modifier.height(14.dp))
        Dropdown(
            label = "Style of language",
            value = register.label,
            options = Register.entries.map { it.name to it.label },
            colors = fieldColors,
            onSelect = { register = Register.of(it) },
        )
        if (register != Register.STANDARD) {
            Spacer(Modifier.height(6.dp))
            Text(
                "Not every word has a ${register.label.lowercase()} variant - those lessons use standard language.",
                color = Color.White.copy(0.65f), fontSize = 12.sp,
            )
        }
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = { selected?.let { onSubmit(it, level, register) } },
            enabled = selected != null,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Violet),
        ) { Text("Submit", fontSize = 18.sp, fontWeight = FontWeight.SemiBold) }
    }
}

/** Read-only dropdown; options are (key, display label) pairs. */
@Composable
private fun Dropdown(
    label: String,
    value: String,
    options: List<Pair<String, String>>,
    colors: TextFieldColors,
    onSelect: (String) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(
            value = value,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            colors = colors,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.menuAnchor().fillMaxWidth(),
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { (key, text) ->
                DropdownMenuItem(
                    text = { Text(text) },
                    onClick = { onSelect(key); expanded = false },
                )
            }
        }
    }
}

// ---------------------------------------------------------------- today's lesson

private fun Lesson.steps(): List<Step> = buildList {
    add(Step(word, lang)); add(Step(sentence, lang))
    if (lang != "en") { add(Step(enWord, "en")); add(Step(enSentence, "en")) }
    if (lang != "de" && deWord.isNotBlank()) { add(Step(deWord, "de")); add(Step(deSentence, "de")) }
    if (lang != "ar" && arWord.isNotBlank()) { add(Step(arWord, "ar")); add(Step(arSentence, "ar")) }
}

@Composable
private fun LessonScreen(vm: LessonViewModel, speech: SpeechEngine, playing: Boolean, onMore: () -> Unit) {
    val lesson = vm.lesson
    Column(
        Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState()).padding(20.dp),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) { Title("Your lesson", "A new word, twice a day") }
            OutlinedButton(
                onClick = { vm.changeLanguage() },
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
            ) { Text("🌐 " + Languages.nameOf(vm.languageCode ?: "")) }
        }

        Row(Modifier.padding(bottom = 14.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(true to "👩 Female voice", false to "👨 Male voice").forEach { (isFemale, label) ->
                FilterChip(
                    selected = vm.female == isFemale,
                    onClick = { vm.setVoice(isFemale) },
                    label = { Text(label) },
                    colors = FilterChipDefaults.filterChipColors(
                        labelColor = Color.White.copy(0.8f),
                        selectedContainerColor = Violet,
                        selectedLabelColor = Color.White,
                    ),
                )
            }
        }

        when {
            vm.loading && lesson == null -> Box(Modifier.fillMaxWidth().padding(60.dp), Alignment.Center) {
                CircularProgressIndicator(color = Mint)
            }
            lesson == null -> GlassCard {
                Text(vm.error ?: "Loading...", color = Color.White)
                Spacer(Modifier.height(12.dp))
                Button(onClick = { vm.retry() }) { Text("Try again") }
            }
            else -> {
                WordCard(lesson)
                Spacer(Modifier.height(20.dp))
                PlayControls(playing, onToggle = {
                    if (playing) speech.stop() else speech.play(lesson.steps(), loop = true)
                })
                Spacer(Modifier.height(20.dp))
                TranslationsCard(lesson)
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = onMore,
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(0.14f)),
                ) { Text("📚  More sentences", fontSize = 16.sp) }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun WordCard(lesson: Lesson) {
    val shape = RoundedCornerShape(30.dp)
    Column(
        Modifier.fillMaxWidth().clip(shape)
            .background(Brush.linearGradient(listOf(Violet, Color(0xFFB04FD6), Pink)))
            .padding(26.dp),
    ) {
        Text(lesson.langName.uppercase(), fontSize = 12.sp, letterSpacing = 2.sp, color = Color.White.copy(0.8f))
        Text("${lesson.level} · ${Register.of(lesson.register).label}", fontSize = 12.sp, color = Color.White.copy(0.8f))
        Spacer(Modifier.height(10.dp))
        Text(lesson.word, fontSize = 44.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, lineHeight = 50.sp)
        Spacer(Modifier.height(14.dp))
        Text(lesson.sentence, fontSize = 20.sp, color = Color.White.copy(0.95f), lineHeight = 28.sp)
    }
}

@Composable
private fun PlayControls(playing: Boolean, onToggle: () -> Unit) {
    val pulse by rememberInfiniteTransition(label = "pulse").animateFloat(
        initialValue = 1f, targetValue = 1.12f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse), label = "scale",
    )
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier.size(84.dp).scale(if (playing) pulse else 1f).clip(CircleShape)
                .background(Brush.linearGradient(listOf(Mint, Color(0xFF3BB3E8))))
                .clickable(role = Role.Button, onClick = onToggle)
                .semantics { contentDescription = if (playing) "Stop repeating" else "Listen on repeat" },
            contentAlignment = Alignment.Center,
        ) {
            Text(
                if (playing) "■" else "▶", fontSize = 34.sp, color = Color(0xFF14112B),
                modifier = Modifier.clearAndSetSemantics {},
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            if (playing) "Repeating... tap to stop" else "Tap to listen on repeat",
            color = Color.White.copy(0.75f), fontSize = 14.sp,
        )
    }
}

@Composable
private fun TranslationsCard(l: Lesson) {
    GlassCard {
        Text("Translations", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Gold)
        Spacer(Modifier.height(10.dp))
        TranslationRow("EN", l.enWord, l.enSentence)
        if (l.deWord.isNotBlank()) TranslationRow("DE", l.deWord, l.deSentence)
        if (l.arWord.isNotBlank()) TranslationRow("AR", l.arWord, l.arSentence)
    }
}

@Composable
private fun TranslationRow(code: String, word: String, sentence: String) {
    Row(Modifier.padding(vertical = 8.dp)) {
        Box(
            Modifier.width(40.dp).height(26.dp).clip(RoundedCornerShape(8.dp)).background(Violet.copy(0.6f)),
            contentAlignment = Alignment.Center,
        ) { Text(code, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White) }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(word, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
            Text(sentence, fontSize = 14.sp, color = Color.White.copy(0.75f))
        }
    }
}

// ---------------------------------------------------------------- idiom of the day

private sealed interface IdiomState {
    data object Loading : IdiomState
    data object Failed : IdiomState
    data class Ok(val text: String, val meaning: String) : IdiomState
}

@Composable
private fun IdiomScreen(vm: LessonViewModel, speech: SpeechEngine, playing: Boolean) {
    var showHistory by rememberSaveable { mutableStateOf(false) }
    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.statusBarsPadding().padding(horizontal = 20.dp).padding(top = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf(false to "Today", true to "History").forEach { (h, label) ->
                FilterChip(
                    selected = showHistory == h,
                    onClick = { showHistory = h },
                    label = { Text(label) },
                    colors = FilterChipDefaults.filterChipColors(
                        labelColor = Color.White.copy(0.8f),
                        selectedContainerColor = Violet,
                        selectedLabelColor = Color.White,
                    ),
                )
            }
        }
        if (showHistory) IdiomHistory(vm, speech, playing) else IdiomToday(vm, speech, playing)
    }
}

private fun monthTitle(ym: String): String = runCatching {
    val m = java.time.YearMonth.parse(ym)
    m.month.getDisplayName(java.time.format.TextStyle.FULL, java.util.Locale.ENGLISH) + " " + m.year
}.getOrDefault(ym)

@Composable
private fun IdiomHistory(vm: LessonViewModel, speech: SpeechEngine, playing: Boolean) {
    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp).padding(top = 12.dp)) {
        Title("Idiom history", "Your idioms, month by month")
        if (vm.idiomHistory.isEmpty()) {
            Text("Nothing here yet. Open today's idiom and it will be saved here.", color = Color.White.copy(0.7f))
            return
        }
        val byMonth = vm.idiomHistory.groupBy { it.month } // already newest first
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 16.dp)) {
            byMonth.forEach { (month, records) ->
                item(key = "h-$month") {
                    Text(
                        monthTitle(month), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Gold,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
                items(records, key = { "${it.date}-${it.lang}" }) { r ->
                    GlassCard(onClick = {
                        if (playing) speech.stop() else speech.play(
                            buildList {
                                if (r.lang != "en") { add(Step(r.tText, r.lang)); add(Step(r.tMeaning, r.lang)) }
                                add(Step(r.text, "en")); add(Step(r.meaning, "en"))
                            },
                            loop = false,
                        )
                    }) {
                        Text("${r.date} · ${Languages.nameOf(r.lang).uppercase()}", fontSize = 11.sp, letterSpacing = 1.sp, color = Gold)
                        if (r.lang != "en") {
                            Text(r.tText, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            Text(r.tMeaning, fontSize = 15.sp, color = Color.White.copy(0.85f))
                        }
                        Text("${r.text} - ${r.meaning}", fontSize = 13.sp, color = Mint.copy(0.9f))
                    }
                }
            }
        }
    }
}

@Composable
private fun IdiomToday(vm: LessonViewModel, speech: SpeechEngine, playing: Boolean) {
    val code = vm.languageCode ?: return
    val today = remember { java.time.LocalDate.now() }
    val idiom = remember(today) { language.learning.data.Idioms.of(today) }
    var attempt by remember { mutableIntStateOf(0) }

    // Translations into the chosen language, plus German and Arabic like the daily lesson.
    val langs = remember(code) { listOf(code, "de", "ar").distinct().filter { it != "en" } }
    val states by produceState<Map<String, IdiomState>>(emptyMap(), code, attempt) {
        value = langs.associateWith { IdiomState.Loading }
        // Languages load in parallel (the translator itself caps concurrent requests).
        kotlinx.coroutines.coroutineScope {
            for (lang in langs) launch {
                val t = vm.translator.translate(idiom.text, lang)
                val m = vm.translator.translate(idiom.meaning, lang)
                val result = if (t != null && m != null) IdiomState.Ok(t, m) else IdiomState.Failed
                value = value + (lang to result)
            }
        }
    }

    val own = states[code] as? IdiomState.Ok
    LaunchedEffect(own, code) {
        if (code == "en" || own != null) {
            vm.recordIdiom(
                IdiomRecord(
                    today.toString(), code, idiom.text, idiom.meaning,
                    own?.text ?: idiom.text, own?.meaning ?: idiom.meaning,
                ),
            )
        }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
    ) {
        Title("Idiom of the day", "A new expression every day")

        val shape = RoundedCornerShape(30.dp)
        Column(
            Modifier.fillMaxWidth().clip(shape)
                .background(Brush.linearGradient(listOf(Violet, Color(0xFFB04FD6), Pink)))
                .padding(26.dp),
        ) {
            Text(Languages.nameOf(code).uppercase(), fontSize = 12.sp, letterSpacing = 2.sp, color = Color.White.copy(0.8f))
            Spacer(Modifier.height(10.dp))
            when {
                code == "en" -> {
                    Text(idiom.text, fontSize = 34.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, lineHeight = 40.sp)
                    Spacer(Modifier.height(14.dp))
                    Text(idiom.meaning, fontSize = 18.sp, color = Color.White.copy(0.95f), lineHeight = 26.sp)
                }
                own != null -> {
                    Text(own.text, fontSize = 34.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, lineHeight = 40.sp)
                    Spacer(Modifier.height(14.dp))
                    Text(own.meaning, fontSize = 18.sp, color = Color.White.copy(0.95f), lineHeight = 26.sp)
                }
                states[code] == IdiomState.Failed -> {
                    Text("Could not load the translation. Check your internet connection and try again.", color = Color.White)
                    Spacer(Modifier.height(10.dp))
                    Button(onClick = { attempt++ }) { Text("Try again") }
                }
                else -> CircularProgressIndicator(color = Mint)
            }
        }

        Spacer(Modifier.height(20.dp))
        // Main language first, then the other three (German, English, Arabic), skipping the chosen one.
        val others = listOf("de", "en", "ar").filter { it != code }
        fun textFor(lang: String): Pair<String, String>? =
            if (lang == "en") idiom.text to idiom.meaning
            else (states[lang] as? IdiomState.Ok)?.let { it.text to it.meaning }
        val steps = buildList {
            textFor(code)?.let { add(Step(it.first, code)); add(Step(it.second, code)) }
            for (lang in others) textFor(lang)?.let { add(Step(it.first, lang)); add(Step(it.second, lang)) }
        }
        PlayControls(playing, onToggle = { if (playing) speech.stop() else speech.play(steps, loop = false) })
        Spacer(Modifier.height(20.dp))

        GlassCard {
            Text("Translations", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Gold)
            Spacer(Modifier.height(10.dp))
            for (lang in others) {
                val t = textFor(lang)
                if (t != null) TranslationRow(lang.uppercase(), t.first, t.second)
                else Text(
                    if (states[lang] == IdiomState.Failed) "${lang.uppercase()}: could not load" else "${lang.uppercase()}: loading...",
                    color = Color.White.copy(0.6f), modifier = Modifier.padding(vertical = 8.dp),
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "Idioms are not meant literally - the translation may differ from the usual expression in that language.",
                fontSize = 12.sp, color = Color.White.copy(0.55f),
            )
        }
        Spacer(Modifier.height(16.dp))
    }
}

// ---------------------------------------------------------------- pronunciation practice

@Composable
private fun SpeakScreen(vm: LessonViewModel, speech: SpeechEngine, playing: Boolean) {
    val context = LocalContext.current
    val lesson = vm.lesson
    var sentenceMode by rememberSaveable { mutableStateOf(false) }
    var state by remember { mutableStateOf<ListenState>(ListenState.Idle) }
    val listener = remember { SpeechListener(context) { state = it } }
    DisposableEffect(Unit) { onDispose { listener.cancel() } }

    val target = lesson?.let { if (sentenceMode) it.sentence else it.word }
    // A new target (other lesson, word/sentence switch) invalidates the previous result.
    LaunchedEffect(target, lesson?.lang) { listener.cancel(); state = ListenState.Idle }

    fun begin() {
        val l = lesson ?: return
        speech.stop()
        listener.start(l.lang)
    }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) begin() else state = ListenState.Failed("Microphone permission is needed to check your pronunciation.")
    }
    fun onMicTap() {
        if (state is ListenState.Listening) { listener.cancel(); state = ListenState.Idle; return }
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) begin()
        else permission.launch(Manifest.permission.RECORD_AUDIO)
    }

    Column(Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState()).padding(20.dp)) {
        Title("Speak", "Listen, say it yourself, get feedback")
        if (lesson == null || target == null) {
            GlassCard { Text("Today's lesson is not loaded yet. Open the Today tab first.", color = Color.White) }
            return@Column
        }
        Row(Modifier.padding(bottom = 14.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(false to "Word", true to "Sentence").forEach { (isSentence, label) ->
                FilterChip(
                    selected = sentenceMode == isSentence,
                    onClick = { sentenceMode = isSentence },
                    label = { Text(label) },
                    colors = FilterChipDefaults.filterChipColors(
                        labelColor = Color.White.copy(0.8f),
                        selectedContainerColor = Violet,
                        selectedLabelColor = Color.White,
                    ),
                )
            }
        }

        val shape = RoundedCornerShape(30.dp)
        Column(
            Modifier.fillMaxWidth().clip(shape)
                .background(Brush.linearGradient(listOf(Violet, Color(0xFFB04FD6), Pink)))
                .padding(26.dp),
        ) {
            Text(lesson.langName.uppercase(), fontSize = 12.sp, letterSpacing = 2.sp, color = Color.White.copy(0.8f))
            Spacer(Modifier.height(10.dp))
            Text(target, fontSize = if (sentenceMode) 24.sp else 40.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, lineHeight = 46.sp)
            Spacer(Modifier.height(8.dp))
            Text(if (sentenceMode) lesson.enSentence else lesson.enWord, fontSize = 14.sp, color = Color.White.copy(0.8f))
        }

        Spacer(Modifier.height(20.dp))
        Text("1. Listen", fontWeight = FontWeight.Bold, color = Gold)
        Spacer(Modifier.height(8.dp))
        OutlinedButton(
            onClick = {
                if (playing) speech.stop() else {
                    listener.cancel(); state = ListenState.Idle
                    speech.play(listOf(Step(target, lesson.lang)), loop = false)
                }
            },
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
        ) { Text(if (playing) "■  Stop" else "🔊  Listen to the app", fontSize = 16.sp) }

        Spacer(Modifier.height(20.dp))
        Text("2. Now you speak", fontWeight = FontWeight.Bold, color = Gold)
        Spacer(Modifier.height(12.dp))
        val listening = state is ListenState.Listening
        val pulse by rememberInfiniteTransition(label = "mic").animateFloat(
            initialValue = 1f, targetValue = 1.12f,
            animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse), label = "micScale",
        )
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                Modifier.size(84.dp).scale(if (listening) pulse else 1f).clip(CircleShape)
                    .background(Brush.linearGradient(if (listening) listOf(Pink, Color(0xFFFF6B6B)) else listOf(Mint, Color(0xFF3BB3E8))))
                    .clickable(role = Role.Button, onClick = ::onMicTap)
                    .semantics { contentDescription = if (listening) "Stop listening" else "Speak now" },
                contentAlignment = Alignment.Center,
            ) { Text(if (listening) "■" else "🎤", fontSize = 32.sp, color = Color(0xFF14112B), modifier = Modifier.clearAndSetSemantics {}) }
            Spacer(Modifier.height(8.dp))
            Text(
                if (listening) "Listening... say it now" else "Tap the microphone and say it",
                color = Color.White.copy(0.75f), fontSize = 14.sp,
            )
        }

        Spacer(Modifier.height(20.dp))
        when (val st = state) {
            is ListenState.Heard -> ResultCard(Pronunciation.evaluate(target, st.alternatives), target)
            is ListenState.Failed -> GlassCard { Text(st.message, color = Color.White) }
            else -> Unit
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun ResultCard(result: PronunciationResult, expected: String) {
    GlassCard {
        Text(
            if (result.correct) "✅ Correct! Well pronounced" else "❌ Not quite right - try again",
            fontSize = 20.sp, fontWeight = FontWeight.Bold,
            color = if (result.correct) Mint else Pink,
        )
        Spacer(Modifier.height(8.dp))
        Text("Match: ${result.score}%", fontSize = 16.sp, color = Color.White)
        Spacer(Modifier.height(6.dp))
        Text("I heard: ${result.heard}", fontSize = 15.sp, color = Color.White.copy(0.85f))
        if (!result.correct) {
            Text("Expected: $expected", fontSize = 15.sp, color = Color.White.copy(0.85f))
            Spacer(Modifier.height(6.dp))
            Text("Tip: listen again, then say it slowly and clearly.", fontSize = 13.sp, color = Color.White.copy(0.6f))
        }
    }
}

// ---------------------------------------------------------------- more sentences

@Composable
private fun MoreScreen(vm: LessonViewModel, speech: SpeechEngine) {
    val code = vm.languageCode ?: return
    Column(Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 20.dp).padding(top = 20.dp)) {
        Title("More sentences", "Words you have learned - tap a card to hear it in ${Languages.nameOf(code)} and English")
        // Only words already taught: translating the whole catalog would hammer the free translation API.
        val learned = remember(vm.lesson) { vm.learnedWords() }
        val entries = remember(learned, vm.level) { Catalog.pool(vm.level).filter { it.word in learned } }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 16.dp)) {
            items(entries, key = { it.word }) { entry ->
                val (word, sentence) = Catalog.textFor(entry, vm.register)
                SentenceCard(vm, speech, code, word, sentence)
            }
        }
    }
}

private sealed interface Translated {
    data object Loading : Translated
    data object Failed : Translated
    data class Ok(val word: String, val sentence: String) : Translated
}

@Composable
private fun SentenceCard(vm: LessonViewModel, speech: SpeechEngine, code: String, word: String, sentence: String) {
    var attempt by remember { mutableIntStateOf(0) }
    val state by produceState<Translated>(Translated.Loading, code, word, sentence, attempt) {
        value = Translated.Loading
        val w = vm.translator.translate(word, code)
        val s = vm.translator.translate(sentence, code)
        value = if (w != null && s != null) Translated.Ok(w, s) else Translated.Failed
    }
    GlassCard(onClick = {
        when (val st = state) {
            is Translated.Ok -> speech.play(
                buildList {
                    add(Step(st.word, code)); add(Step(st.sentence, code))
                    if (code != "en") add(Step(sentence, "en"))
                },
                loop = false,
            )
            Translated.Failed -> attempt++ // tap to retry
            Translated.Loading -> Unit
        }
    }) {
        when (val st = state) {
            Translated.Loading -> Text("$word  -  loading...", color = Color.White.copy(0.6f))
            Translated.Failed -> Text(
                "$word  -  could not load, tap to retry", color = Color.White.copy(0.6f),
            )
            is Translated.Ok -> {
                Text(st.word, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text(st.sentence, fontSize = 16.sp, color = Color.White.copy(0.9f))
                Spacer(Modifier.height(6.dp))
                Text("$word - $sentence", fontSize = 13.sp, color = Mint.copy(0.9f))
            }
        }
    }
}

// ---------------------------------------------------------------- history

@Composable
private fun HistoryScreen(vm: LessonViewModel, onOpen: (Lesson) -> Unit) {
    Column(Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 20.dp).padding(top = 20.dp)) {
        Title("History", "Words and sentences you have received")
        if (vm.history.isEmpty()) {
            Text("Nothing here yet. Your lessons will appear in this list.", color = Color.White.copy(0.7f))
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 16.dp)) {
                items(vm.history, key = { it.key }) { l ->
                    GlassCard(onClick = { onOpen(l) }) {
                        Text(l.langName.uppercase(), fontSize = 11.sp, letterSpacing = 2.sp, color = Gold)
                        Text(l.word, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text(l.sentence, fontSize = 15.sp, color = Color.White.copy(0.85f))
                        Text("${l.enWord} - ${l.enSentence}", fontSize = 13.sp, color = Mint.copy(0.9f))
                    }
                }
            }
        }
    }
}
