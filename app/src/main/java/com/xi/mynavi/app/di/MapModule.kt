package com.xi.mynavi.app.di

import android.content.Context
import com.xi.mynavi.data.remote.AMapLocationWrapper
import com.xi.mynavi.data.remote.AMapSearchWrapper
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object MapModule {

    @Provides
    @Singleton
    fun provideLocationWrapper(@ApplicationContext context: Context): AMapLocationWrapper =
        AMapLocationWrapper(context)

    @Provides
    @Singleton
    fun provideSearchWrapper(@ApplicationContext context: Context): AMapSearchWrapper =
        AMapSearchWrapper(context)
}
