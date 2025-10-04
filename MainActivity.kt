package com.example.studentgrade8909157

import android.os.Bundle
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import androidx.compose.material3.TextFieldDefaults
import android.widget.EditText
import androidx.compose.ui.graphics.Color
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.studentgrade8909157.ui.theme.AppColors
import com.example.studentgrade8909157.ui.theme.StudentGradeTheme
import com.example.studentgrade8909157.viewmodel.GradeCalculatorViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            StudentGradeTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    StudentGradeApp()
                }
            }
        }
    }
}
@Composable
fun StudentGradeApp(viewModel: GradeCalculatorViewModel = viewModel()) {
    val context = LocalContext.current
    val scroll = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
            .padding(horizontal = 24.dp)
            .verticalScroll(scroll),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Logo(modifier = Modifier.padding(top = 16.dp))

        Text(
            text = stringResource(id = R.string.title),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 12.dp, bottom = 24.dp)
        )

        OutlinedTextField(
                    value = viewModel.name,
                    onValueChange = viewModel::onNameChange,
                    label = { Text(stringResource(id = R.string.hint_name)) },
                    singleLine = true,
                    modifier = Modifier.padding(bottom = 12.dp),
                    colors = TextFieldDefaults.colors(
                        // text
                        focusedTextColor = MaterialTheme.colorScheme.onBackground,
                        unfocusedTextColor = MaterialTheme.colorScheme.onBackground,
                        disabledTextColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),

                        // container (keep the field background transparent so it looks outlined)
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        disabledContainerColor = Color.Transparent,

                        // outline/indicator (the “outline” colors for OutlinedTextField)
                        focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                        unfocusedIndicatorColor = MaterialTheme.colorScheme.outline,
                        disabledIndicatorColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),

                        // cursor
                        cursorColor = MaterialTheme.colorScheme.primary,

                        // label
                        focusedLabelColor = MaterialTheme.colorScheme.primary,
                        unfocusedLabelColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                        disabledLabelColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),

                        // placeholder
                        focusedPlaceholderColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                        unfocusedPlaceholderColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                        disabledPlaceholderColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f)
                    )
                )
        // Number fields using AndroidView (EditText) -> numeric keypad, themed colors
        NumberFieldAndroidView(
            value = viewModel.mark1,
            onChange = viewModel::onMark1Change,
            label = stringResource(id = R.string.hint_mark1)
        )
        NumberFieldAndroidView(
            value = viewModel.mark2,
            onChange = viewModel::onMark2Change,
            label = stringResource(id = R.string.hint_mark2)
        )
        NumberFieldAndroidView(
            value = viewModel.mark3,
            onChange = viewModel::onMark3Change,
            label = stringResource(id = R.string.hint_mark3)
        )

        Spacer(Modifier.height(8.dp))

        Button(
            onClick = {
                val ok = viewModel.calculateGrade()
                if (!ok) {
                    val msg =
                        if (viewModel.name.isBlank() ||
                            viewModel.mark1.isBlank() ||
                            viewModel.mark2.isBlank() ||
                            viewModel.mark3.isBlank()
                        ) {
                            context.getString(R.string.toast_enter_all)
                        } else {
                            context.getString(R.string.toast_invalid_range)
                        }
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            },
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
            modifier = Modifier.padding(vertical = 6.dp)
        ) { Text(text = stringResource(id = R.string.btn_calculate)) }

        Button(
            onClick = { viewModel.reset() },
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
            modifier = Modifier.padding(bottom = 16.dp)
        ) { Text(text = stringResource(id = R.string.btn_reset)) }

        viewModel.result?.let { res ->
            ResultCard(name = res.name, average = res.average, grade = res.grade)
        }
        Spacer(Modifier.height(24.dp))
    }
}
@Composable
private fun NumberFieldAndroidView(
    value: String,
    onChange: (String) -> Unit,
    label: String
) {
    Column(Modifier.padding(bottom = 12.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium)

        // Pull colors from Material theme and convert to Android ints for EditText
        val textColorInt = MaterialTheme.colorScheme.onBackground.toArgb()
        val hintColorInt = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f).toArgb()

        // One TextWatcher instance kept across recompositions
        val watcher = remember {
            object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
                override fun afterTextChanged(s: Editable?) {
                    val raw = s?.toString().orEmpty()
                    // Allow up to 3 digits + optional .xx
                    val ok = Regex("^\\d{0,3}(\\.\\d{0,2})?$")
                    val filtered = if (ok.matches(raw)) raw else raw.takeWhile { it.isDigit() || it == '.' }
                    if (filtered != raw) {
                        s?.replace(0, raw.length, filtered)
                        return
                    }
                    onChange(filtered)
                }
            }
        }
        AndroidView(
            factory = { ctx ->
                EditText(ctx).apply {
                    hint = label
                    setSingleLine(true)
                    // Numeric keypad WITHOUT KeyboardOptions
                    inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
                    // Theme-aware colors
                    setTextColor(textColorInt)
                    setHintTextColor(hintColorInt)
                    setBackgroundColor(android.graphics.Color.TRANSPARENT)
                    setText(value)
                    setSelection(text.length)
                    addTextChangedListener(watcher)
                }
            },
            update = { et ->
                val current = et.text?.toString().orEmpty()
                if (current != value) {
                    et.setText(value)
                    et.setSelection(et.text.length)
                }
            }
        )
        DisposableEffect(Unit) { onDispose { } }
    }
}
@Composable
private fun ResultCard(name: String, average: Double, grade: String) {
    val isLight = MaterialTheme.colorScheme.background.luminance() > 0.5f
    val container =
        if (isLight) AppColors.successContainerLight else MaterialTheme.colorScheme.secondaryContainer
    val onContainer =
        if (isLight) AppColors.successOnContainerLight else MaterialTheme.colorScheme.onSecondaryContainer

    Card(
        colors = CardDefaults.cardColors(containerColor = container),
        modifier = Modifier.padding(top = 8.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(text = stringResource(id = R.string.result_title), style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(6.dp))
            Text(text = stringResource(id = R.string.result_name, name), color = onContainer)
            Text(text = stringResource(id = R.string.result_average, average), color = onContainer)
            Text(text = stringResource(id = R.string.result_grade, grade), color = onContainer)
        }
    }
}
@Composable
private fun Logo(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(id = R.drawable.my_logo),
        contentDescription = null,                          // decorative
        modifier = modifier.size(120.dp)
    )
}
