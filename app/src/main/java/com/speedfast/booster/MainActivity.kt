package com.speedfast.booster

import android.app.Activity
import android.app.ActivityManager
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ApplicationInfo
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Environment
import android.os.StatFs
import android.view.Gravity
import android.view.View
import android.widget.*
import android.content.res.ColorStateList

class MainActivity : Activity() {

    private val red = Color.rgb(239, 48, 40)
    private val dark = Color.rgb(30, 30, 35)
    private val muted = Color.rgb(120, 120, 130)
    private val pageBg = Color.rgb(250, 249, 251)
    private val white = Color.WHITE

    private lateinit var content: LinearLayout
    private lateinit var root: LinearLayout

    private var currentPage = "Home"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = white
        window.navigationBarColor = white
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR

        createShell()
        showDashboard()
    }

    private fun dp(v: Int): Int =
        (v * resources.displayMetrics.density).toInt()

    private fun rounded(color: Int, radius: Int = 20): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
        }
    }

    private fun text(
        value: String,
        size: Float,
        color: Int = dark,
        bold: Boolean = false
    ): TextView {
        return TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) typeface = Typeface.DEFAULT_BOLD
        }
    }

    private fun createShell() {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(white)
        }

        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(pageBg)
        }

        val scroll = ScrollView(this).apply {
            isFillViewport = true
            addView(content)
        }

        root.addView(
            scroll,
            LinearLayout.LayoutParams(
                -1, 0, 1f
            )
        )

        val nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(5), dp(8), dp(5), dp(8))
            setBackgroundColor(white)
        }

        listOf(
            Triple("⌂", "Home", "Home"),
            Triple("🎮", "Games", "Games"),
            Triple("◉", "Analyser", "Analyser"),
            Triple("⚙", "Settings", "Settings")
        ).forEach { item ->
            val button = TextView(this).apply {
                text = "${item.first}\n${item.second}"
                textSize = 11f
                gravity = Gravity.CENTER
                setTextColor(if (currentPage == item.third) red else muted)
                setPadding(dp(10), dp(5), dp(10), dp(5))
                setOnClickListener { openPage(item.third) }
            }
            nav.addView(
                button,
                LinearLayout.LayoutParams(0, dp(52), 1f)
            )
        }

        root.addView(nav)
        setContentView(root)
    }

    private fun openPage(page: String) {
        currentPage = page
        when (page) {
            "Home" -> showDashboard()
            "Games" -> showGames()
            "Analyser" -> showAnalyser()
            "Settings" -> showSettings()
        }
    }

    private fun resetPage(title: String, subtitle: String) {
        content.removeAllViews()
        content.setPadding(dp(20), dp(24), dp(20), dp(24))

        content.addView(
            text("SPEED FAST", 25f, red, true)
        )
        content.addView(
            text(title, 19f, dark, true).apply {
                setPadding(0, dp(18), 0, dp(3))
            }
        )
        content.addView(text(subtitle, 13f, muted))
        gap(22)
    }

    private fun gap(height: Int) {
        content.addView(
            View(this),
            LinearLayout.LayoutParams(1, dp(height))
        )
    }

    private fun section(title: String) {
        content.addView(
            text(title, 16f, dark, true).apply {
                setPadding(0, dp(8), 0, dp(12))
            }
        )
    }

    private fun card(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(16))
            background = rounded(Color.rgb(245, 244, 247), 22)
        }
    }

    private fun actionButton(
        label: String,
        onClick: () -> Unit
    ): Button {
        return Button(this).apply {
            text = label
            isAllCaps = false
            textSize = 14f
            setTextColor(white)
            backgroundTintList = ColorStateList.valueOf(red)
            setOnClickListener { onClick() }
        }
    }

    private fun showDashboard() {
        resetPage("Game Mode PRO", "Your gaming performance dashboard")

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        header.addView(
            text("Game Mode", 18f, dark, true),
            LinearLayout.LayoutParams(0, -2, 1f)
        )
        header.addView(text("PRO", 12f, red, true))
        content.addView(header)

        gap(18)

        val tabs = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            background = rounded(Color.rgb(240, 239, 242), 18)
            setPadding(dp(5), dp(5), dp(5), dp(5))
        }

        listOf("🔥", "◉", "☷").forEachIndexed { index, label ->
            val tab = TextView(this).apply {
                text = label
                textSize = 23f
                gravity = Gravity.CENTER
                setTextColor(if (index == 0) white else dark)
                background = if (index == 0) rounded(red, 15) else rounded(
                    Color.TRANSPARENT, 15
                )
                setOnClickListener {
                    Toast.makeText(
                        this@MainActivity,
                        when (index) {
                            0 -> "Game Mode"
                            1 -> "Performance Monitor"
                            else -> "Game Profiles"
                        },
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            tabs.addView(
                tab,
                LinearLayout.LayoutParams(0, dp(58), 1f)
            )
        }

        content.addView(tabs)
        gap(18)

        val status = card()
        status.addView(text("Status", 13f, muted))
        gapInside(status, 12)

        val statusRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val battery = batteryInfo()
        statusRow.addView(
            text("◉  ${battery.first}%", 32f, dark, true),
            LinearLayout.LayoutParams(0, -2, 1f)
        )
        statusRow.addView(
            actionButton("〽 Analyse Ping") {
                showAnalyser()
            }
        )
        status.addView(statusRow)
        gapInside(status, 18)

        val metrics = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        val memory = memoryInfo()
        val batteryData = batteryInfo()

        listOf(
            "Battery" to "${batteryData.second}°",
            "FPS" to "Unavailable",
            "Ping" to "Not measured",
            "Free RAM" to memory
        ).forEachIndexed { index, pair ->
            val item = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
            }
            item.addView(text(pair.first, 10f, muted))
            item.addView(text(pair.second, 13f, dark, true))
            metrics.addView(
                item,
                LinearLayout.LayoutParams(0, -2, 1f)
            )
        }

        status.addView(metrics)
        content.addView(status)

        gap(24)
        section("Game Launcher")

        val games = getGames()
        val gameRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        val shownGames = games.take(3)
        shownGames.forEach { app ->
            val item = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(dp(4), dp(5), dp(4), dp(5))
                setOnClickListener { launchGame(app.packageName) }
            }

            val icon = ImageView(this).apply {
                setImageDrawable(app.loadIcon(packageManager))
                scaleType = ImageView.ScaleType.FIT_CENTER
            }
            item.addView(icon, LinearLayout.LayoutParams(dp(58), dp(58)))
            item.addView(
                text(app.loadLabel(packageManager).toString(), 11f, dark)
            )
            gameRow.addView(
                item,
                LinearLayout.LayoutParams(0, dp(100), 1f)
            )
        }

        val add = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setOnClickListener { showGames() }
        }
        add.addView(text("＋", 35f, dark))
        add.addView(text("Add Game", 11f, dark))
        gameRow.addView(add, LinearLayout.LayoutParams(0, dp(100), 1f))

        if (games.isEmpty()) {
            content.addView(
                text("No games detected. Open My Games to see available apps.", 13f, muted)
            )
        } else {
            content.addView(gameRow)
        }

        gap(20)
        section("Game Performance")

        val info = card()
        info.addView(text("Device information", 15f, dark, true))
        info.addView(text("RAM: $memory", 13f, muted))
        info.addView(text("Battery: ${batteryData.first}% • ${batteryData.second}°C", 13f, muted))
        content.addView(info)

        gap(16)
        content.addView(
            actionButton("⚡  REFRESH PERFORMANCE") {
                showDashboard()
                Toast.makeText(this, "Information refreshed", Toast.LENGTH_SHORT).show()
            }
        )
    }

    private fun gapInside(view: LinearLayout, height: Int) {
        view.addView(View(this), LinearLayout.LayoutParams(1, dp(height)))
    }

    private fun batteryInfo(): Pair<Int, Int> {
        val intent = registerReceiver(
            null,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        )
        val level = intent?.getIntExtra("level", 0) ?: 0
        val scale = intent?.getIntExtra("scale", 100) ?: 100
        val temp = intent?.getIntExtra("temperature", 0) ?: 0
        val percent = if (scale > 0) level * 100 / scale else 0
        return Pair(percent, temp / 10)
    }

    private fun memoryInfo(): String {
        val manager = getSystemService(ACTIVITY_SERVICE) as ActivityManager
        val info = ActivityManager.MemoryInfo()
        manager.getMemoryInfo(info)
        return String.format(
            "%.1f GB",
            info.availMem / (1024.0 * 1024.0 * 1024.0)
        )
    }

    private fun getGames(): List<ApplicationInfo> {
        return try {
            packageManager.getInstalledApplications(0)
                .filter {
                    it.packageName != packageName &&
                    it.category == ApplicationInfo.CATEGORY_GAME &&
                    packageManager.getLaunchIntentForPackage(it.packageName) != null
                }
                .sortedBy {
                    it.loadLabel(packageManager).toString().lowercase()
                }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun launchGame(packageName: String) {
        val intent = packageManager.getLaunchIntentForPackage(packageName)
        if (intent != null) {
            startActivity(intent)
        } else {
            Toast.makeText(this, "Unable to launch game", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showGames() {
        resetPage("Games", "Discover and download popular games")

        val searchBox = EditText(this).apply {
            hint = "Search games..."
            textSize = 14f
            isSingleLine = true
            setPadding(dp(16), dp(12), dp(16), dp(12))
            background = rounded(Color.rgb(245, 246, 249), 24)
        }
        content.addView(searchBox, LinearLayout.LayoutParams(-1, dp(52)))
        gap(20)

        fun openStore(packageName: String, gameName: String) {
            try {
                val market = Intent(
                    Intent.ACTION_VIEW,
                    android.net.Uri.parse("market://details?id=$packageName")
                )
                startActivity(market)
            } catch (_: Exception) {
                val web = Intent(
                    Intent.ACTION_VIEW,
                    android.net.Uri.parse(
                        "https://play.google.com/store/search?q=" +
                            android.net.Uri.encode(gameName) + "&c=apps"
                    )
                )
                startActivity(web)
            }
        }

        val recommended = listOf(
            Triple("Free Fire", "com.dts.freefireth", "🔥"),
            Triple("PUBG MOBILE", "com.tencent.ig", "🎯"),
            Triple("Call of Duty: Mobile", "com.activision.callofduty.shooter", "🔫")
        )

        val fpsGames = listOf(
            Triple("Free Fire MAX", "com.dts.freefiremax", "🔥"),
            Triple("Modern Combat 5", "com.gameloft.android.ANMP.GloftM5HM", "🎮"),
            Triple("Critical Ops", "com.criticalforceentertainment.criticalops", "🎯")
        )

        val shooterGames = listOf(
            Triple("PUBG MOBILE", "com.tencent.ig", "🪖"),
            Triple("Call of Duty: Mobile", "com.activision.callofduty.shooter", "🔫"),
            Triple("Standoff 2", "com.axlebolt.standoff2", "💥")
        )

        fun addGameSection(
            title: String,
            games: List<Triple<String, String, String>>
        ) {
            content.addView(
                text(title, 18f, dark, true).apply {
                    setPadding(0, dp(5), 0, dp(12))
                }
            )

            val horizontal = HorizontalScrollView(this).apply {
                isHorizontalScrollBarEnabled = false
            }
            val items = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
            }

            games.forEach { game ->
                val gameCard = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(dp(14), dp(14), dp(14), dp(14))
                    background = rounded(Color.rgb(247, 247, 250), 20)
                }

                val top = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                }

                top.addView(
                    text(game.third, 34f),
                    LinearLayout.LayoutParams(dp(52), dp(52))
                )
                val info = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(dp(9), 0, 0, 0)
                }
                info.addView(text(game.first, 14f, dark, true))
                info.addView(text("Action • Online", 11f, muted))
                top.addView(info)

                gameCard.addView(top)
                gapInside(gameCard, 14)

                gameCard.addView(
                    actionButton("Download") {
                        openStore(game.second, game.first)
                    },
                    LinearLayout.LayoutParams(-1, dp(46))
                )

                items.addView(
                    gameCard,
                    LinearLayout.LayoutParams(dp(235), -2).apply {
                        rightMargin = dp(12)
                    }
                )
            }

            horizontal.addView(items)
            content.addView(horizontal)
            gap(22)
        }

        addGameSection("Recommended for You", recommended)
        addGameSection("FPS Games", fpsGames)
        addGameSection("Shooter Games", shooterGames)

        searchBox.setOnEditorActionListener { _, _, _ ->
            val query = searchBox.text.toString().trim()
            if (query.isNotEmpty()) {
                val intent = Intent(
                    Intent.ACTION_VIEW,
                    android.net.Uri.parse(
                        "https://play.google.com/store/search?q=" +
                            android.net.Uri.encode(query) + "&c=apps"
                    )
                )
                startActivity(intent)
            }
            true
        }
    }

    private fun showAnalyser() {
        resetPage("Game Analyser", "Check your device condition")

        val battery = batteryInfo()
        val memory = memoryInfo()

        val panel = card()
        panel.addView(text("Device Status", 17f, dark, true))
        gapInside(panel, 15)

        listOf(
            "Battery level" to "${battery.first}%",
            "Battery temperature" to "${battery.second} °C",
            "Available RAM" to memory,
            "FPS" to "Not available on this device",
            "Network Ping" to "Tap test to measure"
        ).forEach {
            panel.addView(text(it.first, 12f, muted))
            panel.addView(text(it.second, 18f, dark, true))
            gapInside(panel, 12)
        }

        content.addView(panel)
        gap(16)

        content.addView(
            actionButton("〽  CHECK NETWORK") {
                Toast.makeText(
                    this,
                    "A reliable game-server ping is not available yet.",
                    Toast.LENGTH_LONG
                ).show()
            }
        )
        gap(10)
        content.addView(
            actionButton("↻  REFRESH ANALYSIS") {
                showAnalyser()
            }
        )
    }

    private fun showSettings() {
        resetPage("Game Settings", "Customize your gaming experience")

        val profile = card()
        profile.addView(text("Game Profile", 17f, dark, true))
        gapInside(profile, 10)

        val options = listOf(
            "Enable game profile",
            "Sound profile",
            "Performance reminders",
            "Battery information"
        )

        options.forEach { option ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }
            row.addView(
                text(option, 14f, dark),
                LinearLayout.LayoutParams(0, dp(48), 1f)
            )
            val toggle = Switch(this).apply {
                isChecked = getPreferences(MODE_PRIVATE)
                    .getBoolean(option, option == "Battery information")
                buttonTintList = ColorStateList.valueOf(red)
                setOnCheckedChangeListener { _, checked ->
                    getPreferences(MODE_PRIVATE).edit()
                        .putBoolean(option, checked).apply()
                }
            }
            row.addView(toggle)
            profile.addView(row)
        }

        content.addView(profile)
        gap(18)

        val about = card()
        about.addView(text("About SPEED FAST", 16f, dark, true))
        about.addView(text("Game Turbo • Version 1.0", 13f, muted))
        about.addView(text("Device monitoring and game launcher", 12f, muted))
        content.addView(about)
    }
}
