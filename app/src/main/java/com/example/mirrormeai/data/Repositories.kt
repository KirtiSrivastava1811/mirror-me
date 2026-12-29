package com.example.mirrormeai.data

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import retrofit2.http.*

interface TwinRepository {
    suspend fun generateTwin(selfieUri: String?, profile: BodyProfile): DigitalTwin
    suspend fun deleteTwin()
}
interface StylistRepository {
    suspend fun reply(message: String, occasion: String, budget: String): String
}
interface ShoppingRepository {
    suspend fun importProduct(urlOrDescription: String): Product
}
interface FriendsRepository {
    suspend fun vote(comparison: OutfitComparison, lookA: Boolean): OutfitComparison
}
interface WardrobeRepository {
    fun observeItems(): Flow<List<WardrobeItem>>
    suspend fun save(item: WardrobeItem)
    suspend fun toggleFavorite(id: String)
    suspend fun delete(item: WardrobeItem)
    suspend fun clear()
}

interface MirrorMeApi {
    @POST("api/auth/login") suspend fun login(@Body body: Map<String, String>): User
    @POST("api/twin/generate") suspend fun generateTwin(@Body body: Map<String, String>): DigitalTwin
    @POST("api/stylist/chat") suspend fun stylist(@Body body: Map<String, String>): Map<String, String>
    @GET("api/wardrobe/items") suspend fun wardrobe(): List<WardrobeItem>
}

class MockTwinRepository : TwinRepository {
    override suspend fun generateTwin(selfieUri: String?, profile: BodyProfile): DigitalTwin {
        delay(900)
        return DigitalTwin(selfieUri, profile)
    }
    override suspend fun deleteTwin() { }
}
class MockStylistRepository : StylistRepository {
    override suspend fun reply(message: String, occasion: String, budget: String): String {
        delay(450)
        return "For $occasion within $budget, try an ivory overshirt with tailored black trousers and champagne accessories. This is a simulated recommendation."
    }
}
class MockShoppingRepository : ShoppingRepository {
    override suspend fun importProduct(urlOrDescription: String): Product {
        delay(500)
        return Product("imported", "Imported statement piece", "Smart shopping", "₹2,499", "Champagne")
    }
}
class MockFriendsRepository : FriendsRepository {
    override suspend fun vote(comparison: OutfitComparison, lookA: Boolean): OutfitComparison =
        if (lookA) comparison.copy(votesA = comparison.votesA + 1) else comparison.copy(votesB = comparison.votesB + 1)
}
class RoomWardrobeRepository(private val dao: WardrobeDao) : WardrobeRepository {
    override fun observeItems(): Flow<List<WardrobeItem>> = dao.observeItems()
    override suspend fun save(item: WardrobeItem) = dao.insertIfAbsent(item)
    override suspend fun toggleFavorite(id: String) = dao.toggleFavorite(id)
    override suspend fun delete(item: WardrobeItem) = dao.delete(item)
    override suspend fun clear() = dao.clear()
}
