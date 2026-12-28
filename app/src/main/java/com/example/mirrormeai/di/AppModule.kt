package com.example.mirrormeai.di

import android.content.Context
import androidx.room.Room
import com.example.mirrormeai.data.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides @Singleton
    fun database(@ApplicationContext context: Context): MirrorMeDatabase =
        Room.databaseBuilder(context, MirrorMeDatabase::class.java, "mirrorme.db").fallbackToDestructiveMigration().build()

    @Provides @Singleton fun wardrobeRepository(db: MirrorMeDatabase): WardrobeRepository = RoomWardrobeRepository(db.wardrobeDao())
    @Provides @Singleton fun twinRepository(): TwinRepository = MockTwinRepository()
    @Provides @Singleton fun stylistRepository(): StylistRepository = MockStylistRepository()
    @Provides @Singleton fun shoppingRepository(): ShoppingRepository = MockShoppingRepository()
    @Provides @Singleton fun friendsRepository(): FriendsRepository = MockFriendsRepository()
    @Provides @Singleton fun retrofit(): Retrofit = Retrofit.Builder().baseUrl("https://example.invalid/").build()
}
