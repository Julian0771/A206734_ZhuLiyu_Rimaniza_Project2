package com.a206734.siramiq

// ╔══════════════════════════════════════════════════════════════╗
//  ■ 模板仪器测试（Android Studio 新建工程时自动生成）
//
//  做的事只有一件：在真机/模拟器上取一次包名，断言它等于
//  com.a206734.siramiq。用来确认测试进程能连上被测 App，
//  不是业务测试，和六屏功能无关。
//  ⭐ 讲师若问「这测什么」：测的是包名，模板默认内容。
// ╚══════════════════════════════════════════════════════════════╝

import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4

import org.junit.Test
import org.junit.runner.RunWith

import org.junit.Assert.*

/**
 * Instrumented test, which will execute on an Android device.
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
@RunWith(AndroidJUnit4::class)
class ExampleInstrumentedTest {
    @Test
    fun useAppContext() {
        // Context of the app under test.
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals("com.a206734.siramiq", appContext.packageName)
    }
}