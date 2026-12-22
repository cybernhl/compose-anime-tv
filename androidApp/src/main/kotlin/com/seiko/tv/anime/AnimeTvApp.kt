package com.seiko.tv.anime

import android.app.Application
import android.content.Context
import com.seiko.tv.anime.di.initKoin
import me.weishu.reflection.Reflection
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.logger.Level

class AnimeTvApp : Application() {

  override fun attachBaseContext(base: Context) {
    super.attachBaseContext(base)
    Reflection.unseal(base)
  }

  override fun onCreate() {
    super.onCreate()
    initKoin {
      androidLogger(if (BuildConfig.DEBUG) Level.ERROR else Level.NONE)
      androidContext(this@AnimeTvApp)
    }
  }
}
