package com.a206734.siramiq.data.remote

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.Exclude
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

// ╔══════════════════════════════════════════════════════════════╗
//  PROJECT 2 · 支柱 3 —— Firebase Firestore（社区共享数据）
//
//  作业原文：Cloud Integration —— "Store or backup **shared community
//  data** remotely"。关键词是 shared：不是把自己那条记录备份上去，
//  而是让**别人也能看到**的数据。
//
//  在 SiramIQ 里就是「社区水源墙」：
//    一个农户省下 12 L，或者发现水管漏了，发一条；
//    村里所有人的 App 都会实时多出一行。这是 shared，不是 backup。
//
//  ⭐ Live Q&A 必问：本地已经有 Room 了，为什么还要云端？
//    -> Room 回答「我的记录」；Firestore 回答「全村的水」。
//       前者是私有的、离线的、只有本机看得到；
//       后者是公共的、联网的、所有人看同一份。
//       两个都写，才叫「本地 + 云端」。
//
//  ⭐ 「实时」是怎么来的？
//    -> addSnapshotListener 是长连接推送，不是轮询。
//       Firestore 一有变化就回调，callbackFlow 把它变成一个 Flow，
//       ViewModel 收下、界面重组。用户不用下拉刷新。
// ╚══════════════════════════════════════════════════════════════╝

/** 社区里一条上报。 */
data class CommunityPost(
    val id: String = "",
    val author: String = "",
    val plotName: String = "",
    val millilitres: Int = 0,
    /** SAVED = 节水成果，LEAK = 漏水报告。 */
    val kind: String = KIND_SAVED,
    val message: String = "",
    val latitude: Double? = null,
    val longitude: Double? = null,
    val createdAt: Long = 0L
) {
    // ⚠️ 这三个是「算出来的」，不是存储字段。
    //    Firestore 的 POJO 映射按 getter 序列化，不加 @get:Exclude 就会把
    //    litresText / coordsText / isLeak 一起写进文档 —— 老文档读回来时
    //    又会因为类里没有对应 setter 刷 "No setter/field" 警告。
    @get:Exclude
    val isLeak: Boolean get() = kind == KIND_LEAK

    @get:Exclude
    val litresText: String
        get() = String.format(java.util.Locale.US, "%.2f L", millilitres / 1000.0)

    @get:Exclude
    val coordsText: String
        get() = if (latitude != null && longitude != null) {
            String.format(java.util.Locale.US, "%.4f, %.4f", latitude, longitude)
        } else ""

    companion object {
        const val KIND_SAVED = "SAVED"
        const val KIND_LEAK = "LEAK"
    }
}

class CommunityRepository(private val context: Context) {

    /**
     * 有没有接上 Firebase，只看一件事：默认 FirebaseApp 存不存在。
     * 没放 google-services.json 时它就是空列表 —— 于是 App 照常跑，
     * 社区屏显示一段「怎么配置」的说明，而不是崩掉。
     */
    val isConfigured: Boolean
        get() = FirebaseApp.getApps(context).isNotEmpty()

    private val collection
        get() = FirebaseFirestore.getInstance().collection(COLLECTION)

    /** 实时监听最新 50 条。Flow 一收集就开始收推送，取消收集就断开监听。 */
    fun observePosts(limit: Long = 50): Flow<List<CommunityPost>> = callbackFlow {
        if (!isConfigured) {
            trySend(emptyList())
            awaitClose { }
            return@callbackFlow
        }

        val registration = collection
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(limit)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val posts = snapshot?.documents?.mapNotNull { doc ->
                    // 文档 id 才是权威的 id，模型里那个空字符串不用。
                    doc.toObject(CommunityPost::class.java)?.copy(id = doc.id)
                }.orEmpty()
                trySend(posts)
            }

        // ⭐ callbackFlow 的规矩：收集结束时必须把监听摘掉，
        //    否则屏幕已经没了，回调还在往一个死掉的 channel 里写。
        awaitClose { registration.remove() }
    }

    /** 发一条。await() 把 Firestore 的 Task 变成可挂起的调用。 */
    suspend fun publish(post: CommunityPost) {
        collection.add(
            post.copy(id = "", createdAt = System.currentTimeMillis())
        ).await()
    }

    companion object {
        const val COLLECTION = "community_posts"
    }
}

