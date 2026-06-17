package com.example.data.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.local.AppDatabase
import com.example.data.local.entity.CropEntity
import com.example.data.local.entity.UserEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

val Context.dataStore by preferencesDataStore(name = "settings")

class AppRepository(private val context: Context) {
    private val db = AppDatabase.getDatabase(context)
    private val userDao = db.userDao()
    private val cropDao = db.cropDao()
    private val orderDao = db.orderDao()
    private val diseaseDao = db.diseaseReportDao()

    private val LOGGED_IN_USER_ID = stringPreferencesKey("logged_in_user_id")

    val currentUserId: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[LOGGED_IN_USER_ID]
    }

    suspend fun loginUser(userId: String) {
        context.dataStore.edit { prefs ->
            prefs[LOGGED_IN_USER_ID] = userId
        }
    }

    suspend fun logout() {
        context.dataStore.edit { prefs ->
            prefs.remove(LOGGED_IN_USER_ID)
        }
    }

    suspend fun registerUser(user: UserEntity) {
        userDao.insertUser(user)
    }

    suspend fun getUserByEmail(email: String): UserEntity? {
        return userDao.getUserByEmail(email)
    }

    suspend fun getUserByPhone(phone: String): UserEntity? {
        return userDao.getUserByPhone(phone)
    }

    fun getUserById(userId: String): Flow<UserEntity?> {
        return userDao.getUserById(userId)
    }
    
    fun getAllCrops(): Flow<List<CropEntity>> = cropDao.getAllCrops()

    suspend fun insertCrop(crop: CropEntity) {
        cropDao.insertCrop(crop)
    }

    fun getNotificationsByUser(userId: String): Flow<List<com.example.data.local.entity.NotificationEntity>> {
        return db.notificationDao().getNotificationsByUser(userId)
    }

    suspend fun insertNotification(notification: com.example.data.local.entity.NotificationEntity) {
        db.notificationDao().insertNotification(notification)
    }

    // Pre-populate mock data for demonstration
    suspend fun prePopulateData() {
        // Prepopulate only if empty
        val adminUser = userDao.getUserByEmail("admin@agriconnect.com")
        if (adminUser == null) {
            val sampleFarmer = UserEntity(
                userId = "farmer123",
                fullName = "Ramesh Kumar",
                email = "ramesh@example.com",
                phoneNumber = "9876543210",
                role = "Farmer",
                address = "123 Green Village",
                state = "Punjab",
                district = "Ludhiana",
                verificationStatus = "Verified",
                isVerified = true
            )
            val sampleAdmin = UserEntity(
                userId = "admin123",
                fullName = "Admin user",
                email = "admin@agriconnect.com",
                phoneNumber = "0000000000",
                role = "Admin",
                address = "HQ",
                state = "Delhi",
                district = "New Delhi",
                verificationStatus = "Verified",
                isVerified = true
            )
            val sampleBuyer = UserEntity(
                userId = "buyer123",
                fullName = "SuperMart India",
                email = "buyer@supermart.com",
                phoneNumber = "9998887776",
                role = "Buyer",
                address = "Market Square",
                state = "Maharashtra",
                district = "Mumbai",
                verificationStatus = "Verified",
                isVerified = true
            )
            userDao.insertUser(sampleFarmer)
            userDao.insertUser(sampleAdmin)
            userDao.insertUser(sampleBuyer)

            val predefinedCrops = listOf(
                // Vegetables
                Triple("Tomato", "Vegetables", "https://loremflickr.com/400/400/tomato,crop"),
                Triple("Potato", "Vegetables", "https://loremflickr.com/400/400/potato,crop"),
                Triple("Onion", "Vegetables", "https://loremflickr.com/400/400/onion,crop"),
                Triple("Brinjal", "Vegetables", "https://loremflickr.com/400/400/brinjal,crop"),
                Triple("Carrot", "Vegetables", "https://loremflickr.com/400/400/carrot,crop"),
                Triple("Beetroot", "Vegetables", "https://loremflickr.com/400/400/beetroot,crop"),
                Triple("Cabbage", "Vegetables", "https://loremflickr.com/400/400/cabbage,crop"),
                Triple("Cauliflower", "Vegetables", "https://loremflickr.com/400/400/cauliflower,crop"),
                Triple("Okra", "Vegetables", "https://loremflickr.com/400/400/okra,crop"),
                Triple("Spinach", "Vegetables", "https://loremflickr.com/400/400/spinach,crop"),
                Triple("Cucumber", "Vegetables", "https://loremflickr.com/400/400/cucumber,crop"),
                Triple("Pumpkin", "Vegetables", "https://loremflickr.com/400/400/pumpkin,crop"),
                // Fruits
                Triple("Mango", "Fruits", "https://loremflickr.com/400/400/mango,fruit"),
                Triple("Banana", "Fruits", "https://loremflickr.com/400/400/banana,fruit"),
                Triple("Apple", "Fruits", "https://loremflickr.com/400/400/apple,fruit"),
                Triple("Orange", "Fruits", "https://loremflickr.com/400/400/orange,fruit"),
                Triple("Grapes", "Fruits", "https://loremflickr.com/400/400/grapes,fruit"),
                Triple("Papaya", "Fruits", "https://loremflickr.com/400/400/papaya,fruit"),
                Triple("Guava", "Fruits", "https://loremflickr.com/400/400/guava,fruit"),
                Triple("Watermelon", "Fruits", "https://loremflickr.com/400/400/watermelon,fruit"),
                Triple("Pineapple", "Fruits", "https://loremflickr.com/400/400/pineapple,fruit"),
                Triple("Pomegranate", "Fruits", "https://loremflickr.com/400/400/pomegranate,fruit"),
                // Grains
                Triple("Rice Sona Masuri", "Grains", "https://loremflickr.com/400/400/rice,grain"),
                Triple("Rice Basmati", "Grains", "https://loremflickr.com/400/400/basmati,grain"),
                Triple("Wheat", "Grains", "https://loremflickr.com/400/400/wheat,grain"),
                Triple("Maize", "Grains", "https://loremflickr.com/400/400/maize,grain"),
                Triple("Millet", "Grains", "https://loremflickr.com/400/400/millet,grain"),
                Triple("Sorghum", "Grains", "https://loremflickr.com/400/400/sorghum,grain"),
                // Pulses
                Triple("Red Gram", "Pulses", "https://loremflickr.com/400/400/pulses,grain"),
                Triple("Green Gram", "Pulses", "https://loremflickr.com/400/400/beans,grain"),
                Triple("Black Gram", "Pulses", "https://loremflickr.com/400/400/lentil,grain"),
                Triple("Bengal Gram", "Pulses", "https://loremflickr.com/400/400/chickpea,grain"),
                Triple("Lentils", "Pulses", "https://loremflickr.com/400/400/lentils,grain"),
                // Oil Seeds
                Triple("Groundnut", "Oil Seeds", "https://loremflickr.com/400/400/groundnut,crop"),
                Triple("Soybean", "Oil Seeds", "https://loremflickr.com/400/400/soybean,crop"),
                Triple("Sunflower Seeds", "Oil Seeds", "https://loremflickr.com/400/400/sunflower,seeds"),
                Triple("Mustard Seeds", "Oil Seeds", "https://loremflickr.com/400/400/mustard,seeds"),
                Triple("Sesame", "Oil Seeds", "https://loremflickr.com/400/400/sesame,seeds"),
                // Commercial Crops
                Triple("Cotton", "Commercial Crops", "https://loremflickr.com/400/400/cotton,crop"),
                Triple("Sugarcane", "Commercial Crops", "https://loremflickr.com/400/400/sugarcane,crop"),
                Triple("Tea Leaves", "Commercial Crops", "https://loremflickr.com/400/400/tea,plantation"),
                Triple("Coffee Beans", "Commercial Crops", "https://loremflickr.com/400/400/coffee,beans"),
                Triple("Rubber", "Commercial Crops", "https://loremflickr.com/400/400/rubber,tree"),
                // Spices
                Triple("Guntur Red Chilli", "Spices", "https://loremflickr.com/400/400/chilli,spice"),
                Triple("Turmeric", "Spices", "https://loremflickr.com/400/400/turmeric,spice"),
                Triple("Coriander", "Spices", "https://loremflickr.com/400/400/coriander,spice"),
                Triple("Cumin", "Spices", "https://loremflickr.com/400/400/cumin,spice"),
                Triple("Cardamom", "Spices", "https://loremflickr.com/400/400/cardamom,spice"),
                Triple("Black Pepper", "Spices", "https://loremflickr.com/400/400/blackpepper,spice")
            )

            val locations = listOf("Punjab", "Gujarat", "Maharashtra", "Andhra Pradesh", "Telangana", "Karnataka", "Tamil Nadu", "UP", "MP", "Rajasthan")

            predefinedCrops.forEachIndexed { index, crop ->
                val basePrice = 20.0 + (index % 10) * 15.0
                val qty = 50.0 + (index % 5) * 100.0
                val location = locations[index % locations.size]

                val entity = CropEntity(
                    cropId = UUID.randomUUID().toString(),
                    cropName = crop.first,
                    category = crop.second,
                    quantity = qty,
                    pricePerKg = basePrice,
                    description = "Freshly harvested ${crop.first} from local farms. Organic and high quality crop ready for transport.",
                    imageUrl = crop.third,
                    sellerId = sampleFarmer.userId,
                    location = location,
                    harvestDate = System.currentTimeMillis() - 86400000L * (index % 7),
                    status = "Available"
                )
                cropDao.insertCrop(entity)
            }
        }
    }
}
