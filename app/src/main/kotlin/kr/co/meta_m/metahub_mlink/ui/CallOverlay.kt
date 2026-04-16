package kr.co.meta_m.metahub_mlink.ui

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import kr.co.meta_m.metahub_mlink.MlinkActivity
import timber.log.Timber

@SuppressLint("StaticFieldLeak")
object CallOverlay {
    @Volatile
    private var view: View? = null

    fun show(
        context: Context,
        name: String,
        phone: String
    ) {
        val app = context.applicationContext
        if (!Settings.canDrawOverlays(app)) return
        if (view != null) return

        Timber.e("CallOverlay : name = $name // phone = $phone")

        runOnMain {
            val wm = app.getSystemService(Context.WINDOW_SERVICE) as WindowManager
            val lp =
                WindowManager
                    .LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or
                                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
                        PixelFormat.TRANSLUCENT
                    ).apply {
                        gravity = Gravity.CENTER
                    }

            // 카드 배경
            val cardBg =
                GradientDrawable().apply {
                    setColor(Color.WHITE)
                    cornerRadius = 16f.dpF(app)
                    setStroke(1.dp(app), 0x1A000000) // 연한 외곽선
                }
            val root = FrameLayout(app)

            val card =
                LinearLayout(app).apply {
                    orientation = LinearLayout.VERTICAL
                    background = cardBg
                    setPadding(20.dp(app), 16.dp(app), 20.dp(app), 16.dp(app))
                    layoutParams = FrameLayout.LayoutParams(312.dp(app), ViewGroup.LayoutParams.WRAP_CONTENT)
                    elevation = 12f
                }

            // 라벨 + 값 + 구분선
            fun label(text: String) =
                TextView(app).apply {
                    this.text = text
                    setTextColor(0x99000000.toInt())
                    textSize = 12f
                }

            fun value(
                text: String,
                bold: Boolean = true
            ) = TextView(app).apply {
                this.text = text
                setTextColor(0xFF111111.toInt())
                textSize = 16f
                typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
                setPadding(0, 4.dp(app), 0, 8.dp(app))
            }

            fun divider() =
                View(app).apply {
                    setBackgroundColor(0x14000000)
                    layoutParams =
                        LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            1.dp(app)
                        )
                }

            val lblName = label("고객명")
            val valName = value(name)
            val div1 = divider()

            val lblPhone = label("연락처")
            val valPhone = value(phone, bold = true)
            val div2 = divider()

            // 하단 버튼 영역
            val buttons =
                LinearLayout(app).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_HORIZONTAL
                    setPadding(0, 14.dp(app), 0, 0)

                    fun pillButton(
                        text: String,
                        onClick: () -> Unit
                    ): View {
                        val bg =
                            GradientDrawable().apply {
                                setColor(0xFF0A64C5.toInt())
                                cornerRadius = 22f.dpF(app)
                            }
                        return TextView(app).apply {
                            this.text = text
                            setTextColor(Color.WHITE)
                            textSize = 14f
                            typeface = Typeface.DEFAULT_BOLD
                            background = bg
                            gravity = Gravity.CENTER
                            setPadding(0, 0, 0, 0)
                            layoutParams = LinearLayout.LayoutParams(0, 44.dp(app), 1f)
                            setOnClickListener { onClick() }
                        }
                    }

                    val btnClose = pillButton("닫기") { hide(app) }
                    val spacer =
                        View(app).apply {
                            layoutParams = LinearLayout.LayoutParams(16.dp(app), 1)
                        }
                    val btnOpen =
                        pillButton("열기") {
                            hide(app)
                            val i =
                                Intent(app, MlinkActivity::class.java).apply {
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                            ContextCompat.startActivity(app, i, null)
                        }
                    addView(btnClose)
                    addView(spacer)
                    addView(btnOpen)
                }

            // 카드 조립
            card.addView(lblName)
            card.addView(valName)
            card.addView(div1)
            card.addView(lblPhone)
            card.addView(valPhone)
            card.addView(div2)
            card.addView(buttons)

            root.addView(card)
            wm.addView(root, lp)
            view = root
        }
    }

    fun hide(context: Context) {
        val app = context.applicationContext
        val v = view ?: return
        runOnMain {
            val wm = app.getSystemService(Context.WINDOW_SERVICE) as WindowManager
            runCatching { wm.removeView(v) }
            view = null
        }
    }

    private fun Int.dp(ctx: Context): Int = (this * ctx.resources.displayMetrics.density + 0.5f).toInt()

    private fun Float.dpF(ctx: Context): Float = (this * ctx.resources.displayMetrics.density)

    private fun runOnMain(block: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            block()
        } else {
            Handler(Looper.getMainLooper()).post { block() }
        }
    }
}