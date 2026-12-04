package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BrandCharcoal
import com.example.ui.theme.BrandLilac
import com.example.ui.theme.BrandYellow
import com.example.ui.theme.LocalMezoColors

enum class MezoMood {
    HAPPY,
    WOW,
    SAD,
    THINK,
}

private const val MZ_BODY =
    "M2884.168,12304.234c0.109,0.861 -1003.36,0.861 -1003.251,0c-50.396,-3.306 -99.443,-10.954 -146.156,-31.232c-241.452,-104.817 -309.368,-415.694 -134.049,-611.701c105.125,-117.53 232.878,-131.902 381.279,-126.308c2.922,-136.179 -3.939,-239.013 85.692,-353.487c83.052,-106.073 199.358,-155.084 314.86,-152.989c115.501,-2.096 231.808,46.915 314.86,152.989c89.631,114.474 82.77,217.308 85.692,353.487c148.401,-5.594 276.154,8.778 381.279,126.308c175.319,196.007 107.403,506.884 -134.049,611.701c-46.713,20.277 -95.76,27.926 -146.156,31.232Z"
private const val MZ_EYE_1 =
    "M2152.833,11582.248c0.496,44.464 21.695,199 95.031,172.427c59.85,-21.689 66.1,-143.92 65.516,-196.052c-0.473,-42.143 -23.268,-183.125 -89.545,-164.88c-60.471,16.643 -71.563,137.84 -71.001,188.506Z"
private const val MZ_EYE_2 =
    "M2612.253,11582.248c0.561,-50.665 -10.531,-171.862 -71.001,-188.506c-66.278,-18.245 -89.073,122.737 -89.545,164.88c-0.584,52.133 5.666,174.364 65.516,196.052c73.335,26.573 94.535,-127.963 95.031,-172.427Z"
private const val MZ_MOUTH_HAPPY =
    "M2382.543,11845.672l-252.16,-0.365c0.831,54.125 5.952,104.761 34.114,152.442c49.138,83.186 133.721,124.428 218.046,124.459c84.326,-0.031 168.909,-41.273 218.046,-124.459c28.162,-47.681 33.283,-98.317 34.114,-152.442l-252.16,0.365Z"
private const val MZ_MOUTH_SAD = "M2255,12110Q2383,11930 2511,12110"

