package io.github.vovodroid.pinshuffle
//////////////////////////////////////
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.provider.Settings

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.Popup

class MainActivity : ComponentActivity() {
    var textSize by   mutableIntStateOf(26)

    var circleColor by  mutableStateOf(Color.DarkGray)
    var textColor by  mutableStateOf(Color.LightGray)

    var showCirclePicker by  mutableStateOf(false)
    var showTextPicker by  mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            Scaffold(
                topBar = {
                    Surface(color = MaterialTheme.colorScheme.primaryContainer) {
                        Text(
                            text = "Pin Shuffle",
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .padding(16.dp)
                        )
                    }
                }
            ) { innerPadding ->
                Box(Modifier.padding(innerPadding)) {
                }
            }


            val buttonModifier = Modifier.size(150.dp, 40.dp)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
            ) {
                Text("Settings")

                Row(verticalAlignment = Alignment.CenterVertically)
                {
                    Button(
                        modifier = buttonModifier,
                        onClick = {
                            val componentName = ComponentName(
                                this@MainActivity,
                                PinAccessibilityService::class.java
                            ).flattenToString()

                            val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
                                // Неофициальные ключи для перехода к конкретному сервису
                                putExtra(":settings:fragment_args_key", componentName)
                                putExtra(":settings:show_fragment_args", Bundle().apply {
                                    putString(":settings:fragment_args_key", componentName)
                                })
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }

                            try {
                                startActivity(intent)
                            } catch (_: Exception) {
                                // Fallback: открываем общий экран спецвозможностей, если прошивка отклонила интент
                                val fallbackIntent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                                startActivity(fallbackIntent)
                            }
                        }) {
                        Text(if (running)  "Turn off" else "Turn on")

                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    if (!cfgRanOnce)
                    HelpHint("""Choose "Pin Shuffle" in application list, and turn it on.
If it's grayed out, click anyway and confirm the message. Then return to the application and use "Allow restricted settings" button to enabling this switch and turn it on again.""")
                    else
                    HelpHint("Choose \"Pin Shuffle\" in application list, and turn it ${if (running) "off" else "on"}.")

                }

                if (!cfgRanOnce) {
                    Row(verticalAlignment = Alignment.CenterVertically)
                    {
                        Button(
                            {
                                startActivity(Intent(Settings.ACTION_MANAGE_ALL_APPLICATIONS_SETTINGS ))
                            }
                        ) {
                            Text("Allow restricted settings")
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        HelpHint("Choose \"Pin Shuffle\" in the application list, click on \u22EE in the top right corner and allow.")
                    }
                }


                Row(modifier = Modifier.clickable {
                        cfgVibrator = !cfgVibrator
                    },
                    verticalAlignment = Alignment.CenterVertically) {
                    Text("Alternative haptic feedback")

                    Checkbox(
                        checked = cfgVibrator,
                        onCheckedChange = {
                            cfgVibrator = it
                        }
                    )

                    HelpHint("Try this if pin keys haptic feedback doesn't work properly")
                }
                CircleSettings()

                TextWithLink()
            }
        }
    }

    @Composable
    fun TextWithLink(
        modifier: Modifier = Modifier
    ) {
        val annotatedText = buildAnnotatedString {
            append("Project home page ")

            withLink(
                LinkAnnotation.Url(
                    url = "https://github.com/vovodroid/PinShuffle",
                    styles = TextLinkStyles(
                        style = SpanStyle(
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium,
                            textDecoration = TextDecoration.Underline
                        )
                    )
                )
            ) {
                append("https://github.com/vovodroid/PinShuffle")
            }

            append(".")
        }

        Text(
            text = annotatedText,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = modifier
        )
    }
    @Composable
    fun CircleSettings() {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
            ) {
                //Spacer(modifier = Modifier.height(8.dp))


                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp) // аккуратный отступ между кнопками
                ) {
                    Button(
                        onClick = { showCirclePicker = true },
                        modifier = Modifier
                            .weight(1f) // делит доступную ширину ровно пополам
                            .height(45.dp)
                    ) {
                        Text("Button color")
                    }

                    Button(
                        onClick = { showTextPicker = true },
                        modifier = Modifier
                            .weight(1f) // делит доступную ширину ровно пополам
                            .height(45.dp)
                    ) {
                        Text("Digit color")
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp) // аккуратный отступ между кнопками
                ) {

                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .background(circleColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "0",
                            fontSize = textSize.sp,
                            color = textColor
                        )
                    }
                    Column {
                        Text("Text size: $textSize")
                        Slider(
                            value = textSize.toFloat(),
                            onValueChange = { textSize = it.toInt(); cfgTextSizeDp = textSize },
                            valueRange = 10f..30f,
                            steps = 9,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(16.dp))
        }

        // Выбор цвета круга
        if (showCirclePicker) {
            ColorPickerDialog(
                title = "Цвет круга",
                initialColor = circleColor,
                onDismiss = { showCirclePicker = false },
                onColorSelected = {
                    circleColor = it
                    cfgBtnColor = circleColor.toArgb()
                    showCirclePicker = false
                }
            )
        }

        // Выбор цвета текста
        if (showTextPicker) {
            ColorPickerDialog(
                title = "Цвет текста",
                initialColor = textColor,
                onDismiss = { showTextPicker = false },
                onColorSelected = {
                    textColor = it
                    cfgTxtColor = textColor.toArgb()
                    showTextPicker = false
                }
            )
        }
    }


    override fun onResume() {
        super.onResume()
        loadCfg(this)
        textSize = cfgTextSizeDp
        circleColor = Color(cfgBtnColor)
        textColor = Color(cfgTxtColor)
    }

    override fun onPause() {
        super.onPause()
        saveCfg(this)
    }
}



