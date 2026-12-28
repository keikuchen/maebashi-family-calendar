package com.tamurakei.maebashifamilycalendar.ui

import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.drawable.AdaptiveIconDrawable
import androidx.appcompat.content.res.AppCompatResources
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.RoborazziOptions
import com.github.takahirom.roborazzi.captureRoboImage
import com.tamurakei.maebashifamilycalendar.R
import com.tamurakei.maebashifamilycalendar.ui.theme.KosodateTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Android Adaptive Icon（通常・丸型・Android 13+ Monochrome テーマアイコン）および
 * iOS AppIcon 実 PNG（通常・ダーク擬似・色合い擬似・クリア擬似）の
 * リソース整合性検証および PR レビュー用スクリーンショット撮影テスト。
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(
    sdk = [34],
    qualifiers = "ja-rJP-w412dp-h660dp-420dpi",
)
class AppIconScreenshotTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val screenshotOptions = RoborazziOptions(
        compareOptions = RoborazziOptions.CompareOptions(
            changeThreshold = 0.0f,
        ),
    )

    private fun resolveIosAppIconDir(): File {
        val candidates = listOf(
            File("../iosApp/iosApp/Assets.xcassets/AppIcon.appiconset"),
            File("iosApp/iosApp/Assets.xcassets/AppIcon.appiconset"),
            File("mobile-app/iosApp/iosApp/Assets.xcassets/AppIcon.appiconset"),
        )
        return candidates.firstOrNull { it.isDirectory }
            ?: error("iOS AppIcon.appiconset directory not found from user.dir=${System.getProperty("user.dir")}")
    }

    private fun loadIosIconBitmap(fileName: String): ImageBitmap {
        val file = File(resolveIosAppIconDir(), fileName)
        assertTrue("Missing iOS icon asset: ${file.path}", file.isFile)
        val bitmap = BitmapFactory.decodeFile(file.absolutePath)
            ?: error("Failed to decode iOS icon PNG: ${file.path}")
        return bitmap.asImageBitmap()
    }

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
    fun iosAppIconAssets_matchRequiredDimensionsAndAlphaPolicy() {
        val dir = resolveIosAppIconDir()
        listOf("AppIcon.png", "AppIcon-Dark.png", "AppIcon-Tinted.png").forEach { name ->
            val file = File(dir, name)
            assertTrue("Missing iOS icon asset: ${file.path}", file.isFile)
            val bitmap = BitmapFactory.decodeFile(file.absolutePath)
            assertNotNull("Failed to decode $name", bitmap)
            assertEquals("$name width must be 1024px", 1024, bitmap!!.width)
            assertEquals("$name height must be 1024px", 1024, bitmap.height)
            if (name == "AppIcon.png") {
                assertFalse("Default AppIcon.png must be opaque (no alpha) for App Store", bitmap.hasAlpha())
            }
        }
    }

    @Test
    fun appIcon_variantsPreview() {
        val iosLight = loadIosIconBitmap("AppIcon.png")
        val iosDark = loadIosIconBitmap("AppIcon-Dark.png")
        val iosTinted = loadIosIconBitmap("AppIcon-Tinted.png")

        composeTestRule.setContent {
            KosodateTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFFFAF9F6),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Text(
                            text = "Android アプリアイコン（実XMLリソース）",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2C3E50),
                        )

                        // Row 1: Standard adaptive shapes (72/108 visible crop)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                        ) {
                            IconPreviewTile(label = "丸型 (Pixel等)") {
                                AdaptiveColorIcon(size = 80.dp, shape = CircleShape)
                            }
                            IconPreviewTile(label = "角丸四角") {
                                AdaptiveColorIcon(size = 80.dp, shape = RoundedCornerShape(18.dp))
                            }
                            IconPreviewTile(label = "実寸 (48dp)") {
                                Box(
                                    modifier = Modifier.size(80.dp),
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
                                    size = 68.dp,
                                    bgColor = Color(0xFFD8F3E5),
                                    inkColor = Color(0xFF1B5E3F),
                                )
                            }
                            IconPreviewTile(label = "テーマ(青)") {
                                MonochromeThemedIcon(
                                    size = 68.dp,
                                    bgColor = Color(0xFFD6E4FF),
                                    inkColor = Color(0xFF1C4B8F),
                                )
                            }
                            IconPreviewTile(label = "テーマ(暖色)") {
                                MonochromeThemedIcon(
                                    size = 68.dp,
                                    bgColor = Color(0xFFFDE8D3),
                                    inkColor = Color(0xFF8C4308),
                                )
                            }
                            IconPreviewTile(label = "テーマ(ダーク)") {
                                MonochromeThemedIcon(
                                    size = 68.dp,
                                    bgColor = Color(0xFF24302A),
                                    inkColor = Color(0xFFA7E3C1),
                                )
                            }
                        }

                        HorizontalDivider(color = Color(0xFFE2E8E4))

                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "iOS アプリアイコン（実PNG＋擬似背景プレビュー）",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF2C3E50),
                            )
                            Text(
                                text = "※ダーク・色合い・クリアの背景/質感は実機OS描画の擬似プレビューです",
                                fontSize = 10.sp,
                                color = Color(0xFF606F7B),
                            )
                        }

                        // Row 3: iOS actual PNGs with Light / Dark (pseudo) / Tinted (pseudo) / Clear (pseudo)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                        ) {
                            IconPreviewTile(label = "通常 (実PNG)") {
                                Box(Modifier.size(80.dp), contentAlignment = Alignment.Center) {
                                    IosLightIconPreview(bitmap = iosLight, size = 72.dp)
                                }
                            }
                            IconPreviewTile(label = "ダーク (擬似)") {
                                Box(Modifier.size(80.dp), contentAlignment = Alignment.Center) {
                                    IosDarkPseudoPreview(bitmap = iosDark, size = 72.dp)
                                }
                            }
                            IconPreviewTile(label = "色合い (擬似)") {
                                Box(Modifier.size(80.dp), contentAlignment = Alignment.Center) {
                                    IosTintedPseudoPreview(
                                        bitmap = iosTinted,
                                        size = 72.dp,
                                        tintColor = Color(0xFF8AE2B5),
                                    )
                                }
                            }
                            IconPreviewTile(label = "クリア (擬似)") {
                                IosClearPseudoPreview(bitmap = iosTinted, size = 72.dp)
                            }
                        }

                        // Row 4: iOS home-screen actual size check (48dp)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                        ) {
                            IconPreviewTile(label = "通常 48dp") {
                                Box(Modifier.size(56.dp), contentAlignment = Alignment.Center) {
                                    IosLightIconPreview(bitmap = iosLight, size = 48.dp)
                                }
                            }
                            IconPreviewTile(label = "ダーク 48dp") {
                                Box(Modifier.size(56.dp), contentAlignment = Alignment.Center) {
                                    IosDarkPseudoPreview(bitmap = iosDark, size = 48.dp)
                                }
                            }
                            IconPreviewTile(label = "色合い 48dp") {
                                Box(Modifier.size(56.dp), contentAlignment = Alignment.Center) {
                                    IosTintedPseudoPreview(
                                        bitmap = iosTinted,
                                        size = 48.dp,
                                        tintColor = Color(0xFF8AE2B5),
                                    )
                                }
                            }
                            IconPreviewTile(label = "クリア 48dp") {
                                IosClearPseudoPreview(bitmap = iosTinted, size = 48.dp)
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
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        content()
        Text(
            text = label,
            fontSize = 10.sp,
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

@Composable
private fun IosLightIconPreview(
    bitmap: ImageBitmap,
    size: Dp,
) {
    val shape = remember(size) { RoundedCornerShape(size * 0.225f) }
    Image(
        bitmap = bitmap,
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier
            .size(size)
            .clip(shape),
    )
}

@Composable
private fun IosDarkPseudoPreview(
    bitmap: ImageBitmap,
    size: Dp,
) {
    val shape = remember(size) { RoundedCornerShape(size * 0.225f) }
    Box(
        modifier = Modifier
            .size(size)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF323236), Color(0xFF17171A)),
                ),
            )
            .border(1.dp, Color.White.copy(alpha = 0.12f), shape),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            bitmap = bitmap,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Composable
private fun IosTintedPseudoPreview(
    bitmap: ImageBitmap,
    size: Dp,
    tintColor: Color,
) {
    val shape = remember(size) { RoundedCornerShape(size * 0.225f) }
    Box(
        modifier = Modifier
            .size(size)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF28352E), Color(0xFF151C18)),
                ),
            )
            .border(1.dp, tintColor.copy(alpha = 0.22f), shape),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            bitmap = bitmap,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            colorFilter = ColorFilter.tint(tintColor),
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Composable
private fun IosClearPseudoPreview(
    bitmap: ImageBitmap,
    size: Dp,
) {
    val shape = remember(size) { RoundedCornerShape(size * 0.225f) }
    // Simulate a translucent glass icon over a colorful wallpaper backdrop
    Box(
        modifier = Modifier
            .size(size + 8.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF3E8E6E), Color(0xFF4B7BB6), Color(0xFFD98B48)),
                ),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(shape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.34f),
                            Color.White.copy(alpha = 0.14f),
                        ),
                    ),
                )
                .border(1.dp, Color.White.copy(alpha = 0.55f), shape),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                bitmap = bitmap,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                colorFilter = ColorFilter.tint(Color.White.copy(alpha = 0.92f)),
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
