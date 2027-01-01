package com.tamurakei.maebashifamilycalendar.ui

import android.content.Context
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.core.content.ContextCompat
import com.github.takahirom.roborazzi.RoborazziOptions
import com.github.takahirom.roborazzi.captureRoboImage
import com.tamurakei.maebashifamilycalendar.R
import com.tamurakei.maebashifamilycalendar.ui.theme.KosodateTheme
import org.junit.Assert.assertEquals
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
 * Android（SplashScreen API）および iOS（UILaunchScreen）のライト／ダーク
 * ハイブリッドスプラッシュ画面リソース検証・PR レビュー用スクリーンショットテスト。
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(
    sdk = [34],
    qualifiers = "ja-rJP-w412dp-h740dp-420dpi",
)
class SplashScreenScreenshotTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val screenshotOptions = RoborazziOptions(
        compareOptions = RoborazziOptions.CompareOptions(
            changeThreshold = 0.0f,
        ),
    )

    private fun resolveIosAssetsDir(): File {
        val candidates = listOf(
            File("../iosApp/iosApp/Assets.xcassets"),
            File("iosApp/iosApp/Assets.xcassets"),
            File("mobile-app/iosApp/iosApp/Assets.xcassets"),
        )
        return candidates.firstOrNull { it.isDirectory }
            ?: error("iOS Assets.xcassets not found from user.dir=${System.getProperty("user.dir")}")
    }

    private fun resolveIosInfoPlist(): File {
        val candidates = listOf(
            File("../iosApp/iosApp/Info.plist"),
            File("iosApp/iosApp/Info.plist"),
            File("mobile-app/iosApp/iosApp/Info.plist"),
        )
        return candidates.firstOrNull { it.isFile }
            ?: error("iOS Info.plist not found from user.dir=${System.getProperty("user.dir")}")
    }

    private fun createNightContext(base: Context, isNight: Boolean): Context {
        val config = Configuration(base.resources.configuration).apply {
            uiMode = (uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or
                if (isNight) Configuration.UI_MODE_NIGHT_YES else Configuration.UI_MODE_NIGHT_NO
        }
        return base.createConfigurationContext(config)
    }

    private fun renderDrawableToImageBitmap(context: Context, drawableRes: Int, sizePx: Int = 576): ImageBitmap {
        val drawable = AppCompatResources.getDrawable(context, drawableRes)
            ?: error("Drawable not found: $drawableRes")
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, sizePx, sizePx)
        drawable.draw(canvas)
        return bitmap.asImageBitmap()
    }

    private fun loadIosLaunchIcon(fileName: String): ImageBitmap {
        val file = File(resolveIosAssetsDir(), "LaunchIcon.imageset/$fileName")
        assertTrue("Missing iOS launch icon: ${file.path}", file.isFile)
        val bitmap = BitmapFactory.decodeFile(file.absolutePath)
            ?: error("Failed to decode iOS launch icon: ${file.path}")
        return bitmap.asImageBitmap()
    }

    @Test
    fun androidAndIosSplashResources_matchLightAndDarkSpec() {
        val appContext: Context = RuntimeEnvironment.getApplication()
        val lightCtx = createNightContext(appContext, isNight = false)
        val darkCtx = createNightContext(appContext, isNight = true)

        assertEquals(0xFFFAF9F6.toInt(), ContextCompat.getColor(lightCtx, R.color.splash_background))
        assertEquals(0xFF121614.toInt(), ContextCompat.getColor(darkCtx, R.color.splash_background))
        assertNotNull(AppCompatResources.getDrawable(lightCtx, R.drawable.ic_splash_icon))
        assertNotNull(AppCompatResources.getDrawable(darkCtx, R.drawable.ic_splash_icon))

        val plist = resolveIosInfoPlist().readText()
        assertTrue("UILaunchScreen must reference LaunchBackground", plist.contains("<string>LaunchBackground</string>"))
        assertTrue("UILaunchScreen must reference LaunchIcon", plist.contains("<string>LaunchIcon</string>"))

        val assetsDir = resolveIosAssetsDir()
        assertTrue(File(assetsDir, "LaunchBackground.colorset/Contents.json").isFile)
        assertTrue(File(assetsDir, "LaunchIcon.imageset/LaunchIcon@3x.png").isFile)
        assertTrue(File(assetsDir, "LaunchIcon.imageset/LaunchIcon-Dark@3x.png").isFile)
    }

    @Test
    fun splashScreen_lightAndDarkPreview() {
        val appContext: Context = RuntimeEnvironment.getApplication()
        val lightCtx = createNightContext(appContext, isNight = false)
        val darkCtx = createNightContext(appContext, isNight = true)

        val androidLightBg = Color(ContextCompat.getColor(lightCtx, R.color.splash_background))
        val androidDarkBg = Color(ContextCompat.getColor(darkCtx, R.color.splash_background))
        val androidLightIcon = renderDrawableToImageBitmap(lightCtx, R.drawable.ic_splash_icon)
        val androidDarkIcon = renderDrawableToImageBitmap(darkCtx, R.drawable.ic_splash_icon)

        val iosLightIcon = loadIosLaunchIcon("LaunchIcon@3x.png")
        val iosDarkIcon = loadIosLaunchIcon("LaunchIcon-Dark@3x.png")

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
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "スプラッシュ画面プレビュー（ハイブリッド案）",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF2C3E50),
                            )
                            Text(
                                text = "ライト端末: 通常アイコン＋#FAF9F6 ／ ダーク端末: 枠線マーク＋#121614",
                                fontSize = 10.sp,
                                color = Color(0xFF606F7B),
                            )
                        }

                        Text(
                            text = "Android（実 XML: ic_splash_icon / splash_background）",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF2C3E50),
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                        ) {
                            SplashPhoneMockup(
                                label = "Android ライト",
                                bgColor = androidLightBg,
                                isDark = false,
                            ) {
                                Image(
                                    bitmap = androidLightIcon,
                                    contentDescription = null,
                                    modifier = Modifier.size(112.dp),
                                )
                            }
                            SplashPhoneMockup(
                                label = "Android ダーク",
                                bgColor = androidDarkBg,
                                isDark = true,
                            ) {
                                Image(
                                    bitmap = androidDarkIcon,
                                    contentDescription = null,
                                    modifier = Modifier.size(112.dp),
                                )
                            }
                        }

                        HorizontalDivider(color = Color(0xFFE2DFD7))

                        Text(
                            text = "iOS（実 PNG: LaunchIcon@3x / LaunchBackground）",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF2C3E50),
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                        ) {
                            SplashPhoneMockup(
                                label = "iOS ライト",
                                bgColor = Color(0xFFFAF9F6),
                                isDark = false,
                            ) {
                                Image(
                                    bitmap = iosLightIcon,
                                    contentDescription = null,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(56.dp),
                                )
                            }
                            SplashPhoneMockup(
                                label = "iOS ダーク",
                                bgColor = Color(0xFF121614),
                                isDark = true,
                            ) {
                                Image(
                                    bitmap = iosDarkIcon,
                                    contentDescription = null,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(56.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        composeTestRule.onRoot().captureRoboImage(
            filePath = "build/outputs/roborazzi/splash_screen_preview.png",
            roborazziOptions = screenshotOptions,
        )
    }
}

@Composable
private fun SplashPhoneMockup(
    label: String,
    bgColor: Color,
    isDark: Boolean,
    iconContent: @Composable () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        val shape = RoundedCornerShape(22.dp)
        Box(
            modifier = Modifier
                .width(132.dp)
                .height(240.dp)
                .clip(shape)
                .background(bgColor)
                .border(1.5.dp, if (isDark) Color(0xFF2E3833) else Color(0xFFD6D2C8), shape),
            contentAlignment = Alignment.Center,
        ) {
            // Minimal status bar pill indicator
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 10.dp)
                    .width(34.dp)
                    .height(5.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(if (isDark) Color.White.copy(alpha = 0.25f) else Color(0xFF2C3E50).copy(alpha = 0.25f)),
            )
            iconContent()
        }
        Text(
            text = label,
            fontSize = 11.sp,
            color = Color(0xFF606F7B),
        )
    }
}
