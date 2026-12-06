package com.a206734.siramiq.data.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.google.android.gms.location.CurrentLocationRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

// ╔══════════════════════════════════════════════════════════════╗
//  PROJECT 2 · 支柱 4 —— 硬件传感器（GPS / 定位）
//
//  作业原文："utilize at least one on-device sensor (e.g., Camera,
//  GPS/Location, Accelerometer)"。选 GPS 的理由：灌溉本来就发生在
//  **某一块具体的地**上，坐标有业务含义，不是为用传感器而用。
//
//  坐标干两件事：
//    ① 发给 Open-Meteo 换回这块地未来四天的降雨预报；
//    ② 随社区上报存进 Firestore，让邻居知道漏在哪块地。
//
//  ⭐ 为什么代码里有三层回退（Fused → 平台 GPS → 最后已知位置）？
//    真机上 Fused 通常一次就够。但在**模拟器/没有 Play services 的
//    设备**上，Fused 可能因为网络定位被关掉而返回 null。
//    这时候直接报「没有定位」是错的 —— 机器明明有 GPS。
//    所以改成逐层降级，最后一层连缓存都算，只有三层全空才认输。
//    这也是「外部输入默认会失败」这条原则的落地。
//
//  ⭐ Live Q&A 必问：为什么用 FusedLocationProvider，不直接用
//    LocationManager？
//    -> Fused 会把 GPS、Wi-Fi、基站的定位结果融合成一个更省电、
//       更稳的位置；LocationManager 只给你单个 provider 的原始结果。
//       这里的顺序是「先 Fused，再退回平台」—— 两者都用，各取所长。
//
//  ⭐ 权限为什么要运行时申请？
//    -> 位置是危险权限（dangerous permission）。只在 Manifest 里
//       声明不够，Android 6 起必须运行时申请；用户拒绝后代码必须
//       优雅降级，不能崩 —— 见 LocationPermission.granted() 与
//       下面每一层的 try/catch。
// ╚══════════════════════════════════════════════════════════════╝

object LocationPermission {

    /** FINE 或 COARSE 任一给了就算能用：粗定位也够算天气。 */
    fun granted(context: Context): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }
}

class LocationProvider(private val context: Context) {

    private val fused = LocationServices.getFusedLocationProviderClient(context)

    /**
     * 取当前位置：三层回退，任一层拿到就返回。
     * 三层都失败返回 null —— 调用方必须能接受「没有坐标」，
     * 而不是把 null 当成 0.0 发出去查天气（0,0 在几内亚湾）。
     */
    @SuppressLint("MissingPermission")
    suspend fun current(): Location? {
        return fusedCurrent() ?: platformGpsCurrent() ?: lastKnown()
    }

    // ---------- 第 1 层：Fused（省电、融合） ----------
    @SuppressLint("MissingPermission")
    private suspend fun fusedCurrent(): Location? {
        return try {
            val request = CurrentLocationRequest.Builder()
                .setPriority(Priority.PRIORITY_BALANCED_POWER_ACCURACY)
                .setMaxUpdateAgeMillis(120_000)
                .setDurationMillis(8_000)
                .build()
            fused.getCurrentLocation(request, null).await()
        } catch (t: Throwable) {
            null
        }
    }

    // ---------- 第 2 层：平台 GPS（模拟器就靠这一层） ----------
    @SuppressLint("MissingPermission")
    private suspend fun platformGpsCurrent(): Location? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return null
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return null

        return withTimeoutOrNull(12_000) {
            suspendCancellableCoroutine { continuation ->
                try {
                    manager.getCurrentLocation(
                        LocationManager.GPS_PROVIDER,
                        null,
                        ContextCompat.getMainExecutor(context)
                    ) { location ->
                        if (continuation.isActive) continuation.resume(location)
                    }
                } catch (t: Throwable) {
                    if (continuation.isActive) continuation.resume(null)
                }
            }
        }
    }

    // ---------- 第 3 层：任何 provider 的最后已知位置 ----------
    @SuppressLint("MissingPermission")
    private fun lastKnown(): Location? {
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return null
        return try {
            manager.getProviders(true)
                .mapNotNull { provider ->
                    runCatching { manager.getLastKnownLocation(provider) }.getOrNull()
                }
                .maxByOrNull { it.time }
        } catch (t: Throwable) {
            null
        }
    }
}
