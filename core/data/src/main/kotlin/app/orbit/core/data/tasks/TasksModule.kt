package app.orbit.core.data.tasks

import android.content.Context
import androidx.room.Room
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object TasksDatabaseModule {
    @Provides
    @Singleton
    fun provideOrbitDatabase(
        @ApplicationContext context: Context,
    ): OrbitDatabase = Room.databaseBuilder(
        context,
        OrbitDatabase::class.java,
        "orbit.db",
    ).build()

    @Provides
    fun provideTaskDao(database: OrbitDatabase): TaskDao = database.taskDao()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class TasksRepositoryModule {
    @Binds
    @Singleton
    abstract fun bindTaskRepository(implementation: RoomTaskRepository): TaskRepository
}