private const val WM_PATH =
    "M3350.762,16842.392l-14.831,-106.007c52.73,-6.225 91.726,-16.938 116.993,-32.133c25.266,-15.195 40.279,-35.428 45.044,-60.694l-13.734,-4.947l0,-10.981c0,-28.565 -5.033,-51.083 -15.104,-67.561c-10.071,-16.478 -23.892,-24.72 -41.472,-24.72c-9.152,0 -16.934,2.84 -23.341,8.515c-6.412,5.675 -9.616,12.724 -9.616,21.148c0,8.423 3.754,14.922 11.263,19.5c7.504,4.578 18.035,6.863 31.583,6.863c12.082,0 24.533,-1.738 37.349,-5.215c12.815,-3.481 23.619,-8.15 32.406,-14.007l37.904,56.576c-19.045,18.676 -39.46,33.048 -61.245,43.119c-21.789,10.067 -43.67,15.104 -65.641,15.104c-21.971,0 -41.467,-4.487 -58.496,-13.457c-17.029,-8.974 -30.486,-21.698 -40.37,-38.177c-9.889,-16.478 -14.831,-35.701 -14.831,-57.673c0,-29.294 5.402,-55.019 16.205,-77.173c10.799,-22.153 25.999,-39.456 45.586,-51.907c19.591,-12.451 42.573,-18.676 68.936,-18.676c20.874,0 40.006,5.402 57.399,16.205c17.393,10.804 32.497,25.448 45.313,43.943c12.819,18.49 22.795,39.547 29.935,63.165c7.145,23.619 10.713,48.425 10.713,74.429l0,14.28c0,54.191 -18.399,98.594 -55.201,133.198c-36.802,34.604 -94.384,57.031 -172.745,67.284Z M3589.694,16842.392l-14.28,-122.485l29.662,-4.947c33.321,-5.493 57.031,-13.821 71.129,-24.989c14.098,-11.172 21.148,-27.009 21.148,-47.515c0,-10.617 -1.101,-22.795 -3.295,-36.525c-2.198,-13.73 -5.77,-30.395 -10.713,-49.986c-4.942,-19.587 -11.627,-43.115 -20.051,-70.579l102.716,-20.874c3.295,12.819 6.408,25.999 9.338,39.551c2.926,13.548 5.675,26.914 8.237,40.093c1.834,10.257 6.867,18.312 15.104,24.169c8.241,5.861 18.768,8.788 31.587,8.788l7.14,0l10.986,5.493l0,118.094l-10.986,5.493l-8.792,0c-15.746,0 -29.567,-3.295 -41.467,-9.884c-11.9,-6.594 -21.148,-16.296 -27.737,-29.112l28.01,-11.536c-2.562,31.127 -10.804,59.138 -24.716,84.04c-13.916,24.898 -32.502,45.499 -55.752,61.791c-23.255,16.296 -50.441,27.555 -81.569,33.781l-35.701,7.14Zm124.137,-415.249c-17.58,0 -30.945,-5.129 -40.097,-15.382c-9.156,-10.253 -13.734,-22.7 -13.734,-37.349c0,-14.649 4.578,-27.096 13.734,-37.349c9.152,-10.253 22.518,-15.382 40.097,-15.382c17.575,0 30.941,5.129 40.097,15.382c9.152,10.253 13.73,22.7 13.73,37.349c0,14.649 -4.578,27.096 -13.73,37.349c-9.156,10.253 -22.522,15.382 -40.097,15.382Z M3837.417,16706.172l-10.986,-5.493l0,-118.094l10.986,-5.493l168.075,0l10.986,5.493l0,118.094l-10.986,5.493l-168.075,0Z M4005.493,16706.172l-10.986,-5.493l0,-118.094l10.986,-5.493l5.493,0c7.691,0 14.554,-1.37 20.597,-4.119c6.043,-2.744 11.077,-7.504 15.104,-14.28c4.027,-6.776 6.225,-16.205 6.594,-28.288l3.295,-65.914l115.345,0l-3.845,68.663c-0.728,12.447 2.198,22.886 8.792,31.305c6.59,8.423 16.11,12.633 28.561,12.633l3.295,0l10.986,5.493l0,118.094l-10.986,5.493l-4.942,0c-24.902,0 -47.146,-6.59 -66.738,-19.773c-19.591,-13.184 -32.133,-34.786 -37.626,-64.813l17.029,0c-8.055,31.123 -21.512,53.003 -40.37,65.637c-18.859,12.633 -39.642,18.95 -62.346,18.95l-8.237,0Zm146.655,129.63c-15.013,0 -26.545,-4.487 -34.604,-13.457c-8.055,-8.974 -12.082,-19.682 -12.082,-32.133c0,-12.815 4.027,-23.619 12.082,-32.406c8.059,-8.788 19.591,-13.184 34.604,-13.184c15.013,0 26.549,4.396 34.604,13.184c8.055,8.788 12.087,19.591 12.087,32.406c0,12.451 -4.032,23.159 -12.087,32.133c-8.055,8.97 -19.591,13.457 -34.604,13.457Zm-96.673,0c-15.013,0 -26.545,-4.487 -34.6,-13.457c-8.059,-8.974 -12.087,-19.682 -12.087,-32.133c0,-12.815 4.027,-23.619 12.087,-32.406c8.055,-8.788 19.587,-13.184 34.6,-13.184c15.017,0 26.549,4.396 34.604,13.184c8.059,8.788 12.087,19.591 12.087,32.406c0,12.451 -4.027,23.159 -12.087,32.133c-8.055,8.97 -19.587,13.457 -34.604,13.457Z M4208.723,16706.172l-10.986,-5.493l0,-118.094l10.986,-5.493l168.08,0l10.981,5.493l0,118.094l-10.981,5.493l-168.08,0Z M4376.803,16706.172l-10.986,-5.493l0,-118.094l10.986,-5.493l4.392,0c10.986,0 21.148,-3.477 30.486,-10.435c9.338,-6.958 18.217,-17.211 26.64,-30.759l14.28,-23.068c35.151,-56.758 73.969,-85.137 116.446,-85.137c24.533,0 46.227,6.772 65.086,20.32c18.859,13.552 33.781,32.224 44.766,56.029c10.986,23.801 16.478,51.079 16.478,81.838c0,23.805 -4.669,44.766 -14.007,62.892c-9.338,18.126 -22.518,32.224 -39.547,42.295c-17.029,10.071 -36.893,15.104 -59.597,15.104c-24.165,0 -49.34,-6.59 -75.525,-19.773c-26.181,-13.184 -48.976,-31.123 -68.381,-53.827l47.784,-21.421c-6.958,19.405 -15.837,36.252 -26.64,50.532c-10.799,14.28 -22.7,25.266 -35.701,32.957c-12.997,7.686 -26.454,11.532 -40.37,11.532l-6.59,0Zm197.738,-110.953c10.253,0 17.939,-2.835 23.068,-8.51c5.124,-5.679 7.691,-11.627 7.691,-17.853c0,-8.423 -3.204,-16.387 -9.616,-23.892c-6.408,-7.509 -14.372,-11.263 -23.892,-11.263c-6.958,0 -13.548,2.658 -19.773,7.964c-6.225,5.311 -12.269,12.728 -18.126,22.249l-23.619,38.996l-4.396,-38.45c11.354,9.52 22.981,17.029 34.882,22.522c11.9,5.493 23.159,8.237 33.781,8.237Z"

