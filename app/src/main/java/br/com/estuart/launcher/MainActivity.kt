package br.com.estuart.launcher

import android.app.Activity
import android.content.Intent
import android.content.pm.ResolveInfo
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.GridView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var grid: GridView
    private lateinit var appsAdapter: AppsAdapter
    private val apps = mutableListOf<ResolveInfo>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_FULLSCREEN or
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
        window.statusBarColor = Color.rgb(15, 17, 22)
        window.navigationBarColor = Color.rgb(15, 17, 22)
        buildInterface()
        loadApps()
    }

    override fun onResume() {
        super.onResume()
        if (::appsAdapter.isInitialized) loadApps()
    }

    private fun buildInterface() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(34), dp(22), dp(34), dp(18))
            setBackgroundColor(Color.rgb(15, 17, 22))
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val brand = TextView(this).apply {
            text = "ESTUART"
            textSize = 24f
            setTextColor(Color.WHITE)
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            letterSpacing = 0.12f
        }
        header.addView(brand, LinearLayout.LayoutParams(0, dp(42), 1f))

        val subtitle = TextView(this).apply {
            text = "LAUNCHER"
            textSize = 12f
            setTextColor(Color.rgb(145, 153, 168))
            letterSpacing = 0.18f
        }
        header.addView(subtitle)

        root.addView(header)

        val title = TextView(this).apply {
            text = "Seus aplicativos"
            textSize = 25f
            setTextColor(Color.WHITE)
            typeface = Typeface.create("sans-serif", Typeface.NORMAL)
            setPadding(0, dp(18), 0, dp(12))
        }
        root.addView(title)

        grid = GridView(this).apply {
            numColumns = 5
            horizontalSpacing = dp(14)
            verticalSpacing = dp(14)
            stretchMode = GridView.STRETCH_COLUMN_WIDTH
            selector = android.graphics.drawable.ColorDrawable(Color.TRANSPARENT)
            isFocusable = true
            isFocusableInTouchMode = true
            setOnItemClickListener { _, _, position, _ -> launchApp(position) }
        }
        root.addView(grid, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ))

        val footer = TextView(this).apply {
            text = "Use as setas para navegar  •  OK para abrir"
            textSize = 12f
            setTextColor(Color.rgb(105, 114, 130))
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(10), 0, 0)
        }
        root.addView(footer, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(28)
        ))

        setContentView(root)
    }

    private fun loadApps() {
        val intent = Intent(Intent.ACTION_MAIN, null).addCategory(Intent.CATEGORY_LAUNCHER)
        val found = packageManager.queryIntentActivities(intent, 0)
        apps.clear()
        apps.addAll(found
            .filter { it.activityInfo.packageName != packageName }
            .sortedBy { it.loadLabel(packageManager).toString().lowercase() })
        if (::appsAdapter.isInitialized) {
            appsAdapter.notifyDataSetChanged()
        } else {
            appsAdapter = AppsAdapter()
            grid.adapter = appsAdapter
        }
    }

    private fun launchApp(position: Int) {
        val item = apps.getOrNull(position) ?: return
        val launchIntent = packageManager.getLaunchIntentForPackage(item.activityInfo.packageName)
        if (launchIntent != null) startActivity(launchIntent)
    }

    private inner class AppsAdapter : BaseAdapter() {
        override fun getCount() = apps.size
        override fun getItem(position: Int) = apps[position]
        override fun getItemId(position: Int) = position.toLong()

        override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
            val item = apps[position]
            val tile = convertView as? LinearLayout ?: createTile()
            val icon = tile.getChildAt(0) as ImageView
            val label = tile.getChildAt(1) as TextView
            icon.setImageDrawable(item.loadIcon(packageManager))
            label.text = item.loadLabel(packageManager)
            tile.contentDescription = label.text
            return tile
        }

        private fun createTile(): LinearLayout {
            val tile = LinearLayout(this@MainActivity).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                isFocusable = true
                isFocusableInTouchMode = false
                background = getDrawable(R.drawable.app_tile_selector)
                setPadding(dp(8), dp(12), dp(8), dp(10))
            }
            val icon = ImageView(this@MainActivity).apply {
                scaleType = ImageView.ScaleType.FIT_CENTER
            }
            tile.addView(icon, LinearLayout.LayoutParams(dp(54), dp(54)))
            val label = TextView(this@MainActivity).apply {
                textSize = 13f
                setTextColor(Color.WHITE)
                gravity = Gravity.CENTER
                maxLines = 2
                ellipsize = android.text.TextUtils.TruncateAt.END
                setPadding(0, dp(8), 0, 0)
            }
            tile.addView(label, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(38)
            ))
            return tile
        }
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density + 0.5f).toInt()
}
