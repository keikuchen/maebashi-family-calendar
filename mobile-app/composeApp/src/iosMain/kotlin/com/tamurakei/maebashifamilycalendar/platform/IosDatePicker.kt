package com.tamurakei.maebashifamilycalendar.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import com.tamurakei.maebashifamilycalendar.ui.theme.LocalIsDarkTheme
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.datetime.LocalDate
import platform.Foundation.NSCalendar
import platform.Foundation.NSCalendarIdentifierGregorian
import platform.Foundation.NSCalendarUnitDay
import platform.Foundation.NSCalendarUnitHour
import platform.Foundation.NSCalendarUnitMinute
import platform.Foundation.NSCalendarUnitMonth
import platform.Foundation.NSCalendarUnitYear
import platform.Foundation.NSDate
import platform.Foundation.NSDateComponents
import platform.Foundation.NSLocale
import platform.UIKit.NSLayoutConstraint
import platform.UIKit.UIAction
import platform.UIKit.UIApplication
import platform.UIKit.UIButton
import platform.UIKit.UIButtonTypeSystem
import platform.UIKit.UIColor
import platform.UIKit.UIControlEventTouchUpInside
import platform.UIKit.UIControlStateNormal
import platform.UIKit.UIDatePicker
import platform.UIKit.UIDatePickerMode
import platform.UIKit.UIDatePickerStyle
import platform.UIKit.UIFont
import platform.UIKit.UILabel
import platform.UIKit.UIModalPresentationPageSheet
import platform.UIKit.UISheetPresentationControllerDetent
import platform.UIKit.UIUserInterfaceStyle
import platform.UIKit.UIView
import platform.UIKit.UIViewController
import platform.UIKit.UIWindow
import platform.UIKit.UIWindowScene
import platform.UIKit.sheetPresentationController

/**
 * iOS ネイティブのボトムシート（UIViewController + UISheetPresentationController）で
 * OS 標準のホイール式 UIDatePicker を表示する。
 * - Compose の AlertDialog + UIKitView の背景透過問題を回避
 * - アプリのライトテーマに合わせて UIUserInterfaceStyleLight を明示し、ダークモード端末でも視認性を確保
 */
@OptIn(ExperimentalForeignApi::class)
@Composable
actual fun PlatformBirthDatePickerDialog(
    initialDate: LocalDate,
    maxDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
    onDismiss: () -> Unit,
) {
    val isDark = LocalIsDarkTheme.current
    DisposableEffect(initialDate, maxDate, isDark) {
        val presenter = findTopMostViewController()
        if (presenter == null) {
            onDismiss()
            return@DisposableEffect onDispose {}
        }

        val sheetController = BirthDatePickerSheetViewController(
            initialDate = initialDate,
            maxDate = maxDate,
            isDark = isDark,
            onDateSelected = onDateSelected,
            onDismiss = onDismiss,
        )
        presenter.presentViewController(sheetController, animated = true, completion = null)

        onDispose {
            if (sheetController.presentingViewController != null) {
                sheetController.markDismissedByDispose()
                sheetController.dismissViewControllerAnimated(true, completion = null)
            }
        }
    }
}

