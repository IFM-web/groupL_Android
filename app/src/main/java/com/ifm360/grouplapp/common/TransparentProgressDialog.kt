package com.ifm360.grouplapp.common

import android.app.Dialog
import android.content.Context
import android.view.Gravity
import android.view.animation.Animation
import android.view.animation.LinearInterpolator
import android.view.animation.RotateAnimation
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.ifm360.grouplapp.R

class TransparentProgressDialog(context: Context, resourceIdOfImage: Int, message: String) :
    Dialog(context, R.style.TransparentProgressDialog) {

    private val iv: ImageView
    private val tv: TextView

    init {
        val wlmp = window!!.attributes
        wlmp.gravity = Gravity.CENTER_HORIZONTAL
        window!!.attributes = wlmp
        //setTitle(message);
        setCancelable(false)
        setOnCancelListener(null)
        val layout = LinearLayout(context)
        layout.orientation = LinearLayout.VERTICAL
        //        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(LayoutParams.FILL_PARENT, LayoutParams.WRAP_CONTENT);
        val params = LinearLayout.LayoutParams(pxFromDp(context, 40f), pxFromDp(context, 40f))
        iv = ImageView(context)
        tv = TextView(context)
        tv.setPadding(0, pxFromDp(context, 20f), 0, 0)
        tv.textSize = pxFromDp(context, 25f).toFloat()
        iv.setImageResource(resourceIdOfImage)
        tv.text = message

        layout.addView(iv, params)
        layout.addView(tv, params)
        addContentView(layout, params)
    }

    override fun show() {
        if (context != null) {
            try {
                super.show()
            } catch (e: Exception) {
                e.printStackTrace()
            } catch (e: Error) {
                e.printStackTrace()
            }
            val anim = RotateAnimation(
                0.0f,
                360.0f,
                Animation.RELATIVE_TO_SELF,
                .5f,
                Animation.RELATIVE_TO_SELF,
                .5f
            )
            anim.interpolator = LinearInterpolator()
            anim.repeatCount = Animation.INFINITE
            anim.duration = 3000
            iv.animation = anim
            iv.startAnimation(anim)
        }
    }

    fun dpFromPx(context: Context, px: Float): Int {
        return (px / context.resources.displayMetrics.density).toInt()
    }

    fun pxFromDp(context: Context, dp: Float): Int {
        return (dp * context.resources.displayMetrics.density).toInt()
    }
}