// Касание и перетаскивание: возвращает позицию в долях 0..1
@Composable
private fun Modifier.pickPoint(onPick: (Float, Float) -> Unit): Modifier {
    val current by rememberUpdatedState(onPick)
    return pointerInput(Unit) {
        awaitEachGesture {
            fun send(p: Offset) = current(
                (p.x / size.width).coerceIn(0f, 1f),
                (p.y / size.height).coerceIn(0f, 1f)
            )
            val down = awaitFirstDown()
            down.consume()
            send(down.position)
            drag(down.id) {
                it.consume()
                send(it.position)
            }
        }
    }
}

private fun DrawScope.thumb(center: Offset) {
    drawCircle(Color.Black, 11.dp.toPx(), center, style = Stroke(1.dp.toPx()))
    drawCircle(Color.White, 9.dp.toPx(), center, style = Stroke(3.dp.toPx()))
}

// Цвет в виде RRGGBB
private fun Color.toHex(): String = "%06X".format(toArgb() and 0xFFFFFF)

@Composable
fun ColorPickerDialog(
    title: String,
    initialColor: Color,
    onDismiss: () -> Unit,
    onColorSelected: (Color) -> Unit
) {
    val start = remember {
        FloatArray(3).also { android.graphics.Color.colorToHSV(initialColor.toArgb(), it) }
    }

    var hue by remember { mutableFloatStateOf(start[0]) }
    var sat by remember { mutableFloatStateOf(start[1]) }
    var value by remember { mutableFloatStateOf(start[2]) }
    val color = Color.hsv(hue, sat, value)

    // Текст поля хранится отдельно, чтобы можно было вводить по одному символу
    var hex by remember { mutableStateOf(initialColor.toHex()) }
    val focusManager = LocalFocusManager.current

    // Выбор мышью/пальцем: убрать клавиатуру и обновить текст
    fun syncHex() {
        focusManager.clearFocus()
        hex = Color.hsv(hue, sat, value).toHex()
    }

    // Ввод с клавиатуры: применяем цвет, когда набраны все 6 цифр
    fun onHexChange(input: String) {
        hex = input.uppercase().filter { it in "0123456789ABCDEF" }.take(6)
        if (hex.length != 6) return

        val hsv = FloatArray(3)
        android.graphics.Color.colorToHSV(0xFF000000.toInt() or hex.toInt(16), hsv)
        // У серых цветов нет оттенка, а у чёрного и насыщенности: сохраняем прежние
        if (hsv[1] > 0f) hue = hsv[0]
        if (hsv[2] > 0f) sat = hsv[1]
        value = hsv[2]
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(
                // Прокрутка нужна, когда клавиатура занимает часть экрана
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Квадрат насыщенность / яркость
                Canvas(
                    Modifier.fillMaxWidth().aspectRatio(1f)
                        .pickPoint { x, y -> sat = x; value = 1f - y; syncHex() }
                ) {
                    drawRect(Brush.horizontalGradient(listOf(Color.White, Color.hsv(hue, 1f, 1f))))
                    drawRect(Brush.verticalGradient(listOf(Color.Transparent, Color.Black)))
                    thumb(Offset(sat * size.width, (1f - value) * size.height))
                }
                // Полоса оттенков
                Canvas(
                    Modifier.fillMaxWidth().height(28.dp)
                        .pickPoint { x, _ -> hue = x * 360f; syncHex() }
                ) {
                    drawRect(Brush.horizontalGradient(List(7) { Color.hsv(it * 60f, 1f, 1f) }))
                    thumb(Offset(hue / 360f * size.width, size.height / 2))
                }
                // Образец цвета и HEX-поле
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(Modifier.size(56.dp).background(color))
                    OutlinedTextField(
                        value = hex,
                        onValueChange = ::onHexChange,
                        modifier = Modifier.weight(1f),
                        label = { Text("RGB") },
                        prefix = { Text("#") },
                        singleLine = true,
                        isError = hex.length != 6,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Characters,
                            autoCorrectEnabled = false,
                            keyboardType = KeyboardType.Ascii,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() })
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onColorSelected(color) },
                enabled = hex.length == 6
            ) { Text("OK") }
        },
        dismissButton = { TextButton(onDismiss) { Text("Отмена") } }
    )
}

@Composable
fun HelpHint(hint: String) {
    var showHint by remember { mutableStateOf(false) }

    Box {
        Text(
            text = "?",
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .background(
                    MaterialTheme.colorScheme.surfaceVariant,
                    CircleShape
                )
                .clickable { showHint = !showHint }
                .padding(horizontal = 8.dp, vertical = 2.dp)
        )

        if (showHint) {
            Popup(
                alignment = Alignment.TopStart,
                onDismissRequest = { showHint = false }
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.inverseSurface,
                    shadowElevation = 6.dp
                ) {
                    Text(
                        text = hint,
                        color = MaterialTheme.colorScheme.inverseOnSurface,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }
    }
}

