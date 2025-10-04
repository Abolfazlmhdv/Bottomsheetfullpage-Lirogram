package com.example.lirogramnotes.BottomSheet

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.content.Context
import android.graphics.Color
import android.os.Build
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.animation.addListener
import androidx.core.view.WindowInsetsControllerCompat
import com.example.lirogramnotes.R
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog

class CustomBottomSheet(
    context: Context,
    layoutResId: Int
) : BottomSheetDialog(context) {

    init {
        val view = layoutInflater.inflate(layoutResId, null)
        setContentView(view)

        val wdiget_layout_theme: LinearLayout? = view.findViewById(R.id.wdiget_layout_theme)
        val allnote: TextView? = view.findViewById(R.id.allnote)
        val line_all: LinearLayout? = view.findViewById(R.id.line_all)
        val lineview: View? = view.findViewById(R.id.lineview)

        setOnShowListener {
            val bottomSheet = findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
            bottomSheet?.let { sheet ->

                val behavior = BottomSheetBehavior.from(sheet)
                val window = this@CustomBottomSheet.window ?: return@let
                val insetsController = WindowInsetsControllerCompat(window, window.decorView)

                // پیش‌فرض: شفاف
                window.statusBarColor = Color.TRANSPARENT
                insetsController.isAppearanceLightStatusBars = false

                val screenHeight = context.resources.displayMetrics.heightPixels
                behavior.peekHeight = screenHeight / 2      // نیمه صفحه
                sheet.layoutParams.height = screenHeight   // حداکثر ارتفاع
                sheet.requestLayout()
                behavior.isFitToContents = false
                behavior.expandedOffset = 0
                behavior.state = BottomSheetBehavior.STATE_COLLAPSED

                // Threshold برای Fullscreen واقعی
                val fullScreenThreshold = 0.97f

                behavior.addBottomSheetCallback(object : BottomSheetBehavior.BottomSheetCallback() {
                    override fun onStateChanged(bottomSheet: View, newState: Int) {
                        when (newState) {
                            BottomSheetBehavior.STATE_EXPANDED -> {
                                wdiget_layout_theme?.visibility = View.GONE
                                allnote?.visibility = View.GONE
                                lineview?.visibility = View.GONE
                                line_all?.visibility = View.VISIBLE

                               val slideIn = ObjectAnimator.ofFloat(line_all,"translationX",-100f,0f)
                                val fadeIn = ObjectAnimator.ofFloat(line_all,"alpha",0f,5f)

                                AnimatorSet().apply {
                                    playTogether(slideIn,fadeIn)
                                    duration = 150
                                    start()
                                }
                            }
                            else -> {
                                wdiget_layout_theme?.visibility = View.VISIBLE
                                allnote?.visibility = View.VISIBLE
                                lineview?.visibility = View.VISIBLE

                                line_all?.let {
                                    val slideOut = ObjectAnimator.ofFloat(it,"translationX",0f,-100f)
                                    val fadeOut = ObjectAnimator.ofFloat(it,"alpha",5f,0f)

                                    AnimatorSet().apply {
                                        playTogether(slideOut,fadeOut)
                                        duration = 150
                                            addListener(object : AnimatorListenerAdapter() {
                                                override fun onAnimationEnd(animation: Animator) {
                                                    line_all.visibility = View.GONE
                                                    line_all.translationX = 0f
                                                    line_all.alpha = 1f
                                                }
                                            })

                                        start()
                                    }
                                }
                            }
                        }
                    }

                    override fun onSlide(bottomSheet: View, slideOffset: Float) {
                        val window = this@CustomBottomSheet.window ?: return
                        val insetsController = WindowInsetsControllerCompat(window, window.decorView)

                        if (slideOffset >= fullScreenThreshold) {
                            // Fullscreen واقعی → StatusBar سفید و متن تیره
                            bottomSheet.background = context.getDrawable(R.drawable.bottomshet2)
                            window.statusBarColor = Color.WHITE
                            insetsController.isAppearanceLightStatusBars = true
                        } else {
                            // هنوز نیمه یا در حال کشیدن → StatusBar شفاف
                            bottomSheet.background = context.getDrawable(R.drawable.bordershet)
                            window.statusBarColor = Color.TRANSPARENT
                            insetsController.isAppearanceLightStatusBars = false
                        }
                    }
                })
            }
        }
    }

    fun getContentView(): View {
        return findViewById(com.google.android.material.R.id.design_bottom_sheet)!!
    }
}