@Composable
fun MezoMascot(
    mood: MezoMood = MezoMood.HAPPY,
    modifier: Modifier = Modifier,
    bodyColor: Color = BrandCharcoal,
    faceColor: Color = BrandLilac,
) {
    val bodyPath = remember { PathParser().parsePathString(MZ_BODY).toPath() }
    val eye1Path = remember { PathParser().parsePathString(MZ_EYE_1).toPath() }
    val eye2Path = remember { PathParser().parsePathString(MZ_EYE_2).toPath() }
    val mouthHappyPath = remember { PathParser().parsePathString(MZ_MOUTH_HAPPY).toPath() }
    val mouthSadPath = remember { PathParser().parsePathString(MZ_MOUTH_SAD).toPath() }

    Canvas(
        modifier = modifier
            .aspectRatio(1760f / 1276f)
            .semantics { contentDescription = "شخصية ميزو" },
    ) {
        val sx = size.width / 1760f
        val sy = size.height / 1276f
        val scale = minOf(sx, sy)
        val dx = (size.width - 1760f * scale) / 2f
        val dy = (size.height - 1276f * scale) / 2f

        withTransform({
            translate(left = dx, top = dy)
            scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero)
            translate(left = -1502f, top = -11028f)
        }) {
            drawPath(path = bodyPath, color = bodyColor)

            val eyeShiftX = if (mood == MezoMood.THINK) 70f else 0f
            withTransform({
                if (eyeShiftX != 0f) translate(left = eyeShiftX, top = 0f)
            }) {
                drawPath(path = eye1Path, color = faceColor)
                drawPath(path = eye2Path, color = faceColor)
            }

            when (mood) {
                MezoMood.HAPPY -> drawPath(path = mouthHappyPath, color = faceColor)
                MezoMood.WOW -> {
                    drawOval(
                        color = faceColor,
                        topLeft = Offset(2383f - 115f, 12000f - 140f),
                        size = Size(230f, 280f),
                    )
                }
                MezoMood.SAD -> {
                    drawPath(
                        path = mouthSadPath,
                        color = faceColor,
                        style = Stroke(width = 85f, cap = StrokeCap.Round),
                    )
                }
                MezoMood.THINK -> {
                    drawLine(
                        color = faceColor,
                        start = Offset(2260f, 12000f),
                        end = Offset(2510f, 12000f),
                        strokeWidth = 85f,
                        cap = StrokeCap.Round,
                    )
                }
            }
        }
    }
}

