package xyz.labmem.compose.nativeui.components

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.ContextWrapper
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import java.lang.ref.WeakReference

private var nativeAndroidColorPickerBridge: NativeAndroidColorPickerBridgeState? = null

/** Android native color chooser bridge handle. */
class NativeAndroidColorPickerHandle internal constructor(
    private val state: NativeAndroidColorPickerBridgeState,
) {
    fun uninstall() {
        if (nativeAndroidColorPickerBridge === state) {
            nativeAndroidColorPickerBridge = null
        }
    }
}

/**
 * Installs the Android native color chooser used by [NativeColorPicker] when `showPreview = true`.
 *
 * Pass an Activity context so the bridge can show a platform AlertDialog. Installing again after
 * Activity recreation replaces the stale reference.
 */
fun NativeAndroidColorPickerBridge(context: Context): NativeAndroidColorPickerHandle {
    val state = NativeAndroidColorPickerBridgeState(
        activity = context.nativeColorPickerActivity()?.let(::WeakReference),
    )
    nativeAndroidColorPickerBridge = state
    return NativeAndroidColorPickerHandle(state)
}

internal actual fun nativeColorPickerParseNamedColor(name: String): NativeColorPickerPlatformColor? {
    return nativeColorPickerParseNamedColorFallback(name)
}

internal actual fun nativeColorPickerShowNativeChooser(
    title: String,
    red: Int,
    green: Int,
    blue: Int,
): NativeColorPickerPlatformColor? = null

internal actual fun nativeColorPickerShowNativeChooserAsync(
    title: String,
    red: Int,
    green: Int,
    blue: Int,
    onSelected: (NativeColorPickerPlatformColor?) -> Unit,
) {
    nativeAndroidColorPickerBridge?.showChooser(
        title = title,
        red = red,
        green = green,
        blue = blue,
        onSelected = onSelected,
    ) ?: onSelected(null)
}

internal class NativeAndroidColorPickerBridgeState(
    private val activity: WeakReference<Activity>?,
) {
    fun showChooser(
        title: String,
        red: Int,
        green: Int,
        blue: Int,
        onSelected: (NativeColorPickerPlatformColor?) -> Unit,
    ) {
        val host = activity?.get()
        if (host == null || host.isFinishing || host.isDestroyed) {
            onSelected(null)
            return
        }
        host.runOnUiThread {
            nativeAndroidShowColorChooser(
                activity = host,
                title = title,
                initialRed = red,
                initialGreen = green,
                initialBlue = blue,
                onSelected = onSelected,
            )
        }
    }
}

private fun nativeAndroidShowColorChooser(
    activity: Activity,
    title: String,
    initialRed: Int,
    initialGreen: Int,
    initialBlue: Int,
    onSelected: (NativeColorPickerPlatformColor?) -> Unit,
) {
    var red = initialRed.coerceIn(0, 255)
    var green = initialGreen.coerceIn(0, 255)
    var blue = initialBlue.coerceIn(0, 255)
    var completed = false

    fun complete(value: NativeColorPickerPlatformColor?) {
        if (completed) return
        completed = true
        onSelected(value)
    }

    runCatching {
        val content = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(activity.dp(24), activity.dp(8), activity.dp(24), activity.dp(8))
        }
        val previewDrawable = GradientDrawable().apply {
            cornerRadius = activity.dp(6).toFloat()
        }
        val preview = View(activity).apply {
            background = previewDrawable
        }
        content.addView(
            preview,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                activity.dp(48),
            ).apply {
                bottomMargin = activity.dp(8)
            },
        )

        val redLabel = TextView(activity)
        val greenLabel = TextView(activity)
        val blueLabel = TextView(activity)

        fun updatePreview() {
            previewDrawable.setColor(Color.rgb(red, green, blue))
            redLabel.text = "R  $red"
            greenLabel.text = "G  $green"
            blueLabel.text = "B  $blue"
        }

        content.addView(
            activity.nativeColorChannelRow(redLabel, red) {
                red = it
                updatePreview()
            },
        )
        content.addView(
            activity.nativeColorChannelRow(greenLabel, green) {
                green = it
                updatePreview()
            },
        )
        content.addView(
            activity.nativeColorChannelRow(blueLabel, blue) {
                blue = it
                updatePreview()
            },
        )
        updatePreview()

        val dialog = AlertDialog.Builder(activity)
            .setTitle(title)
            .setView(content)
            .setPositiveButton(android.R.string.ok) { _, _ ->
                complete(NativeColorPickerPlatformColor(red, green, blue, 1f))
            }
            .setNegativeButton(android.R.string.cancel) { _, _ -> complete(null) }
            .create()
        dialog.setOnCancelListener { complete(null) }
        dialog.setOnDismissListener { complete(null) }
        dialog.show()
    }.onFailure {
        complete(null)
    }
}

private fun Activity.nativeColorChannelRow(
    label: TextView,
    initialValue: Int,
    onValueChange: (Int) -> Unit,
): LinearLayout {
    return LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        addView(
            label,
            LinearLayout.LayoutParams(dp(64), ViewGroup.LayoutParams.WRAP_CONTENT),
        )
        addView(
            SeekBar(this@nativeColorChannelRow).apply {
                max = 255
                progress = initialValue.coerceIn(0, 255)
                setOnSeekBarChangeListener(
                    object : SeekBar.OnSeekBarChangeListener {
                        override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                            onValueChange(progress)
                        }

                        override fun onStartTrackingTouch(seekBar: SeekBar?) = Unit

                        override fun onStopTrackingTouch(seekBar: SeekBar?) = Unit
                    },
                )
            },
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f),
        )
    }
}

private tailrec fun Context.nativeColorPickerActivity(): Activity? {
    return when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.takeUnless { it === this }?.nativeColorPickerActivity()
        else -> null
    }
}

private fun Context.dp(value: Int): Int {
    return (value * resources.displayMetrics.density).toInt()
}