@OptIn(ExperimentalForeignApi::class)
@Composable
actual fun PlatformTimePickerDialog(
    initialHour: Int,
    initialMinute: Int,
    onTimeSelected: (hour: Int, minute: Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val isDark = LocalIsDarkTheme.current
    DisposableEffect(initialHour, initialMinute, isDark) {
        val presenter = findTopMostViewController()
        if (presenter == null) {
            onDismiss()
            return@DisposableEffect onDispose {}
        }

        val sheetController = NotificationTimePickerSheetViewController(
            initialHour = initialHour,
            initialMinute = initialMinute,
            isDark = isDark,
            onTimeSelected = onTimeSelected,
            onDismiss = onDismiss,
        )
        presenter.presentViewController(sheetController, animated = true, completion = null)

        onDispose {
            if (sheetController.presentingViewController != null) {
                sheetController.markDismissedByDispose()
                sheetController.dismissViewControllerAnimated(true, completion = null)
            }
        }
    }
}

@OptIn(ExperimentalForeignApi::class)
private class BirthDatePickerSheetViewController(
    private val initialDate: LocalDate,
    private val maxDate: LocalDate,
    private val isDark: Boolean,
    private val onDateSelected: (LocalDate) -> Unit,
    private val onDismiss: () -> Unit,
) : UIViewController(nibName = null, bundle = null) {

    private val gregorianCalendar = NSCalendar(calendarIdentifier = NSCalendarIdentifierGregorian)
    private lateinit var datePicker: UIDatePicker
    private var completed = false

    private val uiStyle: UIUserInterfaceStyle
        get() = if (isDark) {
            UIUserInterfaceStyle.UIUserInterfaceStyleDark
        } else {
            UIUserInterfaceStyle.UIUserInterfaceStyleLight
        }

    init {
        modalPresentationStyle = UIModalPresentationPageSheet
        overrideUserInterfaceStyle = uiStyle
    }

    fun markDismissedByDispose() {
        completed = true
    }

    override fun viewDidLoad() {
        super.viewDidLoad()

        val surfaceBg = if (isDark) rgbColor(0x1B, 0x21, 0x1E) else UIColor.whiteColor
        val cancelTint = if (isDark) rgbColor(0x9E, 0xA9, 0xA3) else rgbColor(0x60, 0x6F, 0x7B)
        val titleTint = if (isDark) rgbColor(0xEC, 0xF1, 0xEE) else rgbColor(0x2C, 0x3E, 0x50)
        val confirmTint = if (isDark) rgbColor(0x4D, 0xBD, 0x8A) else rgbColor(0x2E, 0x7D, 0x5B)
        val dividerBg = if (isDark) rgbColor(0x2E, 0x38, 0x33) else rgbColor(0xE2, 0xDF, 0xD7)

        overrideUserInterfaceStyle = uiStyle
        view.backgroundColor = surfaceBg

        sheetPresentationController?.apply {
            detents = listOf(UISheetPresentationControllerDetent.mediumDetent())
            prefersGrabberVisible = true
        }

        // 上部ヘッダー（キャンセル / タイトル / 決定）
        val headerView = UIView().apply {
            translatesAutoresizingMaskIntoConstraints = false
            backgroundColor = surfaceBg
        }

        val cancelButton = UIButton.buttonWithType(UIButtonTypeSystem).apply {
            translatesAutoresizingMaskIntoConstraints = false
            setTitle("キャンセル", forState = UIControlStateNormal)
            titleLabel?.font = UIFont.systemFontOfSize(16.0)
            tintColor = cancelTint
            addAction(
                UIAction.actionWithHandler { _ ->
                    if (!completed) {
                        completed = true
                        dismissViewControllerAnimated(true) {
                            onDismiss()
                        }
                    }
                },
                forControlEvents = UIControlEventTouchUpInside,
            )
        }

        val titleLabel = UILabel().apply {
            translatesAutoresizingMaskIntoConstraints = false
            text = "生年月日を選択"
            font = UIFont.boldSystemFontOfSize(17.0)
            textColor = titleTint
        }

        val confirmButton = UIButton.buttonWithType(UIButtonTypeSystem).apply {
            translatesAutoresizingMaskIntoConstraints = false
            setTitle("決定", forState = UIControlStateNormal)
            titleLabel?.font = UIFont.boldSystemFontOfSize(16.0)
            tintColor = confirmTint
            addAction(
                UIAction.actionWithHandler { _ ->
                    if (!completed) {
                        completed = true
                        val selected = nsDateToLocalDate(datePicker.date, gregorianCalendar) ?: initialDate
                        dismissViewControllerAnimated(true) {
                            onDateSelected(selected)
                        }
                    }
                },
                forControlEvents = UIControlEventTouchUpInside,
            )
        }

        val divider = UIView().apply {
            translatesAutoresizingMaskIntoConstraints = false
            backgroundColor = dividerBg
        }

        datePicker = UIDatePicker().apply {
            translatesAutoresizingMaskIntoConstraints = false
            overrideUserInterfaceStyle = uiStyle
            datePickerMode = UIDatePickerMode.UIDatePickerModeDate
            preferredDatePickerStyle = UIDatePickerStyle.UIDatePickerStyleWheels
            locale = NSLocale("ja_JP")
            calendar = gregorianCalendar
            localDateToNSDate(initialDate, gregorianCalendar)?.let { setDate(it, animated = false) }
            maximumDate = localDateToNSDate(maxDate, gregorianCalendar)
        }

        headerView.addSubview(cancelButton)
        headerView.addSubview(titleLabel)
        headerView.addSubview(confirmButton)

        view.addSubview(headerView)
        view.addSubview(divider)
        view.addSubview(datePicker)

        NSLayoutConstraint.activateConstraints(
            listOf(
                headerView.topAnchor.constraintEqualToAnchor(view.safeAreaLayoutGuide.topAnchor, constant = 12.0),
                headerView.leadingAnchor.constraintEqualToAnchor(view.leadingAnchor),
                headerView.trailingAnchor.constraintEqualToAnchor(view.trailingAnchor),
                headerView.heightAnchor.constraintEqualToConstant(48.0),

                cancelButton.leadingAnchor.constraintEqualToAnchor(headerView.leadingAnchor, constant = 16.0),
                cancelButton.centerYAnchor.constraintEqualToAnchor(headerView.centerYAnchor),

                titleLabel.centerXAnchor.constraintEqualToAnchor(headerView.centerXAnchor),
                titleLabel.centerYAnchor.constraintEqualToAnchor(headerView.centerYAnchor),

                confirmButton.trailingAnchor.constraintEqualToAnchor(headerView.trailingAnchor, constant = -16.0),
                confirmButton.centerYAnchor.constraintEqualToAnchor(headerView.centerYAnchor),

                divider.topAnchor.constraintEqualToAnchor(headerView.bottomAnchor),
                divider.leadingAnchor.constraintEqualToAnchor(view.leadingAnchor),
                divider.trailingAnchor.constraintEqualToAnchor(view.trailingAnchor),
                divider.heightAnchor.constraintEqualToConstant(0.5),

                datePicker.topAnchor.constraintEqualToAnchor(divider.bottomAnchor, constant = 8.0),
                datePicker.leadingAnchor.constraintEqualToAnchor(view.leadingAnchor, constant = 12.0),
                datePicker.trailingAnchor.constraintEqualToAnchor(view.trailingAnchor, constant = -12.0),
            )
        )
    }

    override fun viewDidDisappear(animated: Boolean) {
        super.viewDidDisappear(animated)
        // 下スワイプ等でシートが閉じられた場合も Compose 側の表示フラグを同期する
        if (isBeingDismissed() && !completed) {
            completed = true
            onDismiss()
        }
    }
}

@OptIn(ExperimentalForeignApi::class)
private class NotificationTimePickerSheetViewController(
    private val initialHour: Int,
    private val initialMinute: Int,
    private val isDark: Boolean,
    private val onTimeSelected: (Int, Int) -> Unit,
    private val onDismiss: () -> Unit,
) : UIViewController(nibName = null, bundle = null) {

    private val gregorianCalendar = NSCalendar(calendarIdentifier = NSCalendarIdentifierGregorian)
    private lateinit var timePicker: UIDatePicker
    private var completed = false

    private val uiStyle: UIUserInterfaceStyle
        get() = if (isDark) {
            UIUserInterfaceStyle.UIUserInterfaceStyleDark
        } else {
            UIUserInterfaceStyle.UIUserInterfaceStyleLight
        }

    init {
        modalPresentationStyle = UIModalPresentationPageSheet
        overrideUserInterfaceStyle = uiStyle
    }

    fun markDismissedByDispose() {
        completed = true
    }

    override fun viewDidLoad() {
        super.viewDidLoad()

        val surfaceBg = if (isDark) rgbColor(0x1B, 0x21, 0x1E) else UIColor.whiteColor
        val cancelTint = if (isDark) rgbColor(0x9E, 0xA9, 0xA3) else rgbColor(0x60, 0x6F, 0x7B)
        val titleTint = if (isDark) rgbColor(0xEC, 0xF1, 0xEE) else rgbColor(0x2C, 0x3E, 0x50)
        val confirmTint = if (isDark) rgbColor(0x4D, 0xBD, 0x8A) else rgbColor(0x2E, 0x7D, 0x5B)
        val dividerBg = if (isDark) rgbColor(0x2E, 0x38, 0x33) else rgbColor(0xE2, 0xDF, 0xD7)

        overrideUserInterfaceStyle = uiStyle
        view.backgroundColor = surfaceBg

        sheetPresentationController?.apply {
            detents = listOf(UISheetPresentationControllerDetent.mediumDetent())
            prefersGrabberVisible = true
        }

        val headerView = UIView().apply {
            translatesAutoresizingMaskIntoConstraints = false
            backgroundColor = surfaceBg
        }

        val cancelButton = UIButton.buttonWithType(UIButtonTypeSystem).apply {
            translatesAutoresizingMaskIntoConstraints = false
            setTitle("キャンセル", forState = UIControlStateNormal)
            titleLabel?.font = UIFont.systemFontOfSize(16.0)
            tintColor = cancelTint
            addAction(
                UIAction.actionWithHandler { _ ->
                    if (!completed) {
                        completed = true
                        dismissViewControllerAnimated(true) {
                            onDismiss()
                        }
                    }
                },
                forControlEvents = UIControlEventTouchUpInside,
            )
        }

        val titleLabel = UILabel().apply {
            translatesAutoresizingMaskIntoConstraints = false
            text = "配信時刻を選択"
            font = UIFont.boldSystemFontOfSize(17.0)
            textColor = titleTint
        }

        val confirmButton = UIButton.buttonWithType(UIButtonTypeSystem).apply {
            translatesAutoresizingMaskIntoConstraints = false
            setTitle("決定", forState = UIControlStateNormal)
            titleLabel?.font = UIFont.boldSystemFontOfSize(16.0)
            tintColor = confirmTint
            addAction(
                UIAction.actionWithHandler { _ ->
                    if (!completed) {
                        completed = true
                        val units = NSCalendarUnitHour or NSCalendarUnitMinute
                        val components = gregorianCalendar.components(units, fromDate = timePicker.date)
                        val hour = components.hour.toInt().coerceIn(0, 23)
                        val minute = components.minute.toInt().coerceIn(0, 59)
                        dismissViewControllerAnimated(true) {
                            onTimeSelected(hour, minute)
                        }
                    }
                },
                forControlEvents = UIControlEventTouchUpInside,
            )
        }

        val divider = UIView().apply {
            translatesAutoresizingMaskIntoConstraints = false
            backgroundColor = dividerBg
        }

        timePicker = UIDatePicker().apply {
            translatesAutoresizingMaskIntoConstraints = false
            overrideUserInterfaceStyle = uiStyle
            datePickerMode = UIDatePickerMode.UIDatePickerModeTime
            preferredDatePickerStyle = UIDatePickerStyle.UIDatePickerStyleWheels
            locale = NSLocale("ja_JP")
            calendar = gregorianCalendar
            val initialComponents = NSDateComponents().apply {
                year = 2026L
                month = 1L
                day = 1L
                hour = initialHour.coerceIn(0, 23).toLong()
                minute = initialMinute.coerceIn(0, 59).toLong()
                second = 0L
            }
            gregorianCalendar.dateFromComponents(initialComponents)?.let { setDate(it, animated = false) }
        }

        headerView.addSubview(cancelButton)
        headerView.addSubview(titleLabel)
        headerView.addSubview(confirmButton)

        view.addSubview(headerView)
        view.addSubview(divider)
        view.addSubview(timePicker)

        NSLayoutConstraint.activateConstraints(
            listOf(
                headerView.topAnchor.constraintEqualToAnchor(view.safeAreaLayoutGuide.topAnchor, constant = 12.0),
                headerView.leadingAnchor.constraintEqualToAnchor(view.leadingAnchor),
                headerView.trailingAnchor.constraintEqualToAnchor(view.trailingAnchor),
                headerView.heightAnchor.constraintEqualToConstant(48.0),

                cancelButton.leadingAnchor.constraintEqualToAnchor(headerView.leadingAnchor, constant = 16.0),
                cancelButton.centerYAnchor.constraintEqualToAnchor(headerView.centerYAnchor),

                titleLabel.centerXAnchor.constraintEqualToAnchor(headerView.centerXAnchor),
                titleLabel.centerYAnchor.constraintEqualToAnchor(headerView.centerYAnchor),

                confirmButton.trailingAnchor.constraintEqualToAnchor(headerView.trailingAnchor, constant = -16.0),
                confirmButton.centerYAnchor.constraintEqualToAnchor(headerView.centerYAnchor),

                divider.topAnchor.constraintEqualToAnchor(headerView.bottomAnchor),
                divider.leadingAnchor.constraintEqualToAnchor(view.leadingAnchor),
                divider.trailingAnchor.constraintEqualToAnchor(view.trailingAnchor),
                divider.heightAnchor.constraintEqualToConstant(0.5),

                timePicker.topAnchor.constraintEqualToAnchor(divider.bottomAnchor, constant = 8.0),
                timePicker.leadingAnchor.constraintEqualToAnchor(view.leadingAnchor, constant = 12.0),
                timePicker.trailingAnchor.constraintEqualToAnchor(view.trailingAnchor, constant = -12.0),
            )
        )
    }

    override fun viewDidDisappear(animated: Boolean) {
        super.viewDidDisappear(animated)
        if (isBeingDismissed() && !completed) {
            completed = true
            onDismiss()
        }
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun rgbColor(red: Int, green: Int, blue: Int): UIColor = UIColor(
    red = red / 255.0,
    green = green / 255.0,
    blue = blue / 255.0,
    alpha = 1.0,
)

@OptIn(ExperimentalForeignApi::class)
private fun findTopMostViewController(): UIViewController? {
    val connectedScenes = UIApplication.sharedApplication.connectedScenes
    val windowScene = connectedScenes
        .filterIsInstance<UIWindowScene>()
        .firstOrNull()
    val keyWindow = windowScene?.windows
        ?.filterIsInstance<UIWindow>()
        ?.firstOrNull { it.isKeyWindow() }
        ?: UIApplication.sharedApplication.keyWindow
    var topController = keyWindow?.rootViewController
    while (topController?.presentedViewController != null) {
        topController = topController.presentedViewController
    }
    return topController
}

private fun localDateToNSDate(date: LocalDate, calendar: NSCalendar): NSDate? {
    val components = NSDateComponents().apply {
        year = date.year.toLong()
        month = date.monthNumber.toLong()
        day = date.dayOfMonth.toLong()
        hour = 12L
        minute = 0L
        second = 0L
    }
    return calendar.dateFromComponents(components)
}

private fun nsDateToLocalDate(date: NSDate, calendar: NSCalendar): LocalDate? {
    val units = NSCalendarUnitYear or NSCalendarUnitMonth or NSCalendarUnitDay
    val components = calendar.components(units, fromDate = date)
    val year = components.year.toInt()
    val month = components.month.toInt()
    val day = components.day.toInt()
    return runCatching { LocalDate(year, month, day) }.getOrNull()
}