@Composable
fun MezoWordmark(
    modifier: Modifier = Modifier,
    height: Dp = 30.dp,
    color: Color = LocalMezoColors.current.ink,
) {
    val wmPath = remember { PathParser().parsePathString(WM_PATH).toPath() }
    val width = height * (1392f / 522f)

    Canvas(
        modifier = modifier
            .height(height)
            .width(width)
            .semantics { contentDescription = "ميزو" },
    ) {
        val sx = size.width / 1392f
        val sy = size.height / 522f
        val scale = minOf(sx, sy)
        val dx = (size.width - 1392f * scale) / 2f
        val dy = (size.height - 522f * scale) / 2f

        withTransform({
            translate(left = dx, top = dy)
            scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero)
            translate(left = -3304f, top = -16321f)
        }) {
            drawPath(path = wmPath, color = color)
        }
    }
}

@Composable
fun MezoTile(
    mood: MezoMood = MezoMood.HAPPY,
    size: Dp = 64.dp,
    modifier: Modifier = Modifier,
    tileColor: Color = BrandYellow,
) {
    Surface(
        shape = RoundedCornerShape(size * 0.34f),
        color = tileColor,
        modifier = modifier.size(size),
    ) {
        Box(contentAlignment = Alignment.Center) {
            MezoMascot(
                mood = mood,
                bodyColor = BrandCharcoal,
                faceColor = tileColor,
                modifier = Modifier.width(size * 0.68f),
            )
        }
    }
}

@Composable
fun MezoSpeechBubble(
    mood: MezoMood,
    text: String,
    modifier: Modifier = Modifier,
) {
    val palette = LocalMezoColors.current
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        MezoTile(mood = mood, size = 64.dp)
        Surface(
            shape = RoundedCornerShape(
                topStart = 28.dp,
                topEnd = 28.dp,
                bottomStart = 8.dp,
                bottomEnd = 28.dp,
            ),
            color = palette.card,
            shadowElevation = if (palette.isDark) 0.dp else 4.dp,
            modifier = Modifier.weight(1f),
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.ink,
                fontWeight = FontWeight.SemiBold,
                lineHeight = 22.sp,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            )
        }
    }
}

@Composable
fun MezoTopHeader(
    startIcon: ImageVector,
    startContentDescription: String,
    onStartClick: () -> Unit,
    endIcon: ImageVector,
    endContentDescription: String,
    onEndClick: () -> Unit,
    modifier: Modifier = Modifier,
    startTestTag: String? = null,
    endTestTag: String? = null,
) {
    val palette = LocalMezoColors.current
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MezoCircleIconButton(
            icon = startIcon,
            contentDescription = startContentDescription,
            onClick = onStartClick,
            testTag = startTestTag,
        )

        MezoWordmark(height = 28.dp, color = palette.ink)

        MezoCircleIconButton(
            icon = endIcon,
            contentDescription = endContentDescription,
            onClick = onEndClick,
            testTag = endTestTag,
        )
    }
}

@Composable
fun MezoCircleIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    testTag: String? = null,
) {
    val palette = LocalMezoColors.current
    Surface(
        shape = CircleShape,
        color = palette.card.copy(alpha = if (enabled) 1f else 0.45f),
        shadowElevation = if (palette.isDark || !enabled) 0.dp else 4.dp,
        modifier = modifier
            .size(44.dp)
            .let { m -> if (testTag != null) m.testTag(testTag) else m },
    ) {
        IconButton(
            onClick = onClick,
            enabled = enabled,
            modifier = Modifier.size(44.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = palette.ink.copy(alpha = if (enabled) 1f else 0.4f),
                modifier = Modifier.size(22.dp),
            )
        }
    }
}
