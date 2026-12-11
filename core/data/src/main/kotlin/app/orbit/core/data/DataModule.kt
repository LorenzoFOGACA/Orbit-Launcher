package app.orbit.core.data

import app.orbit.core.model.AppIconLoader
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {
    @Binds
    abstract fun bindInstalledApps(impl: LauncherAppsRepository): InstalledAppsRepository

    @Binds
    abstract fun bindFavorites(impl: DataStoreFavoritesRepository): FavoritesRepository

    @Binds
    abstract fun bindAppIconLoader(impl: LauncherAppIconLoader): AppIconLoader
}
