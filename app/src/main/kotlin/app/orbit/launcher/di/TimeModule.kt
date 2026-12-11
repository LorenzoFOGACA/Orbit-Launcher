package app.orbit.launcher.di

import app.orbit.core.common.time.SystemTimeSource
import app.orbit.core.common.time.TimeSource
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object TimeModule {
    @Provides
    @Singleton
    fun provideTimeSource(): TimeSource = SystemTimeSource
}
