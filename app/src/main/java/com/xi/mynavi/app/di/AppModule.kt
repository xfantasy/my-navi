package com.xi.mynavi.app.di

import android.content.Context
import com.xi.mynavi.service.NaviVoiceFilter
import com.xi.mynavi.service.TtsManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideTtsManager(@ApplicationContext context: Context): TtsManager =
        TtsManager(context)

    @Provides
    @Singleton
    fun provideNaviVoiceFilter(): NaviVoiceFilter = NaviVoiceFilter()
}
