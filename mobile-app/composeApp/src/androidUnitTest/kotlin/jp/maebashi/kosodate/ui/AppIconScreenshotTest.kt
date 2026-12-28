package jp.maebashi.kosodate.ui

import android.content.Context
import android.graphics.drawable.AdaptiveIconDrawable
import androidx.appcompat.content.res.AppCompatResources
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.RoborazziOptions
import com.github.takahirom.roborazzi.captureRoboImage
import jp.maebashi.kosodate.R
import jp.maebashi.kosodate.ui.theme.KosodateTheme
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Android Adaptive Icon（通常・丸型・Android 13+ Monochrome テーマアイコン）の
 * リソース整合性検証および PR レビュー用スクリーンショット撮影テスト。
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(
    sdk = [34],
    qualifiers = "ja-rJP-w412dp-h640dp-420dpi",
)
class AppIconScreenshotTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val screenshotOptions = RoborazziOptions(
        compareOptions = RoborazziOptions.CompareOptions(
            changeThreshold = 0.0f,
        ),
    )

    @Test
    fun adaptiveIconResources_includeBackgroundForegroundAndMonochrome() {
        val context: Context = RuntimeEnvironment.getApplication()
        val launcher = AppCompatResources.getDrawable(context, R.mipmap.ic_launcher)
        val roundLauncher = AppCompatResources.getDrawable(context, R.mipmap.ic_launcher_round)

        assertTrue("ic_launcher should resolve to AdaptiveIconDrawable", launcher is AdaptiveIconDrawable)
        assertTrue("ic_launcher_round should resolve to AdaptiveIconDrawable", roundLauncher is AdaptiveIconDrawable)

        val adaptive = launcher as AdaptiveIconDrawable
        assertNotNull("Adaptive icon background must exist", adaptive.background)
        assertNotNull("Adaptive icon foreground must exist", adaptive.foreground)
        assertNotNull("Adaptive icon monochrome layer must exist for Android 13+ themed icons", adaptive.monochrome)
    }

    @Test
    fun appIcon_variantsPreview() {
        composeTestRule.setContent {
            KosodateTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFFFAF9F6),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp),
                    ) {
                        Text(
                            text = "アプリアイコン確認（Android Adaptive / Monochrome）",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2C3E50),
                        )

                        // Row 1: Standard adaptive shapes (72/108 visible crop)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                        ) {
                            IconPreviewTile(label = "丸型 (Pixel等)") {
                                AdaptiveColorIcon(size = 88.dp, shape = CircleShape)
                            }
                            IconPreviewTile(label = "角丸四角 (iOS相当)") {
                                AdaptiveColorIcon(size = 88.dp, shape = RoundedCornerShape(20.dp))
                            }
                            IconPreviewTile(label = "実寸目安 (48dp)") {
                                Box(
                                    modifier = Modifier.size(88.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    AdaptiveColorIcon(size = 48.dp, shape = CircleShape)
                                }
                            }
                        }

                        // Row 2: Android 13+ Monochrome themed icon variations
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                        ) {
                            IconPreviewTile(label = "テーマ(緑)") {
                                MonochromeThemedIcon(
                                    size = 80.dp,
                                    bgColor = Color(0xFFD8F3E5),
                                    inkColor = Color(0xFF1B5E3F),
                                )
                            }
                            IconPreviewTile(label = "テーマ(青)") {
                                MonochromeThemedIcon(
                                    size = 80.dp,
                                    bgColor = Color(0xFFD6E4FF),
                                    inkColor = Color(0xFF1C4B8F),
                                )
                            }
                            IconPreviewTile(label = "テーマ(暖色)") {
                                MonochromeThemedIcon(
                                    size = 80.dp,
                                    bgColor = Color(0xFFFDE8D3),
                                    inkColor = Color(0xFF8C4308),
                                )
                            }
                        }

                        // Row 3: Dark themed icon + small size check
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                        ) {
                            IconPreviewTile(label = "テーマ(ダーク)") {
                                MonochromeThemedIcon(
                                    size = 80.dp,
                                    bgColor = Color(0xFF24302A),
                                    inkColor = Color(0xFFA7E3C1),
                                )
                            }
                            IconPreviewTile(label = "テーマ実寸 (48dp)") {
                                Box(
                                    modifier = Modifier.size(80.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    MonochromeThemedIcon(
                                        size = 48.dp,
                                        bgColor = Color(0xFFD8F3E5),
                                        inkColor = Color(0xFF1B5E3F),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        composeTestRule.onRoot().captureRoboImage(
            filePath = "build/outputs/roborazzi/app_icon_variants.png",
            roborazziOptions = screenshotOptions,
        )
    }
}

@Composable
private fun IconPreviewTile(
    label: String,
    content: @Composable () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        content()
        Text(
            text = label,
            fontSize = 11.sp,
            color = Color(0xFF606F7B),
        )
    }
}

@Composable
private fun AdaptiveColorIcon(
    size: Dp,
    shape: Shape,
) {
    // Android Adaptive Icon displays the center 72dp of the 108dp canvas (1.5x layer size)
    val layerSize = size * 1.5f
    Box(
        modifier = Modifier
            .size(size)
            .clip(shape),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_launcher_background),
            contentDescription = null,
            modifier = Modifier.requiredSize(layerSize),
        )
        Image(
            painter = painterResource(id = R.drawable.ic_launcher_foreground),
            contentDescription = null,
            modifier = Modifier.requiredSize(layerSize),
        )
    }
}

@Composable
private fun MonochromeThemedIcon(
    size: Dp,
    bgColor: Color,
    inkColor: Color,
) {
    val layerSize = size * 1.5f
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(bgColor),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_launcher_monochrome),
            contentDescription = null,
            colorFilter = ColorFilter.tint(inkColor),
            modifier = Modifier.requiredSize(layerSize),
        )
    }
}
