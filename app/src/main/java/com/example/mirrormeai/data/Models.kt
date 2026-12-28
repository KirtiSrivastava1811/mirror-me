package com.example.mirrormeai.data

import androidx.room.Entity
import androidx.room.PrimaryKey

data class User(val id: String = "guest", val name: String = "Guest", val email: String = "")
data class BodyProfile(
    val heightCm: Int = 170, val weightKg: Int = 65, val bodyShape: String = "Balanced",
    val shoulderWidth: String = "Average", val bellySize: String = "Average",
    val chestCm: Int? = null, val waistCm: Int? = null, val hipCm: Int? = null,
    val hairstyle: String = "Natural", val skinTone: String = "Warm"
)
data class DigitalTwin(val selfieUri: String?, val profile: BodyProfile, val avatarStyle: String = "Editorial")
data class Product(val id: String, val name: String, val category: String, val price: String, val color: String)
data class GlassesFrame(val id: String, val name: String, val shape: String, val color: String)
data class StylistMessage(val fromUser: Boolean, val text: String)
data class OutfitComparison(val lookA: Product, val lookB: Product, val votesA: Int = 62, val votesB: Int = 38)

@Entity(tableName = "wardrobe_items")
data class WardrobeItem(
    @PrimaryKey val id: String,
    val name: String,
    val category: String,
    val color: String,
    val source: String = "Mock catalog",
    val imageUri: String? = null,
    val favorite: Boolean = false
)

@Entity(tableName = "saved_looks")
data class SavedLook(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val productIds: String
)

@Entity(tableName = "user_preferences")
data class UserPreferences(
    @PrimaryKey val id: Int = 1,
    val onboardingComplete: Boolean = false,
    val guestMode: Boolean = true,
    val language: String = "English"
)
