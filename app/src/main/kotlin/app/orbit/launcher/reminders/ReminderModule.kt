package app.orbit.launcher.reminders

import app.orbit.core.data.tasks.TaskReminderScheduler
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ReminderModule {
    @Binds
    @Singleton
    abstract fun bindTaskReminderScheduler(
        implementation: WorkManagerTaskReminderScheduler,
    ): TaskReminderScheduler
}
