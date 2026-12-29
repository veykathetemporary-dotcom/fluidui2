package com.fluidui2.hooks

import android.util.Log
import de.robv.android.xposed.IXposedHookLoadPackage
import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XposedBridge
import de.robv.android.xposed.XposedHelpers
import de.robv.android.xposed.callbacks.XC_LoadPackage

/**
 * Legacy Xposed entry point: compatible with LSPosed's classic XposedBridge loader.
 * We only replace the dialog after our overlay has actually been attached. If any
 * Samsung-specific assumption fails, the original Samsung dialog remains untouched.
 */
class FluidEntry : IXposedHookLoadPackage {
    override fun handleLoadPackage(lpparam: XC_LoadPackage.LoadPackageParam) {
        if (lpparam.packageName != "com.android.systemui") return
        val candidates = listOf(
            "com.android.systemui.volume.VolumeDialogImpl",
            "com.android.systemui.volume.VolumeDialog"
        )
        var hooked = false
        for (name in candidates) {
            try {
                val target = XposedHelpers.findClassIfExists(name, lpparam.classLoader) ?: continue
                if (target.declaredMethods.none { it.name == "showH" }) continue
                XposedBridge.hookAllMethods(target, "showH", object : XC_MethodHook() {
                    override fun beforeHookedMethod(param: MethodHookParam) {
                        try {
                            val context = XposedHelpers.getObjectField(param.thisObject, "mContext") as? android.content.Context
                                ?: de.robv.android.xposed.AndroidAppHelper.currentApplication()
                                ?: return
                            if (FluidVolumeOverlay.show(context)) {
                                // Only consume Samsung/AOSP's panel after our replacement is visible.
                                param.result = null
                            }
                        } catch (t: Throwable) {
                            Log.w("FluidUI2", "Custom volume panel unavailable; keeping stock panel", t)
                        }
                    }
                })
                XposedBridge.hookAllMethods(target, "dismissH", object : XC_MethodHook() {
                    override fun beforeHookedMethod(param: MethodHookParam) {
                        FluidVolumeOverlay.dismiss()
                    }
                })
                hooked = true
                Log.i("FluidUI2", "Hooked SystemUI volume dialog class: $name")
                break
            } catch (t: Throwable) {
                Log.w("FluidUI2", "Could not hook $name; trying next candidate", t)
            }
        }
        if (!hooked) Log.w("FluidUI2", "No known volume dialog class found; Samsung stock panel retained")
    }
}
