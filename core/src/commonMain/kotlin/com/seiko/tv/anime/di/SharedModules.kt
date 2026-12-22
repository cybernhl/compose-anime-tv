package com.seiko.tv.anime.di

import com.seiko.tv.anime.di.module.viewModelModule
import org.koin.core.module.Module

/** All shared (commonMain) Koin modules; platform entry points add their own. */
val sharedModules: List<Module> = listOf(commonModules) + serviceModules + viewModelModule
